/*
 * <p>文件名称: TechRiskScoringEngineRawOnlyTest.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.handler.metric.TechRiskMetricHandler;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskModelMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskModelVersionSnapshot;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObject;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunObject;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunScore;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskScoreRule;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskScoringResult;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricLoadContext;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricValueVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeRangeVo;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** 模型指标“只取原始值、不评分”模式的评分引擎测试（决策25）。 */
class TechRiskScoringEngineRawOnlyTest {

    /** 只取值指标保留原始值，不计分、不进入权重分母，评分指标独占全部总分。 */
    @Test
    void rawOnlyMetricKeepsRawValueAndStaysOutOfWeightDenominator() {
        TechRiskScoringEngineImpl engine = new TechRiskScoringEngineImpl(
            Map.of("TEST_HANDLER", handler(Map.of("RAW_VALUE", "36.75", "SCORED", "10"))));
        TechRiskModelMetric raw = rawOnly("MM1", "M1", "RAW_VALUE");
        TechRiskModelMetric scored = scored("MM2", "M2", "SCORED");

        TechRiskScoringResult result = engine.score(snapshot(raw, scored), objects("O1"),
            (TechRiskTimeRangeVo) null);

        TechRiskRunObject object = result.getObjects().get(0);
        TechRiskRunScore rawScore = object.getScores().get(0);
        assertEquals("SUCCESS", rawScore.getResultStatus());
        assertEquals("36.75", rawScore.getRawValue());
        assertNull(rawScore.getScoreValue());
        assertNull(rawScore.getWeightedScore());
        assertNull(rawScore.getWeightValue());
        assertEquals("0", rawScore.getVetoFlag());
        // 评分指标权重1，只取值指标不进入分母，所以评分指标得100分即占满总分。
        assertEquals(0, object.getScores().get(1).getWeightedScore().compareTo(new BigDecimal("100")));
        assertEquals(0, object.getRawScore().compareTo(new BigDecimal("100")));
    }

    /** 模型全部为只取值指标时不报“正权重总和必须大于0”，也不伪造0分和评级。 */
    @Test
    void allRawOnlyModelProducesValuesWithoutScore() {
        TechRiskScoringEngineImpl engine = new TechRiskScoringEngineImpl(
            Map.of("TEST_HANDLER", handler(Map.of("RAW_VALUE", "5"))));

        TechRiskScoringResult result = engine.score(snapshot(rawOnly("MM1", "M1", "RAW_VALUE")),
            objects("O1", "O2"), (TechRiskTimeRangeVo) null);

        assertTrue(result.getMetricErrors().isEmpty());
        for (TechRiskRunObject object : result.getObjects()) {
            assertEquals("SUCCESS", object.getResultStatus());
            assertNull(object.getRawScore());
            assertNull(object.getFinalScore());
            assertNull(object.getGradeName());
            assertEquals("5", object.getScores().get(0).getRawValue());
        }
    }

    /** 只取值指标取数失败时标记失败，但不记0分。 */
    @Test
    void failedRawOnlyMetricHasNoZeroScore() {
        TechRiskModelMetric raw = rawOnly("MM1", "M1", "RAW_VALUE");

        TechRiskRunScore failed = TechRiskRunScore.failed(raw, null, "取数失败");

        assertEquals("FAILED", failed.getResultStatus());
        assertNull(failed.getScoreValue());
        assertNull(failed.getWeightedScore());
    }

    private TechRiskModelMetric rawOnly(String id, String metricId, String code) {
        TechRiskModelMetric metric = base(id, metricId, code);
        metric.setScoreMode(TechRiskModelMetric.SCORE_MODE_RAW_ONLY);
        metric.setRules(Collections.emptyList());
        return metric;
    }

    private TechRiskModelMetric scored(String id, String metricId, String code) {
        TechRiskModelMetric metric = base(id, metricId, code);
        metric.setWeightValue(BigDecimal.ONE);
        TechRiskScoreRule rule = new TechRiskScoreRule();
        rule.setId("R-" + id); rule.setRuleType("RANGE"); rule.setLowerExpression("0");
        rule.setLowerInclusive("1"); rule.setUpperInclusive("0");
        rule.setScoreValue(new BigDecimal("100")); rule.setSortNo(1); rule.setVetoFlag("0");
        metric.setRules(List.of(rule));
        return metric;
    }

    private TechRiskModelMetric base(String id, String metricId, String code) {
        TechRiskModelMetric metric = new TechRiskModelMetric();
        metric.setId(id); metric.setMetricId(metricId); metric.setMetricCode(code);
        metric.setMetricName(code); metric.setDataType("NUMBER"); metric.setEmptyEnabled("0");
        return metric;
    }

    private TechRiskModelVersionSnapshot snapshot(TechRiskModelMetric... metrics) {
        TechRiskModelVersionSnapshot snapshot = new TechRiskModelVersionSnapshot();
        snapshot.setTotalScore(new BigDecimal("100"));
        snapshot.setMetrics(List.of(metrics));
        List<TechRiskMetric> sources = new ArrayList<>();
        for (TechRiskModelMetric metric : metrics) {
            TechRiskMetric source = new TechRiskMetric();
            source.setId(metric.getMetricId()); source.setMetricCode(metric.getMetricCode());
            source.setSourceType("FIXED"); source.setHandlerCode("TEST_HANDLER");
            source.setDataType("NUMBER");
            sources.add(source);
        }
        snapshot.setMetricSources(sources);
        snapshot.setRatingSegments(Collections.emptyList());
        return snapshot;
    }

    private TechRiskMetricHandler handler(Map<String, String> valuesByCode) {
        return new TechRiskMetricHandler() {
            @Override public String getDisplayName() { return "只取值测试"; }
            @Override public int getSortNo() { return 1; }
            @Override public Set<String> getSupportedDomainCodes() { return Collections.emptySet(); }
            @Override public List<TechRiskMetricValueVo> batchLoad(TechRiskMetricLoadContext context) {
                List<TechRiskMetricValueVo> values = new ArrayList<>();
                for (TechRiskObject object : context.getObjects()) {
                    for (TechRiskMetric metric : context.getMetrics()) {
                        TechRiskMetricValueVo value = new TechRiskMetricValueVo();
                        value.setObjectId(object.getId()); value.setMetricCode(metric.getMetricCode());
                        value.setDataType("NUMBER");
                        value.setRawValue(valuesByCode.get(metric.getMetricCode()));
                        values.add(value);
                    }
                }
                return values;
            }
        };
    }

    private List<TechRiskObject> objects(String... ids) {
        List<TechRiskObject> result = new ArrayList<>();
        for (String id : ids) {
            TechRiskObject object = new TechRiskObject(); object.setId(id); result.add(object);
        }
        return result;
    }
}
