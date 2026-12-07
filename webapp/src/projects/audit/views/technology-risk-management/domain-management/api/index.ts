import { httpClient } from "@szkingdom.koca/template/utils";
import { useRootSetting } from "@szkingdom.koca/template/hooks/setting/useRootSetting";

export interface TechRiskDomain {
  id: string;
  domainName: string;
  domainCode: string;
  domainDesc?: string;
  defaultTimeStrategyId?: string;
  state: "0" | "1";
  revision: number;
  objectCount?: number;
  metricCount?: number;
  scoreMetricCount?: number;
  statMetricCount?: number;
  strategyCount?: number;
  ratingCount?: number;
  sceneCount?: number;
  modelCount?: number;
}

export interface TechRiskDomainQuery {
  keyword?: string;
  state?: "0" | "1";
}

export interface TechRiskDomainAdd {
  domainName: string;
  domainCode: string;
  domainDesc?: string;
  state?: "0" | "1";
}

export interface TechRiskDomainModify extends TechRiskDomainAdd {
  id: string;
  defaultTimeStrategyId?: string;
  revision?: number;
}

export interface TechRiskDomainDelete {
  id: string;
  revision: number;
}

const domainBase = `${useRootSetting().getApiPrefix.value.AUDIT_URL_PREFIX}techRisk/domain`;

export const queryDomains = (query: TechRiskDomainQuery = {}) =>
  httpClient.post<TechRiskDomain[]>(`${domainBase}/query`, query);

export const addDomain = (body: TechRiskDomainAdd) =>
  httpClient.post<string>(`${domainBase}/add`, body);

export const modifyDomain = (body: TechRiskDomainModify) =>
  httpClient.post<void>(`${domainBase}/modify`, body);

export const deleteDomain = (body: TechRiskDomainDelete) =>
  httpClient.post<void>(`${domainBase}/delete`, body);
