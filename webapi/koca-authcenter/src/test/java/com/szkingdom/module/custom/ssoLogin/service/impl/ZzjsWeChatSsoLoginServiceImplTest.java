package com.szkingdom.module.custom.ssoLogin.service.impl;

import com.szkingdom.koca.admin.user.dao.UserOrgInfoDao;
import com.szkingdom.koca.admin.user.service.UserInfoService;
import com.szkingdom.koca.admin.user.vo.response.UserInfoResponseVo;
import com.szkingdom.koca.auth.security.authentication.token.TokenAuthHandlerDelegate;
import com.szkingdom.module.custom.ssoLogin.client.ZzjsWeChatClient;
import com.szkingdom.module.custom.ssoLogin.exception.ZzjsHttpSsoErrorCode;
import com.szkingdom.module.custom.ssoLogin.exception.ZzjsHttpSsoLoginException;
import com.szkingdom.module.custom.ssoLogin.model.ZzjsWeChatUserDetailResponse;
import com.szkingdom.module.custom.ssoLogin.model.ZzjsWeChatUserInfoResponse;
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

class ZzjsWeChatSsoLoginServiceImplTest {

    private ZzjsWeChatClient weChatClient;
    private ZzjsWeChatUserProvisioningService provisioningService;
    private UserInfoService userInfoService;
    private UserOrgInfoDao userOrgInfoDao;
    private TokenAuthHandlerDelegate tokenAuthHandlerDelegate;
    private ZzjsWeChatSsoLoginServiceImpl service;

    @BeforeEach
    void setUp() {
        weChatClient = mock(ZzjsWeChatClient.class);
        provisioningService = mock(ZzjsWeChatUserProvisioningService.class);
        userInfoService = mock(UserInfoService.class);
        userOrgInfoDao = mock(UserOrgInfoDao.class);
        tokenAuthHandlerDelegate = mock(TokenAuthHandlerDelegate.class);
        service = new ZzjsWeChatSsoLoginServiceImpl(
                weChatClient,
                provisioningService,
                userInfoService,
                userOrgInfoDao,
                tokenAuthHandlerDelegate);
        when(provisioningService.normalizeUserId(anyString()))
                .thenAnswer(invocation -> invocation.getArgument(0, String.class).trim().toLowerCase());
        when(userInfoService.getRoleSet(anyString())).thenReturn(Collections.emptySet());
        when(tokenAuthHandlerDelegate.createToken(any())).thenReturn("token-123");
    }

    @Test
    void shouldResolveUserAndLogin() {
        ZzjsWeChatUserDetailResponse detail = detail("zhangsan", 1);
        UserInfoResponseVo localUser = localUser("WX_NEW");
        when(weChatClient.getUserInfo("code-1")).thenReturn(userInfo("ZhangSan"));
        when(weChatClient.getUserDetail("zhangsan")).thenReturn(detail);
        when(provisioningService.resolveLocalUser("zhangsan", detail)).thenReturn(localUser);

        SsoLoginResponse response = service.login("code-1");

        assertEquals(0, response.getStatus());
        assertEquals("token-123", response.getToken());
        assertEquals("zhangsan", response.getUserId());
        assertEquals("code-1", response.getCode());
        assertFalse(response.getGuest());
        verify(provisioningService).resolveLocalUser("zhangsan", detail);
    }

    @Test
    void shouldAllowNonNormalLocalUserAsGuestWithoutLoadingRoles() {
        ZzjsWeChatUserDetailResponse detail = detail("zhangsan", 1);
        UserInfoResponseVo localUser = localUser("WX_LOCKED");
        localUser.setUserStatus("1");
        when(weChatClient.getUserInfo("code-guest")).thenReturn(userInfo("zhangsan"));
        when(weChatClient.getUserDetail("zhangsan")).thenReturn(detail);
        when(provisioningService.resolveLocalUser("zhangsan", detail)).thenReturn(localUser);

        SsoLoginResponse response = service.login("code-guest");

        assertEquals("token-123", response.getToken());
        assertTrue(response.getGuest());
        verify(userInfoService, never()).getRoleSet(anyString());
    }

    @Test
    void shouldRejectInactiveWeChatMemberBeforeResolvingUser() {
        when(weChatClient.getUserInfo("code-3")).thenReturn(userInfo("zhangsan"));
        when(weChatClient.getUserDetail("zhangsan")).thenReturn(detail("zhangsan", 2));

        ZzjsHttpSsoLoginException exception = assertThrows(
                ZzjsHttpSsoLoginException.class,
                () -> service.login("code-3"));

        assertEquals("WE_CHAT_USER_UNAVAILABLE", exception.getCode());
        verify(provisioningService, never()).resolveLocalUser(anyString(), any());
    }

    @Test
    void shouldPropagateProvisioningError() {
        ZzjsWeChatUserDetailResponse detail = detail("zhangsan", 1);
        when(weChatClient.getUserInfo("code-4")).thenReturn(userInfo("zhangsan"));
        when(weChatClient.getUserDetail("zhangsan")).thenReturn(detail);
        when(provisioningService.resolveLocalUser("zhangsan", detail))
                .thenThrow(new ZzjsHttpSsoLoginException(
                        ZzjsHttpSsoErrorCode.WE_CHAT_AUTO_PROVISION_DISABLED));

        ZzjsHttpSsoLoginException exception = assertThrows(
                ZzjsHttpSsoLoginException.class,
                () -> service.login("code-4"));

        assertEquals("WE_CHAT_AUTO_PROVISION_DISABLED", exception.getCode());
    }

    @Test
    void shouldRejectBlankCode() {
        ZzjsHttpSsoLoginException exception = assertThrows(
                ZzjsHttpSsoLoginException.class,
                () -> service.login(" "));

        assertEquals("CAS_INVALID_PARAM", exception.getCode());
        verify(weChatClient, never()).getUserInfo(anyString());
    }

    private ZzjsWeChatUserInfoResponse userInfo(String userId) {
        ZzjsWeChatUserInfoResponse response = new ZzjsWeChatUserInfoResponse();
        response.setUserId(userId);
        return response;
    }

    private ZzjsWeChatUserDetailResponse detail(String userId, int status) {
        ZzjsWeChatUserDetailResponse detail = new ZzjsWeChatUserDetailResponse();
        detail.setUserId(userId);
        detail.setStatus(status);
        detail.setName("张三");
        return detail;
    }

    private UserInfoResponseVo localUser(String userNo) {
        UserInfoResponseVo user = new UserInfoResponseVo();
        user.setUserNo(userNo);
        user.setUserCode("wechat");
        user.setUserName("张三");
        user.setUserType("0");
        user.setUserStatus("0");
        return user;
    }
}
