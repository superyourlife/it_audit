/*
 * <p>文件名称: TechRiskModelConfigurationFormulaValidationTest.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskValidationResultVo;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.Collections;

import static org.junit.Assert.assertTrue;

/** 模型配置阶段跳过运算指标公式校验的回归测试。 */
public class TechRiskModelConfigurationFormulaValidationTest {

    /** 验证模型配置不会检查运算公式的函数、引用、自引用或作废状态。 */
    @Test
    public void shouldSkipFormulaValidationForCalculatedMetrics() {
        // 第一步：构造评分配置有效、但公式包含函数、自引用和不存在引用的运算指标。
        TechRiskModelMetric metric = validMetric();
        metric.setFormulaContent("ROUND(CALC_METRIC + MISSING_METRIC, 2)");

        // 第二步：同时传入公式引用作废集合，覆盖服务端资源状态校验入口。
        TechRiskValidationResultVo result = TechRiskModelValidationRules.validateDraft(
            "测试模型", "domain-1", "strategy-1", "", Collections.singletonList(metric),
            true, Collections.singleton("MISSING_METRIC"));

        // 第三步：模型配置仅校验评分配置，不因公式内容阻止发布。
        assertTrue(result.getErrors().toString(), result.isValid());
        assertTrue(result.getErrors().isEmpty());
    }

    /** 验证模型配置不会检查空公式和运算指标之间的真实循环依赖。 */
    @Test
    public void shouldSkipEmptyAndCircularFormulaValidation() {
        // 第一步：构造一个空公式指标和两个互相引用的运算指标。
        TechRiskModelMetric emptyFormula = validMetric();
        emptyFormula.setMetricId("metric-empty");
        emptyFormula.setMetricCode("EMPTY_FORMULA");
        emptyFormula.setDataType("FORMULA");
        emptyFormula.setFormulaContent("");
        TechRiskModelMetric first = validMetric();
        first.setFormulaContent("CALC_METRIC_2 + 1");
        TechRiskModelMetric second = validMetric();
        second.setMetricId("metric-2");
        second.setMetricCode("CALC_METRIC_2");
        second.setFormulaContent("CALC_METRIC + 1");

        // 第二步：执行不依赖外部资源的模型配置校验。
        TechRiskValidationResultVo result = TechRiskModelValidationRules.validateDraft(
            "测试模型", "domain-1", "strategy-1", "",
            java.util.Arrays.asList(emptyFormula, first, second));

        // 第三步：空公式和循环引用均不属于模型配置阶段的校验范围。
        assertTrue(result.getErrors().toString(), result.isValid());
    }

    /** 验证跳过公式校验后仍会拒绝无效的评分配置。 */
    @Test
    public void shouldContinueToValidateScoringConfiguration() {
        // 第一步：保留任意运算公式，仅制造权重错误。
        TechRiskModelMetric metric = validMetric();
        metric.setFormulaContent("ROUND(MISSING_METRIC, 2)");
        metric.setWeightValue(BigDecimal.ZERO);

        // 第二步：执行模型配置校验并确认评分错误仍会阻止发布。
        TechRiskValidationResultVo result = TechRiskModelValidationRules.validateDraft(
            "测试模型", "domain-1", "strategy-1", "", Collections.singletonList(metric));
        assertTrue(result.getErrors().stream()
            .anyMatch(issue -> "WEIGHT_INVALID".equals(issue.getCode())));
    }

    /** 创建一项满足模型评分配置约束的运算指标。 */
    private TechRiskModelMetric validMetric() {
        // 第一步：设置指标快照及模型权重。
        TechRiskModelMetric metric = new TechRiskModelMetric();
        metric.setMetricId("metric-1");
        metric.setMetricCode("CALC_METRIC");
        metric.setMetricName("运算指标");
        metric.setDataType("NUMBER");
        metric.setWeightValue(BigDecimal.TEN);
        metric.setEmptyEnabled("0");

        // 第二步：使用覆盖全部数值范围的单条评分规则。
        TechRiskScoreRule rule = new TechRiskScoreRule();
        rule.setRuleType("RANGE");
        rule.setLowerInclusive("0");
        rule.setUpperInclusive("0");
        rule.setScoreValue(new BigDecimal("100"));
        rule.setVetoFlag("0");
        rule.setSortNo(1);
        metric.setRules(Collections.singletonList(rule));
        return metric;
    }
}
