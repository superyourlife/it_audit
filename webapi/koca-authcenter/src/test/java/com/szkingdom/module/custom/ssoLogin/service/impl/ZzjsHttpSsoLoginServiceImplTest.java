package com.szkingdom.module.custom.ssoLogin.service.impl;

import com.szkingdom.koca.admin.user.dao.UserOrgInfoDao;
import com.szkingdom.koca.admin.user.service.UserInfoService;
import com.szkingdom.koca.admin.user.vo.response.UserInfoResponseVo;
import com.szkingdom.koca.auth.security.authentication.token.TokenAuthHandlerDelegate;
import com.szkingdom.module.custom.ssoLogin.client.ZzjsHttpCasClient;
import com.szkingdom.module.custom.ssoLogin.exception.ZzjsHttpSsoErrorCode;
import com.szkingdom.module.custom.ssoLogin.exception.ZzjsHttpSsoLoginException;
import com.szkingdom.module.custom.ssoLogin.model.ZzjsHttpAuthenticationSuccess;
import com.szkingdom.module.custom.ssoLogin.model.ZzjsHttpCasAttributes;
import com.szkingdom.module.custom.ssoLogin.model.ZzjsHttpCasResponse;
import com.szkingdom.module.custom.ssoLogin.model.ZzjsHttpServiceResponse;
import com.szkingdom.module.custom.ssoLogin.vo.response.SsoLoginResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ZzjsHttpSsoLoginServiceImplTest {

    private ZzjsHttpCasClient casClient;
    private ZzjsHttpUserProvisioningService provisioningService;
    private UserInfoService userInfoService;
    private UserOrgInfoDao userOrgInfoDao;
    private TokenAuthHandlerDelegate tokenAuthHandlerDelegate;
    private ZzjsHttpSsoLoginServiceImpl service;

    @BeforeEach
    void setUp() {
        casClient = mock(ZzjsHttpCasClient.class);
        provisioningService = mock(ZzjsHttpUserProvisioningService.class);
        userInfoService = mock(UserInfoService.class);
        userOrgInfoDao = mock(UserOrgInfoDao.class);
        tokenAuthHandlerDelegate = mock(TokenAuthHandlerDelegate.class);
        service = new ZzjsHttpSsoLoginServiceImpl(
                casClient,
                provisioningService,
                userInfoService,
                userOrgInfoDao,
                tokenAuthHandlerDelegate);
        when(provisioningService.normalizeExternalUserId(any()))
                .thenAnswer(invocation -> {
                    String id = invocation.getArgument(0, String.class);
                    if (id == null) {
                        return null;
                    }
                    String normalized = id.trim();
                    return normalized.isEmpty() ? null : normalized;
                });
        when(userInfoService.getRoleSet(anyString())).thenReturn(Collections.emptySet());
        when(tokenAuthHandlerDelegate.createToken(any())).thenReturn("token-123");
    }

    @Test
    void shouldLoginUsingOnlyCasAttributesId() {
        ZzjsHttpCasAttributes attributes = attributes();
        when(casClient.validateTicket("ticket-1")).thenReturn(response(attributes, "admin"));
        UserInfoResponseVo localUser = localUser("CAS_NEW");
        when(provisioningService.resolveLocalUser("admin", attributes)).thenReturn(localUser);

        SsoLoginResponse response = service.login("ticket-1");

        assertEquals(0, response.getStatus());
        assertEquals("token-123", response.getToken());
        assertEquals("admin", response.getUser());
        assertEquals("admin", response.getUserId());
        assertEquals("admin", response.getAccount());
        assertFalse(response.getGuest());
        verify(provisioningService).resolveLocalUser("admin", attributes);
    }

    @Test
    void shouldAllowNonNormalLocalUserAsGuestWithoutLoadingRoles() {
        ZzjsHttpCasAttributes attributes = attributes();
        when(casClient.validateTicket("ticket-guest")).thenReturn(response(attributes, "admin"));
        UserInfoResponseVo localUser = localUser("CAS_LOCKED");
        localUser.setUserStatus("3");
        when(provisioningService.resolveLocalUser("admin", attributes)).thenReturn(localUser);

        SsoLoginResponse response = service.login("ticket-guest");

        assertEquals("token-123", response.getToken());
        assertTrue(response.getGuest());
        verify(userInfoService, never()).getRoleSet(anyString());
    }

    @Test
    void shouldRejectBlankIdEvenWhenAccountAndUserArePresent() {
        ZzjsHttpCasAttributes attributes = attributes();
        attributes.setId(" ");
        when(casClient.validateTicket("ticket-2")).thenReturn(response(attributes, "admin"));

        ZzjsHttpSsoLoginException exception = assertThrows(
                ZzjsHttpSsoLoginException.class,
                () -> service.login("ticket-2"));

        assertEquals("ZZJS_HTTP_TICKET_CHECK_FAIL", exception.getCode());
        verify(provisioningService, never()).resolveLocalUser(any(), any());
    }

    @Test
    void shouldRejectLockedExternalAccount() {
        ZzjsHttpCasAttributes attributes = attributes();
        attributes.setAccountLocked("T");
        when(casClient.validateTicket("ticket-3")).thenReturn(response(attributes, "admin"));

        ZzjsHttpSsoLoginException exception = assertThrows(
                ZzjsHttpSsoLoginException.class,
                () -> service.login("ticket-3"));

        assertEquals("ZHONGXINJIANTOU_USER_STATUS_LOCK", exception.getCode());
        verify(provisioningService, never()).resolveLocalUser(any(), any());
    }

    @Test
    void shouldRejectDisabledExternalAccount() {
        ZzjsHttpCasAttributes attributes = attributes();
        attributes.setAccountEnabled("F");
        when(casClient.validateTicket("ticket-4")).thenReturn(response(attributes, "admin"));

        ZzjsHttpSsoLoginException exception = assertThrows(
                ZzjsHttpSsoLoginException.class,
                () -> service.login("ticket-4"));

        assertEquals("ZHONGXINJIANTOU_USER_STATUS_CANCEL", exception.getCode());
        verify(provisioningService, never()).resolveLocalUser(any(), any());
    }

    @Test
    void shouldPropagateAutoProvisionDisabledError() {
        ZzjsHttpCasAttributes attributes = attributes();
        when(casClient.validateTicket("ticket-5")).thenReturn(response(attributes, "admin"));
        when(provisioningService.resolveLocalUser("admin", attributes))
                .thenThrow(new ZzjsHttpSsoLoginException(
                        ZzjsHttpSsoErrorCode.ZZJS_HTTP_AUTO_PROVISION_DISABLED));

        ZzjsHttpSsoLoginException exception = assertThrows(
                ZzjsHttpSsoLoginException.class,
                () -> service.login("ticket-5"));

        assertEquals("ZZJS_HTTP_AUTO_PROVISION_DISABLED", exception.getCode());
    }

    private ZzjsHttpCasResponse response(ZzjsHttpCasAttributes attributes, String user) {
        ZzjsHttpAuthenticationSuccess success = new ZzjsHttpAuthenticationSuccess();
        success.setUser(user);
        success.setAttributes(attributes);
        ZzjsHttpServiceResponse serviceResponse = new ZzjsHttpServiceResponse();
        serviceResponse.setAuthenticationSuccess(success);
        ZzjsHttpCasResponse response = new ZzjsHttpCasResponse();
        response.setServiceResponse(serviceResponse);
        return response;
    }

    private ZzjsHttpCasAttributes attributes() {
        ZzjsHttpCasAttributes attributes = new ZzjsHttpCasAttributes();
        attributes.setId("admin");
        attributes.setAccount("admin");
        attributes.setName("管理员");
        attributes.setAccountLocked("F");
        attributes.setAccountEnabled("T");
        return attributes;
    }

    private UserInfoResponseVo localUser(String userNo) {
        UserInfoResponseVo user = new UserInfoResponseVo();
        user.setUserNo(userNo);
        user.setUserCode("zzjs_http");
        user.setUserName("管理员");
        user.setUserType("0");
        user.setUserStatus("0");
        return user;
    }
}
