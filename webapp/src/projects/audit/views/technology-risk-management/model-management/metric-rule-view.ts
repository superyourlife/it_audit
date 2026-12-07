import type { TechRiskModelMetricDraft, TechRiskScoreRuleDraft } from './types';
import { DEFAULT_SCORE_COLORS } from '../score-color';

export interface MetricGroup { name: string; children: Array<{ name: string; metrics: TechRiskModelMetricDraft[] }>; }

/** Create prototype defaults for each supported data type. */
export function buildDefaultRules(dataType: string): TechRiskScoreRuleDraft[] {
  if (dataType === 'BOOLEAN') return ['TRUE', 'FALSE'].map((matchValue, index) => ({ ruleType: 'DISCRETE', operatorCode: 'EQ', matchValue, scoreValue: index ? 0 : 100, colorValue: index ? DEFAULT_SCORE_COLORS[0] : DEFAULT_SCORE_COLORS[3], vetoFlag: false, sortNo: index + 1 }));
  if (dataType === 'NUMBER') return [{ ruleType: 'RANGE', lowerValue: 0, lowerInclusive: true, upperValue: 5, upperInclusive: false, scoreValue: 0, colorValue: DEFAULT_SCORE_COLORS[0], vetoFlag: false, sortNo: 1 }];
  return [{ ruleType: 'DISCRETE', operatorCode: 'EQ', matchValue: '', scoreValue: 0, colorValue: DEFAULT_SCORE_COLORS[0], vetoFlag: false, sortNo: 1 }];
}

/** Group selected metrics by top and child classification labels. */
export function groupSelectedMetrics(metrics: TechRiskModelMetricDraft[]): MetricGroup[] {
  const groups: MetricGroup[] = [];
  metrics.forEach((metric) => {
    const [top = '综合能力', childName = '综合指标'] = (metric.categoryName || '').split('/').map((item) => item.trim()).filter(Boolean);
    let group = groups.find((item) => item.name === top);
    if (!group) { group = { name: top, children: [] }; groups.push(group); }
    let child = group.children.find((item) => item.name === childName);
    if (!child) { child = { name: childName, metrics: [] }; group.children.push(child); }
    child.metrics.push(metric);
  });
  return groups;
}
