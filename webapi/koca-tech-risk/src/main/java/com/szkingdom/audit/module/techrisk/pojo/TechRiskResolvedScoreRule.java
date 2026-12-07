package com.szkingdom.audit.module.techrisk.pojo;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.Set;

/** 一次模型运行内已经用整批聚合值解析完成的范围规则。 */
public final class TechRiskResolvedScoreRule {
    private final TechRiskScoreRule source;
    private final BigDecimal lowerValue;
    private final BigDecimal upperValue;
    private final String description;

    private TechRiskResolvedScoreRule(TechRiskScoreRule source, BigDecimal lowerValue,
            BigDecimal upperValue, String description) {
        this.source = source;
        this.lowerValue = lowerValue;
        this.upperValue = upperValue;
        this.description = description;
    }

    public static TechRiskResolvedScoreRule resolve(TechRiskScoreRule source,
            TechRiskMetricAggregateContext context) {
        String lowerExpression = source.getEffectiveLowerExpression();
        String upperExpression = source.getEffectiveUpperExpression();
        TechRiskRangeBoundExpression lower = parseOptional(lowerExpression);
        TechRiskRangeBoundExpression upper = parseOptional(upperExpression);
        BigDecimal resolvedLower = lower == null ? null : lower.evaluate(context);
        BigDecimal resolvedUpper = upper == null ? null : upper.evaluate(context);

        Set<String> variables = new LinkedHashSet<>();
        if (lower != null) variables.addAll(lower.getReferencedVariables());
        if (upper != null) variables.addAll(upper.getReferencedVariables());
        String actualRange = range(resolvedLower, source.getLowerInclusive(), resolvedUpper,
                source.getUpperInclusive());
        String expressionValues = describeExpressions(lower, upper, context);
        String description = variables.isEmpty() ? actualRange
                : context.describeReferenced(variables) + expressionValues + "；配置范围="
                + rangeText(lowerExpression, source.getLowerInclusive(), upperExpression,
                source.getUpperInclusive()) + "；实际范围=" + actualRange;
        return new TechRiskResolvedScoreRule(source, resolvedLower, resolvedUpper, description);
    }

    public boolean matches(BigDecimal value) {
        boolean lowerMatched = lowerValue == null || value.compareTo(lowerValue) > 0
                || value.compareTo(lowerValue) == 0 && "1".equals(source.getLowerInclusive());
        boolean upperMatched = upperValue == null || value.compareTo(upperValue) < 0
                || value.compareTo(upperValue) == 0 && "1".equals(source.getUpperInclusive());
        return lowerMatched && upperMatched;
    }

    public TechRiskScoreRule getSource() { return source; }
    public BigDecimal getLowerValue() { return lowerValue; }
    public BigDecimal getUpperValue() { return upperValue; }
    public String getDescription() { return description; }

    /** 描述动态边界表达式及本批次实际求值结果，并对重复表达式去重。 */
    private static String describeExpressions(TechRiskRangeBoundExpression lower,
            TechRiskRangeBoundExpression upper, TechRiskMetricAggregateContext context) {
        Set<String> expressions = new LinkedHashSet<>();
        if (lower != null && !lower.isConstant()) expressions.add(lower.getNormalizedExpression());
        if (upper != null && !upper.isConstant()) expressions.add(upper.getNormalizedExpression());
        if (expressions.isEmpty()) return "";
        StringBuilder result = new StringBuilder();
        expressions.forEach(expression -> result.append("；").append(expression).append("=")
                .append(display(context.evaluateExpression(expression))));
        return result.toString();
    }

    private static TechRiskRangeBoundExpression parseOptional(String expression) {
        return expression == null || expression.trim().isEmpty() ? null
                : TechRiskRangeBoundExpression.parse(expression);
    }

    private static String range(BigDecimal lower, String lowerInclusive,
            BigDecimal upper, String upperInclusive) {
        return rangeText(display(lower, "-∞"), lowerInclusive, display(upper, "+∞"), upperInclusive);
    }

    private static String rangeText(String lower, String lowerInclusive,
            String upper, String upperInclusive) {
        return ("1".equals(lowerInclusive) ? "[" : "(")
                + (lower == null ? "-∞" : lower) + ","
                + (upper == null ? "+∞" : upper)
                + ("1".equals(upperInclusive) ? "]" : ")");
    }

    private static String display(BigDecimal value, String infinity) {
        if (value == null) return infinity;
        BigDecimal stripped = value.stripTrailingZeros();
        return (stripped.scale() < 0 ? stripped.setScale(0) : stripped).toPlainString();
    }

    /** 格式化已求值的有限边界，避免科学计数法和无意义尾零。 */
    private static String display(BigDecimal value) {
        return display(value, "");
    }
}
