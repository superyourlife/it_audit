package com.szkingdom.module.ledger.constant;

import com.szkingdom.koca.core.exception.BizException;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 机构档案页面和页签查询范围。
 */
public final class InstitutionArchiveConstants {

    public static final String PAGE_2060000 = "2060000";
    public static final String PAGE_2080000 = "2080000";
    public static final String TAB_CHANGE_PLAN = "PLAN";
    public static final String TAB_CHANGE_RECORD = "RECORD";
    public static final String TAB_NETWORK_DEVICE = "NETWORK_DEVICE";
    public static final String TAB_CLOUD_PLATFORM = "CLOUD_PLATFORM";
    public static final String TAB_NETWORK_SECURITY_DEVICE = "NETWORK_SECURITY_DEVICE";
    public static final String TAB_HOST_ENDPOINT_SECURITY = "HOST_ENDPOINT_SECURITY";

    private static final List<String> PAGE_ORDER = List.of(
            "1010000", "1020000", "1030000", "1040000", "1050000",
            "1060000", "1090000", "1100000", "1060600", "2010000",
            "2040000", "2060000", "2080000");

    private InstitutionArchiveConstants() {
    }

    public static List<String> pageOrder() {
        return PAGE_ORDER;
    }

    /** pageCode沿用旧版展示标识，不是新版填报表单编码。 */
    public static String sourcePageCode(String pageCode) {
        return switch (pageCode) {
            case "1040000" -> "1120100";
            case "1050000" -> "1120300";
            case "2010000" -> "2010100";
            case "2040000" -> "2010400";
            case PAGE_2060000 -> "2020000";
            case PAGE_2080000 -> "1120000";
            default -> pageCode;
        };
    }

    public static String displayPageName(String pageCode, String sourceName) {
        return switch (pageCode) {
            case "1040000" -> "机房";
            case "1050000" -> "互联网资源信息";
            case "1090000" -> "人工智能模型";
            case "2010000" -> "网络安全等级保护";
            case "2040000" -> "攻防演习情况";
            case PAGE_2080000 -> "供应链安全";
            default -> sourceName;
        };
    }

    public static List<String> commonIndicatorCodes() {
        return List.of("1010101", "1010104", "1010107");
    }

    /**
     * 页面需要额外展示、但不参与页面指标范围分组的三级指标。
     */
    public static List<String> displayIndicatorCodes(
            String pageCode,
            String tabCode,
            String indicatorPrefix) {
        resolve(pageCode, tabCode, indicatorPrefix);
        if ("1060600".equals(pageCode)) {
            return List.of("1060101");
        }
        return Collections.emptyList();
    }

    public static List<FilterDefinition> filterDefinitions(
            String pageCode,
            String tabCode,
            String indicatorPrefix) {
        resolve(pageCode, tabCode, indicatorPrefix);
        Map<String, FilterDefinition> definitions = new LinkedHashMap<>();
        addCommonFilterDefinitions(definitions);
        String normalizedTab = normalizeTab(tabCode);
        switch (pageCode) {
            case "1010000" -> {
                add(definitions, "1010103", "INPUT", "LIKE");
                add(definitions, "1010104", "SELECT", "EQUAL");
            }
            case "1040000" -> add(definitions, "1120101", "INPUT", "LIKE");
            case "1060000" -> add(definitions, "1060101", "INPUT", "LIKE");
            case "1090000" -> add(definitions, "1090101", "INPUT", "LIKE");
            case "1100000" -> add(definitions, "1100101", "INPUT", "LIKE");
            case "1060600" -> add(definitions, "1060101", "INPUT", "LIKE");
            case "2010000" -> add(definitions, "2010102", "INPUT", "LIKE");
            case "2040000" -> add(definitions, "2010401", "SELECT", "EQUAL");
            case PAGE_2060000 -> add(definitions,
                    TAB_CHANGE_PLAN.equals(normalizedTab) ? "2020101" : "2020201",
                    TAB_CHANGE_PLAN.equals(normalizedTab) ? "INPUT" : "SELECT",
                    TAB_CHANGE_PLAN.equals(normalizedTab) ? "LIKE" : "EQUAL");
            case PAGE_2080000 -> addSupplyChainFilter(definitions, tabCode);
            default -> {
                // No page-specific filter.
            }
        }
        return List.copyOf(definitions.values());
    }

    public static boolean isOrgLevelFilter(String indicatorCode) {
        return "1010101".equals(indicatorCode)
                || "1010104".equals(indicatorCode)
                || "1010107".equals(indicatorCode);
    }

    public static PageDefinition resolve(String pageCode, String tabCode, String indicatorPrefix) {
        String normalizedPageCode = StringUtils.trimToNull(pageCode);
        if (normalizedPageCode == null) {
            throw new BizException("200001", "页面编码不能为空");
        }

        String normalizedPrefix = normalizePrefix(indicatorPrefix);
        return switch (normalizedPageCode) {
            case "1010000" -> fixed(normalizedPageCode, List.of("1010%"), Collections.emptyList(),
                    normalizedPrefix);
            case "1020000" -> fixed(normalizedPageCode, List.of("10201%"), Collections.emptyList(),
                    normalizedPrefix);
            case "1030000" -> fixed(normalizedPageCode, List.of("1030%"), Collections.emptyList(),
                    normalizedPrefix);
            case "1040000" -> fixed(normalizedPageCode, List.of("11201%"), Collections.emptyList(),
                    normalizedPrefix);
            case "1050000" -> fixed(normalizedPageCode, List.of("11203%"), Collections.emptyList(),
                    normalizedPrefix);
            case "1060000" -> fixed(normalizedPageCode, List.of("1060%"), List.of("10606%"),
                    normalizedPrefix);
            case "1060600" -> fixed(normalizedPageCode, List.of("10606%"), Collections.emptyList(),
                    normalizedPrefix);
            case "1090000" -> fixed(normalizedPageCode, List.of("1090%"), Collections.emptyList(),
                    normalizedPrefix);
            case "1100000" -> fixed(normalizedPageCode, List.of("1100%"), Collections.emptyList(),
                    normalizedPrefix);
            case "2010000" -> fixed(normalizedPageCode, List.of("20101%"), Collections.emptyList(),
                    normalizedPrefix);
            case "2040000" -> fixed(normalizedPageCode, List.of("20104%"), Collections.emptyList(),
                    normalizedPrefix);
            case PAGE_2060000 -> resolveChange(normalizedPageCode, tabCode, normalizedPrefix);
            case PAGE_2080000 -> resolveSupplyChain(normalizedPageCode, tabCode, normalizedPrefix);
            default -> throw new BizException("200001", "不支持的机构档案页面编码: " + normalizedPageCode);
        };
    }

    private static PageDefinition resolveChange(String pageCode, String tabCode, String prefix) {
        if (prefix != null) {
            assertAllowedPrefix(pageCode, prefix, "20201%", "20202%");
            return new PageDefinition(pageCode, List.of(prefix), Collections.emptyList());
        }
        String normalizedTab = normalizeTab(tabCode);
        return switch (normalizedTab) {
            case TAB_CHANGE_PLAN -> new PageDefinition(pageCode, List.of("20201%"), Collections.emptyList());
            case TAB_CHANGE_RECORD -> new PageDefinition(pageCode, List.of("20202%"), Collections.emptyList());
            default -> throw new BizException("200001", "重大变更页签编码不能为空或不正确");
        };
    }

    private static PageDefinition resolveSupplyChain(String pageCode, String tabCode, String prefix) {
        String normalizedTab = normalizeTab(tabCode);
        if (prefix != null) {
            assertAllowedPrefix(pageCode, prefix, "11204%", "11202%", "11205%");
            if (!"11205%".equals(prefix)) {
                return new PageDefinition(pageCode, List.of(prefix), Collections.emptyList());
            }
            // 新版两个旧安全页签共用1120500，必须保留页签来区分对应字段。
            if (!TAB_NETWORK_SECURITY_DEVICE.equals(normalizedTab)
                    && !TAB_HOST_ENDPOINT_SECURITY.equals(normalizedTab)) {
                throw new BizException("200001", "网络安全防护指标范围需指定原供应链页签");
            }
        }
        return switch (normalizedTab) {
            case TAB_NETWORK_DEVICE -> new PageDefinition(pageCode, List.of("11204%"), Collections.emptyList());
            case TAB_CLOUD_PLATFORM -> new PageDefinition(pageCode, List.of("11202%"), Collections.emptyList());
            case TAB_NETWORK_SECURITY_DEVICE ->
                    new PageDefinition(pageCode, List.of("11205%"), Collections.emptyList(),
                            List.of("1120501", "1120502", "1120503"));
            case TAB_HOST_ENDPOINT_SECURITY ->
                    new PageDefinition(pageCode, List.of("11205%"), Collections.emptyList(),
                            List.of("1120504", "1120505", "1120506"));
            default -> throw new BizException("200001", "供应链页签编码不能为空或不正确");
        };
    }

    private static PageDefinition fixed(
            String pageCode,
            List<String> allowedPrefixes,
            List<String> excludedPrefixes,
            String requestedPrefix) {
        if (requestedPrefix != null) {
            assertAllowedPrefix(pageCode, requestedPrefix,
                    allowedPrefixes.toArray(new String[0]));
            return new PageDefinition(pageCode, List.of(requestedPrefix), excludedPrefixes);
        }
        return new PageDefinition(pageCode, allowedPrefixes, excludedPrefixes);
    }

    private static void assertAllowedPrefix(String pageCode, String requestedPrefix, String... allowedPrefixes) {
        if (!Arrays.asList(allowedPrefixes).contains(requestedPrefix)) {
            throw new BizException("200001", "页面编码与指标范围不匹配: " + pageCode);
        }
    }

    private static String normalizePrefix(String indicatorPrefix) {
        String value = StringUtils.trimToNull(indicatorPrefix);
        if (value == null) {
            return null;
        }
        if (!value.endsWith("%")) {
            value += "%";
        }
        return value.toUpperCase(Locale.ROOT);
    }

    private static String normalizeTab(String tabCode) {
        return StringUtils.defaultString(StringUtils.trimToNull(tabCode)).toUpperCase(Locale.ROOT);
    }

    private static void addCommonFilterDefinitions(Map<String, FilterDefinition> definitions) {
        add(definitions, "1010101", "INPUT", "LIKE");
        add(definitions, "1010104", "SELECT", "EQUAL");
        add(definitions, "1010107", "SELECT", "EQUAL");
    }

    private static void addSupplyChainFilter(
            Map<String, FilterDefinition> definitions,
            String tabCode) {
        String normalizedTab = normalizeTab(tabCode);
        switch (normalizedTab) {
            case TAB_NETWORK_DEVICE -> add(definitions, "1120401", "SELECT", "EQUAL");
            case TAB_CLOUD_PLATFORM -> add(definitions, "1120201", "INPUT", "LIKE");
            case TAB_NETWORK_SECURITY_DEVICE -> add(definitions, "1120501", "SELECT", "EQUAL");
            case TAB_HOST_ENDPOINT_SECURITY -> add(definitions, "1120504", "SELECT", "EQUAL");
            default -> {
                // resolve() has already raised a validation error for unsupported tabs.
            }
        }
    }

    private static void add(
            Map<String, FilterDefinition> definitions,
            String indicatorCode,
            String controlType,
            String matchType) {
        definitions.putIfAbsent(indicatorCode,
                new FilterDefinition(indicatorCode, controlType, matchType));
    }

    public record PageDefinition(
            String pageCode,
            List<String> indicatorPrefixes,
            List<String> excludedIndicatorPrefixes,
            List<String> includedIndicatorCodes) {
        public PageDefinition(String pageCode, List<String> indicatorPrefixes,
                              List<String> excludedIndicatorPrefixes) {
            this(pageCode, indicatorPrefixes, excludedIndicatorPrefixes, Collections.emptyList());
        }
    }

    public record FilterDefinition(
            String indicatorCode,
            String controlType,
            String matchType) {
    }
}
