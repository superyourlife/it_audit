/*
 * <p>文件名称: TechRiskInstitutionRiskDetailDataset.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskInstitutionRiskDetailMetricVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskInstitutionRiskDetailObjectVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskInstitutionRiskDetailValueVo;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 一个成功批次的机构风险详情数据集：全部机构 × 全部详情页指标的已解析原始值。
 *
 * <p>批次结果不再变化，数据集按批次构建一次后可缓存复用；每次查询只按筛选范围在内存中计算统计量。
 * 统计口径见《机构风险详情改造_开发注意事项》§1、§4.2、§5.2、§5.3：</p>
 * <ul>
 *   <li>单机构：本机构值 + 在<strong>全行业</strong>（本批次全部成功机构）中的百分位（决策6、8）；</li>
 *   <li>多机构：只用当前筛选范围内的机构重新计算（五数分布、是/否家数、枚举累加、四分位分档）；</li>
 *   <li>值为空、不适用、取数失败都不计入有效样本（决策9、10）。</li>
 * </ul>
 */
public final class TechRiskInstitutionRiskDetailDataset {
    /** 单机构模式。 */
    public static final String MODE_SINGLE = "SINGLE";
    /** 多机构模式。 */
    public static final String MODE_MULTI = "MULTI";

    private static final BigDecimal P25 = new BigDecimal("0.25");
    private static final BigDecimal P50 = new BigDecimal("0.5");
    private static final BigDecimal P75 = new BigDecimal("0.75");

    private final List<TechRiskInstitutionRiskDetailMetricVo> metrics;
    private final List<TechRiskInstitutionRiskDetailObjectVo> objects;
    private final Map<String, TechRiskInstitutionRiskDetailObjectVo> objectIndex;
    /** 指标主键 → 批次对象主键 → 已解析的值。 */
    private final Map<String, Map<String, Cell>> cells;
    /** 指标主键 → 枚举字典顺序。 */
    private final Map<String, List<String>> enumOrders;

    private TechRiskInstitutionRiskDetailDataset(List<TechRiskInstitutionRiskDetailMetricVo> metrics,
        List<TechRiskInstitutionRiskDetailObjectVo> objects, Map<String, Map<String, Cell>> cells,
        Map<String, List<String>> enumOrders) {
        this.metrics = Collections.unmodifiableList(metrics);
        this.objects = Collections.unmodifiableList(objects);
        this.objectIndex = objects.stream().collect(Collectors.toMap(
            TechRiskInstitutionRiskDetailObjectVo::getRunObjectId, item -> item, (first, ignored) -> first,
            LinkedHashMap::new));
        this.cells = cells;
        this.enumOrders = enumOrders;
    }

    /**
     * 解析批次原始值并构建数据集。
     *
     * @param metrics 详情页展示的指标（已按分类和排序号排列，结果类型未配置时按数据类型推断）
     * @param objects 批次全部成功机构
     * @param values 原始值明细
     * @return 不可变数据集
     */
    public static TechRiskInstitutionRiskDetailDataset build(List<TechRiskInstitutionRiskDetailMetricVo> metrics,
        List<TechRiskInstitutionRiskDetailObjectVo> objects, List<TechRiskInstitutionRiskDetailValueVo> values) {
        List<TechRiskInstitutionRiskDetailMetricVo> safeMetrics = new ArrayList<>();
        Map<String, List<String>> enumOrders = new HashMap<>();
        for (TechRiskInstitutionRiskDetailMetricVo metric : metrics == null
            ? Collections.<TechRiskInstitutionRiskDetailMetricVo>emptyList() : metrics) {
            metric.setResultType(TechRiskMetricResultType.resolve(metric.getResultType(), metric.getDataType()));
            safeMetrics.add(metric);
            if (TechRiskMetricResultType.ENUM.equals(metric.getResultType())) {
                enumOrders.put(metric.getModelMetricId(), SimpleJson.parseStringArray(metric.getEnumOptions()));
            }
        }
        Map<String, TechRiskInstitutionRiskDetailMetricVo> metricIndex = safeMetrics.stream().collect(
            Collectors.toMap(TechRiskInstitutionRiskDetailMetricVo::getModelMetricId, item -> item,
                (first, ignored) -> first));
        Map<String, Map<String, Cell>> cells = new HashMap<>();
        for (TechRiskInstitutionRiskDetailValueVo value : values == null
            ? Collections.<TechRiskInstitutionRiskDetailValueVo>emptyList() : values) {
            TechRiskInstitutionRiskDetailMetricVo metric = metricIndex.get(value.getModelMetricId());
            if (metric == null) {
                continue;
            }
            cells.computeIfAbsent(metric.getModelMetricId(), ignored -> new HashMap<>())
                .put(value.getRunObjectId(), Cell.parse(metric.getResultType(), value));
        }
        return new TechRiskInstitutionRiskDetailDataset(safeMetrics,
            objects == null ? new ArrayList<>() : new ArrayList<>(objects), cells, enumOrders);
    }

    /** 本批次全部成功机构。 */
    public List<TechRiskInstitutionRiskDetailObjectVo> getObjects() {
        return objects;
    }

    /** 详情页指标（元数据）。 */
    public List<TechRiskInstitutionRiskDetailMetricVo> getMetrics() {
        return metrics;
    }

    /** 按批次对象主键查找机构。 */
    public TechRiskInstitutionRiskDetailObjectVo findObject(String runObjectId) {
        return runObjectId == null ? null : objectIndex.get(runObjectId);
    }

    /**
     * 计算单机构结果：本机构值 + 全行业百分位。
     *
     * @param runObjectId 选中的批次对象主键
     * @param metricFilter 需要的指标（统计大类过滤）
     * @return 每个指标一行
     */
    public List<TechRiskInstitutionRiskDetailMetricVo> calculateSingle(String runObjectId,
        Collection<TechRiskInstitutionRiskDetailMetricVo> metricFilter) {
        List<TechRiskInstitutionRiskDetailMetricVo> result = new ArrayList<>();
        Set<String> industry = objectIndex.keySet();
        for (TechRiskInstitutionRiskDetailMetricVo metric : metricFilter) {
            TechRiskInstitutionRiskDetailMetricVo row = metric.copyMetadata();
            Map<String, Cell> metricCells = cells.getOrDefault(metric.getModelMetricId(), Collections.emptyMap());
            // 第一步：参照范围固定为全行业，计数用于悬停提示中的“N 家有效样本”。
            fillCounts(row, "INDUSTRY", industry, metricCells);
            Cell own = metricCells.getOrDefault(runObjectId, Cell.EMPTY);
            row.setCurrentStatus(own.status.name());
            // 第二步：按结果类型输出本机构值；数值型额外计算全行业百分位（升序，不区分指标方向）。
            String type = row.getResultType();
            if (TechRiskMetricResultType.BOOLEAN.equals(type)) {
                // 是否型附带全行业“是/否”家数，供结果条展示全行业占比；机构账号由服务层去掉（决策28）。
                fillYesNo(row, industry, metricCells);
            }
            if (own.singleValue != null && own.status != Status.FAILED) {
                row.setCurrentStatus(Status.VALID.name());
                row.setSingleValue(own.singleValue);
                result.add(row);
                continue;
            }
            if (own.status != Status.VALID) {
                result.add(row);
                continue;
            }
            if (TechRiskMetricResultType.ENUM.equals(type)) {
                row.setEnumCounts(orderEnum(metric.getModelMetricId(), own.enumCounts));
            } else if (TechRiskMetricResultType.BOOLEAN.equals(type)) {
                row.setCurrentValue(own.bool ? "是" : "否");
            } else if (own.number != null) {
                row.setCurrentValue(own.number.toPlainString());
                row.setPercentile(TechRiskMetricAggregateContext.percentileRank(
                    numbers(industry, metricCells), own.number));
            }
            result.add(row);
        }
        return result;
    }

    /**
     * 计算多机构结果：全部统计量只用当前范围内的机构重新计算。
     *
     * @param scope 当前筛选范围内的批次对象主键
     * @param metricFilter 需要的指标（统计大类过滤）
     * @return 每个指标一行
     */
    public List<TechRiskInstitutionRiskDetailMetricVo> calculateMulti(Collection<String> scope,
        Collection<TechRiskInstitutionRiskDetailMetricVo> metricFilter) {
        Set<String> scopeIds = new LinkedHashSet<>(scope);
        List<TechRiskInstitutionRiskDetailMetricVo> result = new ArrayList<>();
        for (TechRiskInstitutionRiskDetailMetricVo metric : metricFilter) {
            TechRiskInstitutionRiskDetailMetricVo row = metric.copyMetadata();
            Map<String, Cell> metricCells = cells.getOrDefault(metric.getModelMetricId(), Collections.emptyMap());
            fillCounts(row, "SCOPE", scopeIds, metricCells);
            String type = row.getResultType();
            if (TechRiskMetricResultType.BOOLEAN.equals(type)) {
                fillYesNo(row, scopeIds, metricCells);
            } else if (TechRiskMetricResultType.ENUM.equals(type)) {
                // 决策B：按字典值累加系统数（单位是系统，不是机构）。
                Map<String, Long> sum = new LinkedHashMap<>();
                for (String id : scopeIds) {
                    Cell cell = metricCells.getOrDefault(id, Cell.EMPTY);
                    if (cell.status == Status.VALID) {
                        cell.enumCounts.forEach((key, count) -> sum.merge(key, count, Long::sum));
                    }
                }
                row.setEnumCounts(orderEnum(metric.getModelMetricId(), sum));
            } else if (type != null) {
                List<BigDecimal> sorted = numbers(scopeIds, metricCells);
                Collections.sort(sorted);
                if (!sorted.isEmpty()) {
                    fillFiveNumbers(row, sorted);
                    if (TechRiskMetricResultType.NUMBER_BINNED.equals(type)) {
                        row.setBinCounts(binCounts(sorted, row.getQ1(), row.getMedian(), row.getQ3()));
                    }
                }
            }
            result.add(row);
        }
        return result;
    }

    /** 统计参照范围内的机构数、有效、空值、失败数。 */
    private void fillCounts(TechRiskInstitutionRiskDetailMetricVo row, String referenceScope,
        Collection<String> ids, Map<String, Cell> metricCells) {
        int valid = 0;
        int empty = 0;
        int failed = 0;
        for (String id : ids) {
            Cell cell = metricCells.getOrDefault(id, Cell.EMPTY);
            Status status = cell.status == Status.EMPTY && cell.singleValue != null && "INDUSTRY".equals(referenceScope)
                ? Status.VALID : cell.status;
            if (status == Status.VALID) { valid++; } else if (status == Status.FAILED) { failed++; } else { empty++; }
        }
        row.setReferenceScope(referenceScope);
        row.setObjectCount(ids.size());
        row.setValidCount(valid);
        row.setEmptyCount(empty);
        row.setFailedCount(failed);
    }

    /** 是否型“是/否”家数；须在 fillCounts 之后调用。 */
    private void fillYesNo(TechRiskInstitutionRiskDetailMetricVo row, Collection<String> ids,
        Map<String, Cell> metricCells) {
        long yes = ids.stream().map(id -> metricCells.getOrDefault(id, Cell.EMPTY))
            .filter(cell -> cell.status == Status.VALID && cell.bool).count();
        row.setYesCount(yes);
        row.setNoCount(row.getValidCount() - yes);
    }

    /** 取范围内有效的数值样本。 */
    private List<BigDecimal> numbers(Collection<String> ids, Map<String, Cell> metricCells) {
        List<BigDecimal> result = new ArrayList<>();
        for (String id : ids) {
            Cell cell = metricCells.get(id);
            if (cell != null && cell.status == Status.VALID && cell.number != null) {
                result.add(cell.number);
            }
        }
        return result;
    }

    /** 最小值、Q1、中位数、Q3、最大值（线性插值，与原型一致）。 */
    private static void fillFiveNumbers(TechRiskInstitutionRiskDetailMetricVo row, List<BigDecimal> sorted) {
        row.setMin(TechRiskMetricAggregateContext.normalize(sorted.get(0)));
        row.setQ1(TechRiskMetricAggregateContext.quantile(sorted, P25));
        row.setMedian(TechRiskMetricAggregateContext.quantile(sorted, P50));
        row.setQ3(TechRiskMetricAggregateContext.quantile(sorted, P75));
        row.setMax(TechRiskMetricAggregateContext.normalize(sorted.get(sorted.size() - 1)));
    }

    /**
     * 四档机构数（决策M、N）：[最小值,Q1)、[Q1,中位数)、[中位数,Q3)、[Q3,最大值]，等于边界的按左闭右开归档。
     */
    static List<Long> binCounts(List<BigDecimal> sorted, BigDecimal q1, BigDecimal median, BigDecimal q3) {
        long[] counts = new long[4];
        for (BigDecimal value : sorted) {
            if (value.compareTo(q1) < 0) {
                counts[0]++;
            } else if (value.compareTo(median) < 0) {
                counts[1]++;
            } else if (value.compareTo(q3) < 0) {
                counts[2]++;
            } else {
                counts[3]++;
            }
        }
        return Arrays.asList(counts[0], counts[1], counts[2], counts[3]);
    }

    /** 按字典顺序输出枚举计数：字典项全部出现（缺省为0），字典外的值追加在末尾。 */
    private LinkedHashMap<String, Long> orderEnum(String metricId, Map<String, Long> counts) {
        LinkedHashMap<String, Long> ordered = new LinkedHashMap<>();
        for (String option : enumOrders.getOrDefault(metricId, Collections.emptyList())) {
            ordered.put(option, counts.getOrDefault(option, 0L));
        }
        counts.forEach(ordered::putIfAbsent);
        return ordered;
    }

    /** 值状态。 */
    enum Status { VALID, EMPTY, FAILED }

    /** 一个机构一个指标的已解析值。 */
    static final class Cell {
        static final Cell EMPTY = new Cell(Status.EMPTY, null, false, null);
        private final Status status;
        private final BigDecimal number;
        private final String singleValue;
        private final boolean bool;
        private final Map<String, Long> enumCounts;

        private Cell(Status status, BigDecimal number, boolean bool, Map<String, Long> enumCounts) {
            this(status, number, bool, enumCounts, null);
        }

        private Cell(Status status, BigDecimal number, boolean bool, Map<String, Long> enumCounts,
            String singleValue) {
            this.singleValue = singleValue == null || singleValue.isBlank() ? null : singleValue.trim();
            this.status = status;
            this.number = number;
            this.bool = bool;
            this.enumCounts = enumCounts;
        }

        /** 取数失败、空值、无法解析分别归入FAILED、EMPTY、FAILED。 */
        static Cell parse(String resultType, TechRiskInstitutionRiskDetailValueVo value) {
            if ("FAILED".equalsIgnoreCase(value.getResultStatus())) {
                return new Cell(Status.FAILED, null, false, null);
            }
            String raw = value.getRawValue() == null ? "" : value.getRawValue().trim();
            if (raw.isEmpty() || resultType == null) {
                return value.getSingleValue() == null ? EMPTY
                    : new Cell(Status.EMPTY, null, false, null, value.getSingleValue());
            }
            try {
                if (TechRiskMetricResultType.BOOLEAN.equals(resultType)) {
                    Boolean bool = parseBoolean(raw);
                    return bool == null ? new Cell(Status.FAILED, null, false, null)
                        : new Cell(Status.VALID, null, bool, null);
                }
                if (TechRiskMetricResultType.ENUM.equals(resultType)) {
                    return new Cell(Status.VALID, null, false, SimpleJson.parseCountObject(raw),
                        value.getSingleValue());
                }
                return new Cell(Status.VALID, TechRiskMetricAggregateContext.normalize(new BigDecimal(raw)),
                    false, null, value.getSingleValue());
            } catch (IllegalArgumentException exception) {
                // NumberFormatException 也是 IllegalArgumentException：原始值格式不符，按取数失败处理。
                return new Cell(Status.FAILED, null, false, null);
            }
        }

        /** 统一转换：true/1/是 为“是”，false/0/否 为“否”。 */
        private static Boolean parseBoolean(String raw) {
            String value = raw.toLowerCase(Locale.ROOT);
            if ("true".equals(value) || "1".equals(value) || "是".equals(value)) {
                return Boolean.TRUE;
            }
            if ("false".equals(value) || "0".equals(value) || "否".equals(value)) {
                return Boolean.FALSE;
            }
            return null;
        }
    }

    /** 只解析两种扁平结构：字符串数组（字典项）和“字符串→整数”对象（枚举计数）。不引入额外依赖。 */
    static final class SimpleJson {
        private final String text;
        private int position;

        private SimpleJson(String text) {
            this.text = text;
        }

        /** 解析 ["每日","每周"]；空白返回空列表。 */
        static List<String> parseStringArray(String json) {
            List<String> result = new ArrayList<>();
            if (json == null || json.trim().isEmpty()) {
                return result;
            }
            SimpleJson parser = new SimpleJson(json.trim());
            parser.expect('[');
            if (!parser.tryConsume(']')) {
                do {
                    result.add(parser.string());
                } while (parser.tryConsume(','));
                parser.expect(']');
            }
            parser.end();
            return result;
        }

        /** 解析 {"每日":2,"每周":1}；计数必须为非负整数。 */
        static Map<String, Long> parseCountObject(String json) {
            Map<String, Long> result = new LinkedHashMap<>();
            SimpleJson parser = new SimpleJson(json.trim());
            parser.expect('{');
            if (!parser.tryConsume('}')) {
                do {
                    String key = parser.string();
                    parser.expect(':');
                    long count = parser.integer();
                    if (count < 0) {
                        throw new IllegalArgumentException("枚举计数不能为负数");
                    }
                    result.merge(key, count, Long::sum);
                } while (parser.tryConsume(','));
                parser.expect('}');
            }
            parser.end();
            return result;
        }

        private void skipWhitespace() {
            while (position < text.length() && Character.isWhitespace(text.charAt(position))) {
                position++;
            }
        }

        private boolean tryConsume(char expected) {
            skipWhitespace();
            if (position < text.length() && text.charAt(position) == expected) {
                position++;
                return true;
            }
            return false;
        }

        private void expect(char expected) {
            if (!tryConsume(expected)) {
                throw new IllegalArgumentException("JSON格式错误，缺少：" + expected);
            }
        }

        private void end() {
            skipWhitespace();
            if (position != text.length()) {
                throw new IllegalArgumentException("JSON末尾存在多余内容");
            }
        }

        private String string() {
            expect('"');
            StringBuilder builder = new StringBuilder();
            while (position < text.length()) {
                char current = text.charAt(position++);
                if (current == '"') {
                    return builder.toString();
                }
                if (current == '\\' && position < text.length()) {
                    char escaped = text.charAt(position++);
                    if (escaped == 'u' && position + 4 <= text.length()) {
                        builder.append((char) Integer.parseInt(text.substring(position, position + 4), 16));
                        position += 4;
                    } else {
                        builder.append(escaped == 'n' ? '\n' : escaped == 't' ? '\t' : escaped);
                    }
                } else {
                    builder.append(current);
                }
            }
            throw new IllegalArgumentException("JSON字符串未结束");
        }

        private long integer() {
            skipWhitespace();
            int start = position;
            while (position < text.length() && (Character.isDigit(text.charAt(position))
                || text.charAt(position) == '-')) {
                position++;
            }
            return Long.parseLong(text.substring(start, position));
        }
    }
}
