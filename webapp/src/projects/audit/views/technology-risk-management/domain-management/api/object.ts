import { useRootSetting } from "@szkingdom.koca/template/hooks/setting/useRootSetting";
import { httpClient } from "@szkingdom.koca/template/utils";

import type { TechRiskState } from "./metric";

export type TechRiskObjectSourceType = "MANUAL" | "SYNC";

export interface TechRiskObject {
  id: string;
  domainId: string;
  categoryId: string;
  categoryName?: string;
  objectName: string;
  objectCode: string;
  sourceType: TechRiskObjectSourceType;
  sourceId?: string;
  objectDesc?: string;
  gmtCreated?: string;
  gmtModified?: string;
  state: TechRiskState;
  revision: number;
}

export interface TechRiskObjectQuery {
  domainId?: string;
  categoryId?: string;
  keyword?: string;
  state?: TechRiskState;
}

export interface TechRiskObjectPageQuery extends TechRiskObjectQuery {
  categoryIds?: string[];
  objectIds?: string[];
  sceneSelected?: boolean;
  sourceType?: TechRiskObjectSourceType;
  pageNum: number;
  pageSize: number;
}

export interface TechRiskObjectAdd {
  domainId: string;
  categoryId: string;
  objectName: string;
  objectCode: string;
  sourceType: TechRiskObjectSourceType;
  sourceId?: string;
  objectDesc?: string;
  state?: TechRiskState;
}

export interface TechRiskObjectModify extends TechRiskObjectAdd {
  id: string;
  revision: number;
}

export interface TechRiskObjectDelete {
  id: string;
  revision: number;
}

export interface TechRiskObjectSync {
  domainId: string;
  handlerCode: string;
}

export interface TechRiskObjectSyncHandler {
  beanName: string;
  displayName: string;
  sortNo: number;
}

export interface TechRiskObjectSyncResult {
  addedCount: number;
  updatedCount: number;
  invalidatedCount: number;
}

const objectBase = `${useRootSetting().getApiPrefix.value.AUDIT_URL_PREFIX}techRisk/object`;

export const queryObjects = (query: TechRiskObjectQuery = {}) =>
  httpClient.post<TechRiskObject[]>(`${objectBase}/query`, query);

export const queryObjectPage = (query: TechRiskObjectPageQuery) =>
  httpClient.post<TechRiskObject[]>(`${objectBase}/queryPage`, query);

export const addObject = (body: TechRiskObjectAdd) =>
  httpClient.post<string>(`${objectBase}/add`, body);

export const modifyObject = (body: TechRiskObjectModify) =>
  httpClient.post<void>(`${objectBase}/modify`, body);

export const deleteObject = (body: TechRiskObjectDelete) =>
  httpClient.post<void>(`${objectBase}/delete`, body);

export const syncObjects = (body: TechRiskObjectSync) =>
  httpClient.post<TechRiskObjectSyncResult>(`${objectBase}/sync`, body);

export const querySyncHandlers = (domainId: string) =>
  httpClient.post<TechRiskObjectSyncHandler[]>(`${objectBase}/querySyncHandlers`, { id: domainId });
