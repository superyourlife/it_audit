import { useRootSetting } from "@szkingdom.koca/template/hooks/setting/useRootSetting";
import { httpClient } from "@szkingdom.koca/template/utils";
import type { MetricDetailMetadata } from "../metric-detail-metadata";

export type TechRiskState = "0" | "1";
export type TechRiskMetricDataType = "NUMBER" | "STRING" | "BOOLEAN";
export type TechRiskMetricSourceType = "FIXED" | "FORMULA";
export type TechRiskStatSourceType = "STAT_HANDLER" | "SCORING_METRIC_REFERENCE";
export type TechRiskMetricVerifyStatus = "PENDING" | "NORMAL";
export type TechRiskMetricUsage = 1 | 2 | 3;
export type TechRiskMetricSingleUsage = 1 | 2;
export type TechRiskMetricUsageMask = 1 | 2;

export interface TechRiskMetric extends MetricDetailMetadata {
  id: string;
  domainId: string;
  typeId: string;
  typeName?: string;
  metricName: string;
  metricCode: string;
  dataType: TechRiskMetricDataType;
  metricDesc?: string;
  sourceType: TechRiskMetricSourceType;
  metricUsage: TechRiskMetricSingleUsage;
  handlerCode?: string;
  statHandlerCode?: string;
  statSourceType?: TechRiskStatSourceType;
  referencedScoringMetricId?: string;
  formulaContent?: string;
  referenceCount?: number;
  state: TechRiskState;
  verifyStatus: TechRiskMetricVerifyStatus;
  revision: number;
}

/** 全量查询参数；不包含分页字段。 */
export interface TechRiskMetricQuery {
  domainId?: string;
  typeId?: string;
  typeIds?: string[];
  keyword?: string;
  state?: TechRiskState;
  verifyStatus?: TechRiskMetricVerifyStatus;
  usageMask?: TechRiskMetricUsageMask;
}

/** 分页查询参数；仅列表分页接口使用。 */
export interface TechRiskMetricPageQuery extends TechRiskMetricQuery {
  pageNum: number;
  pageSize: number;
}

export interface TechRiskMetricAdd {
  domainId: string;
  typeId: string;
  metricName: string;
  metricCode: string;
  dataType: TechRiskMetricDataType;
  metricDesc?: string;
  sourceType: TechRiskMetricSourceType;
  metricUsage: TechRiskMetricSingleUsage;
  handlerCode?: string;
  statHandlerCode?: string;
  statSourceType?: TechRiskStatSourceType;
  referencedScoringMetricId?: string;
  formulaContent?: string;
  state?: TechRiskState;
  /** 评分页签的详情页元数据；修改时不传表示保持原值，传空字符串表示清空。 */
  calcDesc?: string;
  complianceRequirement?: string;
  complianceValue?: string;
  displayUnit?: string;
  resultType?: MetricDetailMetadata["resultType"];
  enumOptions?: string;
  detailVisible?: "0" | "1";
}

export interface TechRiskMetricModify extends TechRiskMetricAdd {
  id: string;
  revision: number;
  force?: boolean;
}

export interface TechRiskMetricDelete {
  id: string;
  revision: number;
  force?: boolean;
}

export interface TechRiskMetricImpact {
  modelId: string;
  modelName: string;
  modelCode: string;
  versionId: string;
  versionNo: string;
  versionName: string;
  metricId: string;
  metricCode: string;
  metricName: string;
}

export interface TechRiskMetricMutationResult {
  changed: boolean;
  confirmationRequired: boolean;
  impacts: TechRiskMetricImpact[];
}

export interface TechRiskMetricDataTest {
  metricId: string;
  objectId: string;
  timeStrategyId: string;
  revision: number;
}

export interface TechRiskMetricDataTestResult {
  metricId: string;
  dataType: TechRiskMetricDataType;
  rawValue: string;
  valueDescription?: string;
  verifyStatus: TechRiskMetricVerifyStatus;
  revision: number;
}

export interface TechRiskMetricBatchDataTest {
  domainId: string;
  objectId: string;
  timeStrategyId: string;
  metrics: Array<{ metricId: string; revision: number }>;
}

export interface TechRiskMetricBatchDataTestItemResult {
  metricId: string;
  metricCode: string;
  metricName: string;
  dataType?: TechRiskMetricDataType;
  rawValue?: string;
  valueDescription?: string;
  verifyStatus: TechRiskMetricVerifyStatus;
  revision: number;
  success: boolean;
  errorMessage?: string;
  purposeResults?: TechRiskMetricDataTestPurposeResult[];
}

export interface TechRiskMetricDataTestPurposeResult {
  purpose: "SCORE" | "STAT";
  handlerCode?: string;
  rawValue?: string;
  valueDescription?: string;
  measureType?: "NUMBER" | "MATCH" | "RATIO" | "AVERAGE" | "DISTINCT_SET";
  numericValue?: string | number;
  matchedFlag?: boolean;
  numeratorValue?: string | number;
  denominatorValue?: string | number;
  success: boolean;
  errorMessage?: string;
}

export interface TechRiskMetricBatchDataTestResult {
  results: TechRiskMetricBatchDataTestItemResult[];
}

export interface TechRiskMetricFormulaValidate {
  domainId: string;
  metricCode: string;
  metricUsage: TechRiskMetricSingleUsage;
  formulaContent: string;
}

export interface TechRiskMetricFormulaTestVariable {
  metricCode: string;
  dataType: TechRiskMetricDataType;
  numberValue?: number;
  stringValue?: string;
  booleanValue?: boolean;
}

export interface TechRiskMetricFormulaTest {
  domainId: string;
  metricCode: string;
  metricUsage: TechRiskMetricSingleUsage;
  formulaContent: string;
  variables: TechRiskMetricFormulaTestVariable[];
}

export interface TechRiskMetricFormulaTestResult {
  resultType: TechRiskMetricDataType | "NULL";
  numberResult?: number;
  stringResult?: string;
  booleanResult?: boolean;
  substitution: string;
}

export interface TechRiskMetricHandler {
  beanName: string;
  displayName: string;
  className: string;
  sortNo: number;
  measureType?: "NUMBER" | "MATCH" | "RATIO" | "AVERAGE" | "DISTINCT_SET";
}

const metricBase = `${useRootSetting().getApiPrefix.value.AUDIT_URL_PREFIX}techRisk/metric`;

export const queryMetrics = (query: TechRiskMetricQuery = {}) =>
    httpClient.post<TechRiskMetric[]>(`${metricBase}/query`, query);

export const queryMetricPage = (query: TechRiskMetricPageQuery) =>
    httpClient.post<TechRiskMetric[]>(`${metricBase}/queryPage`, query);

export const queryMetricById = (id: string) =>
    httpClient.post<TechRiskMetric>(`${metricBase}/queryById`, { id });

export const queryMetricHandlers = (query: {
  domainId: string;
  keyword?: string;
  limit?: number;
}) => httpClient.post<TechRiskMetricHandler[]>(`${metricBase}/queryHandlers`, query);

export const queryStatHandlers = (query: { domainId: string; keyword?: string; limit?: number }) =>
    httpClient.post<TechRiskMetricHandler[]>(`${metricBase}/queryStatHandlers`, query);

export const addMetric = (body: TechRiskMetricAdd) =>
    httpClient.post<string>(`${metricBase}/add`, body);

export const modifyMetric = (body: TechRiskMetricModify) =>
    httpClient.post<TechRiskMetricMutationResult>(`${metricBase}/modify`, body);

export const validateMetricFormulaByServer = (body: TechRiskMetricFormulaValidate) =>
    httpClient.post<void>(`${metricBase}/validateFormula`, body);

export const testMetricFormula = (body: TechRiskMetricFormulaTest) =>
    httpClient.post<TechRiskMetricFormulaTestResult>(`${metricBase}/testFormula`, body);

export const deleteMetric = (body: TechRiskMetricDelete) =>
    httpClient.post<TechRiskMetricMutationResult>(`${metricBase}/delete`, body);
export const restoreMetric = (body: TechRiskMetricDelete) =>
    httpClient.post<TechRiskMetricMutationResult>(`${metricBase}/restore`, body);

export const testMetricData = (body: TechRiskMetricDataTest) =>
    httpClient.post<TechRiskMetricDataTestResult>(`${metricBase}/testData`, body);

export const testMetricDataBatch = (body: TechRiskMetricBatchDataTest) =>
    httpClient.post<TechRiskMetricBatchDataTestResult>(`${metricBase}/testDataBatch`, body);
