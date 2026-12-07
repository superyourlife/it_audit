package com.szkingdom.audit.module.techrisk.pojo;

import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskModelMetricSaveVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskScoreRuleSaveVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskValidationResultVo;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TechRiskModelMetricPurposeTest {

    @Test
    void sameMasterMetricCanCreateIndependentScoreAndStatSnapshots() {
        TechRiskModelMetric score = TechRiskModelMetric.create("S", null, "V", scoreSave("M"));
        TechRiskModelMetric stat = TechRiskModelMetric.create("T", null, "V", statSave("M"));

        assertEquals(1, score.getMetricUsage());
        assertEquals(2, stat.getMetricUsage());
        assertNotEquals(score.getId(), stat.getId());
    }

    @Test
    void statSnapshotClearsScoringConfiguration() {
        TechRiskModelMetric stat = TechRiskModelMetric.create("T", null, "V", statSave("M"));

        assertNull(stat.getWeightValue());
        assertNull(stat.getEmptyEnabled());
        assertTrue(stat.getRules().isEmpty());
    }

    @Test
    void statSnapshotNormalizesNullRulesToEmptyCollection() {
        TechRiskModelMetricSaveVo save = statSave("M");
        save.setRules(null);

        TechRiskModelMetric stat = TechRiskModelMetric.create("T", null, "V", save);

        assertTrue(stat.getRules().isEmpty());
    }

    @Test
    void createCopiesScoringRulesIntoSnapshot() {
        TechRiskModelMetricSaveVo save = scoreSave("M");
        TechRiskScoreRuleSaveVo rule = new TechRiskScoreRuleSaveVo();
        rule.setRuleType("RANGE");
        rule.setScoreValue(BigDecimal.ONE);
        rule.setVetoFlag(false);
        rule.setSortNo(1);
        save.setRules(List.of(rule));

        TechRiskModelMetric metric = TechRiskModelMetric.create("S", null, "V", save);

        assertEquals(1, metric.getRules().size());
        assertEquals("RANGE", metric.getRules().get(0).getRuleType());
    }

    @Test
    void pureStatMetricsPassModelValidation() {
        TechRiskValidationResultVo result = TechRiskModelValidationRules.validateDraft(
            "统计模型", "D", "T", null, List.of(validStatMetric()));

        assertTrue(result.isValid(), () -> result.getErrors().toString());
    }

    @Test
    void statConfigurationUsesStableErrorCodes() {
        assertHasError(statMetric(null, "元", 2, 1), "STAT_AGG_TYPE");
        assertHasError(statMetric("UNKNOWN", "元", 2, 1), "STAT_AGG_TYPE");
        assertHasNoError(statMetric("SUM", " ", 2, 1), "DISPLAY_UNIT");
        assertHasError(statMetric("SUM", "元", -1, 1), "DECIMAL_SCALE");
        assertHasError(statMetric("SUM", "元", 9, 1), "DECIMAL_SCALE");
    }

    private void assertHasError(TechRiskModelMetric metric, String code) {
        TechRiskValidationResultVo result = TechRiskModelValidationRules.validateDraft(
            "统计模型", "D", "T", null, List.of(metric));
        assertTrue(result.getErrors().stream().anyMatch(issue -> code.equals(issue.getCode())),
            () -> code + ": " + result.getErrors());
    }

    private void assertHasNoError(TechRiskModelMetric metric, String code) {
        TechRiskValidationResultVo result = TechRiskModelValidationRules.validateDraft(
            "统计模型", "D", "T", null, List.of(metric));
        assertTrue(result.getErrors().stream().noneMatch(issue -> code.equals(issue.getCode())),
            () -> code + ": " + result.getErrors());
    }

    private TechRiskModelMetric validStatMetric() {
        return TechRiskModelMetric.create("T", null, "V", statSave("M"));
    }

    private TechRiskModelMetric statMetric(String aggregate, String unit, Integer scale, Integer sortNo) {
        TechRiskModelMetricSaveVo save = statSave("M");
        save.setStatAggType(aggregate);
        save.setDisplayUnit(unit);
        save.setDecimalScale(scale);
        save.setStatSortNo(sortNo);
        return TechRiskModelMetric.create("T", null, "V", save);
    }

    private TechRiskModelMetricSaveVo scoreSave(String metricId) {
        TechRiskModelMetricSaveVo save = baseSave(metricId);
        save.setMetricUsage(1);
        save.setWeightValue(BigDecimal.TEN);
        save.setSortNo(1);
        save.setEmptyEnabled(false);
        save.setEmptyVeto(false);
        return save;
    }

    private TechRiskModelMetricSaveVo statSave(String metricId) {
        TechRiskModelMetricSaveVo save = baseSave(metricId);
        save.setMetricUsage(2);
        save.setStatAggType("SUM");
        save.setDisplayUnit("元");
        save.setDecimalScale(2);
        save.setStatSortNo(1);
        return save;
    }

    private TechRiskModelMetricSaveVo baseSave(String metricId) {
        TechRiskModelMetricSaveVo save = new TechRiskModelMetricSaveVo();
        save.setMetricId(metricId);
        save.setMetricCode("CODE");
        save.setMetricName("指标");
        save.setDataType("NUMBER");
        return save;
    }
}
