package com.szkingdom.module.ledger.asset;

import com.szkingdom.module.ledger.asset.AssetClassificationModels.*;
import com.szkingdom.module.ledger.dao.AssetClassificationDao;
import com.szkingdom.koca.core.exception.BizException;
import java.util.*;
import java.util.stream.Collectors;

/** Standard options only. Never derives selectable dictionary values from report data. */
public final class AssetFilterCatalog {
    public static final String MISSING = "@missing";
    public static final String MIXED = "@mixed";
    private static final Map<String, String> DICTIONARIES = Map.ofEntries(
            Map.entry("1010104", "ORG_TYPE"), Map.entry("1020402", "DEPT_DUTY_TYPE"),
            Map.entry("1060102", "SYS_CATEGORY"), Map.entry("1060111", "SYS_BUSINESS_TYPE"),
            Map.entry("1060105", "ISOP_LEVEL"), Map.entry("1060306", "DATA_BACKUP_TYPE"),
            Map.entry("1060602", "SYS_STRESS_TEST_CATEGORY"), Map.entry("1060701", "SEC_CHECK_FREQ"),
            Map.entry("1080102", "DEV_MODE"), Map.entry("1090102", "BUILD_MODE"),
            Map.entry("1090105", "AI_APPLY_SCENE"), Map.entry("1090106", "AI_APPLY_SER_MOD"),
            Map.entry("1100102", "CORE_DATA_CATEGORY"), Map.entry("1100202", "ISOP_LEVEL"), Map.entry("1100203", "DATA_STORE_CLOUD"),
            Map.entry("1100204", "DATA_STORE_LOC"), Map.entry("1120102", "COMPUTER_ROOM_LEVEL"),
            Map.entry("1120103", "ROOM_OPERATE_MODE"), Map.entry("1120202", "CLOUD_TYPE"),
            Map.entry("1120401", "NETWORK_DEVICE_TYPE"), Map.entry("1120501", "NETWORK_SEC_DEVICE_TYPE"),
            Map.entry("1120504", "HOST_SEC_TYPE"), Map.entry("1120507", "DATA_SEC_TYPE"),
            Map.entry("1120510", "DEVELOP_SEC_TYPE"), Map.entry("1120513", "CLOUD_SEC_TYPE"),
            Map.entry("1120516", "APP_SEC_TYPE"), Map.entry("1120519", "SEC_OPERA_TYPE"),
            Map.entry("1120522", "SEC_SER_TYPE"), Map.entry("2010104", "ISOP_LEVEL"),
            Map.entry("2010401", "ATTACK_DEFENSE_DRILL_LEVEL"), Map.entry("2010501", "IT_AUDIT_TYPE"),
            Map.entry("2010502", "IT_AUDIT_SCOPE"), Map.entry("2020201", "SYS_CHANGE_TYPE"));
    private static final Set<String> YES_NO = Set.of("1010108", "1060103", "1060104", "1060601",
            "1060411", "1060412", "1060413", "1060414", "1060415", "1060416",
            "1090108", "1090201", "1090301", "1100301", "1100401", "2010101", "2010202",
            "2020102", "2020208", "2020205");
    private static final Set<String> TOKENS = Set.of("1060111", "1090105", "1100102", "1100204",
            "1120103", "1120501", "1120504", "1120507", "1120510", "1120513", "1120516",
            "1120519", "1120522", "2010502");
    private volatile List<DictionaryItem> cached;
    private volatile long expiresAt;

    // Only globally shared standard dictionaries are cached. Region options are permission-scoped.
    public synchronized List<DictionaryItem> dictionaries(AssetClassificationDao dao) {
        if (cached == null || System.currentTimeMillis() >= expiresAt) {
            Set<String> codes = new TreeSet<>(DICTIONARIES.values());
            codes.add("YN_FLAG");
            cached = List.copyOf(dao.dictionaryItems(new ArrayList<>(codes)));
            expiresAt = System.currentTimeMillis() + 60_000;
        }
        return cached;
    }

    public FilterDefinitions definitions(List<Column> columns, List<DictionaryItem> items, List<String> regions) {
        List<FilterDefinition> fields = new ArrayList<>();
        for (Column column : columns) {
            String code = column.code();
            String dictionary = dictionary(code);
            List<FilterOption> options = new ArrayList<>();
            if (code.equals("1010107")) {
                regions.forEach(name -> options.add(new FilterOption(name, name, List.of())));
            } else if (dictionary != null) {
                List<DictionaryItem> entries = entries(items, dictionary);
                Set<String> ids = entries.stream().map(DictionaryItem::itemCode).collect(Collectors.toSet());
                for (DictionaryItem item : entries) {
                    if (!ids.contains(item.parentCode())) options.add(option(item, entries, new HashSet<>()));
                }
            } else {
                fields.add(new FilterDefinition(code, "TEXT", null, List.of()));
                continue;
            }
            if (code.equals("1100204")) options.add(new FilterOption(MIXED, "境内外混合", List.of()));
            options.add(new FilterOption(MISSING, "未填报", List.of()));
            fields.add(new FilterDefinition(code, options.stream().anyMatch(o -> !o.children().isEmpty()) ? "TREE" : "SELECT", dictionary, options));
        }
        return new FilterDefinitions(fields);
    }

    private FilterOption option(DictionaryItem item, List<DictionaryItem> entries, Set<String> path) {
        if (!path.add(item.itemCode())) throw invalid();
        List<FilterOption> children = entries.stream().filter(i -> item.itemCode().equals(i.parentCode()))
                .map(i -> option(i, entries, new HashSet<>(path))).toList();
        return new FilterOption(item.itemCode(), item.label(), children);
    }

    public Filter resolve(Filter filter, List<DictionaryItem> items, List<String> regions) {
        String code = filter.code();
        if (MISSING.equals(filter.value())) return new Filter(code, "未填报", "FIELD_MISSING");
        if (code.equals("1100204") && MIXED.equals(filter.value())) return new Filter(code, "境内外混合", "STORAGE_LOCATION");
        if (code.equals("1010107")) {
            if (!regions.contains(filter.value())) throw invalid();
            return new Filter(code, filter.value(), "EQUAL");
        }
        String dictionary = dictionary(code);
        if (dictionary == null) throw invalid();
        List<DictionaryItem> entries = entries(items, dictionary);
        DictionaryItem selected = entries.stream().filter(i -> i.itemCode().equals(filter.value())).findFirst().orElseThrow(AssetFilterCatalog::invalid);
        Set<String> subtree = new HashSet<>();
        subtree.add(selected.itemCode());
        boolean changed;
        do {
            changed = false;
            for (DictionaryItem item : entries) if (subtree.contains(item.parentCode()) && subtree.add(item.itemCode())) changed = true;
        } while (changed);
        List<FilterTerm> terms = entries.stream().filter(i -> subtree.contains(i.itemCode())).map(i -> {
            String parent = entries.stream().filter(p -> p.itemCode().equals(i.parentCode())).map(DictionaryItem::label).findFirst().orElse(null);
            return new FilterTerm(i.label(), parent, code.equals("1060111") ? businessOrganizationTypes(i, entries, items) : List.of());
        }).collect(Collectors.toCollection(ArrayList::new));
        // Preserve historical aliases already supported by the room-operation filter.
        if (code.equals("1120103")) {
            if (terms.stream().anyMatch(t -> t.value().equals("自建机房"))) terms.add(new FilterTerm("自建", null));
            if (terms.stream().anyMatch(t -> t.value().equals("托管机房"))) terms.add(new FilterTerm("托管", null));
            if (terms.stream().anyMatch(t -> t.value().equals("自建"))) terms.add(new FilterTerm("自建机房", null));
            if (terms.stream().anyMatch(t -> t.value().equals("托管"))) terms.add(new FilterTerm("托管机房", null));
        }
        String match = code.equals("1120102") ? "DICT_LEVEL" : code.equals("1100203") ? "DICT_CONTAINS"
                : TOKENS.contains(code) ? "DICT_TOKEN" : "DICT_VALUE";
        return new Filter(code, selected.label(), match, terms.stream().distinct().toList());
    }

    /** Business-category labels repeat across institution branches; the stored scalar has no path. */
    private List<String> businessOrganizationTypes(DictionaryItem item, List<DictionaryItem> entries, List<DictionaryItem> all) {
        DictionaryItem root = item;
        Set<String> visited = new HashSet<>();
        while (visited.add(root.itemCode())) {
            String parent = root.parentCode();
            Optional<DictionaryItem> next = entries.stream().filter(i -> i.itemCode().equals(parent)).findFirst();
            if (next.isEmpty()) break;
            root = next.get();
        }
        if (root.itemCode().equals("TY")) return List.of();
        String organizationRoot = root.itemCode().equals("HGDW") ? "HXJG" : root.itemCode();
        List<DictionaryItem> organizations = entries(all, "ORG_TYPE");
        Set<String> codes = new TreeSet<>(Set.of(organizationRoot));
        boolean changed;
        do {
            changed = false;
            for (DictionaryItem organization : organizations)
                if (organization.parentCode() != null && codes.contains(organization.parentCode()) && codes.add(organization.itemCode())) changed = true;
        } while (changed);
        return new ArrayList<>(codes);
    }

    private List<DictionaryItem> entries(List<DictionaryItem> items, String dictionary) {
        return items.stream().filter(i -> dictionary.equals(i.dictCode())).toList();
    }
    private String dictionary(String code) { return YES_NO.contains(code) ? "YN_FLAG" : DICTIONARIES.get(code); }
    private static BizException invalid() { return new BizException("200001", "筛选字典项无效，请刷新筛选项后重试"); }
}
