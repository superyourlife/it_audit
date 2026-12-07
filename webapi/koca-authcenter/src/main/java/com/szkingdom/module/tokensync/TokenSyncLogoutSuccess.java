package com.szkingdom.module.tokensync;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.handler.LogoutSuccess;

/**
 * 退出成功处理包装器：从外网 Redis 删除已同步的 token。
 */
public class TokenSyncLogoutSuccess implements LogoutSuccess<HttpServletRequest, HttpServletResponse> {

    private static final Logger LOGGER = LoggerFactory.getLogger(TokenSyncLogoutSuccess.class);

    private static final String AUTHORIZATION_HEADER = "Authorization";

    private final LogoutSuccess<HttpServletRequest, HttpServletResponse> delegate;

    private final OuterRedisTokenSyncService tokenSyncService;

    public TokenSyncLogoutSuccess(LogoutSuccess<HttpServletRequest, HttpServletResponse> delegate,
        OuterRedisTokenSyncService tokenSyncService) {
        this.delegate = delegate;
        this.tokenSyncService = tokenSyncService;
    }

    @Override
    public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response,
        TrustedPrincipal trustedPrincipal) {
        String token = normalizeToken(request.getHeader(AUTHORIZATION_HEADER));
        if (StringUtils.isBlank(token) && trustedPrincipal != null) {
            token = trustedPrincipal.getAccessToken();
        }
        if (StringUtils.isNotBlank(token)) {
            try {
                tokenSyncService.syncLogoutToken(token);
            } catch (Exception e) {
                LOGGER.warn("提交外网 Redis token 退出同步任务失败", e);
            }
        }
        delegate.onLogoutSuccess(request, response, trustedPrincipal);
    }

    private String normalizeToken(String token) {
        if (StringUtils.isBlank(token)) {
            return token;
        }
        return StringUtils.removeStart(token, "Bearer ");
    }
}
