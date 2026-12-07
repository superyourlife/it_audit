/*
 * <p>文件名称: TechRiskModelMetricScoreModeTest.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskMetricModifyVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskModelMetricSaveVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskScoreRuleSaveVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskValidationResultVo;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** 模型指标评分模式（决策25）与指标主档详情页元数据测试。 */
class TechRiskModelMetricScoreModeTest {

    /** 只取值指标清理权重、空值规则和评分规则，并跳过评分配置校验。 */
    @Test
    void rawOnlyMetricClearsScoringConfigurationAndSkipsValidation() {
        TechRiskModelMetricSaveVo save = scoreSave();
        save.setScoreMode("RAW_ONLY");
        save.setWeightValue(BigDecimal.TEN);
        save.setEmptyEnabled(true);
        save.setRules(List.of(new TechRiskScoreRuleSaveVo()));

        TechRiskModelMetric metric = TechRiskModelMetric.create("MM1", null, "V1", save);

        assertTrue(metric.isRawOnly());
        assertNull(metric.getWeightValue());
        assertNull(metric.getEmptyEnabled());
        assertTrue(metric.getRules().isEmpty());
        assertDoesNotThrow(metric::validateConfiguration);
        TechRiskValidationResultVo result = TechRiskModelValidationRules.validateDraft(
            "模型", "D1", "T1", null, List.of(metric));
        assertTrue(result.isValid(), () -> result.getErrors().toString());
    }

    /** 未指定评分模式时按参与评分处理，原有权重和规则校验不变。 */
    @Test
    void scoreModeDefaultsToScoreAndKeepsWeightValidation() {
        TechRiskModelMetric metric = TechRiskModelMetric.create("MM1", null, "V1", scoreSave());

        assertEquals(TechRiskModelMetric.SCORE_MODE_SCORE, metric.getScoreMode());
        assertTrue(metric.isScoring());
        TechRiskValidationResultVo result = TechRiskModelValidationRules.validateDraft(
            "模型", "D1", "T1", null, List.of(metric));
        assertTrue(result.getErrors().stream().anyMatch(issue -> "WEIGHT_INVALID".equals(issue.getCode())));
    }

    /** 统计页签指标的评分模式统一为SCORE，只取值仅对评分页签生效。 */
    @Test
    void statMetricIgnoresRawOnlyMode() {
        TechRiskModelMetricSaveVo save = scoreSave();
        save.setMetricUsage(2);
        save.setStatAggType("SUM");
        save.setDecimalScale(0);
        save.setScoreMode("RAW_ONLY");

        TechRiskModelMetric metric = TechRiskModelMetric.create("MM1", null, "V1", save);

        assertEquals(TechRiskModelMetric.SCORE_MODE_SCORE, metric.getScoreMode());
        assertTrue(!metric.isRawOnly());
    }

    /** 评分页签指标的展示单位已是主档元数据快照，不再被清理。 */
    @Test
    void scoreMetricKeepsDisplayUnitSnapshot() {
        TechRiskModelMetricSaveVo save = scoreSave();
        save.setDisplayUnit("%");

        TechRiskModelMetric metric = TechRiskModelMetric.create("MM1", null, "V1", save);

        assertEquals("%", metric.getDisplayUnit());
        assertEquals("1", metric.getDetailVisible());
    }

    /** 非法结果类型在快照阶段被拒绝。 */
    @Test
    void rejectsUnknownResultType() {
        TechRiskModelMetricSaveVo save = scoreSave();
        save.setResultType("PERCENT");

        assertThrows(IllegalArgumentException.class,
            () -> TechRiskModelMetric.create("MM1", null, "V1", save));
    }

    /** 修改指标时未提交的元数据保持原值，空字符串表示清空。 */
    @Test
    void metricUpdateKeepsAbsentMetadataAndClearsBlankValues() {
        TechRiskMetric metric = new TechRiskMetric();
        metric.setCalcDesc("1030101 ÷ 1030102 × 100");
        metric.setComplianceValue("≥0");
        metric.setDisplayUnit("%");
        metric.setDetailVisible("1");
        TechRiskMetricModifyVo modify = new TechRiskMetricModifyVo();
        modify.setMetricUsage(1);
        modify.setSourceType("FORMULA");
        modify.setFormulaContent("1030101 / 1030102 * 100");
        modify.setComplianceValue("");

        metric.updateFrom(modify, "USER");

        assertEquals("1030101 ÷ 1030102 × 100", metric.getCalcDesc());
        assertNull(metric.getComplianceValue());
        assertEquals("%", metric.getDisplayUnit());
        assertEquals("1", metric.getDetailVisible());
    }

    /** 未配置结果类型时按数据类型推断，非枚举结果不保留字典项。 */
    @Test
    void resultTypeFallsBackToDataTypeAndEnumOptionsNeedEnum() {
        TechRiskMetric metric = new TechRiskMetric();
        metric.setDataType("BOOLEAN");
        metric.setEnumOptions("[\"是\",\"否\"]");

        metric.normalizeDetailMetadata();

        assertEquals(TechRiskMetricResultType.BOOLEAN, metric.resolveResultType());
        assertNull(metric.getEnumOptions());
    }

    private TechRiskModelMetricSaveVo scoreSave() {
        TechRiskModelMetricSaveVo save = new TechRiskModelMetricSaveVo();
        save.setMetricId("M1");
        save.setMetricCode("CODE");
        save.setMetricName("指标");
        save.setDataType("NUMBER");
        save.setMetricUsage(1);
        save.setSortNo(1);
        return save;
    }
}
