import type { TechRiskModelMetricPurpose } from './types';

export function buildModelMetricQuery(domainId: string, usageMask: TechRiskModelMetricPurpose) {
  return { domainId, state: '1' as const, verifyStatus: 'NORMAL' as const, usageMask };
}
