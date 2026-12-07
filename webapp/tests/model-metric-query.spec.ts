import { buildModelMetricQuery } from '../src/projects/audit/views/technology-risk-management/model-management/metric-query';

test.each([1, 2] as const)('模型配置指标目录请求按用途查询：%s', (usageMask) => {
  expect(buildModelMetricQuery('domain-1', usageMask)).toEqual({
    domainId: 'domain-1', state: '1', verifyStatus: 'NORMAL', usageMask,
  });
});
