import { useRootSetting } from "@szkingdom.koca/template/hooks/setting/useRootSetting";
import { httpClient } from "@szkingdom.koca/template/utils";

export type TechRiskSummaryStrategyState = "0" | "1";

export interface TechRiskSummaryStrategy {
  id: string;
  domainId?: string;
  strategyName: string;
  strategyDesc?: string;
  handlerCode: string;
  sortNo: number;
  state: TechRiskSummaryStrategyState;
  revision: number;
}

export interface TechRiskSummaryStrategyQuery {
  domainId?: string;
  keyword?: string;
  state?: TechRiskSummaryStrategyState;
}
export interface TechRiskSummaryStrategyAdd {
  domainId?: string;
  strategyName: string;
  strategyDesc?: string;
  handlerCode: string;
  sortNo: number;
  state?: TechRiskSummaryStrategyState;
}
export interface TechRiskSummaryStrategyModify extends TechRiskSummaryStrategyAdd {
  id: string;
  revision: number;
}
export interface TechRiskSummaryStrategyDelete {
  id: string;
  revision: number;
}
export interface TechRiskSummaryStrategyHandler {
  beanName: string;
  displayName: string;
  className: string;
  sortNo: number;
}

const base = `${useRootSetting().getApiPrefix.value.AUDIT_URL_PREFIX}techRisk/summaryStrategy`;
export const querySummaryStrategies = (query: TechRiskSummaryStrategyQuery = {}) =>
  httpClient.post<TechRiskSummaryStrategy[]>(`${base}/query`, query);
export const querySummaryStrategyHandlers = () =>
  httpClient.post<TechRiskSummaryStrategyHandler[]>(`${base}/queryHandlers`);
export const addSummaryStrategy = (body: TechRiskSummaryStrategyAdd) =>
  httpClient.post<string>(`${base}/add`, body);
export const modifySummaryStrategy = (body: TechRiskSummaryStrategyModify) =>
  httpClient.post<void>(`${base}/modify`, body);
export const deleteSummaryStrategy = (body: TechRiskSummaryStrategyDelete) =>
  httpClient.post<void>(`${base}/delete`, body);
