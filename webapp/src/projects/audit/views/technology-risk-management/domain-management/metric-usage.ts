import type {
  TechRiskMetricSingleUsage,
  TechRiskMetricUsage,
  TechRiskMetricUsageMask,
} from "./api/metric";

export type TechRiskMetricPurpose = "SCORE" | "STAT";

export function supportsMetricUsage(
  usage: TechRiskMetricUsage,
  mask: TechRiskMetricUsageMask,
): boolean {
  return usage === mask;
}

export function selectionsToMetricUsage(
  selections: TechRiskMetricPurpose[],
): TechRiskMetricSingleUsage | undefined {
  if (selections.length !== 1) return undefined;
  return selections[0] === "SCORE" ? 1 : 2;
}

export function metricUsageSelections(usage: TechRiskMetricUsage): TechRiskMetricPurpose[] {
  const selections: TechRiskMetricPurpose[] = [];
  if (usage === 1) selections.push("SCORE");
  if (usage === 2) selections.push("STAT");
  return selections;
}

export function metricUsageText(usage: TechRiskMetricUsage): string {
  if (usage === 1) return "参与评分";
  if (usage === 2) return "参与统计";
  return "用途不合法";
}
