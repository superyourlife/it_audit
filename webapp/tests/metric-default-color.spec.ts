import { buildDefaultRules } from '../src/projects/audit/views/technology-risk-management/model-management/metric-rule-view';

test('新增指标的默认评分颜色为浅红色背景，而不是深红色', () => {
  expect(buildDefaultRules('NUMBER')[0].colorValue).toBe('#ffeceb');
});
