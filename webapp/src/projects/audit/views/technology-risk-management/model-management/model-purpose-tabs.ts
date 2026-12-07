import type { TechRiskModelMetricDraft } from './types';
import { buildDefaultRules } from './metric-rule-view';

type MetricMaster = Pick<TechRiskModelMetricDraft, 'metricId' | 'metricCode' | 'metricName' | 'dataType'> & Partial<Omit<TechRiskModelMetricDraft, 'metricUsage' | 'rules'>>;

export function splitMetricsByPurpose(metrics: TechRiskModelMetricDraft[]): { scoreMetrics: TechRiskModelMetricDraft[]; statMetrics: TechRiskModelMetricDraft[] } {
  return {
    scoreMetrics: metrics.filter((metric) => metric.metricUsage === 1),
    statMetrics: metrics.filter((metric) => metric.metricUsage === 2),
  };
}

export function mergePurposeMetrics(scoreMetrics: TechRiskModelMetricDraft[], statMetrics: TechRiskModelMetricDraft[]): TechRiskModelMetricDraft[] {
  return [...scoreMetrics, ...statMetrics];
}

export function nextStatSortNo(metrics: TechRiskModelMetricDraft[]): number {
  return metrics.reduce((maximum, metric) => Math.max(maximum, Number(metric.statSortNo) || 0), 0) + 1;
}

export function createScoreMetric(master: MetricMaster): TechRiskModelMetricDraft {
  return { ...master, metricUsage: 1, weightValue: 10, sortNo: 0, emptyEnabled: true, emptyScore: 0, emptyVeto: false, rules: buildDefaultRules(master.dataType) };
}

export function createStatMetric(master: MetricMaster, statSortNo = 1): TechRiskModelMetricDraft {
  return { ...master, metricUsage: 2, statAggType: 'SUM', displayUnit: '', decimalScale: 2, statSortNo, rules: [] };
}
