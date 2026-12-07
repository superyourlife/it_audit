package com.szkingdom.module.custom.ssoLogin.service.impl;

import com.szkingdom.koca.admin.user.vo.response.UserInfoResponseVo;
import com.szkingdom.module.custom.ssoLogin.config.ZzjsHttpSsoLoginProperties;
import com.szkingdom.module.custom.ssoLogin.exception.ZzjsExternalUserProvisioningException;
import com.szkingdom.module.custom.ssoLogin.exception.ZzjsHttpSsoLoginException;
import com.szkingdom.module.custom.ssoLogin.model.ZzjsExternalUserProfile;
import com.szkingdom.module.custom.ssoLogin.model.ZzjsHttpCasAttributes;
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

class ZzjsHttpUserProvisioningServiceTest {

    private ZzjsExternalUserProvisioningService provisioningService;
    private ZzjsHttpSsoLoginProperties properties;
    private ZzjsHttpUserProvisioningService service;

    @BeforeEach
    void setUp() {
        provisioningService = mock(ZzjsExternalUserProvisioningService.class);
        properties = mock(ZzjsHttpSsoLoginProperties.class);
        service = new ZzjsHttpUserProvisioningService(provisioningService, properties);
    }

    @Test
    void shouldTrimButPreserveCasIdCase() {
        assertEquals("AdminUser", service.normalizeExternalUserId("  AdminUser  "));
        assertNull(service.normalizeExternalUserId(" "));
    }

    @Test
    void shouldAllowExternalIdUpToColumnLimit() {
        String externalId = "a".repeat(
                ZzjsHttpUserProvisioningService.EXTERNAL_USER_ID_MAX_LENGTH);

        assertEquals(externalId, service.normalizeExternalUserId(externalId));
    }

    @Test
    void shouldRejectExternalIdBeyondColumnLimit() {
        String externalId = "a".repeat(
                ZzjsHttpUserProvisioningService.EXTERNAL_USER_ID_MAX_LENGTH + 1);

        ZzjsHttpSsoLoginException exception = assertThrows(
                ZzjsHttpSsoLoginException.class,
                () -> service.normalizeExternalUserId(externalId));

        assertEquals("ZZJS_HTTP_TICKET_CHECK_FAIL", exception.getCode());
    }

    @Test
    void shouldDelegateWithCasPolicyAndProfile() {
        ZzjsHttpCasAttributes attributes = attributes();
        UserInfoResponseVo localUser = localUser();
        when(properties.isAutoProvisionEnabled()).thenReturn(true);
        when(provisioningService.resolveOrProvision(any(), any(), any())).thenReturn(localUser);

        UserInfoResponseVo result = service.resolveLocalUser("admin", attributes);

        assertEquals(localUser, result);
        ArgumentCaptor<ZzjsExternalUserProfile> profileCaptor =
                ArgumentCaptor.forClass(ZzjsExternalUserProfile.class);
        verify(provisioningService).resolveOrProvision(
                org.mockito.ArgumentMatchers.same(service),
                org.mockito.ArgumentMatchers.eq("admin"),
                profileCaptor.capture());
        assertEquals("管理员", profileCaptor.getValue().getName());
        assertEquals("13800138000", profileCaptor.getValue().getMobile());
        assertEquals("admin@example.com", profileCaptor.getValue().getEmail());
        assertEquals("zzjs_http", service.getProvider());
        assertEquals("CAS_", service.getUserNoPrefix());
        assertEquals("zzjs_http", service.getUserCode());
        assertEquals("证网", service.getFallbackNamePrefix());
        assertEquals(false, service.isClearRemoteAvatarEnabled());
    }

    @Test
    void shouldMapAutoProvisionDisabledToCasErrorCode() {
        when(provisioningService.resolveOrProvision(any(), any(), any()))
                .thenThrow(new ZzjsExternalUserProvisioningException(
                        ZzjsExternalUserProvisioningException.Reason.AUTO_PROVISION_DISABLED,
                        "disabled"));

        ZzjsHttpSsoLoginException exception = assertThrows(
                ZzjsHttpSsoLoginException.class,
                () -> service.resolveLocalUser("admin", attributes()));

        assertEquals("ZZJS_HTTP_AUTO_PROVISION_DISABLED", exception.getCode());
    }

    @Test
    void shouldMapInactiveBindingToCasErrorCode() {
        when(provisioningService.resolveOrProvision(any(), any(), any()))
                .thenThrow(new ZzjsExternalUserProvisioningException(
                        ZzjsExternalUserProvisioningException.Reason.BINDING_INACTIVE,
                        "inactive"));

        ZzjsHttpSsoLoginException exception = assertThrows(
                ZzjsHttpSsoLoginException.class,
                () -> service.resolveLocalUser("admin", attributes()));

        assertEquals("ZZJS_HTTP_BINDING_CONFLICT", exception.getCode());
    }

    private ZzjsHttpCasAttributes attributes() {
        ZzjsHttpCasAttributes attributes = new ZzjsHttpCasAttributes();
        attributes.setId("admin");
        attributes.setName("管理员");
        attributes.setTelephone("13800138000");
        attributes.setEmail("admin@example.com");
        return attributes;
    }

    private UserInfoResponseVo localUser() {
        UserInfoResponseVo user = new UserInfoResponseVo();
        user.setUserNo("CAS_TEST");
        user.setUserStatus("0");
        return user;
    }
}
