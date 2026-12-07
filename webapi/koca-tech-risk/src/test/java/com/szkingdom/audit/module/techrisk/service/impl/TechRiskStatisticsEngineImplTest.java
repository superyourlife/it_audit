package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMeasure;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskModelMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunObject;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunStat;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunStatResult;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskStatisticsCalculation;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunSummaryGroup;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunSummaryMember;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunSummaryStrategy;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TechRiskStatisticsEngineImplTest {

    @Test
    void aggregatesSumAndMatchCountAtOrganizationCategoryAndAllLevels() {
        TechRiskStatisticsEngineImpl engine = new TechRiskStatisticsEngineImpl();
        List<TechRiskRunObject> objects = List.of(object("RO1", "O1", "R1"),
            object("RO2", "O2", "R1"), object("RO3", "O3", "R2"));
        TechRiskModelMetric sum = metric("MM1", "STAFF_SUM", "SUM");
        TechRiskModelMetric count = metric("MM2", "PASS_COUNT", "MATCH_COUNT");

        TechRiskStatisticsCalculation calculation = engine.calculate("B1", "T1", List.of(sum, count), objects,
            List.of(number("O1", "STAFF_SUM", "10"), number("O2", "STAFF_SUM", "20"),
                number("O3", "STAFF_SUM", "5"), match("O1", "PASS_COUNT", true),
                match("O2", "PASS_COUNT", false), match("O3", "PASS_COUNT", true)));

        assertEquals(new BigDecimal("30"), calculation.findResult("MM1", "CATEGORY", "R1").getResultValue());
        assertEquals(new BigDecimal("35"), calculation.findResult("MM1", "ALL", "ALL").getResultValue());
        assertEquals(BigDecimal.ONE, calculation.findResult("MM2", "CATEGORY", "R1").getResultValue());
        assertEquals(new BigDecimal("2"), calculation.findResult("MM2", "ALL", "ALL").getResultValue());
        assertEquals(BigDecimal.ONE, calculation.findResult("MM2", "ORG", "O1").getResultValue());
        assertEquals(BigDecimal.ZERO, calculation.findResult("MM2", "ORG", "O2").getResultValue());
    }

    @Test
    void distinctCountSumsEachInstitutionsContentCount() {
        TechRiskStatisticsEngineImpl engine = new TechRiskStatisticsEngineImpl();
        TechRiskModelMetric metric = metric("MM-DISTINCT", "SYSTEM_COUNT", "DISTINCT_COUNT");
        List<TechRiskRunObject> objects = List.of(object("RO1", "O1", "R1"),
            object("RO2", "O2", "R1"), object("RO3", "O3", "R2"));

        TechRiskStatisticsCalculation calculation = engine.calculate("B1", "T1", List.of(metric), objects,
            List.of(numberWithContents("O1", "SYSTEM_COUNT", "2", "系统A", "系统B", "系统B"),
                numberWithContents("O2", "SYSTEM_COUNT", "2", "系统B", "系统C"),
                numberWithContents("O3", "SYSTEM_COUNT", "1", "系统D")));

        assertEquals(new BigDecimal("4"),
            calculation.findResult("MM-DISTINCT", "CATEGORY", "R1").getResultValue());
        assertEquals(new BigDecimal("5"),
            calculation.findResult("MM-DISTINCT", "ALL", "ALL").getResultValue());
    }

    @Test
    void distinctCountUsesAggregateValueOnlyWhenRawContentsAreMissing() {
        TechRiskStatisticsEngineImpl engine = new TechRiskStatisticsEngineImpl();
        TechRiskModelMetric metric = metric("MM-DISTINCT", "SYSTEM_COUNT", "DISTINCT_COUNT");
        TechRiskStatMeasure valueOnly = number("O1", "SYSTEM_COUNT", "5");
        valueOnly.setRawValue("5");
        TechRiskStatMeasure withContents = numberWithContents("O2", "SYSTEM_COUNT", "99", "系统A");

        TechRiskStatisticsCalculation calculation = engine.calculate("B1", "T1", List.of(metric),
            List.of(object("RO1", "O1", "R1"), object("RO2", "O2", "R1")),
            List.of(valueOnly, withContents));

        assertEquals(new BigDecimal("6"),
            calculation.findResult("MM-DISTINCT", "ALL", "ALL").getResultValue());
    }

    @Test
    void unionDistinctCountsSameContentAcrossInstitutionsOnce() {
        TechRiskStatisticsEngineImpl engine = new TechRiskStatisticsEngineImpl();
        TechRiskModelMetric metric = metric("MM-UNION", "DEVELOPER", "UNION_DISTINCT");
        List<TechRiskRunObject> objects = List.of(object("RO1", "O1", "R1"),
            object("RO2", "O2", "R1"), object("RO3", "O3", "R2"), object("RO4", "O4", "R2"));

        TechRiskStatisticsCalculation calculation = engine.calculate("B1", "T1", List.of(metric), objects,
            List.of(numberWithContents("O1", "DEVELOPER", "2", "恒生电子", "金证股份"),
                numberWithContents("O2", "DEVELOPER", "2", "金证股份", " 顶点软件 "),
                numberWithContents("O3", "DEVELOPER", "1", "恒生电子"),
                numberWithContents("O4", "DEVELOPER", "0")));

        // R1：恒生、金证、顶点 = 3；R2：恒生 = 1（O4 没有开发商）；全部：3。
        assertEquals(new BigDecimal("3"),
            calculation.findResult("MM-UNION", "CATEGORY", "R1").getResultValue());
        assertEquals(BigDecimal.ONE,
            calculation.findResult("MM-UNION", "CATEGORY", "R2").getResultValue());
        assertEquals(new BigDecimal("3"),
            calculation.findResult("MM-UNION", "ALL", "ALL").getResultValue());
        assertEquals(new BigDecimal("2"),
            calculation.findResult("MM-UNION", "ORG", "O2").getResultValue());
        assertEquals(BigDecimal.ZERO,
            calculation.findResult("MM-UNION", "ORG", "O4").getResultValue());
    }

    @Test
    void aggregatesRatioByNumeratorAndDenominatorAndLeavesZeroDenominatorEmpty() {
        TechRiskStatisticsEngineImpl engine = new TechRiskStatisticsEngineImpl();
        TechRiskModelMetric ratio = metric("MM3", "COVERAGE", "RATIO");
        List<TechRiskRunObject> objects = List.of(object("RO1", "O1", "R1"), object("RO2", "O2", "R1"));

        TechRiskStatisticsCalculation calculation = engine.calculate("B1", "T1", List.of(ratio), objects,
            List.of(ratio("O1", "COVERAGE", "8", "10"), ratio("O2", "COVERAGE", "1", "2")));

        assertEquals(new BigDecimal("0.7500"),
            calculation.findResult("MM3", "CATEGORY", "R1").getResultValue());
        assertEquals(new BigDecimal("9"), calculation.findResult("MM3", "CATEGORY", "R1").getNumeratorValue());
        assertEquals(new BigDecimal("12"), calculation.findResult("MM3", "CATEGORY", "R1").getDenominatorValue());

        TechRiskStatisticsCalculation zero = engine.calculate("B2", "T1", List.of(ratio),
            List.of(object("RO3", "O3", "R2")), List.of(ratio("O3", "COVERAGE", "0", "0")));
        assertNull(zero.findResult("MM3", "ALL", "ALL").getResultValue());
        assertEquals(BigDecimal.ZERO,
            zero.findResult("MM3", "ALL", "ALL").getDenominatorValue());
    }

    @Test
    void isolatesFailedMeasuresAndMarksAggregatePartialSuccess() {
        TechRiskStatisticsEngineImpl engine = new TechRiskStatisticsEngineImpl();
        TechRiskModelMetric sum = metric("MM1", "STAFF_SUM", "SUM");
        TechRiskStatMeasure failed = new TechRiskStatMeasure();
        failed.setObjectId("O2"); failed.setMetricCode("STAFF_SUM");
        failed.setResultStatus("FAILED"); failed.setErrorMessage("非法数值");

        TechRiskStatisticsCalculation calculation = engine.calculate("B1", "T1", List.of(sum),
            List.of(object("RO1", "O1", "R1"), object("RO2", "O2", "R1")),
            List.of(number("O1", "STAFF_SUM", "10"), failed));

        assertEquals("FAILED", calculation.findDetail("MM1", "RO2").getResultStatus());
        assertEquals("PARTIAL_SUCCESS",
            calculation.findResult("MM1", "CATEGORY", "R1").getResultStatus());
        assertEquals(new BigDecimal("10"),
            calculation.findResult("MM1", "ALL", "ALL").getResultValue());
        assertEquals("PARTIAL_SUCCESS", calculation.getStatisticsStatus());
    }

    @Test
    void missingCategoryCodeOnlySkipsCategoryAggregation() {
        TechRiskStatisticsEngineImpl engine = new TechRiskStatisticsEngineImpl();
        TechRiskRunObject unresolved = object("RO1", "O1", null);
        unresolved.setInstitutionTypeName("未编码分类");

        TechRiskStatisticsCalculation calculation = engine.calculate("B1", "T1",
            List.of(metric("MM1", "STAFF_SUM", "SUM")), List.of(unresolved),
            List.of(number("O1", "STAFF_SUM", "10")));

        assertEquals("PARTIAL_SUCCESS", calculation.getStatisticsStatus());
        assertEquals(new BigDecimal("10"),
            calculation.findResult("MM1", "ALL", "ALL").getResultValue());
        assertEquals(new BigDecimal("10"),
            calculation.findResult("MM1", "ORG", "O1").getResultValue());
    }

    @Test
    void calculatesFormulaWithoutAnInstitutionMeasure() {
        TechRiskStatisticsEngineImpl engine = new TechRiskStatisticsEngineImpl();
        TechRiskModelMetric base = metric("MM1", "BASE", "SUM");
        TechRiskModelMetric formula = metric("MM2", "RATE", "SUM");
        formula.setFormulaContent("BASE * 2");

        TechRiskStatisticsCalculation calculation = engine.calculate("B1", "T1",
            List.of(base, formula), List.of(object("RO1", "O1", "R1")),
            List.of(number("O1", "BASE", "10")));

        assertEquals(new BigDecimal("20"),
            calculation.findResult("MM2", "ORG", "O1").getResultValue());
        assertEquals(new BigDecimal("20"),
            calculation.findResult("MM2", "ALL", "ALL").getResultValue());
    }

    @Test
    void calculatesVisibleFormulaUsingHiddenStatisticDependencies() {
        TechRiskStatisticsEngineImpl engine = new TechRiskStatisticsEngineImpl();
        TechRiskModelMetric dependency = metric("MM1", "BASE", "SUM");
        TechRiskModelMetric formula = metric("MM2", "RATE", "SUM");
        formula.setFormulaContent("BASE * 2");

        TechRiskStatisticsCalculation calculation = engine.calculateWithSummaryStrategies("B1", "T1",
            List.of(formula), List.of(dependency), List.of(object("RO1", "O1", "R1"),
                object("RO2", "O2", "R1")),
            List.of(number("O1", "BASE", "10"), number("O2", "BASE", "20")), List.of(strategy("S-ALL")),
            List.of(group("G-ALL", "S-ALL", "ALL", "ALL")),
            List.of(member("G-ALL", "RO1", "O1"), member("G-ALL", "RO2", "O2")));

        assertEquals(new BigDecimal("60"),
            calculation.findSummaryResult("S-ALL", "G-ALL", "MM2").getResultValue());
        // 隐藏依赖只参与公式计算，不产生对外可见的汇总结果；findSummaryResult 找不到时会抛异常，因此直接检查结果集。
        assertTrue(calculation.getResults().stream()
            .noneMatch(result -> "MM1".equals(result.getModelMetricId())));
        assertEquals(2, calculation.getDetails().size());
    }

    @Test
    void summaryStrategyCalculationAlsoKeepsOrganizationResultsForObjectStatistics() {
        TechRiskStatisticsEngineImpl engine = new TechRiskStatisticsEngineImpl();
        TechRiskModelMetric metric = metric("MM1", "STAFF_SUM", "SUM");

        TechRiskStatisticsCalculation calculation = engine.calculateWithSummaryStrategies("B1", "T1",
            List.of(metric), List.of(object("RO1", "O1", "R1")),
            List.of(number("O1", "STAFF_SUM", "10")), List.of(strategy("S-ALL")),
            List.of(group("G-ALL", "S-ALL", "ALL", "ALL")),
            List.of(member("G-ALL", "RO1", "O1")));

        assertEquals(new BigDecimal("10"),
            calculation.findResult("MM1", "ORG", "O1").getResultValue());
    }

    @Test
    void truncatesLongFormulaDiagnosticToDatabaseColumnLength() {
        TechRiskStatisticsEngineImpl engine = new TechRiskStatisticsEngineImpl();
        TechRiskModelMetric formula = metric("MM2", "RATE", "SUM");
        formula.setFormulaContent("BASE * 2");
        List<TechRiskRunObject> objects = new ArrayList<>();
        List<TechRiskRunSummaryMember> members = new ArrayList<>();
        for (int index = 0; index < 300; index++) {
            String runObjectId = "RO" + index;
            String objectId = "O" + index;
            objects.add(object(runObjectId, objectId, "R1"));
            members.add(member("G-ALL", runObjectId, objectId));
        }

        TechRiskStatisticsCalculation calculation = engine.calculateWithSummaryStrategies("B1", "T1",
            List.of(formula), List.of(metric("MM1", "BASE", "SUM")), objects, List.of(),
            List.of(strategy("S-ALL")), List.of(group("G-ALL", "S-ALL", "ALL", "ALL")), members);

        String error = calculation.findSummaryResult("S-ALL", "G-ALL", "MM2").getErrorMessage();
        org.junit.jupiter.api.Assertions.assertTrue(error.length() <= 1900);
    }

    @Test
    void summaryFormulaFailureUsesConciseMessage() {
        TechRiskStatisticsEngineImpl engine = new TechRiskStatisticsEngineImpl();
        TechRiskModelMetric dependency = metric("MM1", "BASE", "SUM");
        TechRiskModelMetric formula = metric("MM2", "RATE", "SUM");
        formula.setFormulaContent("BASE * 2");

        TechRiskStatisticsCalculation calculation = engine.calculateWithSummaryStrategies("B1", "T1",
            List.of(formula), List.of(dependency), List.of(object("RO1", "O1", "R1")),
            List.of(), List.of(strategy("S-ALL")), List.of(group("G-ALL", "S-ALL", "ALL", "ALL")),
            List.of(member("G-ALL", "RO1", "O1")));

        String error = calculation.findSummaryResult("S-ALL", "G-ALL", "MM2").getErrorMessage();
        assertEquals("统计运算失败，汇总所需数据不足", error);
    }

    @Test
    void supportsInstitutionAndLargeBaseAverage() {
        TechRiskStatisticsEngineImpl engine = new TechRiskStatisticsEngineImpl();
        List<TechRiskRunObject> objects = List.of(object("RO1", "O1", "R1"),
            object("RO2", "O2", "R1"));
        TechRiskModelMetric average = metric("MM1", "AVERAGE_VALUE", "AVERAGE");
        TechRiskModelMetric weighted = metric("MM2", "WEIGHTED_VALUE", "WEIGHTED_AVERAGE");

        TechRiskStatisticsCalculation calculation = engine.calculate("B1", "T1",
            List.of(average, weighted), objects, List.of(
                average("O1", "AVERAGE_VALUE", "10", "20", "2"),
                average("O2", "AVERAGE_VALUE", "20", "20", "1"),
                average("O1", "WEIGHTED_VALUE", "10", "20", "2"),
                average("O2", "WEIGHTED_VALUE", "20", "20", "1")));

        assertEquals(new BigDecimal("15.0000"),
            calculation.findResult("MM1", "ALL", "ALL").getResultValue());
        assertEquals(new BigDecimal("13.3333"),
            calculation.findResult("MM2", "ALL", "ALL").getResultValue());
        assertEquals(new BigDecimal("40"),
            calculation.findResult("MM2", "ALL", "ALL").getNumeratorValue());
        assertEquals(new BigDecimal("3"),
            calculation.findResult("MM2", "ALL", "ALL").getDenominatorValue());
    }

    @Test
    void supportsMaximumMinimumAndMedianForNumberMeasures() {
        TechRiskStatisticsEngineImpl engine = new TechRiskStatisticsEngineImpl();
        List<TechRiskRunObject> objects = List.of(object("RO1", "O1", "R1"),
            object("RO2", "O2", "R1"), object("RO3", "O3", "R2"),
            object("RO4", "O4", "R2"));
        TechRiskModelMetric maximum = metric("MM1", "MAX_VALUE", "MAX");
        TechRiskModelMetric minimum = metric("MM2", "MIN_VALUE", "MIN");
        TechRiskModelMetric median = metric("MM3", "MEDIAN_VALUE", "MEDIAN");

        TechRiskStatisticsCalculation calculation = engine.calculate("B1", "T1",
            List.of(maximum, minimum, median), objects, List.of(
                number("O1", "MAX_VALUE", "10"), number("O2", "MAX_VALUE", "30"),
                number("O3", "MAX_VALUE", "20"), number("O4", "MAX_VALUE", "40"),
                number("O1", "MIN_VALUE", "10"), number("O2", "MIN_VALUE", "30"),
                number("O3", "MIN_VALUE", "20"), number("O4", "MIN_VALUE", "40"),
                number("O1", "MEDIAN_VALUE", "10"), number("O2", "MEDIAN_VALUE", "30"),
                number("O3", "MEDIAN_VALUE", "20"), number("O4", "MEDIAN_VALUE", "40")));

        assertEquals(new BigDecimal("40"),
            calculation.findResult("MM1", "ALL", "ALL").getResultValue());
        assertEquals(new BigDecimal("10"),
            calculation.findResult("MM2", "ALL", "ALL").getResultValue());
        assertEquals(new BigDecimal("25.0000"),
            calculation.findResult("MM3", "ALL", "ALL").getResultValue());
    }

    @Test
    void isolatesResultsForMultipleSummaryStrategies() {
        TechRiskStatisticsEngineImpl engine = new TechRiskStatisticsEngineImpl();
        TechRiskModelMetric metric = metric("MM1", "STAFF_SUM", "SUM");
        TechRiskRunSummaryStrategy category = strategy("S-CATEGORY");
        TechRiskRunSummaryStrategy all = strategy("S-ALL");
        TechRiskRunSummaryGroup categoryGroup = group("G-R1", "S-CATEGORY", "CATEGORY", "R1");
        TechRiskRunSummaryGroup allGroup = group("G-ALL", "S-ALL", "ALL", "ALL");
        TechRiskRunSummaryMember first = member("G-R1", "RO1", "O1");
        TechRiskRunSummaryMember second = member("G-ALL", "RO2", "O2");

        TechRiskStatisticsCalculation calculation = engine.calculateWithSummaryStrategies("B1", "T1",
            List.of(metric), List.of(object("RO1", "O1", "R1"), object("RO2", "O2", "R1")),
            List.of(number("O1", "STAFF_SUM", "10"), number("O2", "STAFF_SUM", "20")),
            List.of(category, all), List.of(categoryGroup, allGroup), List.of(first, second));

        assertEquals(new BigDecimal("10"), calculation.findSummaryResult("S-CATEGORY", "G-R1", "MM1").getResultValue());
        assertEquals(new BigDecimal("20"), calculation.findSummaryResult("S-ALL", "G-ALL", "MM1").getResultValue());
    }

    private TechRiskRunSummaryStrategy strategy(String id) {
        TechRiskRunSummaryStrategy strategy = new TechRiskRunSummaryStrategy();
        strategy.setId(id);
        return strategy;
    }

    private TechRiskRunSummaryGroup group(String id, String strategyId, String type, String code) {
        TechRiskRunSummaryGroup group = new TechRiskRunSummaryGroup();
        group.setId(id); group.setSummaryStrategyId(strategyId); group.setGroupType(type);
        group.setGroupCode(code); group.setGroupName(code);
        return group;
    }

    private TechRiskRunSummaryMember member(String groupId, String runObjectId, String objectId) {
        TechRiskRunSummaryMember member = new TechRiskRunSummaryMember();
        member.setSummaryGroupId(groupId); member.setRunObjectId(runObjectId); member.setObjectId(objectId);
        return member;
    }

    /** 整体风险情况查询时重算：比例为 ∑分子 ÷ ∑分母，展示单位为 % 时输出百分数（决策 B5）。 */
    @Test
    void scopeRatioSumsNumeratorsAndDenominatorsAsPercent() {
        TechRiskModelMetric ratio = metric("MM1", "STAFF_RATIO", "RATIO");
        ratio.setDisplayUnit("%"); ratio.setDecimalScale(1);
        List<TechRiskRunStat> details = List.of(stat("RO1", "MM1", "SUCCESS", "128", "763"),
            stat("RO2", "MM1", "SUCCESS", "10", "37"), stat("RO3", "MM1", "EMPTY", null, null));

        TechRiskRunStatResult result = new TechRiskStatisticsEngineImpl().calculateScope(List.of(ratio), details,
            "SCOPE", "SCOPE", "当前范围").get(0);

        // (128 + 10) / (763 + 37) = 17.25%，空值机构不进样本，结果仍为成功。
        assertEquals(new BigDecimal("17.3"), result.getResultValue());
        assertEquals(new BigDecimal("138"), result.getNumeratorValue());
        assertEquals(new BigDecimal("800"), result.getDenominatorValue());
        assertEquals("SUCCESS", result.getResultStatus());
        assertEquals("SCOPE", result.getScopeType());
    }

    /** 范围内全部是空值 / 不适用 / 未报送时结果为空值，不是失败；有失败机构时仍是失败。 */
    @Test
    void scopeWithOnlyEmptyDetailsIsEmptyNotFailed() {
        TechRiskModelMetric sum = metric("MM1", "STAFF_SUM", "SUM");
        TechRiskStatisticsEngineImpl engine = new TechRiskStatisticsEngineImpl();

        TechRiskRunStatResult empty = engine.calculateScope(List.of(sum), List.of(
            stat("RO1", "MM1", "EMPTY", null, null), stat("RO2", "MM1", "NO_REPORT", null, null)),
            "SCOPE", "SCOPE", "当前范围").get(0);
        assertEquals("EMPTY", empty.getResultStatus());
        assertNull(empty.getResultValue());

        TechRiskRunStatResult failed = engine.calculateScope(List.of(sum), List.of(
            stat("RO1", "MM1", "EMPTY", null, null), stat("RO2", "MM1", "FAILED", null, null)),
            "SCOPE", "SCOPE", "当前范围").get(0);
        assertEquals("FAILED", failed.getResultStatus());

        TechRiskRunStatResult partial = engine.calculateScope(List.of(sum), List.of(
            numberStat("RO1", "MM1", "5"), stat("RO2", "MM1", "EMPTY", null, null)),
            "SCOPE", "SCOPE", "当前范围").get(0);
        assertEquals("SUCCESS", partial.getResultStatus());
        assertEquals(new BigDecimal("5"), partial.getResultValue());
    }

    /** 跨机构去重使用落库的 DISTINCT_VALUES：恢复后同一开发商在多家机构只算一次。 */
    @Test
    void scopeUnionDistinctUsesRestoredContents() {
        TechRiskModelMetric union = metric("MM1", "DEVELOPERS", "UNION_DISTINCT");
        TechRiskRunStat first = numberStat("RO1", "MM1", "2");
        first.setDistinctValuesJson("[\"91440300708461136T\",\"恒生电子\"]");
        TechRiskRunStat second = numberStat("RO2", "MM1", "1");
        second.setDistinctValuesJson("[\"恒生电子\"]");
        first.restoreDistinctValues(); second.restoreDistinctValues();

        TechRiskRunStatResult result = new TechRiskStatisticsEngineImpl().calculateScope(List.of(union),
            List.of(first, second), "SCOPE", "SCOPE", "当前范围").get(0);

        assertEquals(new BigDecimal("2"), result.getResultValue());
    }

    /** 公式指标在范围结果上计算；依赖为空值时公式结果为空值。 */
    @Test
    void scopeFormulaEvaluatesOnScopeResults() {
        TechRiskModelMetric base = metric("MM1", "BASE", "SUM");
        TechRiskModelMetric formula = metric("MM2", "DOUBLE_BASE", "SUM");
        formula.setFormulaContent("IF(BASE > 0, BASE * 2, NULL)");
        TechRiskStatisticsEngineImpl engine = new TechRiskStatisticsEngineImpl();

        List<TechRiskRunStatResult> results = engine.calculateScope(List.of(formula, base),
            List.of(numberStat("RO1", "MM1", "4"), numberStat("RO2", "MM1", "6")), "ORG", "O1", "机构1");
        TechRiskRunStatResult doubled = results.stream().filter(item -> "MM2".equals(item.getModelMetricId()))
            .findFirst().orElseThrow();
        assertEquals(0, new BigDecimal("20").compareTo(doubled.getResultValue()));

        TechRiskRunStatResult empty = engine.calculateScope(List.of(formula, base),
            List.of(numberStat("RO1", "MM1", "0")), "ORG", "O1", "机构1").stream()
            .filter(item -> "MM2".equals(item.getModelMetricId())).findFirst().orElseThrow();
        assertEquals("EMPTY", empty.getResultStatus());
    }

    private TechRiskRunStat stat(String runObjectId, String modelMetricId, String status, String numerator,
        String denominator) {
        TechRiskRunStat stat = new TechRiskRunStat();
        stat.setRunObjectId(runObjectId); stat.setModelMetricId(modelMetricId); stat.setResultStatus(status);
        stat.setNumeratorValue(numerator == null ? null : new BigDecimal(numerator));
        stat.setDenominatorValue(denominator == null ? null : new BigDecimal(denominator));
        return stat;
    }

    private TechRiskRunStat numberStat(String runObjectId, String modelMetricId, String value) {
        TechRiskRunStat stat = stat(runObjectId, modelMetricId, "SUCCESS", null, null);
        stat.setNumericValue(new BigDecimal(value));
        return stat;
    }

    private TechRiskModelMetric metric(String id, String code, String aggregation) {
        TechRiskModelMetric metric = new TechRiskModelMetric();
        metric.setId(id); metric.setMetricCode(code); metric.setMetricName(code);
        metric.setMetricUsage(2); metric.setStatAggType(aggregation); metric.setDecimalScale(4);
        return metric;
    }

    private TechRiskRunObject object(String id, String objectId, String categoryCode) {
        TechRiskRunObject object = new TechRiskRunObject();
        object.setId(id); object.setObjectId(objectId); object.setObjectCode(objectId);
        object.setCategoryCode(categoryCode); object.setInstitutionTypeName(categoryCode);
        return object;
    }

    private TechRiskStatMeasure number(String objectId, String code, String value) {
        TechRiskStatMeasure measure = success(objectId, code);
        measure.setNumericValue(new BigDecimal(value));
        return measure;
    }

    private TechRiskStatMeasure numberWithContents(String objectId, String code, String value,
        String... contents) {
        TechRiskStatMeasure measure = number(objectId, code, value);
        measure.setDistinctValues(List.of(contents));
        return measure;
    }

    private TechRiskStatMeasure match(String objectId, String code, boolean value) {
        TechRiskStatMeasure measure = success(objectId, code); measure.setMatchedFlag(value); return measure;
    }

    private TechRiskStatMeasure ratio(String objectId, String code, String numerator, String denominator) {
        TechRiskStatMeasure measure = success(objectId, code);
        measure.setNumeratorValue(new BigDecimal(numerator));
        measure.setDenominatorValue(new BigDecimal(denominator));
        return measure;
    }

    private TechRiskStatMeasure average(String objectId, String code, String value,
        String total, String count) {
        TechRiskStatMeasure measure = number(objectId, code, value);
        measure.setNumeratorValue(new BigDecimal(total));
        measure.setDenominatorValue(new BigDecimal(count));
        return measure;
    }

    private TechRiskStatMeasure success(String objectId, String code) {
        TechRiskStatMeasure measure = new TechRiskStatMeasure();
        measure.setObjectId(objectId); measure.setMetricCode(code); measure.setResultStatus("SUCCESS");
        return measure;
    }
}
