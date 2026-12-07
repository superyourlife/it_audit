package com.szkingdom.audit.module.techrisk.pojo;

import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskValidationResultVo;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TechRiskModelDynamicRangeValidationTest {

    @Test
    void acceptsDynamicRangeSyntaxAndDefersOrderingUntilRuntime() {
        TechRiskValidationResultVo result = validate(metric(
                range("MEDIAN", null, false, false),
                range("MEDIAN * 0.5", "MEDIAN", true, true),
                range("0", "MEDIAN * 0.5", true, false)));

        assertTrue(result.isValid());
    }

    @Test
    void rejectsUnknownDynamicRangeVariable() {
        TechRiskValidationResultVo result = validate(metric(
                range("PERCENTILE * 0.5", null, false, false)));

        assertFalse(result.isValid());
        assertTrue(result.getErrors().stream()
                .anyMatch(error -> "RANGE_EXPRESSION_INVALID".equals(error.getCode())));
    }

    @Test
    void rejectsGapAtEquivalentDynamicBoundary() {
        TechRiskValidationResultVo result = validate(metric(
                range("0", "AVG * 1.50", true, false),
                range("avg*1.5", null, false, false)));

        assertFalse(result.isValid());
        assertTrue(result.getErrors().stream().anyMatch(error -> "RULE_GAP".equals(error.getCode())
                && error.getMessage().contains("SYSTEM_COUNT")
                && error.getMessage().contains("AVG * 1.5")));
    }

    @Test
    void rejectsOverlapAtEquivalentDynamicBoundary() {
        TechRiskValidationResultVo result = validate(metric(
                range("0", "AVG * 1.50", true, true),
                range("avg*1.5", null, true, false)));

        assertFalse(result.isValid());
        assertTrue(result.getErrors().stream()
                .anyMatch(error -> "RULE_OVERLAP".equals(error.getCode())));
    }

    @Test
    void acceptsExactlyOneInclusiveSideAtEquivalentDynamicBoundary() {
        TechRiskValidationResultVo result = validate(metric(
                range("0", "AVG * 1.50", true, false),
                range("avg*1.5", null, true, false)));

        assertTrue(result.isValid());
    }

    private TechRiskValidationResultVo validate(TechRiskModelMetric metric) {
        return TechRiskModelValidationRules.validateDraft(
                "模型", "D1", "TS1", null, Arrays.asList(metric));
    }

    private TechRiskModelMetric metric(TechRiskScoreRule... rules) {
        TechRiskModelMetric metric = new TechRiskModelMetric();
        metric.setMetricId("M1"); metric.setMetricCode("SYSTEM_COUNT");
        metric.setMetricName("系统数量"); metric.setDataType("NUMBER");
        metric.setWeightValue(BigDecimal.ONE); metric.setEmptyEnabled("0");
        metric.setRules(Arrays.asList(rules));
        return metric;
    }

    private TechRiskScoreRule range(String lower, String upper, boolean lowerInclusive,
            boolean upperInclusive) {
        TechRiskScoreRule rule = new TechRiskScoreRule();
        rule.setRuleType("RANGE"); rule.setLowerExpression(lower); rule.setUpperExpression(upper);
        rule.setLowerInclusive(lowerInclusive ? "1" : "0");
        rule.setUpperInclusive(upperInclusive ? "1" : "0");
        rule.setScoreValue(BigDecimal.TEN); rule.setVetoFlag("0"); rule.setSortNo(1);
        return rule;
    }
}
