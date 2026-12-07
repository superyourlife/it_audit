package com.szkingdom.module.custom.ssoLogin.service.impl;

import com.szkingdom.koca.admin.user.dao.UserBaseInfoDao;
import com.szkingdom.koca.admin.user.service.UserInfoService;
import com.szkingdom.koca.admin.user.vo.request.UserInfoRequestVo;
import com.szkingdom.koca.admin.user.vo.response.UserInfoResponseVo;
import com.szkingdom.module.custom.ssoLogin.dao.ZzjsExternalIdentityDao;
import com.szkingdom.module.custom.ssoLogin.exception.ZzjsExternalUserProvisioningException;
import com.szkingdom.module.custom.ssoLogin.model.ZzjsExternalIdentity;
import com.szkingdom.module.custom.ssoLogin.model.ZzjsExternalUserProfile;
import com.szkingdom.module.custom.ssoLogin.service.ZzjsExternalUserProvisioningPolicy;
import com.szkingdom.module.custom.ssoLogin.util.ZzjsExternalUserNoGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ZzjsExternalUserRegistrationServiceTest {

    private UserBaseInfoDao userBaseInfoDao;
    private UserInfoService userInfoService;
    private ZzjsExternalIdentityDao externalIdentityDao;
    private ZzjsExternalUserNoGenerator userNoGenerator;
    private ZzjsExternalUserProvisioningPolicy policy;
    private ZzjsExternalUserRegistrationService service;

    @BeforeEach
    void setUp() {
        userBaseInfoDao = mock(UserBaseInfoDao.class);
        userInfoService = mock(UserInfoService.class);
        externalIdentityDao = mock(ZzjsExternalIdentityDao.class);
        userNoGenerator = mock(ZzjsExternalUserNoGenerator.class);
        policy = mock(ZzjsExternalUserProvisioningPolicy.class);
        service = new ZzjsExternalUserRegistrationService(
                userBaseInfoDao,
                userInfoService,
                externalIdentityDao,
                userNoGenerator);
        when(policy.getProvider()).thenReturn("zzjs_http");
        when(policy.getUserNoPrefix()).thenReturn("CAS_");
        when(policy.getUserCode()).thenReturn("zzjs_http");
        when(policy.getRemark()).thenReturn("中证技术 HTTP CAS 自动开户");
        when(policy.getFallbackNamePrefix()).thenReturn("证网");
    }

    @Test
    void shouldCreateUserAndBindingWithCommonFieldMapping() {
        ZzjsExternalUserProfile profile =
                new ZzjsExternalUserProfile("张三", " 138 0013 8000 ", "zhangsan@example.com");
        UserInfoResponseVo localUser = localUser("CAS_TEST");
        when(userNoGenerator.nextUserNo("CAS_")).thenReturn("CAS_TEST");
        when(userBaseInfoDao.getInfoByUserNo("CAS_TEST")).thenReturn(localUser);

        UserInfoResponseVo result = service.createUserAndBinding(policy, "admin", profile);

        assertEquals(localUser, result);
        ArgumentCaptor<UserInfoRequestVo> userCaptor = ArgumentCaptor.forClass(UserInfoRequestVo.class);
        verify(userInfoService).saveUserInfo(userCaptor.capture());
        UserInfoRequestVo request = userCaptor.getValue();
        assertEquals("CAS_TEST", request.getUserNo());
        assertEquals("0", request.getUserType());
        assertEquals("zzjs_http", request.getUserCode());
        assertEquals("张三", request.getUserName());
        assertEquals("99", request.getIdType());
        assertEquals("1", request.getIdCode());
        assertEquals("13800138000", request.getMobileTel());
        assertEquals("zhangsan@example.com", request.getEmail());
        assertNull(request.getUserIcon());
        assertTrue(request.isCreateFlag());

        ArgumentCaptor<ZzjsExternalIdentity> identityCaptor =
                ArgumentCaptor.forClass(ZzjsExternalIdentity.class);
        verify(externalIdentityDao).insert(identityCaptor.capture());
        ZzjsExternalIdentity identity = identityCaptor.getValue();
        assertEquals("zzjs_http", identity.getProvider());
        assertEquals("admin", identity.getExternalUserId());
        assertEquals("CAS_TEST", identity.getLocalUserNo());
        assertEquals(ZzjsExternalUserProvisioningService.BINDING_STATUS_ACTIVE,
                identity.getBindingStatus());
        assertNotNull(identity.getCreateTime());
        assertNotNull(identity.getLastLoginTime());
    }

    @Test
    void shouldGenerateStableNameWhenSourceNameIsMissingOrTooLong() {
        when(userNoGenerator.nextUserNo("CAS_")).thenReturn("CAS_TEST");
        when(userBaseInfoDao.getInfoByUserNo("CAS_TEST")).thenReturn(localUser("CAS_TEST"));

        service.createUserAndBinding(
                policy, "admin", new ZzjsExternalUserProfile(null, null, null));
        ArgumentCaptor<UserInfoRequestVo> missingCaptor =
                ArgumentCaptor.forClass(UserInfoRequestVo.class);
        verify(userInfoService).saveUserInfo(missingCaptor.capture());
        String missingName = missingCaptor.getValue().getUserName();
        assertTrue(missingName.startsWith("证网_"));
        assertTrue(missingName.length() <= 32);

        String longName =
                "这是一个超过三十二字符长度限制的证网用户姓名用于测试生成占位名称并继续增加长度";
        service.createUserAndBinding(
                policy, "admin", new ZzjsExternalUserProfile(longName, null, null));
        ArgumentCaptor<UserInfoRequestVo> longCaptor =
                ArgumentCaptor.forClass(UserInfoRequestVo.class);
        verify(userInfoService, org.mockito.Mockito.times(2)).saveUserInfo(longCaptor.capture());
        String generatedLongName = longCaptor.getAllValues().get(1).getUserName();
        assertTrue(generatedLongName.matches(".{20}_[0-9A-F]{8}"));
        assertTrue(generatedLongName.length() <= 32);
    }

    @Test
    void shouldFailWhenCreatedUserCannotBeReadBack() {
        when(userNoGenerator.nextUserNo("CAS_")).thenReturn("CAS_TEST");

        ZzjsExternalUserProvisioningException exception = assertThrows(
                ZzjsExternalUserProvisioningException.class,
                () -> service.createUserAndBinding(
                        policy, "admin", new ZzjsExternalUserProfile("张三", null, null)));

        assertEquals(ZzjsExternalUserProvisioningException.Reason.LOCAL_USER_MISSING,
                exception.getReason());
    }

    private UserInfoResponseVo localUser(String userNo) {
        UserInfoResponseVo user = new UserInfoResponseVo();
        user.setUserNo(userNo);
        user.setUserCode("zzjs_http");
        user.setUserName("张三");
        user.setUserType("0");
        user.setUserStatus("0");
        return user;
    }
}
