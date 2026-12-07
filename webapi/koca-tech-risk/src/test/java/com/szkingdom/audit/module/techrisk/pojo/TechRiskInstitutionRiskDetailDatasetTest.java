/*
 * <p>文件名称: TechRiskInstitutionRiskDetailDatasetTest.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskInstitutionRiskDetailMetricVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskInstitutionRiskDetailObjectVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskInstitutionRiskDetailValueVo;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/** 机构风险详情统计口径测试（开发注意事项 §1、§4.2、§5.2、§5.3）。 */
class TechRiskInstitutionRiskDetailDatasetTest {

    @Test
    void blankMinimumPreservesCurrentValueAndEmptyStatus() {
        TechRiskInstitutionRiskDetailValueVo zero = value("O1", "M1", "0");
        zero.setSingleValue(" ");
        TechRiskInstitutionRiskDetailValueVo empty = value("O2", "M1", null);
        empty.setSingleValue("");
        TechRiskInstitutionRiskDetailDataset dataset = dataset(metric("M1", "NUMBER", null), zero, empty);
        assertEquals("0", dataset.calculateSingle("O1", dataset.getMetrics()).get(0).getCurrentValue());
        assertEquals("EMPTY", dataset.calculateSingle("O2", dataset.getMetrics()).get(0).getCurrentStatus());
    }

    @Test
    void retentionMinimumIsOnlyUsedInSingleMode() {
        TechRiskInstitutionRiskDetailValueVo finite = value("O1", "M1", "84");
        finite.setSingleValue("24");
        TechRiskInstitutionRiskDetailValueVo permanent = value("O2", "M1", null);
        permanent.setSingleValue("永久留存");
        TechRiskInstitutionRiskDetailDataset dataset = dataset(metric("M1", "NUMBER_BINNED", null),
            finite, permanent);
        TechRiskInstitutionRiskDetailMetricVo one = dataset.calculateSingle("O1", dataset.getMetrics()).get(0);
        assertEquals("24", one.getSingleValue());
        assertEquals(2, one.getValidCount());
        assertNull(one.getPercentile());
        assertEquals("永久留存", dataset.calculateSingle("O2", dataset.getMetrics()).get(0).getSingleValue());
        TechRiskInstitutionRiskDetailMetricVo multi = dataset.calculateMulti(ids(2), dataset.getMetrics()).get(0);
        assertDecimal("84", multi.getMedian());
        assertEquals(1, multi.getValidCount());
    }

    /** 多机构数值型：五数分布按线性插值；空值、失败不计入有效样本。 */
    @Test
    void multiNumberUsesLinearInterpolationAndSkipsEmptyAndFailed() {
        TechRiskInstitutionRiskDetailDataset dataset = dataset(metric("M1", "NUMBER", null),
            value("O1", "M1", "10"), value("O2", "M1", "20"), value("O3", "M1", "30"),
            value("O4", "M1", "40"), value("O5", "M1", null), failed("O6", "M1"));

        TechRiskInstitutionRiskDetailMetricVo row = dataset.calculateMulti(ids(6), dataset.getMetrics()).get(0);

        assertEquals(4, row.getValidCount());
        assertEquals(1, row.getEmptyCount());
        assertEquals(1, row.getFailedCount());
        assertDecimal("10", row.getMin());
        assertDecimal("17.5", row.getQ1());
        assertDecimal("25", row.getMedian());
        assertDecimal("32.5", row.getQ3());
        assertDecimal("40", row.getMax());
    }

    /** 多机构统计只用当前筛选范围重新计算（例如上海证监局的中位数）。 */
    @Test
    void multiRecalculatesWithinScopeOnly() {
        TechRiskInstitutionRiskDetailDataset dataset = dataset(metric("M1", "NUMBER", null),
            value("O1", "M1", "10"), value("O2", "M1", "20"), value("O3", "M1", "90"));

        TechRiskInstitutionRiskDetailMetricVo row =
            dataset.calculateMulti(List.of("O1", "O2"), dataset.getMetrics()).get(0);

        assertEquals("SCOPE", row.getReferenceScope());
        assertEquals(2, row.getObjectCount());
        assertDecimal("15", row.getMedian());
    }

    /** 单机构：百分位参照全行业，=(低于数+同值数÷2)÷有效样本数×100；不受筛选影响。 */
    @Test
    void singlePercentileUsesWholeIndustry() {
        TechRiskInstitutionRiskDetailDataset dataset = dataset(metric("M1", "NUMBER", null),
            value("O1", "M1", "10"), value("O2", "M1", "20"), value("O3", "M1", "20"),
            value("O4", "M1", "30"), value("O5", "M1", ""));

        TechRiskInstitutionRiskDetailMetricVo row = dataset.calculateSingle("O2", dataset.getMetrics()).get(0);

        assertEquals("INDUSTRY", row.getReferenceScope());
        assertEquals("20", row.getCurrentValue());
        assertEquals("VALID", row.getCurrentStatus());
        assertEquals(4, row.getValidCount());
        assertDecimal("50", row.getPercentile());
        assertNull(row.getMedian());
    }

    /** 本机构值为空时不给百分位，状态为EMPTY。 */
    @Test
    void singleEmptyValueHasNoPercentile() {
        TechRiskInstitutionRiskDetailDataset dataset = dataset(metric("M1", "NUMBER", null),
            value("O1", "M1", "10"), value("O2", "M1", null));

        TechRiskInstitutionRiskDetailMetricVo row = dataset.calculateSingle("O2", dataset.getMetrics()).get(0);

        assertEquals("EMPTY", row.getCurrentStatus());
        assertNull(row.getPercentile());
        assertNull(row.getCurrentValue());
    }

    /** 是否型：true/1/是 统一为“是”；无法识别的值按失败处理。 */
    @Test
    void booleanCountsYesAndNo() {
        TechRiskInstitutionRiskDetailDataset dataset = dataset(metric("M1", "BOOLEAN", null),
            value("O1", "M1", "true"), value("O2", "M1", "是"), value("O3", "M1", "0"),
            value("O4", "M1", "false"), value("O5", "M1", "未知"));

        TechRiskInstitutionRiskDetailMetricVo multi = dataset.calculateMulti(ids(5), dataset.getMetrics()).get(0);
        TechRiskInstitutionRiskDetailMetricVo single = dataset.calculateSingle("O3", dataset.getMetrics()).get(0);

        assertEquals(2L, multi.getYesCount());
        assertEquals(2L, multi.getNoCount());
        assertEquals(1, multi.getFailedCount());
        assertEquals("否", single.getCurrentValue());
    }

    /** 枚举型：按字典顺序输出，多机构按字典值累加系统数，字典外的值追加在末尾。 */
    @Test
    void enumSumsSystemCountsInDictionaryOrder() {
        TechRiskInstitutionRiskDetailDataset dataset = dataset(
            metric("M1", "ENUM", "[\"每日\",\"每周\",\"每月\"]"),
            value("O1", "M1", "{\"每日\":2,\"每周\":1}"),
            value("O2", "M1", "{\"每日\":1,\"其他频率\":1}"));

        TechRiskInstitutionRiskDetailMetricVo multi = dataset.calculateMulti(ids(2), dataset.getMetrics()).get(0);
        TechRiskInstitutionRiskDetailMetricVo single = dataset.calculateSingle("O1", dataset.getMetrics()).get(0);

        Map<String, Long> expected = new LinkedHashMap<>();
        expected.put("每日", 3L); expected.put("每周", 1L); expected.put("每月", 0L); expected.put("其他频率", 1L);
        assertEquals(expected, multi.getEnumCounts());
        assertEquals(List.of("每日", "每周", "每月"), new ArrayList<>(single.getEnumCounts().keySet()));
        assertEquals(2L, single.getEnumCounts().get("每日"));
    }

    /** 日志留存分档：边界为当前范围的四分位数，等于边界按左闭右开归档（决策M、N）。 */
    @Test
    void binnedUsesScopeQuartilesWithLeftClosedBins() {
        TechRiskInstitutionRiskDetailDataset dataset = dataset(metric("M1", "NUMBER_BINNED", null),
            value("O1", "M1", "10"), value("O2", "M1", "20"), value("O3", "M1", "30"),
            value("O4", "M1", "40"), value("O5", "M1", "50"));

        TechRiskInstitutionRiskDetailMetricVo row = dataset.calculateMulti(ids(5), dataset.getMetrics()).get(0);

        assertDecimal("20", row.getQ1());
        assertDecimal("30", row.getMedian());
        assertDecimal("40", row.getQ3());
        assertEquals(Arrays.asList(1L, 1L, 1L, 2L), row.getBinCounts());
    }

    /** 未配置结果类型时按数据类型推断。 */
    @Test
    void resultTypeFallsBackToDataType() {
        TechRiskInstitutionRiskDetailMetricVo metric = metric("M1", null, null);
        metric.setDataType("BOOLEAN");
        TechRiskInstitutionRiskDetailDataset dataset = dataset(metric, value("O1", "M1", "true"));

        assertEquals("BOOLEAN", dataset.getMetrics().get(0).getResultType());
    }

    /** 分位数与百分位的基础算法。 */
    @Test
    void quantileAndPercentileRank() {
        List<BigDecimal> sorted = List.of(new BigDecimal("1"), new BigDecimal("2"), new BigDecimal("3"),
            new BigDecimal("4"));
        assertDecimal("1.75", TechRiskMetricAggregateContext.quantile(sorted, new BigDecimal("0.25")));
        assertDecimal("2.5", TechRiskMetricAggregateContext.quantile(sorted, new BigDecimal("0.5")));
        assertDecimal("62.5", TechRiskMetricAggregateContext.percentileRank(sorted, new BigDecimal("3")));
        TechRiskMetricAggregateContext context = TechRiskMetricAggregateContext.from(List.of("1", "2", "3", "4"));
        assertDecimal("2.5", context.valueOf("MEDIAN"));
        assertDecimal("3.25", context.valueOf("Q3"));
    }

    private static void assertDecimal(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), () -> "expected " + expected + " but " + actual);
    }

    private TechRiskInstitutionRiskDetailDataset dataset(TechRiskInstitutionRiskDetailMetricVo metric,
        TechRiskInstitutionRiskDetailValueVo... values) {
        List<TechRiskInstitutionRiskDetailObjectVo> objects = new ArrayList<>();
        for (String id : ids(6)) {
            TechRiskInstitutionRiskDetailObjectVo object = new TechRiskInstitutionRiskDetailObjectVo();
            object.setRunObjectId(id);
            objects.add(object);
        }
        List<TechRiskInstitutionRiskDetailObjectVo> used = new ArrayList<>();
        for (TechRiskInstitutionRiskDetailObjectVo object : objects) {
            if (Arrays.stream(values).anyMatch(value -> value.getRunObjectId().equals(object.getRunObjectId()))) {
                used.add(object);
            }
        }
        return TechRiskInstitutionRiskDetailDataset.build(new ArrayList<>(List.of(metric)), used, List.of(values));
    }

    private static List<String> ids(int count) {
        List<String> result = new ArrayList<>();
        for (int index = 1; index <= count; index++) { result.add("O" + index); }
        return result;
    }

    private static TechRiskInstitutionRiskDetailMetricVo metric(String id, String resultType, String enumOptions) {
        TechRiskInstitutionRiskDetailMetricVo metric = new TechRiskInstitutionRiskDetailMetricVo();
        metric.setModelMetricId(id);
        metric.setMetricCode(id);
        metric.setDataType("NUMBER");
        metric.setResultType(resultType);
        metric.setEnumOptions(enumOptions);
        return metric;
    }

    private static TechRiskInstitutionRiskDetailValueVo value(String objectId, String metricId, String raw) {
        TechRiskInstitutionRiskDetailValueVo value = new TechRiskInstitutionRiskDetailValueVo();
        value.setRunObjectId(objectId);
        value.setModelMetricId(metricId);
        value.setRawValue(raw);
        value.setResultStatus("SUCCESS");
        return value;
    }

    private static TechRiskInstitutionRiskDetailValueVo failed(String objectId, String metricId) {
        TechRiskInstitutionRiskDetailValueVo value = value(objectId, metricId, null);
        value.setResultStatus("FAILED");
        return value;
    }
}
