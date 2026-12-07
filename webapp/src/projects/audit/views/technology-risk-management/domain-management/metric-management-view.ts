import type { TechRiskMetricUsageMask } from "./api/metric";

interface MetricTypeNode {
  id: string;
  parentId?: string;
  typeName: string;
  sortNo?: number;
}

export const ALL_METRIC_TYPES_TREE_ID = "__all_metric_types__";

export interface MetricTypeTreeNode {
  id: string;
  label: string;
  isRoot?: boolean;
  metricType?: MetricTypeNode;
  children?: MetricTypeTreeNode[];
}

export interface SortableMetricType {
  id: string;
  parentId?: string;
  revision: number;
}

export type MetricTypeDropType = "before" | "after" | "inner";

export interface MetricTypeSortItem {
  id: string;
  revision: number;
  sortNo: number;
}

export interface VisibleMetricTypeRow extends MetricTypeNode {
  depth: number;
  childCount: number;
}

interface MetricListItem {
  id: string;
  typeId: string;
  metricName: string;
  metricCode: string;
  state: string;
  verifyStatus: "PENDING" | "NORMAL";
}

export interface MetricListFilter {
  typeIds?: string[];
  keyword?: string;
  status?: "NORMAL" | "PENDING" | "OBSOLETE";
  page: number;
  pageSize: number;
}

export interface MetricPage<T> {
  items: T[];
  total: number;
  page: number;
  pageSize: number;
  totalPages: number;
}

export interface MetricPageQueryInput {
  domainId: string;
  typeIds?: string[];
  keyword?: string;
  status?: "NORMAL" | "PENDING" | "OBSOLETE";
  usageMask?: TechRiskMetricUsageMask;
  pageNum: number;
  pageSize: number;
}

export function buildMetricCandidateQuery(domainId: string, keyword: string, usageMask: 1 | 2 = 1) {
  return {
    domainId,
    keyword: keyword.trim() || undefined,
    state: "1" as const,
    usageMask,
    pageNum: 1,
    pageSize: 10,
  };
}

export function buildMetricPageQuery(input: MetricPageQueryInput) {
  const verifyStatus = input.status === "NORMAL" || input.status === "PENDING"
    ? input.status
    : undefined;
  return {
    domainId: input.domainId,
    typeIds: input.typeIds,
    keyword: input.keyword?.trim() || undefined,
    state: input.status === "OBSOLETE" ? "0" as const : verifyStatus ? "1" as const : undefined,
    verifyStatus,
    ...(input.usageMask === undefined ? {} : { usageMask: input.usageMask }),
    pageNum: input.pageNum,
    pageSize: input.pageSize,
  };
}

/** 判断请求失败是否来自指标 revision 乐观锁冲突。 */
export function isMetricRevisionConflict(error: unknown): boolean {
  const message = "指标已被其他用户修改，请刷新后重试";
  if (String(error).includes(message)) return true;
  try {
    return JSON.stringify(error).includes(message);
  } catch {
    return false;
  }
}

export function buildVisibleMetricTypeRows(
  metricTypes: MetricTypeNode[],
  expandedIds: string[],
  parentId = "",
  depth = 0,
): VisibleMetricTypeRow[] {
  return metricTypes
    .filter((item) => (item.parentId || "") === parentId)
    .sort((left, right) => (left.sortNo || 0) - (right.sortNo || 0))
    .flatMap((item) => {
      const childCount = metricTypes.filter((child) => child.parentId === item.id).length;
      const row: VisibleMetricTypeRow = { ...item, depth, childCount };
      const children = expandedIds.includes(item.id)
        ? buildVisibleMetricTypeRows(metricTypes, expandedIds, item.id, depth + 1)
        : [];
      return [row, ...children];
    });
}

export function buildMetricTypeTreeNodes(metricTypes: MetricTypeNode[]): MetricTypeTreeNode[] {
  const buildChildren = (parentId = ""): MetricTypeTreeNode[] =>
    metricTypes
      .filter((item) => (item.parentId || "") === parentId)
      .sort((left, right) => (left.sortNo || 0) - (right.sortNo || 0))
      .map((metricType) => {
        const children = buildChildren(metricType.id);
        return {
          id: metricType.id,
          label: metricType.typeName,
          metricType,
          ...(children.length > 0 ? { children } : {}),
        };
      });

  return [
    {
      id: ALL_METRIC_TYPES_TREE_ID,
      label: "全部分类",
      isRoot: true,
      children: buildChildren(),
    },
  ];
}

export function canDropMetricTypeAtSameLevel(
  draggingType: Pick<SortableMetricType, "parentId">,
  dropType: Pick<SortableMetricType, "parentId">,
  position: MetricTypeDropType,
): boolean {
  const normalizeParentId = (parentId?: string): string => parentId?.trim() || "";
  return position !== "inner"
    && normalizeParentId(draggingType.parentId) === normalizeParentId(dropType.parentId);
}

export function buildMetricTypeSortItems(types: SortableMetricType[]): MetricTypeSortItem[] {
  return types.map((metricType, index) => ({
    id: metricType.id,
    revision: metricType.revision,
    sortNo: index + 1,
  }));
}

export function getMetricTypeScopeIds(metricTypes: MetricTypeNode[], typeId: string): string[] {
  const result = [typeId];
  let pending = [typeId];

  while (pending.length > 0) {
    const childIds = metricTypes
      .filter((item) => pending.includes(item.parentId || ""))
      .map((item) => item.id)
      .filter((id) => !result.includes(id));
    result.push(...childIds);
    pending = childIds;
  }

  return result;
}

export function filterAndPaginateMetrics<T extends MetricListItem>(
  metrics: T[],
  filter: MetricListFilter,
): MetricPage<T> {
  const keyword = (filter.keyword || "").trim().toLowerCase();
  const filtered = metrics.filter((item) => {
    const typeMatches = !filter.typeIds || filter.typeIds.includes(item.typeId);
    const stateMatches = !filter.status
      || (filter.status === "OBSOLETE" && item.state === "0")
      || (filter.status !== "OBSOLETE" && item.state === "1"
        && item.verifyStatus === filter.status);
    const keywordMatches =
      !keyword ||
      item.metricName.toLowerCase().includes(keyword) ||
      item.metricCode.toLowerCase().includes(keyword);
    return typeMatches && stateMatches && keywordMatches;
  });
  const pageSize = Math.max(1, filter.pageSize);
  const totalPages = Math.max(1, Math.ceil(filtered.length / pageSize));
  const page = Math.min(Math.max(1, filter.page), totalPages);

  return {
    items: filtered.slice((page - 1) * pageSize, page * pageSize),
    total: filtered.length,
    page,
    pageSize,
    totalPages,
  };
}
