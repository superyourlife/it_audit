import type {
  TechRiskModelDraft,
  TechRiskModelMetricDraft,
  TechRiskValidationIssue,
  TechRiskValidationResult,
} from "./types";
import {
  normalizeRangeBoundExpression,
  validateRangeBoundExpression,
} from "./range-bound-expression";

export interface ModelDraft {
  name?: string;
  domainId?: string;
  strategy?: string;
  ratingStandard?: string;
  metrics?: Array<{ code: string; weight: number; lower?: number; upper?: number; score?: number }>;
}
export interface ModelValidationResult {
  valid: boolean;
  errors: string[];
}
export function validateModelDraft(draft: ModelDraft): ModelValidationResult {
  const errors: string[] = [];
  if (!draft.name?.trim()) errors.push("模型名称不能为空");
  if (!draft.domainId) errors.push("所属领域不能为空");
  if (!draft.strategy) errors.push("数据时间策略不能为空");
  if (!draft.metrics?.length) errors.push("至少选择一个指标");
  if ((draft.metrics ?? []).some((m) => !Number.isFinite(m.weight) || m.weight <= 0))
    errors.push("指标权重必须大于0");
  if (
      (draft.metrics ?? []).some(
          (m) => m.lower !== undefined && m.upper !== undefined && m.lower >= m.upper,
      )
  )
    errors.push("范围规则下限必须小于上限");
  if ((draft.metrics ?? []).some((m) => m.score !== undefined && (m.score < 0 || m.score > 100)))
    errors.push("评分规则得分必须在0至100之间");
  return { valid: errors.length === 0, errors };
}

/** Validate the complete editable configuration before server validation. */
export function validateModelConfiguration(draft: TechRiskModelDraft): TechRiskValidationResult {
  const errors: TechRiskValidationIssue[] = [];
  const issue = (code: string, message: string, metric?: TechRiskModelMetricDraft) =>
      errors.push({
        code,
        message,
        severity: "ERROR",
        target: metric ? `metric:${metric.metricId}` : undefined,
      });
  if (!draft.modelName?.trim()) issue("MODEL_NAME_REQUIRED", "模型名称不能为空");
  if (!draft.domainId) issue("DOMAIN_REQUIRED", "所属领域不能为空");
  if (!draft.timeStrategyId) issue("TIME_STRATEGY_REQUIRED", "数据时间策略不能为空");
  if (!draft.metrics.length) issue("METRIC_REQUIRED", "至少选择一个指标");
  if (draft.metrics.some((metric) => metric.metricUsage === 2) && !draft.summaryStrategyIds?.length)
    issue("SUMMARY_STRATEGY_REQUIRED", "统计模型至少配置一个汇总策略");
  draft.metrics.forEach((metric) => {
    if (metric.metricUsage === 2) {
      validateStatMetric(metric, issue);
      return;
    }
    if (metric.metricUsage !== 1) {
      issue("METRIC_USAGE_INVALID", `${metric.metricName} 的用途不合法`, metric);
      return;
    }
    // 只取原始值的指标不参与评分，跳过权重、空值得分和评分规则校验（与后端 isRawOnly 一致）。
    if (metric.scoreMode === "RAW_ONLY") return;
    if (!Number.isFinite(Number(metric.weightValue)) || Number(metric.weightValue) <= 0)
      issue("METRIC_WEIGHT_INVALID", `${metric.metricName} 的权重必须大于 0`, metric);
    if (
        metric.emptyEnabled &&
        (!Number.isFinite(Number(metric.emptyScore)) ||
            Number(metric.emptyScore) < 0 ||
            Number(metric.emptyScore) > 100)
    )
      issue("EMPTY_SCORE_INVALID", `${metric.metricName} 的空值得分必须在 0 至 100 之间`, metric);
    if (!metric.rules.length)
      issue("RULE_REQUIRED", `${metric.metricName} 至少需要一条评分规则`, metric);
    const seen = new Set<string>();
    const validRanges: typeof metric.rules = [];
    let hasDynamicRange = false;
    metric.rules.forEach((rule) => {
      if (
          !Number.isFinite(Number(rule.scoreValue)) ||
          Number(rule.scoreValue) < 0 ||
          Number(rule.scoreValue) > 100
      )
        issue("RULE_SCORE_INVALID", `${metric.metricName} 的规则得分必须在 0 至 100 之间`, metric);
      const lowerExpression = effectiveBound(rule.lowerExpression, rule.lowerValue);
      const upperExpression = effectiveBound(rule.upperExpression, rule.upperValue);
      const lowerValidation = validateRangeBoundExpression(lowerExpression);
      const upperValidation = validateRangeBoundExpression(upperExpression);
      if (rule.ruleType === "RANGE" && !lowerValidation.valid)
        issue(
            "RANGE_EXPRESSION_INVALID",
            `${metric.metricName}（${metric.metricCode}）：下限${lowerValidation.message}`,
            metric,
        );
      else if (rule.ruleType === "RANGE" && !upperValidation.valid)
        issue(
            "RANGE_EXPRESSION_INVALID",
            `${metric.metricName}（${metric.metricCode}）：上限${upperValidation.message}`,
            metric,
        );
      else if (rule.ruleType === "RANGE" && emptyBound(lowerExpression) && rule.lowerInclusive)
        issue(
            "RANGE_INFINITY_INCLUSIVE",
            `${metric.metricName}（${metric.metricCode}）：负无穷边界必须选择不包含`,
            metric,
        );
      else if (rule.ruleType === "RANGE" && emptyBound(upperExpression) && rule.upperInclusive)
        issue(
            "RANGE_INFINITY_INCLUSIVE",
            `${metric.metricName}（${metric.metricCode}）：正无穷边界必须选择不包含`,
            metric,
        );
      else if (
          rule.ruleType === "RANGE" &&
          lowerValidation.constantValue !== undefined &&
          upperValidation.constantValue !== undefined &&
          lowerValidation.constantValue >= upperValidation.constantValue
      )
        issue(
            "RANGE_INVALID",
            `${metric.metricName}（${metric.metricCode}）：范围下限必须小于上限`,
            metric,
        );
      else if (rule.ruleType === "RANGE") {
        hasDynamicRange ||=
            (!emptyBound(lowerExpression) && lowerValidation.constantValue === undefined) ||
            (!emptyBound(upperExpression) && upperValidation.constantValue === undefined);
        validRanges.push({
          ...rule,
          lowerValue: lowerValidation.constantValue,
          upperValue: upperValidation.constantValue,
        });
      }
      if (
          rule.ruleType === "DISCRETE" &&
          !["IS_NULL", "NOT_NULL"].includes(rule.operatorCode || "") &&
          !String(rule.matchValue || "").trim()
      )
        issue("RULE_MATCH_REQUIRED", `${metric.metricName} 的固定值或匹配值不能为空`, metric);
      const key = `${rule.operatorCode || ""}:${rule.matchValue || ""}`;
      if (rule.ruleType === "DISCRETE" && rule.matchValue && seen.has(key))
        issue("RULE_DUPLICATE", `${metric.metricName} 存在重复的固定值规则`, metric);
      if (rule.ruleType === "DISCRETE" && rule.matchValue) seen.add(key);
    });
    validRanges.forEach((current, index, configured) => {
      if (!index) return;
      const previous = configured[index - 1];
      const previousUpper = normalizeDynamicBound(previous.upperExpression);
      const currentLower = normalizeDynamicBound(current.lowerExpression);
      if (!previousUpper || previousUpper !== currentLower) return;
      if (previous.upperInclusive && current.lowerInclusive)
        issue(
            "RULE_OVERLAP",
            `${metric.metricName}（${metric.metricCode}）：临界值 ${previousUpper} 被多个评分区间重复包含`,
            metric,
        );
      else if (!previous.upperInclusive && !current.lowerInclusive)
        issue(
            "RULE_GAP",
            `${metric.metricName}（${metric.metricCode}）：临界值 ${previousUpper} 未被任何评分区间包含`,
            metric,
        );
    });
    if (!hasDynamicRange)
      validRanges
          .sort((left, right) => lowerBound(left.lowerValue) - lowerBound(right.lowerValue))
          .forEach((current, index, sorted) => {
            if (emptyBound(current.lowerValue) && index !== 0)
              issue(
                  "RANGE_INFINITY_POSITION",
                  `${metric.metricName}（${metric.metricCode}）：负无穷只能作为第一条范围的下限`,
                  metric,
              );
            if (emptyBound(current.upperValue) && index !== sorted.length - 1)
              issue(
                  "RANGE_INFINITY_POSITION",
                  `${metric.metricName}（${metric.metricCode}）：正无穷只能作为最后一条范围的上限`,
                  metric,
              );
            if (!index) return;
            const previous = sorted[index - 1];
            const previousUpper = upperBound(previous.upperValue);
            const currentLower = lowerBound(current.lowerValue);
            if (
                previousUpper > currentLower ||
                (previousUpper === currentLower && previous.upperInclusive && current.lowerInclusive)
            )
              issue(
                  "RULE_OVERLAP",
                  `${metric.metricName}（${metric.metricCode}）：区间 ${previous.lowerValue}–${previous.upperValue} 与 ${current.lowerValue}–${current.upperValue} 重叠`,
                  metric,
              );
            else if (
                previousUpper < currentLower ||
                (previousUpper === currentLower && !previous.upperInclusive && !current.lowerInclusive)
            )
              issue(
                  "RULE_GAP",
                  `${metric.metricName}（${metric.metricCode}）：区间 ${previous.upperValue} 到 ${current.lowerValue} 之间存在断档`,
                  metric,
              );
          });
  });
  return { valid: errors.length === 0, errors, warnings: [] };
}

function validateStatMetric(
    metric: TechRiskModelMetricDraft,
    issue: (code: string, message: string, metric?: TechRiskModelMetricDraft) => void,
): void {
  if (
      !metric.statAggType ||
      ![
        "SUM",
        "DISTINCT_COUNT",
        "UNION_DISTINCT",
        "MAX",
        "MIN",
        "MEDIAN",
        "MATCH_COUNT",
        "RATIO",
        "AVERAGE",
        "WEIGHTED_AVERAGE",
      ].includes(metric.statAggType)
  )
    issue("STAT_AGG_REQUIRED", `${metric.metricName} 的统计方式不能为空或不合法`, metric);
  if (metric.displayUnit?.trim() && metric.displayUnit.trim().length > 32)
    issue("STAT_UNIT_REQUIRED", `${metric.metricName} 的展示单位不能超过 32 个字符`, metric);
  if (
      !Number.isInteger(metric.decimalScale) ||
      metric.decimalScale! < 0 ||
      metric.decimalScale! > 8
  )
    issue("STAT_SCALE_INVALID", `${metric.metricName} 的小数位必须为 0 至 8 的整数`, metric);
}

/** Convert an empty lower bound to negative infinity for sorting and continuity checks. */
function emptyBound(value: number | string | null | undefined): boolean {
  return value === undefined || value === null || value === "";
}
function effectiveBound(
    expression: string | null | undefined,
    legacyValue: number | string | null | undefined,
): number | string | undefined {
  return expression === null || expression === undefined || expression.trim() === ""
      ? (legacyValue ?? undefined)
      : expression;
}
function lowerBound(value: number | string | null | undefined): number {
  return emptyBound(value) ? Number.NEGATIVE_INFINITY : Number(value);
}

/** Convert an empty upper bound to positive infinity for continuity checks. */
function upperBound(value: number | string | null | undefined): number {
  return emptyBound(value) ? Number.POSITIVE_INFINITY : Number(value);
}

/** Normalize a non-constant aggregate expression for shared-boundary checks. */
function normalizeDynamicBound(value: number | string | null | undefined): string | undefined {
  if (emptyBound(value) || Number.isFinite(Number(value))) return undefined;
  try {
    return normalizeRangeBoundExpression(value);
  } catch (_error) {
    return undefined;
  }
}
