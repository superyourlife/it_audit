import { useRootSetting } from "@szkingdom.koca/template/hooks/setting/useRootSetting";
import { httpClient } from "@szkingdom.koca/template/utils";

import type { TechRiskState } from "./metric";

export type TechRiskTimeStrategyType = "FIXED" | "DYNAMIC";
export type TechRiskTimeStrategyFixedMode = "RANGE" | "POINT";

export interface TechRiskTimeStrategy {
  id: string;
  domainId: string;
  strategyName: string;
  strategyType: TechRiskTimeStrategyType;
  strategyDesc?: string;
  fixedMode?: TechRiskTimeStrategyFixedMode;
  startTime?: string;
  endTime?: string;
  timePoint?: string;
  handlerCode?: string;
  sortNo: number;
  isDefault: boolean;
  state: TechRiskState;
  revision: number;
}

export interface TechRiskTimeStrategyQuery {
  domainId?: string;
  keyword?: string;
  state?: TechRiskState;
}

export interface TechRiskTimeStrategyAdd {
  domainId: string;
  strategyName: string;
  strategyType: TechRiskTimeStrategyType;
  strategyDesc?: string;
  fixedMode?: TechRiskTimeStrategyFixedMode;
  startTime?: string;
  endTime?: string;
  timePoint?: string;
  handlerCode?: string;
  sortNo: number;
  state?: TechRiskState;
}

export interface TechRiskTimeStrategyModify extends TechRiskTimeStrategyAdd {
  id: string;
  revision: number;
}

export interface TechRiskTimeStrategyDelete {
  id: string;
  revision: number;
}

export interface TechRiskTimeStrategyHandler {
  beanName: string;
  displayName: string;
  className: string;
  sortNo: number;
}

const timeStrategyBase = `${
  useRootSetting().getApiPrefix.value.AUDIT_URL_PREFIX
}techRisk/timeStrategy`;

export const queryTimeStrategies = (query: TechRiskTimeStrategyQuery = {}) =>
  httpClient.post<TechRiskTimeStrategy[]>(`${timeStrategyBase}/query`, query);

export const queryTimeStrategyHandlers = () =>
  httpClient.post<TechRiskTimeStrategyHandler[]>(`${timeStrategyBase}/queryHandlers`);

export const addTimeStrategy = (body: TechRiskTimeStrategyAdd) =>
  httpClient.post<string>(`${timeStrategyBase}/add`, body);

export const modifyTimeStrategy = (body: TechRiskTimeStrategyModify) =>
  httpClient.post<void>(`${timeStrategyBase}/modify`, body);

export const setDefaultTimeStrategy = (id: string) =>
  httpClient.post<void>(`${timeStrategyBase}/setDefault`, { id });

export const deleteTimeStrategy = (body: TechRiskTimeStrategyDelete) =>
  httpClient.post<void>(`${timeStrategyBase}/delete`, body);
