import { useRootSetting } from "@szkingdom.koca/template/hooks/setting/useRootSetting";
import { httpClient } from "@szkingdom.koca/template/utils";

import type { TechRiskState } from "./metric";

export interface TechRiskRatingSegment {
  id?: string;
  standardId?: string;
  gradeName: string;
  lowerScore?: number | null;
  lowerInclusive: boolean;
  upperScore?: number | null;
  upperInclusive: boolean;
  sortNo?: number;
  colorValue?: string;
}

export interface TechRiskRatingStandard {
  id: string;
  domainId: string;
  domainName?: string;
  standardName: string;
  standardDesc?: string;
  segments: TechRiskRatingSegment[];
  segmentCount: number;
  state: TechRiskState;
  revision: number;
}

export interface TechRiskRatingStandardQuery {
  domainId?: string;
  keyword?: string;
  state?: TechRiskState;
}

export interface TechRiskRatingStandardAdd {
  domainId: string;
  standardName: string;
  standardDesc?: string;
  segments: TechRiskRatingSegment[];
  state?: TechRiskState;
}

export interface TechRiskRatingStandardModify extends TechRiskRatingStandardAdd {
  id: string;
  revision: number;
}

export interface TechRiskRatingStandardDelete {
  id: string;
  revision: number;
}

const ratingStandardBase = `${
  useRootSetting().getApiPrefix.value.AUDIT_URL_PREFIX
}techRisk/ratingStandard`;

export const queryRatingStandards = (query: TechRiskRatingStandardQuery = {}) =>
  httpClient.post<TechRiskRatingStandard[]>(`${ratingStandardBase}/query`, query);

export const queryRatingStandardById = (id: string) =>
  httpClient.post<TechRiskRatingStandard>(`${ratingStandardBase}/queryById`, { id });

export const addRatingStandard = (body: TechRiskRatingStandardAdd) =>
  httpClient.post<string>(`${ratingStandardBase}/add`, body);

export const modifyRatingStandard = (body: TechRiskRatingStandardModify) =>
  httpClient.post<void>(`${ratingStandardBase}/modify`, body);

export const deleteRatingStandard = (body: TechRiskRatingStandardDelete) =>
  httpClient.post<void>(`${ratingStandardBase}/delete`, body);
