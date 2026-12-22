package com.szkingdom.module.ledger.asset;

import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.module.ledger.asset.AssetClassificationModels.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Presentation groups are not filing/version units. Field names come from TSGZ_INDICATOR. */
public final class AssetClassificationCatalog {
    private AssetClassificationCatalog() { }
    public static final List<String> COMMON = List.of("1010101", "1010104", "1010107");
    /** Leaf code -> relation-node prefix. Relation rows are structural, never field values. */
    public static final Map<String, String> RELATIONS = Map.ofEntries(
            Map.entry("1020402", "1020402"), Map.entry("1120102", "1120102"),
            Map.entry("1060401", "1060401"), Map.entry("1060402", "1060401"), Map.entry("1060411", "1060401"),
            Map.entry("1060403", "1060403"), Map.entry("1060404", "1060403"), Map.entry("1060412", "1060403"),
            Map.entry("1060405", "1060405"), Map.entry("1060406", "1060405"), Map.entry("1060413", "1060405"),
            Map.entry("1060407", "1060407"), Map.entry("1060408", "1060407"), Map.entry("1060414", "1060407"),
            Map.entry("1060410", "1060410"), Map.entry("1060416", "1060410"),
            Map.entry("1060602", "1060602"), Map.entry("1060801", "1060800"), Map.entry("1060802", "1060800"),
            Map.entry("1100201", "1100200"), Map.entry("1100202", "1100200"),
            Map.entry("1100205", "1100205"), Map.entry("1100206", "1100205"));
    public static final Set<String> AI_OPTION_CODES = Set.of("1090104", "1090105", "1090106");
    public static final Set<String> MULTI = Set.of("1060111", "1090101", "1100204",
            "1120501", "1120504", "1120507", "1120510", "1120513", "1120516",
            "1120519", "1120522", "2010502");
    public static final List<Group> GROUPS = buildGroups();

    private static List<Group> buildGroups() {
        List<Group> result = new ArrayList<>();
        add(result, "人员和资金投入", "1010000", "机构基本信息", "1010101", "101", "家", true, null, false);
        add(result, "人员和资金投入", "1020100", "人员投入", "1020101", "10201", "家", true, null, true);
        add(result, "人员和资金投入", "1020200", "信息技术治理委员会或类似机构", "1020201", "10202", "家", true, null, true);
        add(result, "人员和资金投入", "1020300", "分管信息技术的公司领导", "1020301", "10203", "家", true, null, false);
        add(result, "人员和资金投入", "1020400", "信息科技部门信息", "1020401", "10204", "个", false, "IT_DEPT_INFO", false);
        add(result, "人员和资金投入", "1030000", "资金投入", "1030101", "103", "家", true, null, true);
        String[] chapters = {"基本情况", "变更情况", "灾备建设", "基础软硬件供应链", "日志管理", "压力测试情况", "安全检查情况", "应急演练"};
        for (int index = 0; index < chapters.length; index++) {
            add(result, "重要信息系统", "1060" + (index + 1) + "00", chapters[index], "1060101",
                    "1060" + (index + 1), "个", false, "IMPORTANT_SYSTEM", true);
        }
        add(result, "网络和基础设施", "1120100", "机房", "1120101", "11201", "个", false, null, false);
        add(result, "网络和基础设施", "1120200", "云平台", "1120201", "11202", "个", false, null, false);
        add(result, "网络和基础设施", "1120300", "互联网资源信息", "1120301", "11203", "家", true, null, false);
        add(result, "网络和基础设施", "1120400", "网络设备", "1120402", "11204", "条", false, null, false);
        String[] products = {"网络安全产品", "主机/终端安全产品", "数据安全产品", "开发安全产品", "云安全产品", "应用安全产品", "安全管理和运营产品", "安全服务"};
        for (int index = 0; index < products.length; index++) {
            int code = 1120501 + index * 3;
            add(result, "网络和基础设施", String.valueOf(code), "网络安全防护—" + products[index],
                    String.valueOf(code + 1), "", "条", false, null, false);
        }
        add(result, "网络和基础设施", "1080100", "门户网站", "1080101", "10801", "个", false, null, false);
        add(result, "人工智能", "1090000", "人工智能应用", "1090111", "109", "个", false, null, false);
        add(result, "重要及核心数据", "1100000", "重要及核心数据", "1100101", "110", "条", false, "IMPORTANT_DATA", true);
        String[] assessments = {"网络安全等级保护", "商用密码应用安全评估", "关基保护评估情况", "攻防演练情况", "信息技术审计"};
        for (int index = 0; index < assessments.length; index++) {
            String prefix = "2010" + (index + 1);
            add(result, "安全评估与审计", prefix + "00", assessments[index], prefix + (index == 0 ? "02" : "01"),
                    prefix, "条", false, null, index == 4);
        }
        add(result, "重大变更计划及记录", "2020100", "年度重大变更计划", "2020101", "20201", "条", false, null, true);
        add(result, "重大变更计划及记录", "2020200", "重大变更记录", "2020202", "20202", "条", false, null, false);
        return List.copyOf(result);
    }

    private static void add(List<Group> groups, String category, String code, String name, String anchor,
                            String prefix, String unit, boolean org, String snapshot, boolean annual) {
        groups.add(new Group(category, code, name, anchor, List.of(prefix), unit, org, snapshot, annual));
    }

    public static Group resolve(String code) {
        return GROUPS.stream().filter(group -> group.code().equals(code)).findFirst()
                .orElseThrow(() -> new BizException("200001", "不支持的资产分类页签"));
    }

    public static boolean includes(Group group, String code) {
        if (group.code().startsWith("11205")) {
            int start = Integer.parseInt(group.code());
            return Integer.parseInt(code) >= start && Integer.parseInt(code) <= start + 2;
        }
        return group.prefixes().stream().anyMatch(code::startsWith);
    }

    public static List<Metric> metrics(Group group) {
        String code = group.code();
        List<Metric> result = new ArrayList<>();
        if (code.startsWith("106")) {
            result.add(new Metric("1060102", "系统类别与机构类型数量分布", "COUNT_STACK", "个"));
            count(result, "1060103", "是否关基");
            count(result, "1060104", "是否实时信息系统"); count(result, "1060105", "等级保护级别");
            count(result, "1060108", "开发模式"); count(result, "1060601", "是否属于交易结算类系统");
            count(result, "1060603", "年度压力测试次数");
            result.add(new Metric("DRILL_COUNT", "年度应急演练次数分布", "DRILLS", "个"));
            result.add(new Metric("1060302", "灾备机房分布", "RECOVERY", "个"));
        } else if (code.equals("1090000")) {
            for (String item : List.of("1090102", "1090104", "1090105", "1090106", "1090108", "1090201", "1090301")) count(result, item, "");
            result.add(new Metric("1090110", "应用上线时间（半年度）", "HALF_YEAR", "个"));
            result.add(new Metric("1090109", "涉及交易执行的应用客户量", "TRADING", "个"));
        } else if (code.equals("1100000")) {
            result.add(new Metric("1100102", "数据总量分布（按分类与存储云平台）", "DATA_STACK", "GB"));
            result.add(new Metric("1100204", "数据存储位置总量", "STORAGE_SUM", "GB"));
            result.add(new Metric("1010104", "个人信息总量（按机构类型）", "PERSONAL_SUM", "万条"));
            result.add(new Metric("1100302", "已申报机构的数据出境评估状态", "EXPORT_ASSESSMENT", "家"));
            count(result, "1100401", "数据安全风险评估（条目）");
        } else if (code.startsWith("11205")) {
            result.add(new Metric(code, group.name().replace("网络安全防护—", "") + "类型与厂商分布", "VENDOR_STACK", "个"));
        } else if (code.equals("1080100")) {
            count(result, "1080102", "");
            result.add(new Metric("1080105", "门户网站防篡改部署分布", "ORG_COUNT", "家"));
        } else {
            List<String> codes = switch (code) {
                case "1010000" -> List.of("1010104");
                case "1120100" -> List.of("1120102", "1120103");
                case "1120200" -> List.of("1120202", "1120203");
                case "1120400" -> List.of("1120401", "1120402");
                case "1080100" -> List.of("1080102", "1080105");
                case "2010100" -> List.of("2010104");
                case "2010200" -> List.of("2010202");
                case "2010300", "2010400", "2010500" -> List.of();
                case "2020100" -> List.of("2020103", "2020102");
                case "2020200" -> List.of("2020208", "2020205");
                default -> code.startsWith("11205") ? List.of(code, String.valueOf(Integer.parseInt(code) + 1)) : List.of();
            };
            codes.forEach(item -> count(result, item, ""));
            if (code.equals("2010300")) result.add(new Metric("2010303", "本年度开展关基保护评估（机构）", "ASSESSMENT_YEAR", "家"));
            if (code.equals("2010400")) result.add(new Metric("2010401", "攻防演习活动级别（机构）", "ORG_COUNT", "家"));
            if (code.equals("2010500")) {
                result.add(new Metric("2010501", "信息技术审计类型（机构）", "AUDIT_TYPE", "家"));
                result.add(new Metric("2010502", "信息技术审计范围覆盖机构数", "ORG_COUNT", "家"));
            }
            if (code.equals("2010100")) result.add(new Metric("2010101", "等保覆盖全部系统（机构）", "COUNT", "家"));
            if (code.equals("2010100")) result.add(new Metric("2010106", "本年度开展等保测评情况", "LEVEL_ASSESSMENT", "个"));
            if (Set.of("1020100", "1020200", "1030000").contains(code)) {
                result.add(new Metric("TOTALS", "合计", "SUM_FIELDS", code.equals("1030000") ? "万元" : "人/次"));
            }
        }
        if (group.category().equals("人员和资金投入")) {
            result.add(new Metric("PROVINCE", "机构与人员资金地域分布", "MAP", "家"));
            result.add(new Metric("PEOPLE_TOTALS", "人员资金年度汇总", "PEOPLE_TOTALS", ""));
        }
        if (code.equals("1120100")) {
            result.add(new Metric("PROVINCE", "机房省级分布", "MAP", "个"));
            result.add(new Metric("CABINETS", "机柜省级分布", "MAP_SUM", "个"));
            result.add(new Metric("ROOM_SUMMARY", "机房省级指标", "ROOM_SUMMARY", "个"));
        }
        if (group.category().equals("重大变更计划及记录")) {
            result.add(1, new Metric("ORG_REPORTS", "会管单位报送条数分布", "ORG_REPORTS", "条"));
        }
        return result;
    }

    private static void count(List<Metric> metrics, String code, String title) {
        metrics.add(new Metric(code, title, "COUNT", ""));
    }
}
