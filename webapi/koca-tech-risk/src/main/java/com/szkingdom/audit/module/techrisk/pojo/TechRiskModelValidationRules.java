/*
 * <p>文件名称: TechRiskModelValidationRules.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskValidationIssueVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskValidationResultVo;

import java.math.BigDecimal;
import java.util.*;

/** 模型草稿评分规则的领域校验器。 */
public final class TechRiskModelValidationRules {
    /** 工具类不允许实例化。 */
    private TechRiskModelValidationRules() {
    }

    /** 返回草稿配置的全部错误信息。 */
    public static List<String> validate(List<TechRiskModelMetric> metrics) {
        List<String> errors = new ArrayList<>();
        if (metrics == null || metrics.isEmpty()) {
            errors.add("请至少选择一个指标");
            return errors;
        }
        for (TechRiskModelMetric metric : metrics) {
            try {
                metric.validateConfiguration();
                validateRules(metric, errors);
            } catch (IllegalArgumentException exception) {
                errors.add(exception.getMessage());
            }
        }
        return errors;
    }

    /**
     * 校验完整模型草稿并返回稳定错误码。
     *
     * @param modelName 模型名称
     * @param domainId 所属领域
     * @param timeStrategyId 时间策略
     * @param ratingStandardId 评级标准
     * @param metrics 指标快照
     * @return 强类型校验结果
     */
    public static TechRiskValidationResultVo validateDraft(String modelName, String domainId,
        String timeStrategyId, String ratingStandardId, List<TechRiskModelMetric> metrics) {
        // 第一步：校验模型级必填配置。
        TechRiskValidationResultVo result = new TechRiskValidationResultVo();
        addRequired(result, modelName, "MODEL_NAME", "模型名称不能为空", "modelName");
        addRequired(result, domainId, "MODEL_DOMAIN", "所属领域不能为空", "domainId");
        addRequired(result, timeStrategyId, "TIME_STRATEGY", "时间策略不能为空", "timeStrategyId");
        // 评级标准允许选择“不评级”，因此空值不是错误。
        if (metrics == null || metrics.isEmpty()) {
            addError(result, "METRIC_EMPTY", "请至少选择一个指标", "metrics");
            result.setValid(false);
            return result;
        }
        // 第二步：逐项校验指标、空值配置和规则字段。
        for (TechRiskModelMetric metric : metrics) {
            validateMetric(metric, result);
        }
        // 第三步：模型配置不重复校验运算公式，仅汇总评分配置是否可发布。
        result.setValid(result.getErrors().isEmpty());
        return result;
    }

    /**
     * 结合服务端资源状态校验草稿评级标准。
     *
     * @param modelName 模型名称
     * @param domainId 所属领域
     * @param timeStrategyId 时间策略
     * @param ratingStandardId 评级标准
     * @param metrics 指标快照
     * @param ratingStandardExists 已选评级标准是否仍有效
     * @param obsoleteMetricCodes 当前主档已明确作废的指标编码，模型配置阶段不校验公式时保留兼容
     * @return 强类型校验结果
     */
    public static TechRiskValidationResultVo validateDraft(String modelName, String domainId,
        String timeStrategyId, String ratingStandardId, List<TechRiskModelMetric> metrics,
        boolean ratingStandardExists, Set<String> obsoleteMetricCodes) {
        // 第一步：执行不依赖外部资源的纯领域校验。
        TechRiskValidationResultVo result = validateDraft(modelName, domainId, timeStrategyId,
            ratingStandardId, metrics);
        // 第二步：仅在用户选择评级时校验其当前有效性。
        if (ratingStandardId != null && !ratingStandardId.trim().isEmpty()
            && !ratingStandardExists) {
            addError(result, "RATING_STANDARD", "所选评级标准不存在或已失效", "ratingStandardId");
        }
        // 第三步：运算公式已在指标维护阶段校验，模型配置阶段不再重复检查。
        result.setValid(result.getErrors().isEmpty());
        return result;
    }

    /** 校验单个指标配置。 */
    private static void validateMetric(TechRiskModelMetric metric, TechRiskValidationResultVo result) {
        String target = "metric:" + (metric.getMetricId() == null ? "" : metric.getMetricId());
        if (metric.isStatMetric()) {
            validateStatMetric(metric, result, target);
            return;
        }
        if (!metric.isScoreMetric()) {
            addError(result, "METRIC_USAGE_INVALID", metric.getMetricName() + "：用途不合法", target);
            return;
        }
        if (metric.isRawOnly()) {
            // 只取原始值的指标不参与评分，跳过权重、空值得分和评分规则校验（决策25）。
            return;
        }
        if (metric.getWeightValue() == null || metric.getWeightValue().compareTo(BigDecimal.ZERO) <= 0) {
            addError(result, "WEIGHT_INVALID", metric.getMetricName() + "：权重必须大于0", target);
        }
        if ("1".equals(metric.getEmptyEnabled()) && !validScore(metric.getEmptyScore())) {
            addError(result, "EMPTY_SCORE", metric.getMetricName() + "：空值得分必须在0至100之间", target);
        }
        if (metric.getRules() == null || metric.getRules().isEmpty()) {
            addError(result, "RULE_EMPTY", metric.getMetricName() + "：至少配置一条评分规则", target);
            return;
        }
        validateTypedRules(metric, result, target);
    }

    /** 校验统计页签的聚合和展示配置。 */
    private static void validateStatMetric(TechRiskModelMetric metric,
        TechRiskValidationResultVo result, String target) {
        if (metric.getStatAggType() == null || metric.getStatAggType().trim().isEmpty()) {
            addError(result, "STAT_AGG_TYPE", metric.getMetricName() + "：统计聚合方式不能为空", target);
        } else if (!Set.of("SUM", "MAX", "MIN", "MEDIAN", "MATCH_COUNT", "RATIO",
            "AVERAGE", "WEIGHTED_AVERAGE", "DISTINCT_COUNT", "UNION_DISTINCT")
            .contains(metric.getStatAggType())) {
            addError(result, "STAT_AGG_TYPE", metric.getMetricName() + "：统计聚合方式不合法", target);
        }
        if (metric.getDisplayUnit() != null && !metric.getDisplayUnit().trim().isEmpty()
            && metric.getDisplayUnit().length() > 32) {
            addError(result, "DISPLAY_UNIT", metric.getMetricName() + "：展示单位不能超过32个字符", target);
        }
        if (metric.getDecimalScale() == null || metric.getDecimalScale() < 0
            || metric.getDecimalScale() > 8) {
            addError(result, "DECIMAL_SCALE", metric.getMetricName() + "：展示小数位必须在0至8之间", target);
        }
    }

    /** 校验规则必填项、顺序、连续性和重复性。 */
    private static void validateTypedRules(TechRiskModelMetric metric, TechRiskValidationResultVo result,
        String target) {
        List<TechRiskScoreRule> ranges = new ArrayList<>();
        Set<String> discrete = new HashSet<>();
        boolean hasDynamicRange = false;
        for (TechRiskScoreRule rule : metric.getRules()) {
            if (!validScore(rule.getScoreValue())) {
                addError(result, "SCORE_RANGE", metric.getMetricName() + "：规则得分必须在0至100之间", target);
            }
            if ("RANGE".equals(rule.getRuleType())) {
                TechRiskRangeBoundExpression lower;
                TechRiskRangeBoundExpression upper;
                try {
                    lower = parseOptional(rule.getEffectiveLowerExpression());
                    upper = parseOptional(rule.getEffectiveUpperExpression());
                } catch (IllegalArgumentException exception) {
                    addError(result, "RANGE_EXPRESSION_INVALID", metric.getMetricName() + "："
                            + exception.getMessage(), target);
                    continue;
                }
                if (lower == null && "1".equals(rule.getLowerInclusive())
                    || upper == null && "1".equals(rule.getUpperInclusive())) {
                    addError(result, "RANGE_INFINITY_INCLUSIVE",
                        metric.getMetricName() + "：无穷边界必须选择不包含", target);
                } else if (lower != null && upper != null && lower.isConstant() && upper.isConstant()
                    && lower.getConstantValue().compareTo(upper.getConstantValue()) >= 0) {
                    addError(result, "RULE_ORDER", metric.getMetricName() + "：范围下限必须小于上限", target);
                } else {
                    hasDynamicRange = hasDynamicRange || lower != null && !lower.isConstant()
                            || upper != null && !upper.isConstant();
                    ranges.add(rule);
                }
            } else if (rule.getOperatorCode() == null || rule.getOperatorCode().trim().isEmpty()) {
                addError(result, "RULE_REQUIRED", metric.getMetricName() + "：比较方式不能为空", target);
            } else {
                boolean optionalValue = "IS_NULL".equals(rule.getOperatorCode())
                    || "NOT_NULL".equals(rule.getOperatorCode());
                if (!optionalValue && (rule.getMatchValue() == null
                    || rule.getMatchValue().trim().isEmpty())) {
                    addError(result, "RULE_REQUIRED", metric.getMetricName() + "：匹配值不能为空", target);
                }
                String key = rule.getOperatorCode() + "\u0000" + rule.getMatchValue();
                if (!discrete.add(key)) {
                    addError(result, "RULE_DUPLICATE", metric.getMetricName() + "：存在重复评分规则", target);
                }
            }
        }
        validateEquivalentDynamicBoundaries(metric, ranges, result, target);
        if (!hasDynamicRange) {
            validateRangeContinuity(metric.getMetricName(), ranges, result, target);
        }
    }

    private static TechRiskRangeBoundExpression parseOptional(String expression) {
        return expression == null || expression.trim().isEmpty() ? null
                : TechRiskRangeBoundExpression.parse(expression);
    }

    /** 校验配置顺序中使用相同动态表达式的共同临界点。 */
    private static void validateEquivalentDynamicBoundaries(TechRiskModelMetric metric,
        List<TechRiskScoreRule> ranges, TechRiskValidationResultVo result, String target) {
        // 相同动态表达式无需等待运行样本即可判断临界点是否被遗漏或重复覆盖。
        for (int index = 1; index < ranges.size(); index++) {
            TechRiskScoreRule previous = ranges.get(index - 1);
            TechRiskScoreRule current = ranges.get(index);
            TechRiskRangeBoundExpression upper = parseOptional(previous.getEffectiveUpperExpression());
            TechRiskRangeBoundExpression lower = parseOptional(current.getEffectiveLowerExpression());
            if (upper == null || lower == null || upper.isConstant() || lower.isConstant()
                || !upper.getNormalizedExpression().equals(lower.getNormalizedExpression())) {
                continue;
            }
            boolean upperInclusive = "1".equals(previous.getUpperInclusive());
            boolean lowerInclusive = "1".equals(current.getLowerInclusive());
            String prefix = metric.getMetricName() + "（" + metric.getMetricCode() + "）：临界值 "
                + upper.getNormalizedExpression();
            if (upperInclusive && lowerInclusive) {
                addError(result, "RULE_OVERLAP", prefix + " 被多个评分区间重复包含", target);
            } else if (!upperInclusive && !lowerInclusive) {
                addError(result, "RULE_GAP", prefix + " 未被任何评分区间包含", target);
            }
        }
    }

    /** 校验相邻范围没有重叠或断档。 */
    private static void validateRangeContinuity(String metricName, List<TechRiskScoreRule> ranges,
        TechRiskValidationResultVo result, String target) {
        ranges.sort(TechRiskModelValidationRules::compareLowerBound);
        for (int index = 0; index < ranges.size(); index++) {
            TechRiskScoreRule current = ranges.get(index);
            if (current.getLowerValue() == null && index != 0
                || current.getUpperValue() == null && index != ranges.size() - 1) {
                addError(result, "RANGE_INFINITY_POSITION",
                    metricName + "：负无穷只能作为首条下限，正无穷只能作为末条上限", target);
            }
        }
        for (int index = 1; index < ranges.size(); index++) {
            TechRiskScoreRule previous = ranges.get(index - 1);
            TechRiskScoreRule current = ranges.get(index);
            int comparison = compareUpperToLower(previous, current);
            boolean bothInclusive = "1".equals(previous.getUpperInclusive())
                && "1".equals(current.getLowerInclusive());
            boolean bothExclusive = !"1".equals(previous.getUpperInclusive())
                && !"1".equals(current.getLowerInclusive());
            if (comparison > 0 || comparison == 0 && bothInclusive) {
                addError(result, "RULE_OVERLAP", metricName + "：评分区间存在重叠", target);
            } else if (comparison < 0 || comparison == 0 && bothExclusive) {
                addError(result, "RULE_GAP", metricName + "：评分区间存在断档", target);
            }
        }
    }

    /** 将空下限视为负无穷，对范围规则进行稳定排序。 */
    private static int compareLowerBound(TechRiskScoreRule left, TechRiskScoreRule right) {
        // 空下限始终排在所有有限下限之前。
        if (left.getLowerValue() == null) {
            return right.getLowerValue() == null ? 0 : -1;
        }
        return right.getLowerValue() == null ? 1
            : left.getLowerValue().compareTo(right.getLowerValue());
    }

    /** 比较前一区间上限与后一区间下限，并识别正负无穷。 */
    private static int compareUpperToLower(TechRiskScoreRule previous,
        TechRiskScoreRule current) {
        // 正无穷上限覆盖后续任意下限；负无穷下限也必然位于有限上限之前。
        if (previous.getUpperValue() == null || current.getLowerValue() == null) {
            return 1;
        }
        return previous.getUpperValue().compareTo(current.getLowerValue());
    }

    /** 判断得分是否处于闭区间零至一百。 */
    private static boolean validScore(BigDecimal score) {
        return score != null && score.compareTo(BigDecimal.ZERO) >= 0
            && score.compareTo(new BigDecimal("100")) <= 0;
    }

    /** 添加字符串必填错误。 */
    private static void addRequired(TechRiskValidationResultVo result, String value, String code,
        String message, String target) {
        if (value == null || value.trim().isEmpty()) {
            addError(result, code, message, target);
        }
    }

    /** 添加强类型错误项。 */
    private static void addError(TechRiskValidationResultVo result, String code, String message,
        String target) {
        result.getErrors().add(new TechRiskValidationIssueVo(code, message, "ERROR", target));
    }

    /** 校验范围连续性和离散规则重复。 */
    private static void validateRules(TechRiskModelMetric metric, List<String> errors) {
        List<TechRiskScoreRule> ranges = new ArrayList<>();
        Set<String> discrete = new HashSet<>();
        for (TechRiskScoreRule rule : metric.getRules()) {
            if ("RANGE".equals(rule.getRuleType())) {
                ranges.add(rule);
            } else {
                String key = rule.getOperatorCode() + "\u0000" + rule.getMatchValue();
                if (!discrete.add(key)) {
                    errors.add(metric.getMetricName() + "：存在重复评分规则");
                }
            }
        }
        ranges.sort(TechRiskModelValidationRules::compareLowerBound);
        for (int index = 1; index < ranges.size(); index++) {
            TechRiskScoreRule previous = ranges.get(index - 1);
            TechRiskScoreRule current = ranges.get(index);
            int comparison = compareUpperToLower(previous, current);
            boolean bothInclusive = "1".equals(previous.getUpperInclusive())
                && "1".equals(current.getLowerInclusive());
            boolean bothExclusive = !"1".equals(previous.getUpperInclusive())
                && !"1".equals(current.getLowerInclusive());
            if (comparison > 0 || comparison == 0 && bothInclusive) {
                errors.add(metric.getMetricName() + "：评分区间存在重叠");
            } else if (comparison < 0 || comparison == 0 && bothExclusive) {
                errors.add(metric.getMetricName() + "：评分区间存在断档");
            }
        }
    }
}
