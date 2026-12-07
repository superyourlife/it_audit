import { useRootSetting } from "@szkingdom.koca/template/hooks/setting/useRootSetting";
import { httpClient } from "@szkingdom.koca/template/utils";

import type { TechRiskState } from "./metric";

export interface TechRiskScene {
  id: string;
  domainId: string;
  sceneName: string;
  sceneDesc?: string;
  state: TechRiskState;
  revision: number;
  objectCount?: number;
}

export interface TechRiskSceneObject {
  id: string;
  objectName: string;
  objectCode: string;
  categoryId: string;
  categoryName?: string;
}

export interface TechRiskSceneQuery {
  domainId?: string;
  keyword?: string;
  state?: TechRiskState;
}

export interface TechRiskSceneAdd {
  domainId: string;
  sceneName: string;
  sceneDesc?: string;
  objectIds: string[];
  state?: TechRiskState;
}

export interface TechRiskSceneModify extends TechRiskSceneAdd {
  id: string;
  revision: number;
}

export interface TechRiskSceneDelete {
  id: string;
  revision: number;
}

const sceneBase = `${useRootSetting().getApiPrefix.value.AUDIT_URL_PREFIX}techRisk/scene`;

export const queryScenes = (query: TechRiskSceneQuery = {}) =>
  httpClient.post<TechRiskScene[]>(`${sceneBase}/query`, query);

export const querySceneObjects = (id: string) =>
  httpClient.post<TechRiskSceneObject[]>(`${sceneBase}/queryObjects`, { id });

export const addScene = (body: TechRiskSceneAdd) =>
  httpClient.post<string>(`${sceneBase}/add`, body);

export const modifyScene = (body: TechRiskSceneModify) =>
  httpClient.post<void>(`${sceneBase}/modify`, body);

export const deleteScene = (body: TechRiskSceneDelete) =>
  httpClient.post<void>(`${sceneBase}/delete`, body);
