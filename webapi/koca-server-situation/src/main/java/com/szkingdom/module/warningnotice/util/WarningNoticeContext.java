package com.szkingdom.module.warningnotice.util;

import com.alibaba.fastjson.JSONObject;
import com.szkingdom.koca.admin.tenant.holder.TenantIdHolder;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.context.AuthContextHolder;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

/**
 * 统一封装当前登录用户和机构信息获取逻辑，避免业务层直接依赖认证上下文细节。
 */
public final class WarningNoticeContext {

    private static final String DEFAULT_USER_NO = "system";
    private static final String DEFAULT_USER_NAME = "系统用户";

    /**
     * 工具类不允许实例化。
     */
    private WarningNoticeContext() {
    }

    /**
     * 获取当前登录用户编号；框架上下文不可用时返回系统默认用户。
     */
    public static String currentUserNo() {
        TrustedPrincipal currentUser = currentPrincipal();
        String userNo = currentUser == null ? null : normalizeUserValue(currentUser.getUserNo());
        if (StringUtils.isBlank(userNo) && currentUser != null) {
            userNo = normalizeUserValue(currentUser.getUserCode());
        }
        if (StringUtils.isBlank(userNo) && currentUser != null) {
            userNo = normalizeUserValue(currentUser.getLoginName());
        }
        if (StringUtils.isBlank(userNo)) {
            userNo = currentRequestUserNo();
        }
        return StringUtils.isBlank(userNo) ? DEFAULT_USER_NO : userNo;
    }

    /**
     * 获取当前登录用户名称；框架上下文不可用时返回系统默认用户名称。
     */
    public static String currentUserName() {
        TrustedPrincipal currentUser = currentPrincipal();
        String userName = currentUser == null ? null : normalizeUserValue(currentUser.getUserName());
        if (StringUtils.isBlank(userName) && currentUser != null) {
            userName = normalizeUserValue(currentUser.getName());
        }
        if (StringUtils.isBlank(userName)) {
            userName = currentRequestUserName();
        }
        return StringUtils.isBlank(userName) ? DEFAULT_USER_NAME : userName;
    }

    /**
     * 获取当前登录机构编码，兼容不同认证主体中的 orgCode、orgNo、orgId 字段。
     */
    public static String currentOrgCode() {
        TrustedPrincipal principal = currentPrincipal();
        String orgCode = nestedOrgCode(principal);
        if (StringUtils.isBlank(orgCode)) {
            orgCode = currentRequestOrgCode();
        }
        return StringUtils.defaultString(orgCode);
    }

    /**
     * 获取当前租户编号，优先使用 KOCA 租户上下文，兼容网关透传请求头中的常见租户字段。
     */
    public static String currentTenantId() {
        String tenantId = normalizeTenantId(TenantIdHolder.getTenantId());
        if (StringUtils.isBlank(tenantId)) {
            tenantId = currentRequestTenantId();
        }
        return StringUtils.defaultString(tenantId);
    }

    /**
     * 归一化租户编号，前端或网关传入 null/undefined 字面量时按无租户处理。
     */
    public static String normalizeTenantId(String tenantId) {
        String normalizedTenantId = StringUtils.trimToNull(tenantId);
        if (normalizedTenantId == null
            || "*".equals(normalizedTenantId)
            || "null".equalsIgnoreCase(normalizedTenantId)
            || "undefined".equalsIgnoreCase(normalizedTenantId)) {
            return null;
        }
        return normalizedTenantId;
    }

    /**
     * 获取当前认证主体。
     */
    private static TrustedPrincipal currentPrincipal() {
        try {
            return AuthContextHolder.getPrincipal();
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    /**
     * 从当前请求头或参数中获取租户编号，兼容不同前端/网关命名。
     */
    private static String currentRequestTenantId() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (!(attributes instanceof ServletRequestAttributes)) {
            return "";
        }
        HttpServletRequest request = ((ServletRequestAttributes) attributes).getRequest();
        String tenantId = firstNotBlankNormalizedHeader(request, "tenantId", "tenant-id", "Tenant-Id", "TENANT_ID", "X-Tenant-Id");
        if (StringUtils.isBlank(tenantId)) {
            tenantId = request.getParameter("tenantId");
        }
        return StringUtils.defaultString(normalizeTenantId(tenantId));
    }

    /**
     * 从当前请求中解析用户编号，兼容网关透传请求头和 JWT payload 中的用户信息。
     */
    private static String currentRequestUserNo() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (!(attributes instanceof ServletRequestAttributes)) {
            return "";
        }
        HttpServletRequest request = ((ServletRequestAttributes) attributes).getRequest();
        String userNo = firstNotBlankUserHeader(request, "userNo", "user-no", "User-No", "USER_NO", "X-User-No",
            "userCode", "user-code", "User-Code", "USER_CODE", "X-User-Code", "loginName", "login-name");
        if (StringUtils.isBlank(userNo)) {
            userNo = normalizeUserValue(request.getParameter("userNo"));
        }
        if (StringUtils.isBlank(userNo)) {
            userNo = normalizeUserValue(request.getParameter("userCode"));
        }
        if (StringUtils.isBlank(userNo)) {
            userNo = userNoFromJwt(request.getHeader("Authorization"));
        }
        return StringUtils.defaultString(userNo);
    }

    /**
     * 从当前请求中解析用户名称，兼容网关透传请求头和 JWT payload 中的用户信息。
     */
    private static String currentRequestUserName() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (!(attributes instanceof ServletRequestAttributes)) {
            return "";
        }
        HttpServletRequest request = ((ServletRequestAttributes) attributes).getRequest();
        String userName = firstNotBlankUserHeader(request, "userName", "user-name", "User-Name", "USER_NAME",
            "X-User-Name", "nickName", "nick-name", "realName", "real-name");
        if (StringUtils.isBlank(userName)) {
            userName = normalizeUserValue(request.getParameter("userName"));
        }
        if (StringUtils.isBlank(userName)) {
            userName = userNameFromJwt(request.getHeader("Authorization"));
        }
        return StringUtils.defaultString(userName);
    }

    /**
     * 从当前请求中解析机构编码，兼容网关透传请求头和 JWT payload 中的机构信息。
     */
    private static String currentRequestOrgCode() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (!(attributes instanceof ServletRequestAttributes)) {
            return "";
        }
        HttpServletRequest request = ((ServletRequestAttributes) attributes).getRequest();
        String orgCode = firstNotBlankHeader(request, "orgCode", "org-code", "Org-Code", "ORG_CODE", "X-Org-Code");
        if (StringUtils.isBlank(orgCode)) {
            orgCode = request.getParameter("orgCode");
        }
        if (StringUtils.isBlank(orgCode)) {
            orgCode = orgCodeFromJwt(request.getHeader("Authorization"));
        }
        return StringUtils.defaultString(StringUtils.trimToNull(orgCode));
    }

    /**
     * 按候选名称读取第一个非空请求头。
     */
    private static String firstNotBlankNormalizedHeader(HttpServletRequest request, String... headerNames) {
        for (String headerName : headerNames) {
            String value = normalizeTenantId(request.getHeader(headerName));
            if (StringUtils.isNotBlank(value)) {
                return value;
            }
        }
        return "";
    }

    /**
     * 按候选名称读取第一个非空请求头。
     */
    private static String firstNotBlankHeader(HttpServletRequest request, String... headerNames) {
        for (String headerName : headerNames) {
            String value = StringUtils.trimToNull(request.getHeader(headerName));
            if (StringUtils.isNotBlank(value)) {
                return value;
            }
        }
        return "";
    }

    /**
     * 按候选名称读取第一个有效用户请求头。
     */
    private static String firstNotBlankUserHeader(HttpServletRequest request, String... headerNames) {
        for (String headerName : headerNames) {
            String value = normalizeUserValue(request.getHeader(headerName));
            if (StringUtils.isNotBlank(value)) {
                return value;
            }
        }
        return "";
    }

    /**
     * 兼容 JWT 中 others.orgInfo.orgCode 这类嵌套机构信息。
     */
    private static String nestedOrgCode(TrustedPrincipal principal) {
        if (principal == null) {
            return "";
        }
        return orgCodeFromContainer(childValue(principal.getOthers(), "orgInfo"));
    }

    /**
     * 解析已通过网关和认证过滤器校验的 JWT，兜底读取 others.orgInfo.orgCode。
     */
    private static String orgCodeFromJwt(String authorization) {
        JSONObject payloadJson = jwtPayload(authorization);
        if (payloadJson == null) {
            return "";
        }
        String orgCode = orgCodeFromContainer(payloadJson.get("orgInfo"));
        if (StringUtils.isNotBlank(orgCode)) {
            return orgCode;
        }
        return orgCodeFromContainer(childValue(payloadJson.get("others"), "orgInfo"));
    }

    private static String userNoFromJwt(String authorization) {
        JSONObject payloadJson = jwtPayload(authorization);
        if (payloadJson == null) {
            return "";
        }
        String userNo = normalizeUserValue(payloadJson.getString("jti"));
        if (StringUtils.isBlank(userNo)) {
            userNo = normalizeUserValue(payloadJson.getString("userCode"));
        }
        if (StringUtils.isBlank(userNo)) {
            userNo = normalizeUserValue(payloadJson.getString("userNo"));
        }
        if (StringUtils.isBlank(userNo)) {
            userNo = normalizeUserValue(payloadJson.getString("loginName"));
        }
        if (StringUtils.isBlank(userNo)) {
            Object others = payloadJson.get("others");
            userNo = normalizeUserValue(childValue(others, "userCode"));
            if (StringUtils.isBlank(userNo)) {
                userNo = normalizeUserValue(childValue(others, "userNo"));
            }
            if (StringUtils.isBlank(userNo)) {
                userNo = normalizeUserValue(childValue(others, "loginName"));
            }
        }
        return StringUtils.defaultString(userNo);
    }

    private static String userNameFromJwt(String authorization) {
        JSONObject payloadJson = jwtPayload(authorization);
        if (payloadJson == null) {
            return "";
        }
        String userName = normalizeUserValue(payloadJson.getString("sub"));
        if (StringUtils.isBlank(userName)) {
            userName = normalizeUserValue(payloadJson.getString("userName"));
        }
        if (StringUtils.isBlank(userName)) {
            userName = normalizeUserValue(payloadJson.getString("name"));
        }
        if (StringUtils.isBlank(userName)) {
            Object others = payloadJson.get("others");
            userName = normalizeUserValue(childValue(others, "userName"));
            if (StringUtils.isBlank(userName)) {
                userName = normalizeUserValue(childValue(others, "realName"));
            }
            if (StringUtils.isBlank(userName)) {
                userName = normalizeUserValue(childValue(others, "nickName"));
            }
        }
        return StringUtils.defaultString(userName);
    }

    /**
     * 解析已通过网关和认证过滤器校验的 JWT payload。
     */
    private static JSONObject jwtPayload(String authorization) {
        String token = StringUtils.removeStartIgnoreCase(StringUtils.defaultString(authorization), "Bearer ");
        String[] parts = token.split("\\.");
        if (parts.length < 2) {
            return null;
        }
        try {
            String payload = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
            return JSONObject.parseObject(payload);
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private static String normalizeUserValue(Object userValue) {
        String normalizedUserValue = StringUtils.trimToNull(stringValue(userValue));
        if (normalizedUserValue == null
            || "unknown".equalsIgnoreCase(normalizedUserValue)
            || "null".equalsIgnoreCase(normalizedUserValue)
            || "undefined".equalsIgnoreCase(normalizedUserValue)) {
            return null;
        }
        return normalizedUserValue;
    }

    private static Object invokeObjectGetter(Object target, String methodName) {
        if (target == null) {
            return null;
        }
        try {
            Method method = target.getClass().getMethod(methodName);
            return method.invoke(target);
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }

    private static Object childValue(Object target, String fieldName) {
        if (target instanceof Map<?, ?>) {
            return ((Map<?, ?>) target).get(fieldName);
        }
        String methodSuffix = StringUtils.capitalize(fieldName);
        Object value = invokeObjectGetter(target, "get" + methodSuffix);
        if (value == null) {
            value = invokeObjectGetter(target, fieldName);
        }
        return value;
    }

    private static String orgCodeFromContainer(Object orgInfo) {
        if (orgInfo == null) {
            return "";
        }
        String orgCode = stringValue(childValue(orgInfo, "orgCode"));
        if (StringUtils.isBlank(orgCode)) {
            orgCode = stringValue(childValue(orgInfo, "orgNo"));
        }
        if (StringUtils.isBlank(orgCode)) {
            orgCode = stringValue(childValue(orgInfo, "orgId"));
        }
        return orgCode;
    }

    private static String stringValue(Object value) {
        return value == null ? "" : String.valueOf(value);
    }
}
