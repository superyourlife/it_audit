import { useRootSetting } from "@szkingdom.koca/template/hooks/setting/useRootSetting";
import { httpClient } from "@szkingdom.koca/template/utils";

import type { TechRiskState } from "./metric";

export interface TechRiskObjectCategory {
  id: string;
  domainId: string;
  parentId?: string;
  categoryName: string;
  categoryCode: string;
  sortNo?: number;
  state: TechRiskState;
  revision: number;
  objectCount?: number;
  childCount?: number;
}

export interface TechRiskObjectCategoryQuery {
  domainId?: string;
  parentId?: string;
  keyword?: string;
  state?: TechRiskState;
}

export interface TechRiskObjectCategoryAdd {
  domainId: string;
  parentId?: string;
  categoryName: string;
  categoryCode?: string;
  sortNo?: number;
  state?: TechRiskState;
}

export interface TechRiskObjectCategoryModify extends TechRiskObjectCategoryAdd {
  id: string;
  revision: number;
}

export interface TechRiskObjectCategoryDelete {
  id: string;
  revision: number;
}

const objectCategoryBase = `${
  useRootSetting().getApiPrefix.value.AUDIT_URL_PREFIX
}techRisk/objectCategory`;

export const queryObjectCategories = (query: TechRiskObjectCategoryQuery = {}) =>
  httpClient.post<TechRiskObjectCategory[]>(`${objectCategoryBase}/query`, query);

export const addObjectCategory = (body: TechRiskObjectCategoryAdd) =>
  httpClient.post<string>(`${objectCategoryBase}/add`, body);

export const modifyObjectCategory = (body: TechRiskObjectCategoryModify) =>
  httpClient.post<void>(`${objectCategoryBase}/modify`, body);

export const deleteObjectCategory = (body: TechRiskObjectCategoryDelete) =>
  httpClient.post<void>(`${objectCategoryBase}/delete`, body);
