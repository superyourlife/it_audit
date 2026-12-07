import type {
  TechRiskStatisticsGroup,
  TechRiskStatisticsGroupObject,
  TechRiskStatisticsMetric,
  TechRiskStatisticsOrganizationMetric,
  TechRiskStatisticsStrategy,
} from "./types";

export interface TechRiskStatisticsOrganizationRow {
  objectCode: string;
  objectName: string;
  regionCode?: string;
  regionName?: string;
  metrics: TechRiskStatisticsOrganizationMetric[];
}

export function formatStatisticValue(metric: Partial<TechRiskStatisticsMetric>): string {
  // 部分机构无数据时后端会以 PARTIAL_SUCCESS 标记，但仍返回基于有效机构的汇总值；
  // 只有明确失败或没有结果值时才隐藏数值，避免可用的 SUM/计数/极值/中位数被误显示为 --。
  if (metric.resultStatus === "FAILED" || metric.resultValue == null) return "--";
  if (metric.denominatorValue === 0) return "--";
  const scale = Math.max(0, Math.min(8, metric.decimalScale ?? 2));
  const value = Number(metric.resultValue).toFixed(scale).replace(/\B(?=(\d{3})+(?!\d))/g, ",");
  return metric.displayUnit ? `${value} ${metric.displayUnit}` : value;
}

export function groupStatisticOrganizations(
  items: TechRiskStatisticsOrganizationMetric[],
): TechRiskStatisticsOrganizationRow[] {
  const rows = new Map<string, TechRiskStatisticsOrganizationRow>();
  items.forEach((item) => {
    const row = rows.get(item.objectCode) || {
      objectCode: item.objectCode,
      objectName: item.objectName,
      regionCode: item.regionCode,
      regionName: item.regionName,
      metrics: [],
    };
    row.metrics.push(item);
    rows.set(item.objectCode, row);
  });
  return [...rows.values()];
}

export interface TechRiskStatisticsSelection {
  strategyId: string;
  groupId: string;
}

/** Create a blank selector; results are always supplied by the snapshot APIs. */
export function createStatisticsSelection(): TechRiskStatisticsSelection {
  return { strategyId: "", groupId: "" };
}

/** Select the first persisted strategy and clear its dependent group selection. */
export function selectStatisticsStrategy(
  strategies: TechRiskStatisticsStrategy[],
  strategyId?: string,
): TechRiskStatisticsSelection {
  const selected =
    strategyId && strategies.some((item) => item.id === strategyId)
      ? strategyId
      : strategies[0]?.id || "";
  return { strategyId: selected, groupId: "" };
}

/** Select a persisted group belonging to the selected strategy. */
export function selectStatisticsGroup(groups: TechRiskStatisticsGroup[], groupId?: string): string {
  return groupId && groups.some((item) => item.id === groupId) ? groupId : groups[0]?.id || "";
}

/** Build a read-only snapshot query; this function intentionally has no aggregation logic. */
export function buildStatisticsSnapshotQuery(
  batchId: string,
  strategyId: string,
  groupId?: string,
): { batchId: string; strategyId: string; groupId?: string } {
  return { batchId, strategyId, ...(groupId ? { groupId } : {}) };
}

/** Group persisted member rows for display only; values are never summed or recalculated. */
export function groupStatisticsSnapshotObjects(
  items: TechRiskStatisticsGroupObject[],
): TechRiskStatisticsOrganizationRow[] {
  const rows = new Map<string, TechRiskStatisticsOrganizationRow>();
  items.forEach((item) => {
    const key = item.runObjectId || item.objectId || item.objectCode;
    const row = rows.get(key) || {
      objectCode: item.objectCode,
      objectName: item.objectName,
      regionCode: item.regionCode,
      regionName: item.regionName,
      metrics: [],
    };
    const metric: TechRiskStatisticsOrganizationMetric = {
      ...item,
      resultValue: item.resultValue ?? item.numericValue,
      resultStatus: item.resultStatus,
    };
    row.metrics.push(metric);
    rows.set(key, row);
  });
  return [...rows.values()];
}
