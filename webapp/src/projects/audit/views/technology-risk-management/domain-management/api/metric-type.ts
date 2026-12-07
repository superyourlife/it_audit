import { useRootSetting } from "@szkingdom.koca/template/hooks/setting/useRootSetting";
import { httpClient } from "@szkingdom.koca/template/utils";

import type { TechRiskMetricSingleUsage, TechRiskState } from "./metric";

export interface TechRiskMetricType {
  id: string;
  domainId: string;
  parentId?: string;
  typeName: string;
  typeCode: string;
  typeUsage: TechRiskMetricSingleUsage;
  sortNo?: number;
  state: TechRiskState;
  revision: number;
  metricCount?: number;
  childCount?: number;
}

export interface TechRiskMetricTypeQuery {
  domainId?: string;
  typeUsage: TechRiskMetricSingleUsage;
  parentId?: string;
  keyword?: string;
  state?: TechRiskState;
}

export interface TechRiskMetricTypeAdd {
  domainId: string;
  typeUsage: TechRiskMetricSingleUsage;
  parentId?: string;
  typeName: string;
  typeCode?: string;
  sortNo?: number;
  state?: TechRiskState;
}

export interface TechRiskMetricTypeModify extends TechRiskMetricTypeAdd {
  id: string;
  revision: number;
}

export interface TechRiskMetricTypeDelete {
  id: string;
  revision: number;
}

export interface TechRiskMetricTypeSortItem {
  id: string;
  revision: number;
  sortNo: number;
}

export interface TechRiskMetricTypeSort {
  domainId: string;
  typeUsage: TechRiskMetricSingleUsage;
  parentId?: string;
  items: TechRiskMetricTypeSortItem[];
}

const metricTypeBase = `${useRootSetting().getApiPrefix.value.AUDIT_URL_PREFIX}techRisk/metricType`;

export const queryMetricTypes = (query: TechRiskMetricTypeQuery) =>
  httpClient.post<TechRiskMetricType[]>(`${metricTypeBase}/query`, query);

export const addMetricType = (body: TechRiskMetricTypeAdd) =>
  httpClient.post<string>(`${metricTypeBase}/add`, body);

export const modifyMetricType = (body: TechRiskMetricTypeModify) =>
  httpClient.post<void>(`${metricTypeBase}/modify`, body);

export const sortMetricTypes = (body: TechRiskMetricTypeSort) =>
  httpClient.post<void>(`${metricTypeBase}/sort`, body);

export const deleteMetricType = (body: TechRiskMetricTypeDelete) =>
  httpClient.post<void>(`${metricTypeBase}/delete`, body);
