package com.szkingdom.audit.util;

/**
 * @Description:
 * @Author: Liangbaohua
 * @Date: 2026-01-13 11:21
 */
public class TenantUtil {

    public static boolean isSameTenant(String tenantId, String tenantId2) {
        if (tenantId == null && tenantId2 == null) {
            return true;
        }

        if (tenantId == null || tenantId2 == null) {
            return false;
        }

        return tenantId.equals(tenantId2);
    }
}
