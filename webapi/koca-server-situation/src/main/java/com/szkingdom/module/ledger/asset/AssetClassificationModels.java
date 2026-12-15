package com.szkingdom.module.ledger.asset;

import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Asset read-model contracts. Query scope is always rebuilt by the server. */
public final class AssetClassificationModels {
    private AssetClassificationModels() { }

    @Data
    public static class Query {
        private String groupCode;
        private String reportYear;
        private int pageNum = 1;
        private int pageSize = 20;
        private List<Filter> filters = new ArrayList<>();
        private String sortCode;
        private boolean descending;
        private List<String> visibleCodes;
        private String province;
        private Long recordId;
        private String orgCode;
    }

    public record Filter(String code, String value, String match, List<FilterTerm> terms) {
        public Filter(String code, String value, String match) { this(code, value, match, List.of()); }
    }
    public record FilterTerm(String value, String parent, List<String> organizationTypes) {
        public FilterTerm(String value, String parent) { this(value, parent, List.of()); }
    }
    public record DictionaryItem(String dictCode, String itemCode, String label, String parentCode) { }
    public record FilterOption(String value, String label, List<FilterOption> children) { }
    public record FilterDefinition(String code, String kind, String dictionaryCode, List<FilterOption> options) { }
    public record FilterDefinitions(List<FilterDefinition> fields) { }
    public record Column(String code, String name, String parentCode) { }
    public record Group(String category, String code, String name, String anchor,
                        List<String> prefixes, String unit, boolean organizationGrain,
                        String snapshotColumn, boolean annual) { }
    public record Metric(String code, String title, String kind, String unit) { }
    public record Catalog(List<Group> groups, List<String> years, boolean regionLocked) { }
    public record Metadata(List<Column> columns, List<Column> filterColumns, List<Metric> metrics) { }

    @Data
    public static class Scope {
        private final Set<String> aiOptionCodes = AssetClassificationCatalog.AI_OPTION_CODES;
        private Group group;
        /** Single form-level answer shared by all detail rows of this assessment. */
        public String getFormFieldCode() {
            return switch (group.code()) {
                case "2010100" -> "2010101";
                case "2010400" -> "2010406";
                default -> null;
            };
        }
        private String reportYear;
        public String getPreviousYear() { return String.valueOf(Integer.parseInt(reportYear) - 1); }
        private String regionName;
        private List<Filter> filters = new ArrayList<>();
        private List<String> codes = new ArrayList<>();
        private Map<String, String> relationPrefixes = AssetClassificationCatalog.RELATIONS;
        private Map<String, List<Filter>> relationFilters = new LinkedHashMap<>();
        private boolean needsDrillCount;
        private List<String> dataCodes = new ArrayList<>();
        private List<String> multiCodes = new ArrayList<>();
        private List<String> measureCodes = new ArrayList<>();
        private Filter organizationFilter;
        private String sortCode;
        private boolean descending;
        private int offset;
        private int limit;
        private String province;
        private Long recordId;
        private String orgCode;
        private boolean includeEmptyRows;
        private String measureCode;
        private String secondaryCode;
        private String metricKind;
        private boolean numericSort;
        private List<String> provinceTerms;
        private List<Root> roots;
        private Metadata metadata;
    }

    @Data
    public static class Root {
        private Long id;
        private String orgCode;
        private String reportYear;
        private String reportPeriod;
        private String reportVersion;
        private String parentId;
        private String indicatorCode;
        private String indicatorValue;
        private Integer drillCount;
    }

    @Data
    @EqualsAndHashCode(callSuper = true)
    public static class Value extends Root {
        private String remark;
        private String ownerParentId;
    }

    @Data
    public static class Row {
        private Long recordId;
        private String orgCode;
        private String reportYear;
        private String parentId;
        @com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
        private String rectificationFileId;
        private Map<String, List<String>> values = new LinkedHashMap<>();
        private Map<String, Object> details = new LinkedHashMap<>();
        private List<String> warnings = new ArrayList<>();
    }

    @Data
    public static class Bucket {
        private String name;
        private String group;
        private BigDecimal value;
    }

    public record Series(String code, String title, String kind, String unit, List<Bucket> data) { }
    public record Totals(long records, long institutions, long pressureTested) { }
    public record Statistics(Totals totals, List<Series> series) { }
    public record Page(long total, long institutions, List<Row> rows) { }
}
