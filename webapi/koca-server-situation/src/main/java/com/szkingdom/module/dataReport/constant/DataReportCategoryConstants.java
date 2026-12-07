package com.szkingdom.module.dataReport.constant;

import java.util.*;

public final class DataReportCategoryConstants {

    /**
     * 机构基本信息
     */
    public static final String CATEGORY_ORG_BASIC = "1010000";

    /**
     * 人员投入
     */
    public static final String CATEGORY_STAFF_INPUT = "1020100";

    /**
     * 信息技术治理委员会或类似机构
     */
    public static final String CATEGORY_IT_GOV_COMMITTEE = "1020200";

    /**
     * 分管信息技术的公司领导
     */
    public static final String CATEGORY_IT_LEADER = "1020300";

    /**
     * 信息科技部门信息
     */
    public static final String CATEGORY_IT_DEPARTMENT = "1020400";

    /**
     * 资金投入
     */
    public static final String CATEGORY_CAPITAL_INVESTMENT = "1030000";

    /**
     * 机房
     */
    public static final String CATEGORY_COMPUTER_ROOM = "1120100";

    /**
     * 云平台
     */
    public static final String CATEGORY_CLOUD_PLATFORM = "1120200";

    /**
     * 互联网资源信息
     */
    public static final String CATEGORY_INTERNET_RESOURCE = "1120300";

    /**
     * 网络设备
     */
    public static final String CATEGORY_NETWORK_DEVICE = "1120400";

    /**
     * 网络安全防护，表单数据为 NetworkSecurityProtectionInfo 单对象。
     */
    public static final String CATEGORY_NETWORK_SECURITY = "1120500";

    /**
     * 重要信息系统
     */
    public static final String CATEGORY_IMPORTANT_SYSTEM = "1060000";

    /**
     * 门户网站
     */
    public static final String CATEGORY_WEBSITE = "1080000";

    /**
     * 生成式人工智能（大语言模型）
     */
    public static final String CATEGORY_AI_MODEL = "1090000";

    /**
     * 重要及核心数据
     */
    public static final String CATEGORY_IMPORTANT_DATA = "1100000";

    /**
     * 网络安全等级保护
     */
    public static final String CATEGORY_LEVEL_PROTECTION = "2010100";

    /**
     * 商用密码应用安全评估
     */
    public static final String CATEGORY_CRYPTO_ASSESSMENT = "2010200";

    /**
     * 关基保护评估情况
     */
    public static final String CATEGORY_CRITICAL_ASSESSMENT = "2010300";

    /**
     * 攻防演习情况
     */
    public static final String CATEGORY_CYBER_DRILL = "2010400";

    /**
     * 信息技术审计
     */
    public static final String CATEGORY_RISK_AUDIT = "2010500";

    /**
     * 年度重大变更计划
     */
    public static final String CATEGORY_CHANGE_PLAN = "2020100";

    /**
     * 重大变更记录
     */
    public static final String CATEGORY_CHANGE_RECORD = "2020200";

    /**
     * 其他
     */
    public static final String CATEGORY_CUSTOM_FORM = "3010000";

    /**
     * 旧版组织和人员合并分类，保留以兼容尚未迁移的调用。
     */
    public static final String CATEGORY_ORG_AND_PERSONNEL = "1020000";



    /**
     * 旧版供应链安全合并分类，保留以兼容尚未迁移的调用。
     */
    public static final String CATEGORY_SUPPLY_CHAIN = "2080000";

    /**
     * 填报频率为：变更，表单代码
     */
    public static final List<String> REALTIME_FORM_CODES = List.of(
            CATEGORY_ORG_BASIC,
            CATEGORY_IT_LEADER,
            CATEGORY_IT_DEPARTMENT,
            CATEGORY_INTERNET_RESOURCE,
            CATEGORY_WEBSITE,
            CATEGORY_CHANGE_RECORD
    );

    /**
     * 填报频率为：定期，表单代码
     */
    public static final List<String> ANNUAL_FORM_CODES = List.of(
            CATEGORY_STAFF_INPUT,
            CATEGORY_IT_GOV_COMMITTEE,
            CATEGORY_CAPITAL_INVESTMENT,
            CATEGORY_COMPUTER_ROOM,
            CATEGORY_CLOUD_PLATFORM,
            CATEGORY_NETWORK_DEVICE,
            CATEGORY_NETWORK_SECURITY,
            CATEGORY_LEVEL_PROTECTION,
            CATEGORY_CRYPTO_ASSESSMENT,
            CATEGORY_CRITICAL_ASSESSMENT,
            CATEGORY_CYBER_DRILL,
            CATEGORY_RISK_AUDIT,
            CATEGORY_IMPORTANT_SYSTEM,
            CATEGORY_AI_MODEL,
            CATEGORY_IMPORTANT_DATA,
            CATEGORY_CHANGE_PLAN,
            CATEGORY_CUSTOM_FORM
    );

    public static final String REPORT_PERIOD_YEAR = "年报";
    public static final String CRITICAL_YES = "Y";

    public static final List<String> REGULATOR_REPORT_LIST_EXPORT_HEADERS = List.of(
            "任务名称",
            "报告期",
            "机构名称",
            "机构代码",
            "机构类型",
            "所属证监局",
            "更新时间",
            "报送状态"
    );

    public static final String ORG_GOVERNANCE_SUMMARY_SHEET_NAME = CATEGORY_IT_GOV_COMMITTEE + "-治理委员会汇总";
    public static final String COMMITTEE_MEETING_DETAIL_SHEET_NAME = CATEGORY_IT_GOV_COMMITTEE + "-委员会会议明细";
    public static final String LEADER_INFO_SHEET_NAME = CATEGORY_IT_LEADER + "-分管信息技术的公司领导";
    public static final String DEPARTMENT_INFO_SHEET_NAME = CATEGORY_IT_DEPARTMENT + "-信息科技部门信息";

    public static final String ORG_COMMITTEE_MEETING_PARENT_PREFIX = CATEGORY_IT_GOV_COMMITTEE;
    public static final String LEADER_DEPARTMENT_PARENT_PREFIX = CATEGORY_IT_DEPARTMENT;
    public static final String CHANGE_PLAN_PARENT_PREFIX = CATEGORY_CHANGE_PLAN;
    public static final String CHANGE_RECORD_PARENT_PREFIX = CATEGORY_CHANGE_RECORD;

    public static final Set<String> NO_DICT_CATEGORY_CODES = Set.of(
            CATEGORY_ORG_BASIC,
            CATEGORY_STAFF_INPUT,
            CATEGORY_IT_GOV_COMMITTEE,
            CATEGORY_IT_LEADER,
            CATEGORY_CAPITAL_INVESTMENT,
            CATEGORY_INTERNET_RESOURCE,
            CATEGORY_CRITICAL_ASSESSMENT
    );
    public static final String SUFFIX_VALUE  = "Value";
    public static final String SUFFIX_REMARK = "Remark";
    /**
     * 有自定义值的指标代码
     */
    public static final Set<String> CUSTOM_VALUE_CODE = Set.of(
            "1060401",
            "1060403",
            "1060405",
            "1060407",
            "1060409",
            "1060410",
            "1060802",
            "1090104",
            "1090105",
            "2010502",
            "1120203",
            "1120402",
            "1120502",
            "1120505",
            "1120508",
            "1120511",
            "1120514",
            "1120517",
            "1120520",
            "1120523"
    );/**
     * 有备注的指标代码
     */
    public static final Set<String> CUSTOM_REMARK_CODE = Set.of(
            "1020102",
            "1020103",
            "1030101",
            "1030104"
    );

    public static final List<String> CRITICAL_ASSESSMENT_CATEGORY_CODES = List.of(
            CATEGORY_CRYPTO_ASSESSMENT,
            CATEGORY_CRITICAL_ASSESSMENT
    );

    public static final List<String> REQUIRED_SUBMIT_CATEGORY_CODES = List.of(
            CATEGORY_ORG_BASIC,
            CATEGORY_STAFF_INPUT,
            CATEGORY_IT_GOV_COMMITTEE,
            CATEGORY_IT_LEADER,
            CATEGORY_IT_DEPARTMENT,
            CATEGORY_CAPITAL_INVESTMENT,
            CATEGORY_IMPORTANT_SYSTEM,
            CATEGORY_COMPUTER_ROOM,
            CATEGORY_CLOUD_PLATFORM,
            CATEGORY_INTERNET_RESOURCE,
            CATEGORY_NETWORK_DEVICE,
            CATEGORY_NETWORK_SECURITY,
            CATEGORY_WEBSITE,
            CATEGORY_AI_MODEL,
            CATEGORY_IMPORTANT_DATA,
            CATEGORY_LEVEL_PROTECTION,
            CATEGORY_CYBER_DRILL,
            CATEGORY_RISK_AUDIT,
            CATEGORY_CHANGE_PLAN,
            CATEGORY_CHANGE_RECORD
    );

    public static final List<String> SUBMIT_CATEGORY_CODES = List.of(
            CATEGORY_ORG_BASIC,
            CATEGORY_STAFF_INPUT,
            CATEGORY_IT_GOV_COMMITTEE,
            CATEGORY_IT_LEADER,
            CATEGORY_IT_DEPARTMENT,
            CATEGORY_CAPITAL_INVESTMENT,
            CATEGORY_IMPORTANT_SYSTEM,
            CATEGORY_COMPUTER_ROOM,
            CATEGORY_CLOUD_PLATFORM,
            CATEGORY_INTERNET_RESOURCE,
            CATEGORY_NETWORK_DEVICE,
            CATEGORY_NETWORK_SECURITY,
            CATEGORY_WEBSITE,
            CATEGORY_AI_MODEL,
            CATEGORY_IMPORTANT_DATA,
            CATEGORY_LEVEL_PROTECTION,
            CATEGORY_CRYPTO_ASSESSMENT,
            CATEGORY_CRITICAL_ASSESSMENT,
            CATEGORY_CYBER_DRILL,
            CATEGORY_RISK_AUDIT,
            CATEGORY_CHANGE_PLAN,
            CATEGORY_CHANGE_RECORD
    );

    public static final List<String> ORG_PERSONNEL_CODES = List.of(
            "1020101",
            "1020102",
            "1020103",
            "1020104",
            "1020105",
            "1020106",
            "1020107"
    );

    public static final List<String> ORG_GOVERNANCE_SUMMARY_CODES = List.of(
            "1020201",
            "1020202",
            "1020203"
    );

    public static final List<String> COMMITTEE_MEETING_DETAIL_CODES = List.of(
            "1020204",
            "1020205"
    );

    public static final List<String> ORG_TECH_LEADER_CODES = List.of(
            "1110101",
            "1110102",
            "1110103",
            "1110104",
            "1110105",
            "1110106",
            "1110107"
    );

    public static final Map<String, List<SecondCategory>> DOWNLOAD_SECOND_CATEGORY_MAP = Map.of(
            CATEGORY_IMPORTANT_SYSTEM, List.of(
                    new SecondCategory("1060100", "重要信息系统基本情况"),
                    new SecondCategory("1060200", "重要信息系统变更情况"),
                    new SecondCategory("1060300", "重要信息系统的灾备建设"),
                    new SecondCategory("1060400", "重要信息系统基础软硬件供应链"),
                    new SecondCategory("1060500", "重要信息系统日志管理"),
                    new SecondCategory("1060600", "重要信息系统压力测试情况"),
                    new SecondCategory("1060700", "重要信息系统安全检查情况"),
                    new SecondCategory("1060800", "重要信息系统应急演练")
            ),
            CATEGORY_AI_MODEL, List.of(
                    new SecondCategory("1090100", "基本信息"),
                    new SecondCategory("1090200", "安全评估"),
                    new SecondCategory("1090300", "备案情况")
            ),
            CATEGORY_IMPORTANT_DATA, List.of(
                    new SecondCategory("1100100", "重要及核心数据基本信息"),
                    new SecondCategory("1100200", "重要及核心数据存储情况"),
                    new SecondCategory("1100300", "数据出境安全评估情况"),
                    new SecondCategory("1100400", "数据安全风险评估情况")
            ),
            CATEGORY_CHANGE_PLAN, List.of(
                    new SecondCategory(CATEGORY_CHANGE_PLAN, "重大变更计划")
            ),
            CATEGORY_CHANGE_RECORD, List.of(
                    new SecondCategory(CATEGORY_CHANGE_RECORD, "重大变更记录")
            ),
            CATEGORY_SUPPLY_CHAIN, List.of(
                    new SecondCategory("2080100", "网络设备"),
                    new SecondCategory("2080200", "云平台"),
                    new SecondCategory("2080300", "网络安全设备"),
                    new SecondCategory("2080400", "主机/终端安全产品")
            )
    );

    private static final Map<String, String> CATEGORY_NAMES = Map.ofEntries(
            Map.entry(CATEGORY_ORG_BASIC, "机构基本信息"),
            Map.entry(CATEGORY_STAFF_INPUT, "人员投入"),
            Map.entry(CATEGORY_IT_GOV_COMMITTEE, "信息技术治理委员会或类似机构"),
            Map.entry(CATEGORY_IT_LEADER, "分管信息技术的公司领导"),
            Map.entry(CATEGORY_IT_DEPARTMENT, "信息科技部门信息"),
            Map.entry(CATEGORY_ORG_AND_PERSONNEL, "组织和人员"),
            Map.entry(CATEGORY_CAPITAL_INVESTMENT, "资金投入"),
            Map.entry(CATEGORY_COMPUTER_ROOM, "机房"),
            Map.entry(CATEGORY_CLOUD_PLATFORM, "云平台"),
            Map.entry(CATEGORY_INTERNET_RESOURCE, "互联网资源信息"),
            Map.entry(CATEGORY_NETWORK_DEVICE, "网络设备"),
            Map.entry(CATEGORY_NETWORK_SECURITY, "网络安全防护"),
            Map.entry(CATEGORY_IMPORTANT_SYSTEM, "重要信息系统"),
            Map.entry(CATEGORY_WEBSITE, "门户网站"),
            Map.entry(CATEGORY_AI_MODEL, "生成式人工智能（大语言模型）"),
            Map.entry(CATEGORY_IMPORTANT_DATA, "重要及核心数据"),
            Map.entry(CATEGORY_LEVEL_PROTECTION, "网络安全等级保护"),
            Map.entry(CATEGORY_CRYPTO_ASSESSMENT, "商用密码应用安全评估"),
            Map.entry(CATEGORY_CRITICAL_ASSESSMENT, "关基保护评估情况"),
            Map.entry(CATEGORY_CYBER_DRILL, "攻防演习情况"),
            Map.entry(CATEGORY_RISK_AUDIT, "信息技术审计"),
            Map.entry(CATEGORY_CHANGE_PLAN, "年度重大变更计划"),
            Map.entry(CATEGORY_CHANGE_RECORD, "重大变更记录"),
            Map.entry(CATEGORY_CUSTOM_FORM, "其他"),
            Map.entry(CATEGORY_SUPPLY_CHAIN, "供应链安全")
    );

    /**
     * 表单代码和 sheet 页名称的映射关系。
     */
    public static final Map<String, String> FORM_CODE_SHEET_NAME_MAP = Map.ofEntries(
            Map.entry(CATEGORY_ORG_BASIC, "表1 机构基本信息"),
            Map.entry(CATEGORY_STAFF_INPUT, "表2.1.人员投入"),
            Map.entry(CATEGORY_IT_GOV_COMMITTEE, "表2.2.信息技术治理委员会或类似机构"),
            Map.entry(CATEGORY_IT_LEADER, "表2.3.分管信息技术的公司领导"),
            Map.entry(CATEGORY_IT_DEPARTMENT, "表2.4.信息科技部门信息"),
            Map.entry(CATEGORY_CAPITAL_INVESTMENT, "表3 资金投入"),
            Map.entry(CATEGORY_COMPUTER_ROOM, "表4.1.机房"),
            Map.entry(CATEGORY_CLOUD_PLATFORM, "表4.2.云平台"),
            Map.entry(CATEGORY_INTERNET_RESOURCE, "表4.3.互联网资源信息"),
            Map.entry(CATEGORY_NETWORK_DEVICE, "表4.4.网络设备"),
            Map.entry(CATEGORY_NETWORK_SECURITY, "表4.5.网络安全防护"),
            Map.entry(CATEGORY_LEVEL_PROTECTION, "表5.1网络安全等级保护"),
            Map.entry(CATEGORY_CRYPTO_ASSESSMENT, "表5.2.商用密码应用安全评估（等保三级以上的系统必填）"),
            Map.entry(CATEGORY_CRITICAL_ASSESSMENT, "表5.3.关基保护评估情况（限关基单位填） "),
            Map.entry(CATEGORY_CYBER_DRILL, "表5.4.攻防演练情况"),
            Map.entry(CATEGORY_RISK_AUDIT, "表5.5.信息技术审计"),
            Map.entry("1060100", "表6.1.重要信息系统基本情况"),
            Map.entry("1060200", "表6.2.重要信息系统变更情况"),
            Map.entry("1060300", "表6.3.重要信息系统的灾备建设"),
            Map.entry("1060400", "表6.4.重要信息系统基础软硬件供应链"),
            Map.entry("1060500", "表6.5.重要信息系统日志管理"),
            Map.entry("1060600", "表6.6.重要信息系统压力测试情况"),
            Map.entry("1060700", "表6.7.重要信息系统安全检查情况"),
            Map.entry("1060800", "表6.8.重要信息系统应急演练"),
            Map.entry(CATEGORY_WEBSITE, "表7 门户网站"),
            Map.entry(CATEGORY_AI_MODEL, "表8 生成式人工智能（大语言模型）"),
            Map.entry(CATEGORY_IMPORTANT_DATA, "表9 重要及核心数据"),
            Map.entry(CATEGORY_CHANGE_PLAN, "表10.1.年度重大变更计划（限核心机构填报）"),
            Map.entry(CATEGORY_CHANGE_RECORD, "表10.2.重大变更记录（限核心机构填报）")
    );

    private DataReportCategoryConstants() {
    }

    public static String categoryName(String categoryCode) {
        return CATEGORY_NAMES.getOrDefault(categoryCode, categoryCode);
    }

    public static final class SecondCategory {
        private final String code;
        private final String name;

        private SecondCategory(String code, String name) {
            this.code = code;
            this.name = name;
        }

        public String sheetName() {
            return code + "-" + name;
        }

        public String codePrefix() {
            return code.substring(0, 5);
        }
    }

    /**
     * 实时/年度 指标报送记录表，表单代码和指标的对应关系
     */
    public static final Map<String, String> INDICATOR_CODE_COLUMN_MAP;

    static {
        Map<String, String> map = new HashMap<>();
        map.put(CATEGORY_ORG_BASIC, "ORG_INFO");
        map.put(CATEGORY_STAFF_INPUT, "STAFF_INPUT");
        map.put(CATEGORY_IT_GOV_COMMITTEE, "IT_GOV_COMMITTEE");
        map.put(CATEGORY_IT_LEADER, "IT_EXECUTIVE");
        map.put(CATEGORY_IT_DEPARTMENT, "IT_DEPT_INFO");
        map.put(CATEGORY_CAPITAL_INVESTMENT, "FUND_INVEST");
        map.put(CATEGORY_IMPORTANT_SYSTEM, "IMPORTANT_SYSTEM");
        map.put(CATEGORY_COMPUTER_ROOM, "MACHINE_ROOM");
        map.put(CATEGORY_CLOUD_PLATFORM, "CLOUD_PLATFORM");
        map.put(CATEGORY_INTERNET_RESOURCE, "INTERNET_RES");
        map.put(CATEGORY_NETWORK_DEVICE, "NETWORK_DEVICE");
        map.put(CATEGORY_NETWORK_SECURITY, "NETWORK_SECURITY");
        map.put(CATEGORY_WEBSITE, "WEBSITE");
        map.put(CATEGORY_AI_MODEL, "AI_MODEL");
        map.put(CATEGORY_IMPORTANT_DATA, "IMPORTANT_DATA");
        map.put(CATEGORY_LEVEL_PROTECTION, "LEVEL_PROTECT");
        map.put(CATEGORY_CRYPTO_ASSESSMENT, "CRYPTO_ASSESS");
        map.put(CATEGORY_CRITICAL_ASSESSMENT, "CII_PROTECT");
        map.put(CATEGORY_CYBER_DRILL, "ATTACK_DEFENSE");
        map.put(CATEGORY_RISK_AUDIT, "RISK_AUDIT");
        map.put(CATEGORY_CHANGE_PLAN, "SYSTEM_CHANGE_PLAN");
        map.put(CATEGORY_CHANGE_RECORD, "SYSTEM_CHANGE");
        map.put(CATEGORY_CUSTOM_FORM, "OTHER");
        INDICATOR_CODE_COLUMN_MAP = Collections.unmodifiableMap(map);
    }

    /**
     * 等保三级及以上的等保级别字典值
     */
    public static final List<String> LEVEL3_LIST = List.of("三级","四级","五级");
}
