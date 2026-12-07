/*
 * <p>文件名称: TechRiskScoreRule.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskScoreRuleSaveVo;
import lombok.Data;
import org.springframework.util.Assert;

import java.math.BigDecimal;

/** 模型指标的强类型评分规则。 */
@Data
public class TechRiskScoreRule {
    private String id;
    private String tenantId;
    private String modelMetricId;
    private String ruleType;
    private String operatorCode;
    private String matchValue;
    private BigDecimal lowerValue;
    private String lowerExpression;
    private String lowerInclusive;
    private BigDecimal upperValue;
    private String upperExpression;
    private String upperInclusive;
    private BigDecimal scoreValue;
    private String vetoFlag;
    private Integer sortNo;
    private String colorValue;

    /**
     * 从强类型保存入参创建评分规则快照。
     *
     * @param id 规则编号
     * @param tenantId 租户编号
     * @param modelMetricId 模型指标编号
     * @param saveVo 评分规则保存入参
     * @return 评分规则快照
     */
    public static TechRiskScoreRule create(String id, String tenantId, String modelMetricId,
        TechRiskScoreRuleSaveVo saveVo) {
        // 第一步：复制规则身份、类型和比较条件。
        TechRiskScoreRule rule = new TechRiskScoreRule();
        rule.id=id; rule.tenantId=tenantId; rule.modelMetricId=modelMetricId; rule.ruleType=saveVo.getRuleType();
        rule.operatorCode=saveVo.getOperatorCode(); rule.matchValue=saveVo.getMatchValue();
        applyLowerBound(rule, saveVo);
        applyUpperBound(rule, saveVo);
        rule.lowerInclusive=Boolean.TRUE.equals(saveVo.getLowerInclusive())?"1":"0";
        rule.upperInclusive=Boolean.TRUE.equals(saveVo.getUpperInclusive())?"1":"0";
        rule.scoreValue=saveVo.getScoreValue(); rule.vetoFlag=Boolean.TRUE.equals(saveVo.getVetoFlag())?"1":"0";
        rule.sortNo=saveVo.getSortNo();
        rule.colorValue=saveVo.getColorValue();
        // 第二步：返回可独立校验和持久化的规则快照。
        return rule;
    }

    private static void applyLowerBound(TechRiskScoreRule rule, TechRiskScoreRuleSaveVo saveVo) {
        String source = expressionOrLegacy(saveVo.getLowerExpression(), saveVo.getLowerValue());
        if (source == null) {
            return;
        }
        TechRiskRangeBoundExpression parsed = TechRiskRangeBoundExpression.parse(source);
        rule.lowerExpression = parsed.getNormalizedExpression();
        rule.lowerValue = parsed.isConstant() ? parsed.getConstantValue() : null;
    }

    private static void applyUpperBound(TechRiskScoreRule rule, TechRiskScoreRuleSaveVo saveVo) {
        String source = expressionOrLegacy(saveVo.getUpperExpression(), saveVo.getUpperValue());
        if (source == null) {
            return;
        }
        TechRiskRangeBoundExpression parsed = TechRiskRangeBoundExpression.parse(source);
        rule.upperExpression = parsed.getNormalizedExpression();
        rule.upperValue = parsed.isConstant() ? parsed.getConstantValue() : null;
    }

    private static String expressionOrLegacy(String expression, BigDecimal legacyValue) {
        if (expression != null && !expression.trim().isEmpty()) {
            return expression;
        }
        return legacyValue == null ? null : display(legacyValue);
    }

    public String getEffectiveLowerExpression() {
        return effectiveExpression(lowerExpression, lowerValue);
    }

    public String getEffectiveUpperExpression() {
        return effectiveExpression(upperExpression, upperValue);
    }

    private static String effectiveExpression(String expression, BigDecimal legacyValue) {
        if (expression != null && !expression.trim().isEmpty()) {
            return expression;
        }
        return legacyValue == null ? null : display(legacyValue);
    }

    private static String display(BigDecimal value) {
        BigDecimal stripped = value.stripTrailingZeros();
        return (stripped.scale() < 0 ? stripped.setScale(0) : stripped).toPlainString();
    }

    /**
     * 校验当前规则的必填字段、范围顺序和得分。
     *
     * @throws IllegalArgumentException 配置不符合评分规则约束时抛出
     */
    public void validateConfiguration() {
        // 第一步：校验所有规则共用的类型和得分约束。
        Assert.hasText(ruleType, "规则类型不能为空");
        Assert.notNull(scoreValue, "规则得分不能为空");
        Assert.isTrue(scoreValue.compareTo(BigDecimal.ZERO) >= 0
            && scoreValue.compareTo(new BigDecimal("100")) <= 0, "规则得分必须在0至100之间");
        if ("RANGE".equals(ruleType)) {
            TechRiskRangeBoundExpression lower = parseOptional(getEffectiveLowerExpression());
            TechRiskRangeBoundExpression upper = parseOptional(getEffectiveUpperExpression());
            // 第二步：空下限和空上限分别表示负无穷和正无穷，无穷端不可包含。
            Assert.isTrue(lower != null || !"1".equals(lowerInclusive), "负无穷边界必须选择不包含");
            Assert.isTrue(upper != null || !"1".equals(upperInclusive), "正无穷边界必须选择不包含");
            Assert.isTrue(lower == null || upper == null || !lower.isConstant() || !upper.isConstant()
                || lower.getConstantValue().compareTo(upper.getConstantValue()) < 0, "范围下限必须小于上限");
        } else {
            // 第二步：离散规则校验比较方式以及非空操作所需的匹配值。
            Assert.hasText(operatorCode, "比较方式不能为空");
            boolean optionalValue = "IS_NULL".equals(operatorCode) || "NOT_NULL".equals(operatorCode);
            Assert.isTrue(optionalValue || matchValue != null && !matchValue.trim().isEmpty(), "匹配值不能为空");
        }
    }

    private static TechRiskRangeBoundExpression parseOptional(String expression) {
        return expression == null || expression.trim().isEmpty()
                ? null : TechRiskRangeBoundExpression.parse(expression);
    }

}
