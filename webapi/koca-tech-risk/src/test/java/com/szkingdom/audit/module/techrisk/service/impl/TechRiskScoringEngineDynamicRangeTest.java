package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.handler.metric.TechRiskMetricHandler;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskModelMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskModelVersionSnapshot;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObject;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunObject;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskScoringResult;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskScoreRule;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricLoadContext;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricValueVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeRangeVo;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TechRiskScoringEngineDynamicRangeTest {

    @Test
    void scoresAllSelectedObjectsAgainstSharedMedianRanges() {
        Map<String, String> rawValues = Map.of(
                "O1", "5", "O2", "15", "O3", "20", "O4", "30", "O5", "40");
        TechRiskScoringEngineImpl engine = new TechRiskScoringEngineImpl(
                Map.of("TEST_HANDLER", handler(rawValues)));

        List<TechRiskRunObject> results = engine.score(snapshot(),
                objects("O1", "O2", "O3", "O4", "O5"),
                (TechRiskTimeRangeVo) null).getObjects();

        assertEquals(Arrays.asList("0", "80", "80", "100", "100"), scores(results));
        assertTrue(results.get(3).getScores().get(0).getMatchedRule().contains("MEDIAN=20"));
        assertTrue(results.get(3).getScores().get(0).getMatchedRule().contains("实际范围=(20,+∞)"));
    }

    @Test
    void isolatesInvalidDynamicRangesToOneZeroScoreMetric() {
        TechRiskScoringEngineImpl engine = new TechRiskScoringEngineImpl(
                Map.of("TEST_HANDLER", twoMetricHandler()));

        TechRiskScoringResult result = engine.score(snapshotWithInvalidAndValidMetric(),
                objects("O1", "O2"), (TechRiskTimeRangeVo) null);

        assertEquals(1, result.getMetricErrors().size());
        assertEquals("BROKEN_RANGE", result.getMetricErrors().get(0).getMetricCode());
        assertTrue(result.getMetricErrors().get(0).getMessage().contains("评分区间存在断档"));
        for (TechRiskRunObject object : result.getObjects()) {
            assertEquals("SUCCESS", object.getResultStatus());
            assertEquals("FAILED", object.getScores().get(0).getResultStatus());
            assertEquals(0, object.getScores().get(0).getWeightedScore().compareTo(BigDecimal.ZERO));
            assertEquals("SUCCESS", object.getScores().get(1).getResultStatus());
            assertEquals(0, object.getScores().get(1).getWeightedScore()
                    .compareTo(new BigDecimal("50.00000000")));
        }
    }

    @Test
    void isolatesHandlerFailureAndContinuesUnrelatedMetric() {
        TechRiskMetricHandler failing = new TechRiskMetricHandler() {
            @Override public String getDisplayName() { return "失败处理器"; }
            @Override public int getSortNo() { return 1; }
            @Override public Set<String> getSupportedDomainCodes() { return Collections.emptySet(); }
            @Override public List<TechRiskMetricValueVo> batchLoad(TechRiskMetricLoadContext context) {
                throw new IllegalStateException("连接指标源失败");
            }
        };
        TechRiskScoringEngineImpl engine = new TechRiskScoringEngineImpl(
                Map.of("FAIL_HANDLER", failing, "TEST_HANDLER", handler(Map.of("O1", "10", "O2", "20"))));
        TechRiskModelVersionSnapshot snapshot = snapshotWithHandlerFailureAndValidMetric();

        TechRiskScoringResult result = engine.score(snapshot, objects("O1", "O2"),
                (TechRiskTimeRangeVo) null);

        assertEquals(1, result.getMetricErrors().size());
        assertEquals("BROKEN_SOURCE", result.getMetricErrors().get(0).getMetricCode());
        result.getObjects().forEach(object -> {
            assertEquals("FAILED", object.getScores().get(0).getResultStatus());
            assertEquals("SUCCESS", object.getScores().get(1).getResultStatus());
        });
    }

    @Test
    void recordsFormulaTypeErrorForOnlyFailingObject() {
        TechRiskScoringEngineImpl engine = new TechRiskScoringEngineImpl(
                Map.of("TEST_HANDLER", formulaErrorHandler()));

        TechRiskScoringResult result = engine.score(snapshotWithObjectScopedFormulaError(),
                objects("O1", "O2"), (TechRiskTimeRangeVo) null);

        assertEquals(0, result.getMetricErrors().size());
        TechRiskRunObject failedObject = result.getObjects().get(0);
        TechRiskRunObject validObject = result.getObjects().get(1);
        assertEquals("SUCCESS", failedObject.getResultStatus());
        assertEquals(0, failedObject.getScores().get(1).getWeightedScore().compareTo(BigDecimal.ZERO));
        assertEquals("FAILED", failedObject.getScores().get(1).getResultStatus());
        assertTrue(failedObject.getScores().get(1).getMatchedRule().startsWith("指标计算失败："));
        assertEquals(0, failedObject.getScores().get(2).getWeightedScore().compareTo(BigDecimal.ZERO));
        assertEquals("FAILED", failedObject.getScores().get(2).getResultStatus());
        assertTrue(failedObject.getScores().get(2).getMatchedRule().contains("公式依赖指标计算失败"));
        assertEquals(new BigDecimal("50.00000000"), failedObject.getScores().get(3).getWeightedScore());
        assertEquals(new BigDecimal("25.00000000"), validObject.getScores().get(1).getWeightedScore());
        assertEquals(new BigDecimal("25.00000000"), validObject.getScores().get(2).getWeightedScore());
        assertEquals(new BigDecimal("50.00000000"), validObject.getScores().get(3).getWeightedScore());
    }

    private TechRiskModelVersionSnapshot snapshotWithObjectScopedFormulaError() {
        TechRiskModelVersionSnapshot snapshot = new TechRiskModelVersionSnapshot();
        snapshot.setTotalScore(new BigDecimal("100"));
        TechRiskModelMetric base = metric("MM1", "M1", "BASE_VALUE", "基础值");
        base.setWeightValue(BigDecimal.ZERO);
        base.setRules(Collections.emptyList());
        TechRiskModelMetric formula = metric("MM2", "M2", "FORMULA_RATIO", "公式比例");
        formula.setFormulaContent("BASE_VALUE * 2");
        formula.setEmptyEnabled("1"); formula.setEmptyScore(new BigDecimal("30"));
        formula.setRules(List.of(range("R2", "0", null, true, false, "100", 1)));
        TechRiskModelMetric dependent = metric("MM3", "M3", "FORMULA_DOUBLE", "依赖公式");
        dependent.setFormulaContent("FORMULA_RATIO + 1");
        dependent.setEmptyEnabled("1"); dependent.setEmptyScore(new BigDecimal("40"));
        dependent.setRules(List.of(range("R3", "0", null, true, false, "100", 1)));
        TechRiskModelMetric unrelated = metric("MM3", "M3", "UNRELATED", "其他指标");
        unrelated.setId("MM4"); unrelated.setMetricId("M4"); unrelated.setWeightValue(new BigDecimal("2"));
        unrelated.setRules(List.of(range("R4", "0", null, true, false, "100", 1)));
        snapshot.setMetrics(Arrays.asList(base, formula, dependent, unrelated));
        snapshot.setMetricSources(Arrays.asList(source("BASE_VALUE"), formulaSource("FORMULA_RATIO"),
            formulaSource("FORMULA_DOUBLE"), source("UNRELATED")));
        snapshot.setRatingSegments(Collections.emptyList());
        return snapshot;
    }

    private TechRiskMetric formulaSource(String code) {
        TechRiskMetric source = source(code); source.setSourceType("FORMULA");
        source.setHandlerCode(null); return source;
    }

    private TechRiskMetricHandler formulaErrorHandler() {
        return new TechRiskMetricHandler() {
            @Override public String getDisplayName() { return "公式错误测试"; }
            @Override public int getSortNo() { return 1; }
            @Override public Set<String> getSupportedDomainCodes() { return Collections.emptySet(); }
            @Override public List<TechRiskMetricValueVo> batchLoad(TechRiskMetricLoadContext context) {
                List<TechRiskMetricValueVo> result = new ArrayList<>();
                for (TechRiskObject object : context.getObjects()) {
                    TechRiskMetricValueVo value = new TechRiskMetricValueVo();
                    value.setObjectId(object.getId()); value.setMetricCode("BASE_VALUE");
                    value.setDataType("NUMBER"); value.setRawValue("O1".equals(object.getId()) ? "文本" : "5");
                    result.add(value);
                    TechRiskMetricValueVo unrelated = new TechRiskMetricValueVo();
                    unrelated.setObjectId(object.getId()); unrelated.setMetricCode("UNRELATED");
                    unrelated.setDataType("NUMBER"); unrelated.setRawValue("5"); result.add(unrelated);
                }
                return result;
            }
        };
    }

    private TechRiskModelVersionSnapshot snapshotWithHandlerFailureAndValidMetric() {
        TechRiskModelVersionSnapshot snapshot = snapshotWithInvalidAndValidMetric();
        TechRiskModelMetric broken = snapshot.getMetrics().get(0);
        broken.setMetricCode("BROKEN_SOURCE");
        snapshot.getMetricSources().get(0).setMetricCode("BROKEN_SOURCE");
        snapshot.getMetricSources().get(0).setHandlerCode("FAIL_HANDLER");
        return snapshot;
    }

    private TechRiskModelVersionSnapshot snapshot() {
        TechRiskModelVersionSnapshot snapshot = new TechRiskModelVersionSnapshot();
        snapshot.setTotalScore(new BigDecimal("100"));
        TechRiskModelMetric metric = new TechRiskModelMetric();
        metric.setId("MM1"); metric.setMetricId("M1"); metric.setMetricCode("SYSTEM_COUNT");
        metric.setMetricName("系统数量"); metric.setDataType("NUMBER");
        metric.setWeightValue(BigDecimal.ONE); metric.setEmptyEnabled("0");
        metric.setRules(Arrays.asList(
                range("R1", "MEDIAN", null, false, false, "100", 1),
                range("R2", "MEDIAN * 0.5", "MEDIAN", true, true, "80", 2),
                range("R3", "0", "MEDIAN * 0.5", true, false, "0", 3)));
        snapshot.setMetrics(List.of(metric));
        TechRiskMetric source = new TechRiskMetric();
        source.setMetricCode("SYSTEM_COUNT"); source.setSourceType("FIXED");
        source.setHandlerCode("TEST_HANDLER"); source.setDataType("NUMBER");
        snapshot.setMetricSources(List.of(source));
        snapshot.setRatingSegments(Collections.emptyList());
        return snapshot;
    }

    private TechRiskModelVersionSnapshot snapshotWithInvalidAndValidMetric() {
        TechRiskModelVersionSnapshot snapshot = new TechRiskModelVersionSnapshot();
        snapshot.setTotalScore(new BigDecimal("100"));
        TechRiskModelMetric broken = metric("MM1", "M1", "BROKEN_RANGE", "错误范围");
        broken.setRules(Arrays.asList(
                range("R1", "0", "AVG * 1.5", true, false, "0", 1),
                range("R2", "AVG * 1.5", null, false, false, "100", 2)));
        TechRiskModelMetric valid = metric("MM2", "M2", "VALID_RANGE", "正常范围");
        valid.setRules(List.of(range("R3", "0", null, true, false, "100", 1)));
        snapshot.setMetrics(Arrays.asList(broken, valid));
        snapshot.setMetricSources(Arrays.asList(
                source("BROKEN_RANGE"), source("VALID_RANGE")));
        snapshot.setRatingSegments(Collections.emptyList());
        return snapshot;
    }

    private TechRiskModelMetric metric(String id, String metricId, String code, String name) {
        TechRiskModelMetric metric = new TechRiskModelMetric();
        metric.setId(id); metric.setMetricId(metricId); metric.setMetricCode(code);
        metric.setMetricName(name); metric.setDataType("NUMBER");
        metric.setWeightValue(BigDecimal.ONE); metric.setEmptyEnabled("0");
        return metric;
    }

    private TechRiskMetric source(String code) {
        TechRiskMetric source = new TechRiskMetric(); source.setMetricCode(code);
        source.setSourceType("FIXED"); source.setHandlerCode("TEST_HANDLER");
        source.setDataType("NUMBER"); return source;
    }

    private TechRiskMetricHandler twoMetricHandler() {
        return new TechRiskMetricHandler() {
            @Override public String getDisplayName() { return "双指标测试"; }
            @Override public int getSortNo() { return 1; }
            @Override public Set<String> getSupportedDomainCodes() { return Collections.emptySet(); }
            @Override public List<TechRiskMetricValueVo> batchLoad(TechRiskMetricLoadContext context) {
                List<TechRiskMetricValueVo> values = new ArrayList<>();
                for (TechRiskObject object : context.getObjects()) {
                    for (TechRiskMetric metric : context.getMetrics()) {
                        TechRiskMetricValueVo value = new TechRiskMetricValueVo();
                        value.setObjectId(object.getId()); value.setMetricCode(metric.getMetricCode());
                        value.setDataType("NUMBER"); value.setRawValue("20"); values.add(value);
                    }
                }
                return values;
            }
        };
    }

    private TechRiskScoreRule range(String id, String lower, String upper, boolean lowerInclusive,
            boolean upperInclusive, String score, int sort) {
        TechRiskScoreRule rule = new TechRiskScoreRule();
        rule.setId(id); rule.setRuleType("RANGE"); rule.setLowerExpression(lower);
        rule.setUpperExpression(upper); rule.setLowerInclusive(lowerInclusive ? "1" : "0");
        rule.setUpperInclusive(upperInclusive ? "1" : "0");
        rule.setScoreValue(new BigDecimal(score)); rule.setSortNo(sort); rule.setVetoFlag("0");
        return rule;
    }

    private TechRiskMetricHandler handler(Map<String, String> values) {
        return new TechRiskMetricHandler() {
            @Override public String getDisplayName() { return "测试"; }
            @Override public int getSortNo() { return 1; }
            @Override public Set<String> getSupportedDomainCodes() { return Collections.emptySet(); }
            @Override public List<TechRiskMetricValueVo> batchLoad(TechRiskMetricLoadContext context) {
                List<TechRiskMetricValueVo> result = new ArrayList<>();
                values.forEach((objectId, rawValue) -> {
                    TechRiskMetricValueVo value = new TechRiskMetricValueVo();
                    value.setObjectId(objectId); value.setMetricCode("SYSTEM_COUNT");
                    value.setDataType("NUMBER"); value.setRawValue(rawValue); result.add(value);
                });
                return result;
            }
        };
    }

    private List<TechRiskObject> objects(String... ids) {
        List<TechRiskObject> result = new ArrayList<>();
        for (String id : ids) { TechRiskObject object = new TechRiskObject(); object.setId(id); result.add(object); }
        return result;
    }

    private List<String> scores(List<TechRiskRunObject> results) {
        List<String> scores = new ArrayList<>();
        for (TechRiskRunObject result : results) {
            scores.add(result.getScores().get(0).getScoreValue().stripTrailingZeros().toPlainString());
        }
        return scores;
    }
}
