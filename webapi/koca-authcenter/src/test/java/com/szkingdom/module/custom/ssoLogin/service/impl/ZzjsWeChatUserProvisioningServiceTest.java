package com.szkingdom.module.custom.ssoLogin.service.impl;

import com.szkingdom.koca.admin.user.vo.response.UserInfoResponseVo;
import com.szkingdom.module.custom.ssoLogin.config.ZzjsWeChatSsoLoginProperties;
import com.szkingdom.module.custom.ssoLogin.exception.ZzjsExternalUserProvisioningException;
import com.szkingdom.module.custom.ssoLogin.exception.ZzjsHttpSsoLoginException;
import com.szkingdom.module.custom.ssoLogin.model.ZzjsExternalUserProfile;
import com.szkingdom.module.custom.ssoLogin.model.ZzjsWeChatUserDetailResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ZzjsWeChatUserProvisioningServiceTest {

    private ZzjsExternalUserProvisioningService provisioningService;
    private ZzjsWeChatSsoLoginProperties properties;
    private ZzjsWeChatUserProvisioningService service;

    @BeforeEach
    void setUp() {
        provisioningService = mock(ZzjsExternalUserProvisioningService.class);
        properties = mock(ZzjsWeChatSsoLoginProperties.class);
        service = new ZzjsWeChatUserProvisioningService(provisioningService, properties);
    }

    @Test
    void shouldNormalizeUserIdToLowerCase() {
        assertEquals("zhangsan", service.normalizeUserId("  ZhangSan  "));
        assertNull(service.normalizeUserId(" "));
    }

    @Test
    void shouldDelegateWithWeChatPolicyAndProfile() {
        ZzjsWeChatUserDetailResponse detail = detail();
        UserInfoResponseVo localUser = localUser();
        when(properties.isAutoProvisionEnabled()).thenReturn(true);
        when(provisioningService.resolveOrProvision(any(), any(), any())).thenReturn(localUser);

        UserInfoResponseVo result = service.resolveLocalUser("zhangsan", detail);

        assertEquals(localUser, result);
        ArgumentCaptor<ZzjsExternalUserProfile> profileCaptor =
                ArgumentCaptor.forClass(ZzjsExternalUserProfile.class);
        verify(provisioningService).resolveOrProvision(
                org.mockito.ArgumentMatchers.same(service),
                org.mockito.ArgumentMatchers.eq("zhangsan"),
                profileCaptor.capture());
        assertEquals("张三", profileCaptor.getValue().getName());
        assertEquals("13800138000", profileCaptor.getValue().getMobile());
        assertEquals("a@b.com", profileCaptor.getValue().getEmail());
        assertEquals("zzjs_we_chat", service.getProvider());
        assertEquals("WX_", service.getUserNoPrefix());
        assertEquals("wechat", service.getUserCode());
        assertEquals("企微", service.getFallbackNamePrefix());
        assertEquals(true, service.isClearRemoteAvatarEnabled());
    }

    @Test
    void shouldMapAutoProvisionDisabledToWeChatErrorCode() {
        when(provisioningService.resolveOrProvision(any(), any(), any()))
                .thenThrow(new ZzjsExternalUserProvisioningException(
                        ZzjsExternalUserProvisioningException.Reason.AUTO_PROVISION_DISABLED,
                        "disabled"));

        ZzjsHttpSsoLoginException exception = assertThrows(
                ZzjsHttpSsoLoginException.class,
                () -> service.resolveLocalUser("zhangsan", detail()));

        assertEquals("WE_CHAT_AUTO_PROVISION_DISABLED", exception.getCode());
    }

    @Test
    void shouldMapMissingLocalUserToWeChatErrorCode() {
        when(provisioningService.resolveOrProvision(any(), any(), any()))
                .thenThrow(new ZzjsExternalUserProvisioningException(
                        ZzjsExternalUserProvisioningException.Reason.LOCAL_USER_MISSING,
                        "missing"));

        ZzjsHttpSsoLoginException exception = assertThrows(
                ZzjsHttpSsoLoginException.class,
                () -> service.resolveLocalUser("zhangsan", detail()));

        assertEquals("WE_CHAT_LOCAL_USER_INVALID", exception.getCode());
    }

    private ZzjsWeChatUserDetailResponse detail() {
        ZzjsWeChatUserDetailResponse detail = new ZzjsWeChatUserDetailResponse();
        detail.setUserId("zhangsan");
        detail.setName("张三");
        detail.setMobile("13800138000");
        detail.setEmail("a@b.com");
        detail.setStatus(1);
        return detail;
    }

    private UserInfoResponseVo localUser() {
        UserInfoResponseVo user = new UserInfoResponseVo();
        user.setUserNo("WX_TEST");
        user.setUserStatus("0");
        return user;
    }
}
