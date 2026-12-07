export type RunObjectVetoFilter = boolean | '';

export interface RunObjectFilters {
  keyword: string;
  vetoFlag: RunObjectVetoFilter;
  ratings: string[];
}

export interface RunObjectPageQuery {
  batchId: string;
  keyword?: string;
  vetoFlag?: boolean;
  ratings?: string[];
  pageNum: number;
  pageSize: number;
}

export interface RunSummaryGroupObjectQuery {
  batchId: string;
  strategyId: string;
  groupId: string;
}

/** Build a query for persisted group members; it never carries current scene/region filters. */
export function buildRunSummaryGroupObjectQuery(
  batchId: string, strategyId: string, groupId: string,
): RunSummaryGroupObjectQuery {
  return { batchId, strategyId, groupId };
}

export function snapshotRunObjectFilters(filters: RunObjectFilters): RunObjectFilters {
  return { keyword: filters.keyword, vetoFlag: filters.vetoFlag, ratings: [...filters.ratings] };
}

export function createLatestRequestGuard(): { begin: () => number; isLatest: (token: number) => boolean } {
  let latest = 0;
  return {
    begin: () => ++latest,
    isLatest: (token: number) => token === latest,
  };
}

export function buildRunObjectPageQuery(
  batchId: string,
  filters: RunObjectFilters,
  pageNum: number,
  pageSize: number,
): RunObjectPageQuery {
  const keyword = filters.keyword.trim();
  return {
    batchId,
    ...(keyword ? { keyword } : {}),
    ...(filters.vetoFlag === '' ? {} : { vetoFlag: filters.vetoFlag }),
    ...(filters.ratings.length ? { ratings: [...filters.ratings] } : {}),
    pageNum,
    pageSize,
  };
}

export function runObjectRank(pageNum: number, pageSize: number, index: number): number {
  return (pageNum - 1) * pageSize + index + 1;
}
