/*
 * <p>文件名称: GatewayAccessAppServiceImpl.java</p>
 * <p>项目描述: KOCA 金证云原生平台 v1.3.0</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */

package com.szkingdom.koca.auth.security.accessapp.meta;

import com.szkingdom.koca.auth.bean.AccessApp;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.config.AccessAppProperties;
import com.szkingdom.koca.auth.constanst.SecurityConstants;
import com.szkingdom.koca.auth.security.utils.WebfluxIpUtils;
import com.szkingdom.koca.auth.service.AccessAppAuthMetaManager;
import com.szkingdom.koca.auth.service.AccessAppWebfluxService;
import com.szkingdom.koca.auth.util.AccessAppUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpMethod;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.util.ObjectUtils;
import org.springframework.web.server.ServerWebExchange;

import java.util.HashSet;
import java.util.List;

/**
 * 第三方应用授权网关处实现.
 *
 * @author PengShuai
 * @since 1.6.0
 */
public class DefaultAccessAppWebfluxServiceImpl implements AccessAppWebfluxService {

    private static final Logger logger = LoggerFactory.getLogger(DefaultAccessAppWebfluxServiceImpl.class);

    private AccessAppAuthMetaManager accessAppAuthMetaManager;

    private AccessAppProperties authAccessAppProperties;

    public void setAccessAppAuthMetaManager(AccessAppAuthMetaManager accessAppAuthMetaManager) {
        this.accessAppAuthMetaManager = accessAppAuthMetaManager;
    }

    public void setAuthAccessAppProperties(AccessAppProperties authAccessAppProperties) {
        this.authAccessAppProperties = authAccessAppProperties;
    }

    @Override
    public TrustedPrincipal authenticate(ServerWebExchange serverWebExchange) {

        if (accessAppAuthMetaManager == null) {
            return null;
        }

        AccessAppProperties.RequestDefaultPolicy requestPolicy =
                authAccessAppProperties.getRequestSign().getDefaultPolicy();
        String appKey = "";
        if (SecurityConstants.AccessApp.GET_SIGN_FROM_HEADER.equals(requestPolicy.getAppKeyParamPosition())) {
            List<String> appKeys = serverWebExchange.getRequest().getHeaders().get(requestPolicy.getAppKeyParamName());
            if (appKeys != null && !appKeys.isEmpty()) {
                appKey = appKeys.get(0);
            }
        }
        if (ObjectUtils.isEmpty(appKey)) {
            return null;
        }
        AccessApp accessApp = accessAppAuthMetaManager.queryAccessApp(appKey);
        if (accessApp == null) {
            return null;
        }
        String sign = null;
        if (SecurityConstants.AccessApp.GET_SIGN_FROM_HEADER.equals(requestPolicy.getSignParamPosition())) {
            List<String> signs = serverWebExchange.getRequest().getHeaders().get(requestPolicy.getSignParamName());
            if (signs != null && !signs.isEmpty()) {
                sign = signs.get(0);
            }
        }
        String timestamp = "";
        List<String> timestamps = serverWebExchange.getRequest().getHeaders().get("timestamp");
        if (timestamps != null && !timestamps.isEmpty()) {
            timestamp = timestamps.get(0);
        }
        Boolean isAccessSuccess = AccessAppUtil.isAccessSuccess(requestPolicy, accessApp, appKey, sign, timestamp);
        if (isAccessSuccess) {
            if (hasPermission(serverWebExchange.getRequest(), appKey)) {
                TrustedPrincipal trustedPrincipal = new TrustedPrincipal();
                trustedPrincipal.setUserNo(appKey);
                trustedPrincipal.setUserType("app");
                trustedPrincipal.setAuthRoles(new HashSet<>());

                return trustedPrincipal;
            }
        }
        return null;

    }

    private boolean hasPermission(ServerHttpRequest request, String appKey) {
        String requestFullPath = request.getPath().value();
        HttpMethod method = request.getMethod();
        String methodName = method.name();
        String ip = WebfluxIpUtils.getIp(request);
        return AccessAppUtil.hasPermission(appKey, requestFullPath, accessAppAuthMetaManager, ip, methodName);
    }
}
