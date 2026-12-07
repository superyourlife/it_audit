import type { TechRiskRunFilter, TechRiskRunPageQuery } from "./types";

export function createRunBatchPageQuery(
  filter: TechRiskRunFilter,
  pageNum: number,
  pageSize: number
): TechRiskRunPageQuery {
  return { ...filter, pageNum, pageSize };
}

export interface TechRiskStatisticsQuery {
  batchId: string;
  strategyId?: string;
  groupId?: string;
}

/** Parameters for loading persisted summary strategies for a batch. */
export function createStatisticsStrategyQuery(batchId: string): TechRiskStatisticsQuery {
  return { batchId };
}

/** Parameters for loading persisted groups under one strategy. */
export function createStatisticsGroupQuery(batchId: string, strategyId: string): TechRiskStatisticsQuery {
  return { batchId, strategyId };
}

/** Parameters for loading one persisted summary result snapshot. */
export function createStatisticsResultQuery(batchId: string, strategyId: string, groupId: string): TechRiskStatisticsQuery {
  return { batchId, strategyId, groupId };
}
