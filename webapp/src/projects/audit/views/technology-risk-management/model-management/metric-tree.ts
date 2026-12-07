import type { TechRiskModelMetricDraft } from './types';

export interface MetricTreeType { id: string; parentId?: string; typeName: string; sortNo?: number; }
export interface MetricTreeNode { id: string; label: string; kind: 'type' | 'metric'; code?: string; metric?: TechRiskModelMetricDraft; children: MetricTreeNode[]; }

/** Build the prototype hierarchy from metric classifications and metric leaves. */
export function buildMetricTree(types: MetricTreeType[], metrics: Array<TechRiskModelMetricDraft & { typeId?: string; typeName?: string }>): MetricTreeNode[] {
  const sortedTypes = (items: MetricTreeType[]): MetricTreeType[] => [...items].sort((left, right) => (left.sortNo ?? 0) - (right.sortNo ?? 0));
  const buildType = (type: MetricTreeType): MetricTreeNode | undefined => {
    const children = sortedTypes(types.filter((child) => child.parentId === type.id))
      .map(buildType)
      .filter((node): node is MetricTreeNode => Boolean(node))
      .concat(
        metrics
          .filter((metric) => metric.typeId === type.id || (!metric.typeId && metric.typeName === type.typeName))
          .map((metric) => ({ id: `metric:${metric.metricId}`, label: metric.metricName, code: metric.metricCode, kind: 'metric' as const, metric, children: [] })),
      );
    return children.length ? { id: type.id, label: type.typeName, kind: 'type', children } : undefined;
  };
  return sortedTypes(types.filter((type) => !type.parentId))
    .map(buildType)
    .filter((node): node is MetricTreeNode => Boolean(node));
}

/** Flatten metric leaves in the same recursive order rendered by the classification tree. */
export function flattenMetricTree(nodes: MetricTreeNode[]): TechRiskModelMetricDraft[] {
  return nodes.flatMap((node) => node.metric ? [node.metric] : flattenMetricTree(node.children));
}

/** Filter metric leaves while retaining every matching ancestor. */
export function filterMetricTree(nodes: MetricTreeNode[], keyword: string): MetricTreeNode[] {
  const value = keyword.trim().toLowerCase();
  if (!value) return nodes;
  return nodes.flatMap((node) => {
    const children = filterMetricTree(node.children, value);
    const matches = node.label.toLowerCase().includes(value) || node.code?.toLowerCase().includes(value);
    return matches || children.length ? [{ ...node, children: matches ? node.children : children }] : [];
  });
}
