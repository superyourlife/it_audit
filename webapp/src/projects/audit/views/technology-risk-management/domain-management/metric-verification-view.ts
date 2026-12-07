import type {
  TechRiskMetricBatchDataTestItemResult,
  TechRiskMetricImpact,
  TechRiskMetricVerifyStatus,
  TechRiskState,
} from "./api/metric";

export interface MetricPurposeView {
  purpose: "SCORE" | "STAT";
  label: string;
  handlerCode?: string;
  rawValue?: string;
  detail: string;
  success: boolean;
  errorMessage?: string;
}

export interface MetricDataTestRow {
  metricId: string;
  metricCode: string;
  metricName: string;
  state: TechRiskState;
  verifyStatus: TechRiskMetricVerifyStatus;
  revision: number;
  rawValue?: string;
  valueDescription?: string;
  success?: boolean;
  errorMessage?: string;
  purposeResults?: import("./api/metric").TechRiskMetricDataTestPurposeResult[];
}

export function buildMetricDataTestRows(
  metrics: Array<{
    id: string;
    metricCode: string;
    metricName: string;
    state: TechRiskState;
    verifyStatus: TechRiskMetricVerifyStatus;
    revision: number;
  }>,
): MetricDataTestRow[] {
  return metrics.map((metric) => ({
    metricId: metric.id,
    metricCode: metric.metricCode,
    metricName: metric.metricName,
    state: metric.state,
    verifyStatus: metric.verifyStatus,
    revision: metric.revision,
    rawValue: undefined,
    valueDescription: undefined,
    success: undefined,
    errorMessage: undefined,
  }));
}

export function mergeMetricDataTestResults(
  rows: MetricDataTestRow[],
  results: TechRiskMetricBatchDataTestItemResult[],
): MetricDataTestRow[] {
  const resultMap = new Map(results.map((item) => [item.metricId, item]));
  return rows.map((row) => {
    const result = resultMap.get(row.metricId);
    return result ? { ...row, ...result, state: row.state } : row;
  });
}

export function metricStatus(metric: {
  state: TechRiskState;
  verifyStatus: TechRiskMetricVerifyStatus;
}): { text: string; tagType: "success" | "warning" | "danger" } {
  if (metric.state === "0") return { text: "已作废", tagType: "danger" };
  if (metric.verifyStatus === "PENDING") return { text: "待验证", tagType: "warning" };
  return { text: "正常", tagType: "success" };
}

export function buildMetricImpactMessage(impacts: TechRiskMetricImpact[]): string {
  const groups = new Map<string, { title: string; metrics: string[] }>();
  impacts.forEach((impact) => {
    const key = `${impact.modelId}\u0000${impact.versionId}`;
    const group = groups.get(key) || {
      title: `${impact.modelName}（${impact.versionNo}）`,
      metrics: [],
    };
    if (!group.metrics.includes(impact.metricName)) group.metrics.push(impact.metricName);
    groups.set(key, group);
  });
  return [...groups.values()]
    .map((group) => `${group.title}：${group.metrics.join("、")}`)
    .join("\n");
}

export function canRunMetricDataTest(objectId?: string, timeStrategyId?: string): boolean {
  return Boolean(objectId?.trim() && timeStrategyId?.trim());
}

export function buildMetricPurposeViews(
  purposes: Array<{
    purpose: "SCORE" | "STAT";
    handlerCode?: string;
    rawValue?: string;
    valueDescription?: string;
      measureType?: "NUMBER" | "MATCH" | "RATIO" | "AVERAGE" | "DISTINCT_SET";
    numericValue?: string | number;
    matchedFlag?: boolean;
    numeratorValue?: string | number;
    denominatorValue?: string | number;
    success: boolean;
    errorMessage?: string;
  }>,
): MetricPurposeView[] {
  return purposes.map((purpose) => ({
    purpose: purpose.purpose,
    label: purpose.purpose === "SCORE" ? "评分取值" : "统计取值",
    handlerCode: purpose.handlerCode,
    rawValue: purpose.rawValue,
    detail:
      purpose.purpose === "STAT"
        ? [
            purpose.measureType,
            purpose.numericValue !== undefined ? `数值：${purpose.numericValue}` : "",
            purpose.matchedFlag !== undefined ? `匹配：${purpose.matchedFlag ? "是" : "否"}` : "",
            purpose.numeratorValue !== undefined || purpose.denominatorValue !== undefined
              ? `分子/分母：${purpose.numeratorValue ?? "--"} / ${purpose.denominatorValue ?? "--"}`
              : "",
          ]
            .filter(Boolean)
            .join(" · ")
        : purpose.valueDescription || "",
    success: purpose.success,
    errorMessage: purpose.errorMessage,
  }));
}
