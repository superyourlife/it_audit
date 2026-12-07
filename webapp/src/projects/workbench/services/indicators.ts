import { httpClient } from "@szkingdom.koca/template/utils";
import { useRootSetting } from "@szkingdom.koca/template/hooks/setting/useRootSetting";

export interface IndustryMetric {
  modelMetricId: string;
  metricCode: string;
  metricName: string;
  categoryName: string | null;
  displayValue: string;
  displayUnit: string | null;
  resultStatus: string | null;
  errorMessage: string | null;
}

export interface IndustryIndicators {
  batchId: string | null;
  generatedAt: string | null;
  metrics: IndustryMetric[];
}

export async function queryIndustryIndicators(): Promise<IndustryIndicators | null> {
  const prefix = useRootSetting().getApiPrefix.value.AUDIT_URL_PREFIX;
  const response = await httpClient.post<IndustryIndicators>(
    `${prefix}techRisk/workbench/indicators`,
    {},
    { waiting_tip: 0 },
  );
  return response.data ?? null;
}
