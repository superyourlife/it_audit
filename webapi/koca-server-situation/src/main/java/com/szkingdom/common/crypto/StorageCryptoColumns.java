package com.szkingdom.common.crypto;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 互联网需要落库加密的表和字段（12-15 确认的范围）。同步服务、存量加密和填报模块的 MyBatis 拦截器
 * （{@link StorageCryptoInterceptor}）都以这里为准。
 */
public final class StorageCryptoColumns {

    public static final String ANNUAL_RECORD = "TSGZ_ANNUAL_INDICATOR_REPORT_RECORD";
    public static final String REALTIME_RECORD = "TSGZ_REALTIME_INDICATOR_REPORT_RECORD";
    public static final String INDICATOR_DATA = "TSGZ_INDICATOR_DATA";

    private static final Map<String, List<String>> COLUMNS;

    static {
        Map<String, List<String>> map = new LinkedHashMap<>();
        // 年度填报 18 个内容字段
        map.put(ANNUAL_RECORD, List.of(
            "ORG_INFO", "STAFF_INPUT", "IT_GOV_COMMITTEE", "FUND_INVEST", "MACHINE_ROOM", "CLOUD_PLATFORM",
            "NETWORK_DEVICE", "NETWORK_SECURITY", "LEVEL_PROTECT", "CRYPTO_ASSESS", "CII_PROTECT", "ATTACK_DEFENSE",
            "RISK_AUDIT", "IMPORTANT_SYSTEM", "AI_MODEL", "IMPORTANT_DATA", "SYSTEM_CHANGE_PLAN", "OTHER"));
        // 实时填报 5 个内容字段；ANNUAL_VERSION 存的是整份年度记录的 JSON，也要加密
        map.put(REALTIME_RECORD, List.of(
            "IT_EXECUTIVE", "IT_DEPT_INFO", "INTERNET_RES", "WEBSITE", "SYSTEM_CHANGE", "ANNUAL_VERSION"));
        map.put(INDICATOR_DATA, List.of("INDICATOR_VALUE", "REMARK"));
        COLUMNS = Collections.unmodifiableMap(map);
    }

    private StorageCryptoColumns() {
    }

    /** 全部加密表和字段，表名、列名均为大写。 */
    public static Map<String, List<String>> all() {
        return COLUMNS;
    }

    /** 某张表的加密字段，表名大小写不敏感；不加密的表返回空列表。 */
    public static List<String> of(String table) {
        if (table == null) {
            return List.of();
        }
        return COLUMNS.getOrDefault(table.toUpperCase(), List.of());
    }
}
