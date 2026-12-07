package com.szkingdom.audit.module.techrisk.pojo;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** 纯数字指标代码公式规则与执行测试。 */
class TechRiskNumericMetricFormulaTest {

    /** 变量集合包含纯数字代码时，执行器必须按变量值而不是数字常量计算。 */
    @Test
    void evaluatesNumericTokensFromVariableCandidates() {
        TechRiskMetricFormulaEvaluator.EvaluationResult result =
            TechRiskMetricFormulaEvaluator.evaluate("1020202 / 1020201", List.of(
                TechRiskMetricFormulaEvaluator.VariableValue.number("1020202", new BigDecimal("20")),
                TechRiskMetricFormulaEvaluator.VariableValue.number("1020201", new BigDecimal("4"))));

        assertEquals(new BigDecimal("5"), result.getNumberValue());
    }

    /** 数字开头且包含下划线的变量编码必须作为完整变量执行。 */
    @Test
    void evaluatesNumericLeadingCodesWithUnderscoresAsVariables() {
        TechRiskMetricFormulaEvaluator.EvaluationResult result =
            TechRiskMetricFormulaEvaluator.evaluate("1060302_SUM * 100 / 1060101_SUM", List.of(
                TechRiskMetricFormulaEvaluator.VariableValue.number("1060302_SUM",
                    BigDecimal.ONE),
                TechRiskMetricFormulaEvaluator.VariableValue.number("1060101_SUM",
                    BigDecimal.ONE)));

        assertEquals(new BigDecimal("100"), result.getNumberValue());
    }

    /** 纯数字当前指标代码也必须被识别为自引用。 */
    @Test
    void rejectsNumericSelfReferenceFromAvailableMetrics() {
        TechRiskMetric current = metric("1020202");

        assertThrows(IllegalArgumentException.class, () ->
            TechRiskMetricFormulaRules.validate("1020202 + 1", "1020202", List.of(current)));
    }

    /** 数字开头且包含下划线的指标代码必须作为完整引用解析。 */
    @Test
    void extractsNumericLeadingCodesWithUnderscoresAsCompleteReferences() {
        assertEquals(List.of("1060302_SUM", "1060101_SUM"),
            TechRiskMetricFormulaRules.extractReferences(
                "1060302_SUM * 100 / 1060101_SUM",
                List.of("1060302_SUM", "1060101_SUM")));
    }

    /** 候选代码存在包含关系时必须优先匹配最长完整代码。 */
    @Test
    void prefersLongestCandidateCodeWhenCodesOverlap() {
        assertEquals(List.of("1060302_SUM"),
            TechRiskMetricFormulaRules.extractReferences(
                "1060302_sum", List.of("1060", "1060302_SUM")));
    }

    /** 截断函数必须按指定位数舍弃多余小数，负数同样向零截断。 */
    @Test
    void truncatesDecimalsWithoutRounding() {
        assertEquals(new BigDecimal("1.23"), evaluateNumber("TRUNC(1.239, 2)"));
        assertEquals(new BigDecimal("-1.23"), evaluateNumber("TRUNC(-1.239, 2)"));
    }

    /** 向上和向下取整必须遵循数学方向，尤其正确处理负数。 */
    @Test
    void roundsDecimalsTowardCeilingAndFloor() {
        assertEquals(new BigDecimal("2"), evaluateNumber("CEIL(1.2)"));
        assertEquals(new BigDecimal("-1"), evaluateNumber("CEIL(-1.2)"));
        assertEquals(new BigDecimal("1"), evaluateNumber("FLOOR(1.2)"));
        assertEquals(new BigDecimal("-2"), evaluateNumber("FLOOR(-1.2)"));
    }

    /** 新增数值函数必须复用小数位范围校验，防止产生超大精度结果。 */
    @Test
    void rejectsInvalidTruncScale() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> evaluateNumber("TRUNC(1.239, 21)"));

        assertEquals("TRUNC小数位数必须在0到20之间", error.getMessage());
    }

    /** 执行无变量数值公式并返回结果。 */
    private BigDecimal evaluateNumber(String formula) {
        return TechRiskMetricFormulaEvaluator.evaluate(formula, List.of()).getNumberValue();
    }

    /** 创建公式候选指标。 */
    private TechRiskMetric metric(String code) {
        TechRiskMetric metric = new TechRiskMetric();
        metric.setMetricCode(code);
        metric.setState("1");
        metric.setSourceType("FIXED");
        return metric;
    }
}
