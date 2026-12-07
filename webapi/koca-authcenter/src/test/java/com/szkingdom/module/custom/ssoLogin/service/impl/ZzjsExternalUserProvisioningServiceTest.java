package com.szkingdom.module.custom.ssoLogin.service.impl;

import com.szkingdom.koca.admin.user.dao.UserBaseInfoDao;
import com.szkingdom.koca.admin.user.model.UserInfoBase;
import com.szkingdom.koca.admin.user.vo.response.UserInfoResponseVo;
import com.szkingdom.module.custom.ssoLogin.dao.ZzjsExternalIdentityDao;
import com.szkingdom.module.custom.ssoLogin.dao.ZzjsLocalUserDao;
import com.szkingdom.module.custom.ssoLogin.exception.ZzjsExternalUserProvisioningException;
import com.szkingdom.module.custom.ssoLogin.exception.ZzjsHttpSsoLoginException;
import com.szkingdom.module.custom.ssoLogin.model.ZzjsExternalIdentity;
import com.szkingdom.module.custom.ssoLogin.model.ZzjsExternalUserProfile;
import com.szkingdom.module.custom.ssoLogin.service.ZzjsExternalUserProvisioningPolicy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ZzjsExternalUserProvisioningServiceTest {

    private ZzjsExternalIdentityDao externalIdentityDao;
    private UserBaseInfoDao userBaseInfoDao;
    private ZzjsLocalUserDao localUserDao;
    private ZzjsExternalUserRegistrationService registrationService;
    private ZzjsExternalUserProvisioningPolicy policy;
    private ZzjsExternalUserProvisioningService service;

    @BeforeEach
    void setUp() {
        externalIdentityDao = mock(ZzjsExternalIdentityDao.class);
        userBaseInfoDao = mock(UserBaseInfoDao.class);
        localUserDao = mock(ZzjsLocalUserDao.class);
        registrationService = mock(ZzjsExternalUserRegistrationService.class);
        policy = mock(ZzjsExternalUserProvisioningPolicy.class);
        service = new ZzjsExternalUserProvisioningService(
                externalIdentityDao, userBaseInfoDao, localUserDao, registrationService);
        when(policy.getProvider()).thenReturn("zzjs_http");
        when(policy.isAutoProvisionEnabled()).thenReturn(true);
        when(policy.isClearRemoteAvatarEnabled()).thenReturn(false);
    }

    @Test
    void shouldResolveBoundUserAndRefreshProfile() {
        ZzjsExternalIdentity binding = binding("admin", "CAS_EXISTING");
        UserInfoResponseVo localUser = localUser("CAS_EXISTING");
        when(externalIdentityDao.getByExternalUserId("zzjs_http", "admin")).thenReturn(binding);
        when(userBaseInfoDao.getInfoByUserNo("CAS_EXISTING")).thenReturn(localUser);
        when(userBaseInfoDao.updateByObject(any(UserInfoBase.class))).thenReturn(true);

        UserInfoResponseVo result = service.resolveOrProvision(
                policy, "admin", new ZzjsExternalUserProfile("李四", "13800138000", "a@b.com"));

        assertEquals(localUser, result);
        verify(userBaseInfoDao).updateByObject(any(UserInfoBase.class));
        verify(externalIdentityDao).updateLastLoginTime(anyString(), anyString(), any());
        verify(registrationService, never()).createUserAndBinding(any(), anyString(), any());
    }

    @Test
    void shouldClearRemoteAvatarOnlyWhenPolicyRequiresIt() {
        ZzjsExternalIdentity binding = binding("zhangsan", "WX_EXISTING");
        binding.setProvider("zzjs_we_chat");
        UserInfoResponseVo localUser = localUser("WX_EXISTING");
        localUser.setUserIcon("https://example.com/avatar.png");
        when(policy.getProvider()).thenReturn("zzjs_we_chat");
        when(policy.isClearRemoteAvatarEnabled()).thenReturn(true);
        when(externalIdentityDao.getByExternalUserId("zzjs_we_chat", "zhangsan"))
                .thenReturn(binding);
        when(userBaseInfoDao.getInfoByUserNo("WX_EXISTING")).thenReturn(localUser);
        when(userBaseInfoDao.updateByObject(any(UserInfoBase.class))).thenReturn(true);

        service.resolveOrProvision(
                policy, "zhangsan", new ZzjsExternalUserProfile(null, null, null));

        org.mockito.ArgumentCaptor<UserInfoBase> captor =
                org.mockito.ArgumentCaptor.forClass(UserInfoBase.class);
        verify(userBaseInfoDao).updateByObject(captor.capture());
        assertEquals("", captor.getValue().getUserIcon());
    }

    @Test
    void shouldProvisionWhenBindingDoesNotExist() {
        UserInfoResponseVo localUser = localUser("CAS_NEW");
        when(externalIdentityDao.getByExternalUserId("zzjs_http", "admin")).thenReturn(null);
        when(registrationService.createUserAndBinding(
                any(), anyString(), any(ZzjsExternalUserProfile.class)))
                .thenReturn(localUser);

        UserInfoResponseVo result = service.resolveOrProvision(
                policy, "admin", new ZzjsExternalUserProfile("张三", null, null));

        assertEquals(localUser, result);
        verify(registrationService).createUserAndBinding(
                org.mockito.ArgumentMatchers.same(policy),
                org.mockito.ArgumentMatchers.eq("admin"),
                any(ZzjsExternalUserProfile.class));
    }

    @Test
    void shouldRejectUnboundUserWhenAutoProvisionDisabled() {
        when(policy.isAutoProvisionEnabled()).thenReturn(false);
        when(externalIdentityDao.getByExternalUserId("zzjs_http", "admin")).thenReturn(null);

        ZzjsExternalUserProvisioningException exception = assertThrows(
                ZzjsExternalUserProvisioningException.class,
                () -> service.resolveOrProvision(
                        policy, "admin", new ZzjsExternalUserProfile("张三", null, null)));

        assertEquals(ZzjsExternalUserProvisioningException.Reason.AUTO_PROVISION_DISABLED,
                exception.getReason());
        verify(registrationService, never()).createUserAndBinding(any(), anyString(), any());
    }

    @Test
    void shouldRejectInactiveBinding() {
        ZzjsExternalIdentity binding = binding("admin", "CAS_EXISTING");
        binding.setBindingStatus("1");
        when(externalIdentityDao.getByExternalUserId("zzjs_http", "admin")).thenReturn(binding);

        ZzjsExternalUserProvisioningException exception = assertThrows(
                ZzjsExternalUserProvisioningException.class,
                () -> service.resolveOrProvision(
                        policy, "admin", new ZzjsExternalUserProfile("张三", null, null)));

        assertEquals(ZzjsExternalUserProvisioningException.Reason.BINDING_INACTIVE,
                exception.getReason());
    }

    @Test
    void shouldRejectBindingWhenLocalUserIsMissing() {
        when(externalIdentityDao.getByExternalUserId("zzjs_http", "admin"))
                .thenReturn(binding("admin", "CAS_MISSING"));

        ZzjsExternalUserProvisioningException exception = assertThrows(
                ZzjsExternalUserProvisioningException.class,
                () -> service.resolveOrProvision(
                        policy, "admin", new ZzjsExternalUserProfile("张三", null, null)));

        assertEquals(ZzjsExternalUserProvisioningException.Reason.LOCAL_USER_MISSING,
                exception.getReason());
    }

    @Test
    void shouldRepairMissingBindingByMobile() {
        ZzjsExternalIdentity binding = binding("13594587991", "CAS_MISSING");
        binding.setProvider("zzjs_we_chat");
        UserInfoResponseVo localUser = localUser("CAS_EXISTING");
        ZzjsExternalUserProfile profile =
                new ZzjsExternalUserProfile("张三", "13800138000", null);
        when(policy.getProvider()).thenReturn("zzjs_we_chat");
        when(externalIdentityDao.getByExternalUserId("zzjs_we_chat", "13594587991"))
                .thenReturn(binding);
        when(userBaseInfoDao.getInfoByUserNo("CAS_MISSING")).thenReturn(null);
        when(localUserDao.getUserNosByMobileTel("13800138000"))
                .thenReturn(List.of("CAS_EXISTING"));
        when(userBaseInfoDao.getInfoByUserNo("CAS_EXISTING")).thenReturn(localUser);
        when(externalIdentityDao.updateLocalUserNo(
                "zzjs_we_chat", "13594587991", "CAS_MISSING", "CAS_EXISTING", any()))
                .thenReturn(1);
        when(userBaseInfoDao.updateByObject(any(UserInfoBase.class))).thenReturn(true);

        UserInfoResponseVo result = service.resolveOrProvision(
                policy, "13594587991", profile);

        assertEquals(localUser, result);
        assertEquals("CAS_EXISTING", binding.getLocalUserNo());
        verify(externalIdentityDao).updateLocalUserNo(
                "zzjs_we_chat", "13594587991", "CAS_MISSING", "CAS_EXISTING", any());
        verify(externalIdentityDao).updateLastLoginTime(anyString(), anyString(), any());
    }

    @Test
    void shouldNotOverwriteExistingProfileWithEmptyValues() {
        service.refreshProfile(
                "CAS_EXISTING", new ZzjsExternalUserProfile(" ", null, ""));

        verify(userBaseInfoDao, never()).updateByObject(any(UserInfoBase.class));
    }

    @Test
    void shouldRejectCancelledLocalUser() {
        UserInfoResponseVo localUser = localUser("CAS_EXISTING");
        localUser.setUserStatus("2");
        when(externalIdentityDao.getByExternalUserId("zzjs_http", "admin"))
                .thenReturn(binding("admin", "CAS_EXISTING"));
        when(userBaseInfoDao.getInfoByUserNo("CAS_EXISTING")).thenReturn(localUser);

        ZzjsHttpSsoLoginException exception = assertThrows(
                ZzjsHttpSsoLoginException.class,
                () -> service.resolveOrProvision(
                        policy, "admin", new ZzjsExternalUserProfile("张三", null, null)));

        assertEquals("ZHONGXINJIANTOU_USER_STATUS_CANCEL", exception.getCode());
    }

    @Test
    void shouldRejectLockedLocalUser() {
        assertLocalStatusRejected("3", "ZHONGXINJIANTOU_USER_STATUS_LOCK");
    }

    @Test
    void shouldRejectFrozenLocalUser() {
        assertLocalStatusRejected("1", "ZHONGXINJIANTOU_USER_STATUS_FREEZE");
    }

    @Test
    void shouldRecoverConcurrentProvisioningConflict() {
        ZzjsExternalIdentity binding = binding("admin", "CAS_CONCURRENT");
        UserInfoResponseVo localUser = localUser("CAS_CONCURRENT");
        ZzjsExternalUserProfile profile = new ZzjsExternalUserProfile("张三", null, null);
        when(externalIdentityDao.getByExternalUserId("zzjs_http", "admin"))
                .thenReturn(null, binding);
        when(registrationService.createUserAndBinding(policy, "admin", profile))
                .thenThrow(new DataIntegrityViolationException("duplicate"));
        when(userBaseInfoDao.getInfoByUserNo("CAS_CONCURRENT")).thenReturn(localUser);

        UserInfoResponseVo result = service.resolveOrProvision(policy, "admin", profile);

        assertEquals(localUser, result);
        verify(externalIdentityDao).updateLastLoginTime(anyString(), anyString(), any());
    }

    private void assertLocalStatusRejected(String userStatus, String expectedCode) {
        UserInfoResponseVo localUser = localUser("CAS_EXISTING");
        localUser.setUserStatus(userStatus);
        when(externalIdentityDao.getByExternalUserId("zzjs_http", "admin"))
                .thenReturn(binding("admin", "CAS_EXISTING"));
        when(userBaseInfoDao.getInfoByUserNo("CAS_EXISTING")).thenReturn(localUser);

        ZzjsHttpSsoLoginException exception = assertThrows(
                ZzjsHttpSsoLoginException.class,
                () -> service.resolveOrProvision(
                        policy, "admin", new ZzjsExternalUserProfile("张三", null, null)));

        assertEquals(expectedCode, exception.getCode());
    }

    private ZzjsExternalIdentity binding(String externalUserId, String localUserNo) {
        ZzjsExternalIdentity binding = new ZzjsExternalIdentity();
        binding.setProvider("zzjs_http");
        binding.setExternalUserId(externalUserId);
        binding.setLocalUserNo(localUserNo);
        binding.setBindingStatus(ZzjsExternalUserProvisioningService.BINDING_STATUS_ACTIVE);
        return binding;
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
