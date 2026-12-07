package com.szkingdom.module.tokensync;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.handler.LoginSuccess;

/**
 * 登录成功处理包装器：保留 KOCA 原响应逻辑，并将内网 token 同步到外网 Redis。
 */
public class TokenSyncLoginSuccess implements LoginSuccess<HttpServletRequest, HttpServletResponse> {

    private static final Logger LOGGER = LoggerFactory.getLogger(TokenSyncLoginSuccess.class);

    private static final String AUTHORIZATION_HEADER = "Authorization";

    private final LoginSuccess<HttpServletRequest, HttpServletResponse> delegate;

    private final OuterRedisTokenSyncService tokenSyncService;

    public TokenSyncLoginSuccess(LoginSuccess<HttpServletRequest, HttpServletResponse> delegate,
        OuterRedisTokenSyncService tokenSyncService) {
        this.delegate = delegate;
        this.tokenSyncService = tokenSyncService;
    }

    @Override
    public void onLoginSuccess(HttpServletRequest request, HttpServletResponse response,
        TrustedPrincipal trustedPrincipal) {
        String token = normalizeToken(response.getHeader(AUTHORIZATION_HEADER));
        if (StringUtils.isNotBlank(token)) {
            try {
                tokenSyncService.syncLoginToken(token, trustedPrincipal);
            } catch (Exception e) {
                LOGGER.warn("提交外网 Redis token 登录同步任务失败，用户号={}", trustedPrincipal.getUserNo(), e);
            }
        }
        delegate.onLoginSuccess(request, response, trustedPrincipal);
    }

    private String normalizeToken(String token) {
        if (StringUtils.isBlank(token)) {
            return token;
        }
        return StringUtils.removeStart(token, "Bearer ");
    }
}
