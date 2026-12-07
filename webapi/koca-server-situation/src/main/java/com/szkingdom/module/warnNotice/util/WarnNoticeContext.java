package com.szkingdom.module.warnNotice.util;

import com.alibaba.fastjson.JSONObject;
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

public final class WarnNoticeContext {

    private static final String DEFAULT_USER_ID = "system";
    private static final String DEFAULT_USER_NAME = "系统用户";

    private WarnNoticeContext() {
    }

    public static String currentUserId() {
        TrustedPrincipal principal = currentPrincipal();
        String userId = principal == null ? null : firstNotBlank(principal.getUserNo(), principal.getUserCode(), principal.getLoginName());
        if (StringUtils.isBlank(userId)) {
            userId = requestValue("userNo", "userCode", "loginName", "X-User-No", "X-User-Code");
        }
        if (StringUtils.isBlank(userId)) {
            userId = jwtValue("jti", "userCode", "userNo", "loginName");
        }
        return StringUtils.defaultIfBlank(clean(userId), DEFAULT_USER_ID);
    }

    public static String currentUserName() {
        TrustedPrincipal principal = currentPrincipal();
        String userName = principal == null ? null : firstNotBlank(principal.getUserName(), principal.getName());
        if (StringUtils.isBlank(userName)) {
            userName = requestValue("userName", "realName", "nickName", "X-User-Name");
        }
        if (StringUtils.isBlank(userName)) {
            userName = jwtValue("userName", "realName", "nickName", "sub");
        }
        return StringUtils.defaultIfBlank(clean(userName), DEFAULT_USER_NAME);
    }

    public static String trustedOrgCode() {
        TrustedPrincipal p = currentPrincipal();
        return p == null ? "" : orgCodeFromContainer(childValue(p.getOthers(), "orgInfo"));
    }

    public static String currentOrgCode() {
        TrustedPrincipal principal = currentPrincipal();
        String orgCode = orgCodeFromContainer(childValue(principal == null ? null : principal.getOthers(), "orgInfo"));
        if (StringUtils.isBlank(orgCode)) {
            orgCode = requestValue("orgCode", "org-code", "X-Org-Code");
        }
        if (StringUtils.isBlank(orgCode)) {
            JSONObject payload = jwtPayload();
            orgCode = orgCodeFromContainer(payload == null ? null : payload.get("orgInfo"));
            if (StringUtils.isBlank(orgCode)) {
                orgCode = orgCodeFromContainer(childValue(payload == null ? null : payload.get("others"), "orgInfo"));
            }
        }
        return StringUtils.defaultString(clean(orgCode));
    }

    public static String currentIdIssAgcy() {
        String value = requestValue("id_iss_agcy", "idIssAgcy", "issAgcy", "X-Id-Iss-Agcy");
        if (StringUtils.isBlank(value)) {
            value = jwtValue("id_iss_agcy", "idIssAgcy", "issAgcy");
        }
        return StringUtils.defaultString(clean(value));
    }

    public static String currentAgencyCode() {
        return StringUtils.defaultString(clean(requestValue("agencyCode", "idOrg", "orgCode", "X-Agency-Code")));
    }

    public static String currentAgencyName() {
        String value = requestValue("agencyName", "id_iss_agcy", "idIssAgcy", "X-Agency-Name");
        if (StringUtils.isBlank(value)) {
            value = jwtValue("agencyName", "id_iss_agcy", "idIssAgcy");
        }
        return StringUtils.defaultString(clean(value));
    }

    private static TrustedPrincipal currentPrincipal() {
        try {
            return AuthContextHolder.getPrincipal();
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private static String requestValue(String... names) {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (!(attributes instanceof ServletRequestAttributes)) {
            return "";
        }
        HttpServletRequest request = ((ServletRequestAttributes) attributes).getRequest();
        for (String name : names) {
            String value = clean(request.getHeader(name));
            if (StringUtils.isBlank(value)) {
                value = clean(request.getParameter(name));
            }
            if (StringUtils.isNotBlank(value)) {
                return value;
            }
        }
        return "";
    }

    private static String jwtValue(String... names) {
        JSONObject payload = jwtPayload();
        if (payload == null) {
            return "";
        }
        for (String name : names) {
            String value = clean(payload.getString(name));
            if (StringUtils.isNotBlank(value)) {
                return value;
            }
            value = clean(childValue(payload.get("others"), name));
            if (StringUtils.isNotBlank(value)) {
                return value;
            }
        }
        return "";
    }

    private static JSONObject jwtPayload() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (!(attributes instanceof ServletRequestAttributes)) {
            return null;
        }
        String authorization = ((ServletRequestAttributes) attributes).getRequest().getHeader("Authorization");
        String token = StringUtils.removeStartIgnoreCase(StringUtils.defaultString(authorization), "Bearer ");
        String[] parts = token.split("\\.");
        if (parts.length < 2) {
            return null;
        }
        try {
            return JSONObject.parseObject(new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8));
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private static String orgCodeFromContainer(Object orgInfo) {
        if (orgInfo == null) {
            return "";
        }
        return firstNotBlank(childValue(orgInfo, "orgCode"), childValue(orgInfo, "orgNo"), childValue(orgInfo, "orgId"));
    }

    private static Object childValue(Object target, String fieldName) {
        if (target == null) {
            return null;
        }
        if (target instanceof Map<?, ?>) {
            return ((Map<?, ?>) target).get(fieldName);
        }
        String suffix = StringUtils.capitalize(fieldName);
        Object value = invoke(target, "get" + suffix);
        return value == null ? invoke(target, fieldName) : value;
    }

    private static Object invoke(Object target, String methodName) {
        try {
            Method method = target.getClass().getMethod(methodName);
            return method.invoke(target);
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }

    private static String firstNotBlank(Object... values) {
        for (Object value : values) {
            String text = clean(value);
            if (StringUtils.isNotBlank(text)) {
                return text;
            }
        }
        return "";
    }

    private static String clean(Object value) {
        String text = StringUtils.trimToNull(value == null ? null : String.valueOf(value));
        if (text == null
            || "null".equalsIgnoreCase(text)
            || "undefined".equalsIgnoreCase(text)
            || "unknown".equalsIgnoreCase(text)) {
            return null;
        }
        return text;
    }
}
