package com.szkingdom.module.warnNotice.util;

import org.apache.commons.lang3.StringUtils;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** 预警通报 2.0 的状态、字典和按类型的规则。 */
public final class WarnNoticeRules {

    private WarnNoticeRules() {
    }

    // ===== 通报状态 =====
    public static final String DRAFT = "DRAFT";
    public static final String PENDING_AUDIT = "PENDING_AUDIT";
    public static final String AUDIT_REJECTED = "AUDIT_REJECTED";
    public static final String PUBLISHED = "PUBLISHED";
    public static final String COMPLETED = "COMPLETED";
    public static final String ARCHIVED = "ARCHIVED";

    // ===== 机构办理状态。逾期、已归档不落库，由查询按截止时间和通报状态得出 =====
    public static final String PENDING = "PENDING";
    public static final String REVIEW = "REVIEW";
    public static final String REJECT = "REJECT";
    public static final String DONE = "DONE";
    public static final String OVERDUE = "OVERDUE";

    // ===== 通报类型 =====
    public static final String NETWORK_RISK = "NETWORK_RISK";
    public static final String NETWORK_EMERGENCY = "NETWORK_EMERGENCY";
    public static final String MINISTRY_NOTICE = "MINISTRY_NOTICE";
    public static final String TRADE_RISK = "TRADE_RISK";
    public static final String ZERO_REPORT = "ZERO_REPORT";
    public static final String DATA_QUALITY = "DATA_QUALITY";
    public static final String OTHER = "OTHER";
    public static final Map<String, String> TYPES;
    public static final Map<String, String> LEVELS;

    // ===== 单位编码。证监局不建机构，用辖区标识 =====
    public static final String KJS = "KJS";
    public static final String ZZJS = "ZZJS";
    public static final String BUREAU_PREFIX = "ZJJ_";

    // ===== 限定可见角色 =====
    /** 数据质量问题通知：只有接收机构的运维人员可见。 */
    public static final String AUDIENCE_OPS = "OPS";
    /** 交易运行风险发给交易所：只有“交易监测运维”可见。 */
    public static final String AUDIENCE_TRADE = "TRADE";
    public static final String TRADE_ROLE_NAME = "交易监测运维";

    public static final String REQUIRED = "REQUIRED";
    public static final String OPTIONAL = "OPTIONAL";
    public static final String REISSUE = "REISSUE";
    public static final String FORWARD = "FORWARD";

    public static final String UNREAD_24H = "UNREAD_24H";
    public static final String BEFORE_24H = "BEFORE_24H";
    public static final String BEFORE_1H = "BEFORE_1H";
    public static final String URGE = "URGE";

    /** 重保零报告的“异常”结论，选它时三个事件字段必填。 */
    public static final String ABNORMAL = "ABNORMAL";

    private static final Map<String, String> GENERAL_CONCLUSIONS;
    private static final Map<String, String> TRADE_CONCLUSIONS;
    private static final Map<String, String> ZERO_CONCLUSIONS;

    static {
        TYPES = ordered(NETWORK_RISK, "日常网络安全风险", NETWORK_EMERGENCY, "网络安全应急指挥", "THREAT_INTEL", "威胁情报",
            "SOFTWARE_VULN", "行业专用软件漏洞", MINISTRY_NOTICE, "其他部委通报事项", TRADE_RISK, "交易运行风险",
            "APP_SECURITY", "APP合规安全", ZERO_REPORT, "重保零报告", DATA_QUALITY, "数据质量问题通知", OTHER, "其他事项");
        LEVELS = ordered("BLUE", "蓝色", "YELLOW", "黄色", "ORANGE", "橙色", "RED", "红色");
        GENERAL_CONCLUSIONS = ordered("FIXED", "存在相关风险 - 已完成整改", "UNFIXED", "存在相关风险 - 未完成整改", "NO_RISK", "无相关风险");
        TRADE_CONCLUSIONS = ordered("TRUE", "情况属实", "FALSE", "情况不属实");
        ZERO_CONCLUSIONS = ordered("NORMAL", "正常，未发生信息安全事件", ABNORMAL, "异常，有信息安全事件发生");
    }

    private static Map<String, String> ordered(String... pairs) {
        Map<String, String> map = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2) map.put(pairs[i], pairs[i + 1]);
        return Collections.unmodifiableMap(map);
    }

    /** 该类型的反馈结论字典；“其他事项”只填在线表单，没有反馈结论。 */
    public static Map<String, String> conclusions(String type) {
        if (OTHER.equals(type)) return Map.of();
        return TRADE_RISK.equals(type) ? TRADE_CONCLUSIONS : ZERO_REPORT.equals(type) ? ZERO_CONCLUSIONS : GENERAL_CONCLUSIONS;
    }

    public static boolean live(String status) {
        return PUBLISHED.equals(status) || COMPLETED.equals(status);
    }

    public static boolean editable(String status) {
        return DRAFT.equals(status) || AUDIT_REJECTED.equals(status);
    }

    // ------------------------------------------------------------------ 单位

    public static boolean isBureau(String code) {
        return code != null && code.startsWith(BUREAU_PREFIX);
    }

    public static boolean isUnit(String code) {
        return KJS.equals(code) || ZZJS.equals(code) || isBureau(code);
    }

    /** 辖区名称去掉“证监局”后缀，账号上两种写法都有。 */
    public static String region(String value) {
        return StringUtils.removeEnd(StringUtils.trimToEmpty(value), "证监局").trim();
    }

    public static String bureauCode(String region) {
        return BUREAU_PREFIX + region(region);
    }

    public static String unitName(String code) {
        if (KJS.equals(code)) return "科技司";
        if (ZZJS.equals(code)) return "中证技术";
        return isBureau(code) ? code.substring(BUREAU_PREFIX.length()) + "证监局" : code;
    }

    /** 机构的辖区是否属于该证监局。 */
    public static boolean inRegion(String orgRegion, String bureauCode) {
        String region = isBureau(bureauCode) ? bureauCode.substring(BUREAU_PREFIX.length()) : "";
        return !region.isEmpty() && region(orgRegion).contains(region);
    }

    // ------------------------------------------------------------------ 机构类型

    /** 经营机构类型。 */
    public static final List<String> OPERATING = List.of("证券公司", "基金公司", "期货公司");

    /** 证券、期货交易所。机构类型没有细分到交易所时按机构名称判断。 */
    public static boolean isExchange(String orgType, String orgName) {
        String type = StringUtils.defaultString(orgType), name = StringUtils.defaultString(orgName);
        if (type.contains("交易所")) return true;
        return OPERATING.stream().noneMatch(type::contains) && name.contains("交易所") && !type.contains("中国结算");
    }

    /** 通报对该接收单位的可见角色限制，没有限制返回 null。 */
    public static String audience(String noticeType, String code, String orgType, String orgName) {
        if (isUnit(code)) return null;
        if (DATA_QUALITY.equals(noticeType)) return AUDIENCE_OPS;
        return TRADE_RISK.equals(noticeType) && isExchange(orgType, orgName) ? AUDIENCE_TRADE : null;
    }

    /** 导出排序：证监局、证券交易所、期货交易所、中国结算、期货市场监控中心、其他会管单位、证券公司、基金公司、期货公司。 */
    public static int orgRank(String code, String orgType, String orgName) {
        if (isBureau(code)) return 0;
        String type = StringUtils.defaultString(orgType), name = StringUtils.defaultString(orgName);
        for (int i = 0; i < OPERATING.size(); i++) if (type.contains(OPERATING.get(i))) return 6 + i;
        if (isExchange(type, name)) {
            return type.contains("期货") || !type.contains("证券交易所") && !name.contains("证券交易所") ? 2 : 1;
        }
        String both = type + name;
        if (both.contains("中国结算") || both.contains("登记结算")) return 3;
        return both.contains("期货市场监控") ? 4 : 5;
    }

    public static final Set<String> FEEDBACK_REMINDS = Set.of(BEFORE_24H, BEFORE_1H);
}
