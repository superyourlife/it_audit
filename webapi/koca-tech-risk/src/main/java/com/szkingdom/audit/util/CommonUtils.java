package com.szkingdom.audit.util;

import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.context.AuthContextHolder;
import lombok.extern.slf4j.Slf4j;

import java.util.Collection;
import java.lang.reflect.Method;
import java.util.Map;

/**
 * @Classname: CommonUtils
 * @Description: 常用的公共方法
 * @Date: 3/26/25 5:22 PM
 * @Created by LiGuangqiao
 */
@Slf4j
public class CommonUtils {

    private static final String SECURITY_PROTECTION_ADMIN_ROLE_NAME = "等保管理员";

    public static String getUserNo(){
        //获取当前用户
        TrustedPrincipal currentUser = AuthContextHolder.getPrincipal();
        //debug
//        String userNo = currentUser==null?"admin":currentUser.getUserNo();
        if (currentUser == null || currentUser.getUserNo() == null) {
            log.info("当前用户信息缺失");
            return "";
        }
        return currentUser.getUserNo();
    }

    public static String getOrgCode() {
        TrustedPrincipal currentUser = AuthContextHolder.getPrincipal();
        if (currentUser == null || currentUser.getOthers() == null) {
            log.info("当前用户机构信息缺失");
            return "";
        }
        Object orgInfo = currentUser.getOthers().get("orgInfo");
        if (orgInfo instanceof Map) {
            Object orgCode = ((Map<?, ?>) orgInfo).get("orgCode");
            return orgCode == null ? "" : String.valueOf(orgCode);
        }
        if (orgInfo == null) {
            return "";
        }
        try {
            Method getOrgCode = orgInfo.getClass().getMethod("getOrgCode");
            Object orgCode = getOrgCode.invoke(orgInfo);
            return orgCode == null ? "" : String.valueOf(orgCode);
        } catch (Exception e) {
            log.info("解析当前用户机构编码失败，orgInfo={}", orgInfo);
            return "";
        }
    }

    public static String getOrgName() {
        TrustedPrincipal currentUser = AuthContextHolder.getPrincipal();
        if (currentUser == null || currentUser.getOthers() == null) {
            log.info("当前用户机构信息缺失");
            return "";
        }
        Object orgInfo = currentUser.getOthers().get("orgInfo");
        if (orgInfo instanceof Map) {
            Object orgName = ((Map<?, ?>) orgInfo).get("orgName");
            return orgName == null ? "" : String.valueOf(orgName);
        }
        if (orgInfo == null) {
            return "";
        }
        try {
            Method getOrgName = orgInfo.getClass().getMethod("getOrgName");
            Object orgName = getOrgName.invoke(orgInfo);
            return orgName == null ? "" : String.valueOf(orgName);
        } catch (Exception e) {
            log.info("解析当前用户机构名称失败，orgInfo={}", orgInfo);
            return "";
        }
    }

    public static boolean isSecurityProtectionAdmin() {
        TrustedPrincipal currentUser = AuthContextHolder.getPrincipal();
        if (currentUser == null) {
            return false;
        }
        Map<String, Object> others = currentUser.getOthers();
        if (others != null && (containsSecurityProtectionAdminRole(others.get("roleInfos"))
                || containsSecurityProtectionAdminRole(others.get("authRoles")))) {
            return true;
        }
        return containsSecurityProtectionAdminRole(invokeGetter(currentUser, "getRoleInfos"))
                || containsSecurityProtectionAdminRole(invokeGetter(currentUser, "getAuthRoles"));
    }

    private static boolean containsSecurityProtectionAdminRole(Object roles) {
        if (roles instanceof Collection) {
            for (Object role : (Collection<?>) roles) {
                if (isSecurityProtectionAdminRole(role)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isSecurityProtectionAdminRole(Object role) {
        if (role == null) {
            return false;
        }
        String roleName;
        if (role instanceof Map) {
            Map<?, ?> roleMap = (Map<?, ?>) role;
            roleName = str(roleMap.get("roleName"));
        } else {
            roleName = str(invokeGetter(role, "getRoleName"));
        }
        return SECURITY_PROTECTION_ADMIN_ROLE_NAME.equals(roleName);
    }

    private static Object invokeGetter(Object target, String methodName) {
        if (target == null) {
            return null;
        }
        try {
            Method method = target.getClass().getMethod(methodName);
            return method.invoke(target);
        } catch (Exception e) {
            return null;
        }
    }

    private static String str(Object value) {
        return value == null ? "" : String.valueOf(value);
    }
}
