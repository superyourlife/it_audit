package com.szkingdom.module.ledger.asset;

import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.module.dataReport.util.DocUtil;
import com.szkingdom.module.ledger.asset.AssetClassificationModels.*;
import com.szkingdom.module.ledger.dao.AssetClassificationDao;
import com.szkingdom.module.ledger.service.LedgerAccessScopeService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static com.szkingdom.module.ledger.asset.AssetClassificationCatalog.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AssetClassificationService {
    private final AssetClassificationDao dao;
    private final LedgerAccessScopeService access;
    private final AssetFilterCatalog filterCatalog = new AssetFilterCatalog();
    private static final Set<String> CUSTOMER_BANDS = Set.of("0-500", "500-1000", "1000-5000", "5000-1万",
            "1万-10万人", "10万-100万人", "100万人以上", "未填报");
    private static final List<String> PROVINCES = List.of("北京", "天津", "河北", "山西", "内蒙古", "辽宁", "吉林", "黑龙江",
            "上海", "江苏", "浙江", "安徽", "福建", "江西", "山东", "河南", "湖北", "湖南", "广东", "广西", "海南",
            "重庆", "四川", "贵州", "云南", "西藏", "陕西", "甘肃", "青海", "宁夏", "新疆", "台湾", "香港", "澳门");
    private static final Map<String, String> CITY_PROVINCE = Map.of("深圳", "广东", "大连", "辽宁", "宁波", "浙江", "厦门", "福建", "青岛", "山东");

    public Catalog catalog() {
        var scope = access.currentScope();
        return new Catalog(GROUPS, availableYears(scope.isRegulatorBureau() ? scope.getRegionName() : null), scope.isRegulatorBureau());
    }

    private List<String> availableYears(String regionName) {
        List<String> years = dao.years(regionName);
        return years.isEmpty() ? List.of(java.time.Year.now().toString()) : years;
    }

    public Metadata metadata(Query query) {
        if (query == null) throw invalid("请求不能为空");
        Group group = resolve(query.getGroupCode());
        access.currentScope();
        return buildMetadata(group, dao.definitions());
    }

    private Metadata buildMetadata(Group group, List<Column> all) {
        List<Column> domain = domainColumns(group, all);
        List<Column> columns = new ArrayList<>(domain.stream().filter(column -> (COMMON.contains(column.code())
                || includes(group, column.code()) || column.code().equals(group.anchor()))
                && !Set.of("1060402", "1060404", "1060406", "1060408", "2010107").contains(column.code()))
                .map(column -> Set.of("1060401", "1060403", "1060405", "1060407").contains(column.code())
                        ? new Column(column.code(), column.name() + " / 版本", column.parentCode()) : column).toList());
        if (group.code().equals("1060800")) {
            columns.removeIf(column -> Set.of("1060801", "1060802").contains(column.code()));
            columns.add(new Column("DRILL_COUNT", "演练次数", "1060800"));
        }
        List<Metric> metrics = metrics(group).stream().map(metric -> new Metric(metric.code(),
                StringUtils.defaultIfBlank(metric.title(), columnName(all, metric.code()) + "分布"),
                metric.kind(), StringUtils.defaultIfBlank(metric.unit(), group.unit()))).toList();
        List<Column> filters = new ArrayList<>(domain.stream().filter(column -> !column.code().equals("1010109")
                && !column.code().equals("1020204") && !column.code().equals("1020205")).toList());
        if (group.anchor().startsWith("106")) filters.add(new Column("DRILL_COUNT", "演练次数", "1060800"));
        if (group.code().equals("1060400")) filters.add(new Column("PRODUCT_NAME", "产品名称", "1060400"));
        return new Metadata(columns, filters, metrics);
    }

    public Page page(Query query) {
        Scope scope = prepare(query);
        scope.setIncludeEmptyRows(true);
        Totals totals = dao.totals(scope);
        scope.setLimit(query.getPageSize());
        scope.setOffset((query.getPageNum() - 1) * query.getPageSize());
        return new Page(totals.records(), totals.institutions(), rows(scope, dao.roots(scope)));
    }

    public Row detail(Query query) {
        if (query.getRecordId() == null && StringUtils.isBlank(query.getOrgCode())) throw invalid("记录标识或机构代码不能为空");
        Scope scope = prepare(query);
        scope.setIncludeEmptyRows(true);
        if (scope.getCodes().contains("2010107")) scope.getDataCodes().add("2010107");
        scope.setOrgCode(StringUtils.trimToNull(query.getOrgCode()));
        scope.setLimit(1);
        List<Row> rows = rows(scope, dao.roots(scope));
        if (rows.isEmpty()) throw invalid("记录不存在或无权访问");
        return rows.get(0);
    }

    public List<String> options(Query query, String code) {
        FilterDefinition field = filterDefinitions(query).fields().stream().filter(f -> f.code().equals(code))
                .findFirst().orElseThrow(() -> invalid("筛选字段不支持"));
        List<String> labels = new ArrayList<>();
        appendOptionLabels(field.options(), labels);
        return labels;
    }

    public FilterDefinitions filterDefinitions(Query query) {
        if (query == null) throw invalid("请求不能为空");
        Group group = resolve(query.getGroupCode());
        var permission = access.currentScope();
        var columns = buildMetadata(group, dao.definitions()).filterColumns();
        return filterCatalog.definitions(columns, filterCatalog.dictionaries(dao),
                dao.filterRegions(permission.isRegulatorBureau() ? permission.getRegionName() : null));
    }

    private void appendOptionLabels(List<FilterOption> options, List<String> labels) {
        for (FilterOption option : options) {
            labels.add(option.label());
            appendOptionLabels(option.children(), labels);
        }
    }

    public Statistics statistics(Query query) {
        Scope scope = prepare(query);
        Totals totals = dao.totals(scope);
        List<Series> series = new ArrayList<>();
        Metadata metadata = scope.getMetadata();
        for (Metric metric : metadata.metrics()) {
            scope.setMetricKind(metric.kind());
            scope.setMeasureCode(metric.code());
            if (metric.kind().startsWith("MAP")) scope.setMeasureCode(scope.getGroup().code().equals("1120100") ? "1120104" : "1010107");
            List<Bucket> buckets;
            if (metric.kind().equals("ROOM_SUMMARY")) buckets = roomSummary(scope);
            else if (metric.kind().equals("ORG_REPORTS")) buckets = organizationReportBuckets(scope);
            else if (metric.code().equals("2010502")) buckets = auditScopeBuckets(scope);
            else if (scope.getGroup().code().equals("2010100") && metric.code().equals("2010101")) buckets = dao.levelProtectionCoverage(scope);
            else if (metric.kind().equals("DRILLS")) {
                boolean needed = scope.isNeedsDrillCount();
                scope.setNeedsDrillCount(true);
                buckets = dao.drillDistribution(scope);
                scope.setNeedsDrillCount(needed);
            }
            else if (metric.kind().equals("VENDOR_STACK")) buckets = vendorBuckets(scope);
            else if (metric.kind().equals("LEVEL_ASSESSMENT")) buckets = dao.levelProtectionAssessment(scope);
            else if (Set.of("COUNT_STACK", "DATA_STACK").contains(metric.kind())) {
                scope.setSecondaryCode(metric.kind().equals("COUNT_STACK") ? "1010104" : "1100203");
                buckets = dao.pairedDistribution(scope);
            }
            else if (metric.kind().equals("PEOPLE_TOTALS")) buckets = dao.peopleTotals(scope);
            else if (metric.kind().equals("RECOVERY")) buckets = dao.recoveryDistribution(scope);
            else if (Set.of("ASSESSMENT_YEAR", "AUDIT_TYPE", "EXPORT_ASSESSMENT").contains(metric.kind())) buckets = dao.organizationDistribution(scope);
            else if (!AI_OPTION_CODES.contains(scope.getMeasureCode()) && !MULTI.contains(scope.getMeasureCode()) && !RELATIONS.containsKey(scope.getMeasureCode())
                    && Set.of("COUNT", "MAP", "ORG_COUNT", "HALF_YEAR", "TRADING").contains(metric.kind())) buckets = dao.directDistribution(scope);
            else {
                // Only numeric scalar fields belong in a sum; meeting dates/topics are details.
                if (metric.kind().equals("SUM_FIELDS")) scope.setMeasureCodes(switch (scope.getGroup().code()) {
                    case "1020100" -> List.of("1020101", "1020102", "1020103", "1020104", "1020105");
                    case "1020200" -> List.of("1020201", "1020202", "1020203");
                    default -> List.of("1030101", "1030102", "1030103", "1030104", "1030105");
                });
                buckets = dao.distribution(scope);
            }
            if (metric.kind().equals("HALF_YEAR")) buckets = launchTimeBuckets(scope, buckets);
            if (metric.code().equals("1060603") || metric.code().equals("DRILL_COUNT")) buckets = frequencyBuckets(buckets);
            if (metric.kind().startsWith("MAP")) buckets = provinceBuckets(buckets);
            if (metric.kind().equals("SUM_FIELDS")) {
                buckets.forEach(bucket -> bucket.setName(columnName(metadata.columns(), bucket.getName())));
            }
            series.add(new Series(metric.code(), metric.title(), metric.kind(), metric.unit(), buckets));
        }
        return new Statistics(totals, series);
    }

    public DocUtil.DownloadFile export(Query query) {
        Scope scope = prepare(query);
        scope.setIncludeEmptyRows(true);
        List<Column> columns = scope.getMetadata().columns();
        Set<String> visible = query.getVisibleCodes() == null ? columns.stream().map(Column::code).collect(Collectors.toSet())
                : new LinkedHashSet<>(query.getVisibleCodes());
        if (visible.isEmpty() || !columns.stream().map(Column::code).collect(Collectors.toSet()).containsAll(visible)) throw invalid("导出字段无效");
        columns = columns.stream().filter(column -> visible.contains(column.code())).toList();
        List<List<String>> values = new ArrayList<>();
        scope.setRecordId(null);
        scope.setLimit(500);
        for (int offset = 0; ; offset += 500) {
            scope.setOffset(offset);
            List<Root> roots = dao.roots(scope);
            for (Row row : rows(scope, roots)) {
                List<String> cells = new ArrayList<>();
                for (Column column : columns) cells.add(String.join("；", row.getValues().getOrDefault(column.code(), List.of())));
                values.add(cells);
            }
            if (roots.size() < 500) break;
        }
        return DocUtil.buildXlsxDownloadFile("资产分类统计.xlsx", List.of(new DocUtil.SheetData("资产分类统计",
                columns.stream().map(Column::name).toList(), values)));
    }

    private Scope prepare(Query query) {
        if (query == null) throw invalid("请求不能为空");
        Group group = resolve(query.getGroupCode());
        if (query.getPageNum() < 1 || query.getPageSize() < 1 || query.getPageSize() > 100
                || (long) query.getPageNum() * query.getPageSize() > Integer.MAX_VALUE) throw invalid("分页参数无效");
        var permission = access.currentScope();
        Scope scope = new Scope();
        scope.setGroup(group);
        scope.setRegionName(permission.isRegulatorBureau() ? permission.getRegionName() : null);
        String year = StringUtils.trimToNull(query.getReportYear());
        if (year == null) year = availableYears(scope.getRegionName()).get(0);
        if (!year.matches("[0-9]{4}")) throw invalid("数据年度格式无效");
        scope.setReportYear(year);
        List<Column> all = dao.definitions();
        List<Column> domain = domainColumns(group, all);
        scope.setMetadata(buildMetadata(group, all));
        scope.setCodes(domain.stream().map(Column::code).filter(code -> !COMMON.contains(code)).toList());
        Set<String> dataCodes = scope.getMetadata().columns().stream().map(Column::code)
                .filter(code -> !code.equals("DRILL_COUNT")).collect(Collectors.toCollection(LinkedHashSet::new));
        // Hidden version fields are needed to pair product names with their own version.
        if (group.code().equals("1060400")) dataCodes.addAll(RELATIONS.keySet().stream().filter(code -> code.startsWith("10604")).toList());
        if (group.code().equals("1060800")) dataCodes.addAll(List.of("1060801", "1060802"));
        if (dataCodes.contains("1100205")) dataCodes.add("1100206");
        scope.setDataCodes(new ArrayList<>(dataCodes));
        scope.setNeedsDrillCount(group.code().equals("1060800") || (query.getFilters() != null
                && query.getFilters().stream().anyMatch(filter -> filter != null && filter.code().equals("DRILL_COUNT"))));
        scope.setMultiCodes(new ArrayList<>(MULTI));
        Set<String> allowed = scope.getMetadata().filterColumns().stream().map(Column::code).collect(Collectors.toSet());
        if (group.anchor().startsWith("106")) allowed.add("DRILL_COUNT");
        List<Filter> filters = new ArrayList<>();
        if (query.getFilters() != null && query.getFilters().size() > 64) throw invalid("筛选条件过多");
        for (Filter filter : query.getFilters() == null ? List.<Filter>of() : query.getFilters()) {
            if (filter == null || StringUtils.isBlank(filter.value())) continue;
            if (!allowed.contains(filter.code()) || filter.value().length() > 1000) throw invalid("筛选字段或值无效");
            String match = StringUtils.defaultIfBlank(filter.match(), "EQUAL");
            if (!Set.of("OPTION", "EQUAL", "LIKE", "GT_ZERO", "COUNT_BUCKET", "HALF_YEAR", "MISSING", "TAMPER_STATE", "STORAGE_LOCATION", "TRADING", "ASSESSMENT_YEAR", "AUDIT_TYPE", "EXPORT_ASSESSMENT", "RECOVERY").contains(match)) throw invalid("筛选操作无效");
            if (match.equals("OPTION")) {
                Filter resolved = filterCatalog.resolve(filter, filterCatalog.dictionaries(dao),
                        filter.code().equals("1010107") ? dao.filterRegions(scope.getRegionName()) : List.of());
                filters.add(resolved);
                continue;
            }
            if (match.equals("COUNT_BUCKET") && (!Set.of("1060603", "DRILL_COUNT").contains(filter.code()) || !Set.of("0", "1", "2", "3及以上").contains(filter.value()))) throw invalid("次数分桶筛选无效");
            if (match.equals("GT_ZERO") && !Set.of("1060603", "DRILL_COUNT").contains(filter.code())) throw invalid("不支持此数值筛选");
            if (match.equals("RECOVERY") && (!filter.code().equals("1060302") || !Set.of("同城+异地", "同城", "异地", "无").contains(filter.value()))) throw invalid("灾备分组无效");
            if (match.equals("HALF_YEAR") && (!filter.code().equals("1090110") || !(filter.value().equals(scope.getPreviousYear() + "年以前") || filter.value().matches("[0-9]{4}(上|下)半年|未填报")))) throw invalid("半年度筛选无效");
            if (match.equals("TAMPER_STATE") && (!filter.code().equals("1080105") || !Set.of("有", "无", "部署厂商产品", "自建", "无防篡改").contains(filter.value()))) throw invalid("防篡改状态无效");
            if (match.equals("STORAGE_LOCATION") && (!filter.code().equals("1100204") || !Set.of("境内", "境外", "境内外混合", "未填报").contains(filter.value()))) throw invalid("存储位置无效");
            if (match.equals("TRADING")) {
                if (!filter.code().equals("1090109") || !CUSTOMER_BANDS.contains(filter.value())) throw invalid("客户量筛选无效");
                filters.add(new Filter("1090108", "是", "EQUAL"));
            }
            if (Set.of("ASSESSMENT_YEAR", "AUDIT_TYPE", "EXPORT_ASSESSMENT").contains(match)) {
                if (!(match.equals("ASSESSMENT_YEAR") && group.code().equals("2010300") && filter.code().equals("2010303") && Set.of("已开展", "未开展").contains(filter.value())
                        || match.equals("AUDIT_TYPE") && group.code().equals("2010500") && filter.code().equals("2010501") && Set.of("内部审计", "外部审计", "内部和外部", "未开展", "未填报").contains(filter.value())
                        || match.equals("EXPORT_ASSESSMENT") && group.code().equals("1100000") && filter.code().equals("1100302") && Set.of("开展", "未开展").contains(filter.value()))
                        || scope.getOrganizationFilter() != null) throw invalid("机构分类筛选无效");
                scope.setOrganizationFilter(new Filter(filter.code(), filter.value(), match));
                continue;
            }
            var normalized = new Filter(filter.code(), filter.value().trim(), match);
            filters.add(normalized);
        }
        // Positive criteria for one nested item must share its relation node.
        for (Filter filter : filters) {
            String prefix = RELATIONS.get(filter.code());
            if (prefix != null && !Set.of("MISSING", "FIELD_MISSING").contains(filter.match()) && !filter.value().equals("未填报")) {
                scope.getRelationFilters().computeIfAbsent(prefix, key -> new ArrayList<>()).add(filter);
            } else scope.getFilters().add(filter);
        }
        if (StringUtils.isNotBlank(query.getSortCode())) {
            if (!scope.getDataCodes().contains(query.getSortCode()) || RELATIONS.containsKey(query.getSortCode()) || Set.of("DRILL_COUNT", "PRODUCT_NAME").contains(query.getSortCode())) throw invalid("排序字段无效");
            scope.setSortCode(query.getSortCode());
            scope.setDescending(query.isDescending());
            String name = columnName(domain, query.getSortCode());
            scope.setNumericSort(name.matches(".*(人数|次数|数量|总数|金额|万元|GB|万条|总值).*"));
        }
        if (StringUtils.isNotBlank(query.getProvince())) {
            if (!PROVINCES.contains(query.getProvince())) throw invalid("省份无效");
            List<String> terms = new ArrayList<>(List.of(query.getProvince()));
            CITY_PROVINCE.forEach((city, province) -> { if (province.equals(query.getProvince())) terms.add(city); });
            scope.setProvinceTerms(terms);
        }
        scope.setRecordId(query.getRecordId());
        return scope;
    }

    private List<Column> domainColumns(Group group, List<Column> columns) {
        String family = group.anchor().substring(0, 3);
        return columns.stream().filter(column -> COMMON.contains(column.code()) ||
                (Set.of("106", "109", "110").contains(family) ? column.code().startsWith(family) : includes(group, column.code()))).toList();
    }

    /** Keep original record identity before expanding multi-select types; credit codes are not a vendor dimension. */
    private List<Bucket> vendorBuckets(Scope scope) {
        record Pair(String type, String vendor) { }
        Map<Pair, BigDecimal> counts = new LinkedHashMap<>();
        String typeCode = scope.getMeasureCode();
        String vendorCode = String.valueOf(Integer.parseInt(typeCode) + 1);
        scope.setLimit(500);
        for (int offset = 0; ; offset += 500) {
            scope.setOffset(offset);
            List<Root> roots = dao.roots(scope);
            if (roots.isEmpty()) break;
            scope.setRoots(roots);
            Map<List<String>, List<Value>> values = dao.values(scope).stream()
                    .collect(Collectors.groupingBy(AssetClassificationService::productIdentity));
            for (Root root : roots) {
                List<Value> fields = values.getOrDefault(productIdentity(root), List.of());
                String vendor = fields.stream().filter(value -> vendorCode.equals(value.getIndicatorCode()))
                        .map(Value::getIndicatorValue).filter(StringUtils::isNotBlank).map(String::trim)
                        .findFirst().orElse("未填报");
                Set<String> types = fields.stream().filter(value -> typeCode.equals(baseCode(value.getIndicatorCode())))
                        .map(Value::getIndicatorValue).filter(StringUtils::isNotBlank).map(String::trim)
                        .collect(Collectors.toCollection(LinkedHashSet::new));
                if (types.isEmpty()) types.add("未填报");
                types.forEach(type -> counts.merge(new Pair(type, vendor), BigDecimal.ONE, BigDecimal::add));
            }
            if (roots.size() < 500) break;
        }
        scope.setOffset(0);
        scope.setLimit(0);
        Map<String, BigDecimal> vendors = new HashMap<>();
        Map<String, BigDecimal> types = new HashMap<>();
        counts.forEach((pair, count) -> {
            vendors.merge(pair.vendor(), count, BigDecimal::add);
            types.merge(pair.type(), count, BigDecimal::add);
        });
        java.text.Collator chinese = java.text.Collator.getInstance(Locale.CHINA);
        Comparator<String> vendorOrder = Comparator.<String, BigDecimal>comparing(vendors::get).reversed()
                .thenComparing(chinese::compare).thenComparing(Comparator.naturalOrder());
        List<String> top = vendors.keySet().stream().sorted(vendorOrder).limit(5).toList();
        Map<Pair, BigDecimal> merged = new LinkedHashMap<>();
        counts.forEach((pair, count) -> merged.merge(new Pair(pair.type(), top.contains(pair.vendor()) ? pair.vendor() : "其他"), count, BigDecimal::add));
        Comparator<String> typeOrder = Comparator.<String, BigDecimal>comparing(types::get).reversed()
                .thenComparing(chinese::compare).thenComparing(Comparator.naturalOrder());
        return merged.entrySet().stream().sorted(Map.Entry.<Pair, BigDecimal>comparingByKey(
                Comparator.comparing(Pair::type, typeOrder).thenComparingInt(pair -> {
                    int index = top.indexOf(pair.vendor());
                    return index < 0 ? top.size() : index;
                }))).map(entry -> {
                    Bucket bucket = new Bucket();
                    bucket.setName(entry.getKey().type()); bucket.setGroup(entry.getKey().vendor()); bucket.setValue(entry.getValue());
                    return bucket;
                }).toList();
    }

    /** Scope is stored as a comma-delimited string as well as legacy suffixed KV entries. */
    private List<Bucket> auditScopeBuckets(Scope scope) {
        Map<String, Set<String>> institutions = new LinkedHashMap<>();
        dao.auditScopeNames().stream().map(String::trim).forEach(name -> institutions.putIfAbsent(name, new HashSet<>()));
        scope.setLimit(500);
        for (int offset = 0; ; offset += 500) {
            scope.setOffset(offset);
            List<Root> roots = dao.roots(scope);
            if (roots.isEmpty()) break;
            scope.setRoots(roots);
            Map<List<String>, List<Value>> values = dao.values(scope).stream()
                    .filter(value -> "2010502".equals(baseCode(value.getIndicatorCode())))
                    .collect(Collectors.groupingBy(AssetClassificationService::productIdentity));
            for (Root root : roots) {
                if (!Set.of("内部审计", "外部审计").contains(StringUtils.trimToEmpty(root.getIndicatorValue()))) continue;
                for (Value value : values.getOrDefault(productIdentity(root), List.of())) {
                    for (String token : StringUtils.defaultString(value.getIndicatorValue()).split("[,，、;；]")) {
                        Set<String> orgs = institutions.get(token.trim());
                        if (orgs != null) orgs.add(root.getOrgCode());
                    }
                }
            }
            if (roots.size() < 500) break;
        }
        scope.setOffset(0);
        scope.setLimit(0);
        if (institutions.values().stream().allMatch(Set::isEmpty)) return List.of();
        return institutions.entrySet().stream().map(entry -> {
            Bucket bucket = new Bucket(); bucket.setName(entry.getKey());
            bucket.setValue(BigDecimal.valueOf(entry.getValue().size())); return bucket;
        }).toList();
    }

    private List<Bucket> organizationReportBuckets(Scope scope) {
        java.text.Collator chinese = java.text.Collator.getInstance(Locale.CHINA);
        List<Bucket> buckets = new ArrayList<>(dao.organizationReports(scope));
        buckets.sort(Comparator.comparing(Bucket::getValue).reversed()
                .thenComparing(Bucket::getName, chinese::compare).thenComparing(Bucket::getName));
        if (buckets.size() <= 5) return buckets;
        Bucket others = new Bucket();
        others.setName("其他");
        others.setValue(buckets.subList(5, buckets.size()).stream().map(Bucket::getValue).reduce(BigDecimal.ZERO, BigDecimal::add));
        List<Bucket> result = new ArrayList<>(buckets.subList(0, 5));
        result.add(others);
        return result;
    }

    private List<Bucket> roomSummary(Scope scope) {
        Map<String, Map<String, BigDecimal>> counts = new LinkedHashMap<>();
        scope.setLimit(500);
        for (int offset = 0; ; offset += 500) {
            scope.setOffset(offset);
            List<Root> roots = dao.roots(scope);
            if (roots.isEmpty()) break;
            scope.setRoots(roots);
            Map<List<String>, List<Value>> values = dao.values(scope).stream()
                    .collect(Collectors.groupingBy(AssetClassificationService::productIdentity));
            for (Root root : roots) {
                List<Value> fields = values.getOrDefault(productIdentity(root), List.of());
                String address = fields.stream().filter(v -> "1120104".equals(v.getIndicatorCode()))
                        .map(Value::getIndicatorValue).filter(Objects::nonNull).findFirst().orElse("");
                Map<String, BigDecimal> totals = counts.computeIfAbsent(province(address), key -> new LinkedHashMap<>(Map.of(
                        "ROOMS", BigDecimal.ZERO, "SELF", BigDecimal.ZERO, "HOSTED", BigDecimal.ZERO, "CABINETS", BigDecimal.ZERO)));
                totals.merge("ROOMS", BigDecimal.ONE, BigDecimal::add);
                Set<String> modes = fields.stream().filter(v -> "1120103".equals(v.getIndicatorCode()))
                        .flatMap(v -> Arrays.stream(StringUtils.defaultString(v.getIndicatorValue()).split("[,，、;；]")))
                        .map(String::trim).collect(Collectors.toSet());
                if (modes.contains("自建机房") || modes.contains("自建")) totals.merge("SELF", BigDecimal.ONE, BigDecimal::add);
                if (modes.contains("托管机房") || modes.contains("托管")) totals.merge("HOSTED", BigDecimal.ONE, BigDecimal::add);
                fields.stream().filter(v -> "1120105".equals(v.getIndicatorCode()))
                        .map(Value::getIndicatorValue).filter(Objects::nonNull).filter(v -> v.matches("[0-9]+"))
                        .findFirst().ifPresent(v -> totals.merge("CABINETS", new BigDecimal(v), BigDecimal::add));
            }
            if (roots.size() < 500) break;
        }
        scope.setOffset(0); scope.setLimit(0);
        List<Bucket> result = new ArrayList<>();
        counts.forEach((name, totals) -> totals.forEach((group, value) -> {
            Bucket bucket = new Bucket(); bucket.setName(name); bucket.setGroup(group); bucket.setValue(value); result.add(bucket);
        }));
        return result;
    }

    private static List<String> productIdentity(Root root) {
        return List.of(root.getOrgCode(), StringUtils.defaultString(root.getReportVersion()),
                StringUtils.defaultString(root.getReportPeriod()), StringUtils.defaultString(root.getParentId()));
    }

    private List<Row> rows(Scope scope, List<Root> roots) {
        if (roots.isEmpty()) return List.of();
        scope.setRoots(roots);
        List<Value> values = new ArrayList<>(dao.values(scope));
        values.removeIf(value -> COMMON.contains(value.getIndicatorCode()));
        values.addAll(dao.commonValues(scope));
        List<Row> result = new ArrayList<>();
        for (Root root : roots) {
            Row row = new Row();
            row.setRecordId(root.getId()); row.setOrgCode(root.getOrgCode());
            row.setReportYear(root.getReportYear()); row.setParentId(root.getParentId());
            Map<String, Map<String, String>> meetings = new LinkedHashMap<>();
            for (Value value : values) {
                if (!value.getOrgCode().equals(root.getOrgCode())) continue;
                String code = baseCode(value.getIndicatorCode());
                boolean common = COMMON.contains(code);
                String expectedParent = code.equals(scope.getFormFieldCode()) ? scope.getGroup().code() : root.getParentId();
                if (!common && (!Objects.equals(value.getReportVersion(), root.getReportVersion())
                        || !Objects.equals(value.getReportPeriod(), root.getReportPeriod())
                        || (!scope.getGroup().organizationGrain() && !Objects.equals(value.getOwnerParentId(), expectedParent)))) continue;
                if (scope.getGroup().code().equals("1020200") && Set.of("1020204", "1020205").contains(code)) {
                    meetings.computeIfAbsent(value.getParentId(), key -> new LinkedHashMap<>())
                            .put(code.equals("1020204") ? "meetingDate" : "meetingTopic", value.getIndicatorValue());
                }
                if (code.equals("2010405") && "file".equals(value.getIndicatorValue())) {
                    row.setRectificationFileId(StringUtils.trimToNull(value.getRemark()));
                    continue;
                }
                String text = code.equals("2010405") && "txt".equals(value.getIndicatorValue())
                        ? value.getRemark() : displayValue(value);
                row.getValues().computeIfAbsent(code, key -> new ArrayList<>()).add(StringUtils.defaultString(text));
            }
            List<Value> nested = values.stream().filter(value -> RELATIONS.containsKey(value.getIndicatorCode())
                    && Objects.equals(value.getOrgCode(), root.getOrgCode())
                    && Objects.equals(value.getReportVersion(), root.getReportVersion())
                    && Objects.equals(value.getReportPeriod(), root.getReportPeriod())
                    && Objects.equals(value.getOwnerParentId(), root.getParentId())).toList();
            if (!nested.isEmpty()) enrichRelations(scope.getGroup(), row, nested);
            if (root.getDrillCount() != null) row.getValues().put("DRILL_COUNT", List.of(root.getDrillCount().toString()));
            if (!meetings.isEmpty()) row.getDetails().put("委员会会议", new ArrayList<>(meetings.values()));
            result.add(row);
        }
        return result;
    }

    /** Each group is one explicitly linked child instance, independent of array order. */
    private void enrichRelations(Group group, Row row, List<Value> fields) {
        Map<String, Map<String, Value>> children = new LinkedHashMap<>();
        for (Value field : fields) children.computeIfAbsent(field.getParentId(), key -> new LinkedHashMap<>())
                .put(field.getIndicatorCode(), field);
        if (group.code().equals("1060400")) {
            String[][] products = {{"1060401", "1060402", "1060411", "操作系统"},
                    {"1060403", "1060404", "1060412", "数据库"}, {"1060405", "1060406", "1060413", "中间件"},
                    {"1060407", "1060408", "1060414", "中央处理器"}, {"1060410", "", "1060416", "服务器厂商"}};
            for (String[] product : products) {
                List<String> labels = new ArrayList<>();
                List<Map<String, String>> details = new ArrayList<>();
                for (Map<String, Value> child : children.values()) {
                    if (child.keySet().stream().noneMatch(code -> product[0].equals(RELATIONS.get(code)))) continue;
                    Value name = child.get(product[0]);
                    String version = rawValue(child.get(product[1]));
                    labels.add(displayValue(name) + (version.isBlank() ? "" : " / " + version));
                    details.add(Map.of("dictValue", rawValue(name), "actualValue", name == null ? "" : StringUtils.defaultString(name.getRemark()),
                            "version", version, "isDomestic", rawValue(child.get(product[2]))));
                }
                if (!labels.isEmpty()) row.getValues().put(product[0], labels);
                row.getValues().remove(product[1]);
                if (!details.isEmpty()) row.getDetails().put(product[3], details);
            }
        }
        if (group.code().equals("1100000")) {
            List<Map<String, String>> systems = new ArrayList<>();
            List<String> interactions = new ArrayList<>();
            for (Map<String, Value> child : children.values()) {
                if (child.containsKey("1100201") || child.containsKey("1100202")) systems.add(Map.of(
                        "systemName", rawValue(child.get("1100201")), "protectionLevel", rawValue(child.get("1100202"))));
                String interaction = rawValue(child.get("1100205")).trim();
                if (!interaction.isEmpty()) {
                    String processor = rawValue(child.get("1100206")).trim();
                    interactions.add(processor.isEmpty() ? interaction : interaction.replace("_", processor));
                }
            }
            if (!systems.isEmpty()) row.getDetails().put("数据存储系统", systems);
            if (!interactions.isEmpty()) row.getValues().put("1100205", List.of(String.join("，", interactions)));
        }
        if (group.code().equals("1060800")) {
            List<Map<String, Object>> drills = new ArrayList<>();
            List<String> dates = new ArrayList<>(), scopes = new ArrayList<>();
            for (Map<String, Value> child : children.values()) {
                String date = rawValue(child.get("1060801"));
                if (date.isBlank() || date.equals("无")) continue;
                String scope = rawValue(child.get("1060802"));
                dates.add(date); scopes.add(scope);
                drills.add(Map.of("drillDate", date, "drillScope", scope.isBlank() ? List.of() : Arrays.asList(scope.split("[,，、;；]"))));
            }
            row.getValues().put("1060801", dates); row.getValues().put("1060802", scopes);
            if (!drills.isEmpty()) row.getDetails().put("应急演练", drills);
        }
    }

    private static String rawValue(Value value) {
        return value == null ? "" : StringUtils.defaultString(value.getIndicatorValue());
    }

    private static String displayValue(Value value) {
        String text = rawValue(value);
        return value == null || StringUtils.isBlank(value.getRemark()) ? text : text + "（" + value.getRemark() + "）";
    }

    private static String frequencyBucket(String value) {
        if (value == null || !value.matches("[0-9]+")) return null;
        BigDecimal count = new BigDecimal(value);
        return count.compareTo(BigDecimal.valueOf(3)) >= 0 ? "3及以上" : count.toPlainString();
    }

    private List<Bucket> launchTimeBuckets(Scope scope, List<Bucket> reported) {
        String year = scope.getReportYear(), previous = scope.getPreviousYear();
        Map<String, BigDecimal> counts = new HashMap<>();
        for (Bucket bucket : reported) {
            if (bucket != null) counts.put(bucket.getName(), bucket.getValue());
        }
        return List.of(previous + "年以前", previous + "上半年", previous + "下半年", year + "上半年", year + "下半年")
                .stream().map(name -> {
                    Bucket bucket = new Bucket();
                    bucket.setName(name);
                    bucket.setValue(counts.getOrDefault(name, BigDecimal.ZERO));
                    return bucket;
                }).toList();
    }

    private List<Bucket> frequencyBuckets(List<Bucket> buckets) {
        Map<String, BigDecimal> counts = new LinkedHashMap<>();
        for (Bucket source : buckets) {
            String name = frequencyBucket(source.getName());
            if (name == null && source.getName().equals("来源待匹配")) name = source.getName();
            if (name != null) counts.merge(name, source.getValue(), BigDecimal::add);
        }
        return counts.entrySet().stream().map(entry -> { Bucket bucket = new Bucket(); bucket.setName(entry.getKey()); bucket.setValue(entry.getValue()); return bucket; }).toList();
    }

    static String province(String value) {
        if (value == null) return "未识别";
        for (var city : CITY_PROVINCE.entrySet()) if (value.contains(city.getKey())) return city.getValue();
        for (String province : PROVINCES) if (value.contains(province)) return province;
        return "未识别";
    }

    private List<Bucket> provinceBuckets(List<Bucket> buckets) {
        Map<String, BigDecimal> merged = new LinkedHashMap<>();
        buckets.forEach(bucket -> merged.merge(province(bucket.getName()), bucket.getValue(), BigDecimal::add));
        return merged.entrySet().stream().map(entry -> { Bucket bucket = new Bucket(); bucket.setName(entry.getKey()); bucket.setValue(entry.getValue()); return bucket; }).toList();
    }

    private static String baseCode(String code) { return code != null && code.length() > 7 && code.substring(7).matches("[0-9]+") ? code.substring(0, 7) : code; }
    private static String columnName(List<Column> columns, String code) { return columns.stream().filter(column -> column.code().equals(code)).map(Column::name).findFirst().orElse(code); }
    private static BizException invalid(String message) { return new BizException("200001", message); }
}
