export interface RiskModel {
  id: string;
  name: string;
  code: string;
  domainId: string;
  domainName: string;
  version: string;
  strategy: string;
  status: "已生效" | "草稿";
  execution: string;
}

export interface TechRiskModelQuery {
  modelId?: string;
  domainId?: string;
  keyword?: string;
  state?: "DRAFT" | "ACTIVE" | "ALL";
}
export interface TechRiskModelAdd {
  domainId: string;
  modelName: string;
  modelCode: string;
  modelDesc?: string;
}
export type TechRiskModelMetricPurpose = 1 | 2;
export type TechRiskStatAggType =
    | "SUM"
    | "DISTINCT_COUNT"
    | "UNION_DISTINCT"
    | "MAX"
    | "MIN"
    | "MEDIAN"
    | "MATCH_COUNT"
    | "RATIO"
    | "AVERAGE"
    | "WEIGHTED_AVERAGE";
export type TechRiskModelMetricScoreMode = "SCORE" | "RAW_ONLY";
export interface TechRiskModelMetricDraft {
  id?: string;
  metricId: string;
  typeId?: string;
  typeName?: string;
  metricCode: string;
  metricName: string;
  categoryName?: string;
  dataType: string;
  formulaContent?: string;
  metricUsage: TechRiskModelMetricPurpose;
  /** 评分页签：SCORE 参与评分；RAW_ONLY 只取原始值、不评分（不校验权重和规则，不计入总分）。 */
  scoreMode?: TechRiskModelMetricScoreMode;
  weightValue?: number;
  sortNo?: number;
  emptyEnabled?: boolean | "0" | "1";
  emptyScore?: number;
  emptyColorValue?: string;
  emptyVeto?: boolean | "0" | "1";
  statAggType?: TechRiskStatAggType;
  displayUnit?: string;
  decimalScale?: number;
  statSortNo?: number;
  rules: TechRiskScoreRuleDraft[];
}
export interface TechRiskScoreRuleDraft {
  ruleType: "RANGE" | "DISCRETE";
  operatorCode?: string;
  matchValue?: string;
  lowerValue?: number | string | null;
  lowerExpression?: string | null;
  lowerInclusive?: boolean | "0" | "1";
  upperValue?: number | string | null;
  upperExpression?: string | null;
  upperInclusive?: boolean | "0" | "1";
  scoreValue: number;
  colorValue?: string;
  vetoFlag: boolean | "0" | "1";
  sortNo: number;
}
export interface TechRiskSummaryStrategy {
  id: string;
  domainId?: string;
  strategyName: string;
  strategyDesc?: string;
  handlerCode?: string;
  sortNo?: number;
  state?: "0" | "1";
}
export interface TechRiskModelDraft {
  modelId: string;
  modelName: string;
  modelCode: string;
  modelDesc?: string;
  domainId: string;
  versionId?: string;
  versionNo: string;
  versionType?: "MAJOR" | "MINOR";
  versionName?: string;
  versionState?: string;
  timeStrategyId: string;
  ratingStandardId?: string;
  totalScore?: number;
  validated: boolean;
  summaryStrategyIds: string[];
  summaryStrategies?: TechRiskSummaryStrategy[];
  metrics: TechRiskModelMetricDraft[];
}
export interface TechRiskModelVersionDetail extends TechRiskModelDraft {
  readOnly: true;
  domainName?: string;
  timeStrategyName?: string;
  ratingStandardName?: string;
}
export interface TechRiskValidationIssue {
  code: string;
  message: string;
  severity: "ERROR" | "WARNING";
  target?: string;
}
export interface TechRiskValidationResult {
  valid: boolean;
  errors: TechRiskValidationIssue[];
  warnings: TechRiskValidationIssue[];
}
export interface TechRiskModelVersion {
  id: string;
  modelId: string;
  versionNo: string;
  versionName?: string;
  versionState: "DRAFT" | "PUBLISHED" | "ACTIVE" | "ARCHIVED";
  timeStrategyId: string;
  timeStrategyName?: string;
  ratingStandardId?: string;
  ratingStandardName?: string;
  validated: boolean;
  createdUserNo?: string;
  gmtCreated?: string;
}
export interface TechRiskModelChangeLog {
  id: string;
  modelId: string;
  versionId?: string;
  versionNo?: string;
  changeType: string;
  changeDetail?: string;
  operatorNo: string;
  gmtCreated: string;
}
export interface TechRiskDomainOption {
  id: string;
  domainName: string;
  state: "0" | "1";
}
export interface TechRiskResourceOption {
  id: string;
  name?: string;
  strategyName?: string;
  standardName?: string;
  objectCount?: number;
  objectIds?: string[];
}
export interface TechRiskCategoryOption {
  id: string;
  categoryName: string;
  parentId?: string;
  objectCount?: number;
}
export interface TechRiskObjectOption {
  id: string;
  objectName: string;
  objectCode: string;
  categoryId: string;
}
export interface TechRiskSceneResource {
  id: string;
  sceneName: string;
  objectCount?: number;
}

export interface ModelMetric {
  code: string;
  name: string;
  category: string;
  format: "数值" | "布尔" | "字符串";
  weight: number;
  veto: boolean;
  ruleMode: "范围" | "固定值";
  lower?: number;
  upper?: number;
  score: number;
}
export interface ModelSchedule {
  id: string;
  name: string;
  modelId: string;
  period: "每天" | "每周" | "每月" | "每季度" | "每年";
  nextRunTime: string;
  enabled: boolean;
}
export interface ModelBatch {
  id: string;
  modelId: string;
  modelName: string;
  domainName: string;
  trigger: string;
  strategy: string;
  objectCount: number;
  status: "成功" | "失败" | "运行中" | "手动终止";
  progress?: number;
  time: string;
}

export type TechRiskRunScopeType = "CATEGORY" | "SCENE" | "ALL";
export interface TechRiskRunScope {
  type: TechRiskRunScopeType;
  categoryIds: string[];
  sceneIds: string[];
  objectCount: number;
}
export interface TechRiskScopeResponse {
  id: string;
  domainId: string;
  type: TechRiskRunScopeType;
  categoryIds: string[];
  sceneIds: string[];
}
export interface TechRiskRunOption {
  versionId: string;
  versionNo: string;
  versionName?: string;
  modelId: string;
  domainId: string;
  timeStrategyId: string;
  runningBatchId?: string;
}
export interface TechRiskSceneOption extends TechRiskResourceOption {
  objectIds?: string[];
  objectCount?: number;
}
export interface TechRiskRunSubmit {
  modelId: string;
  versionId: string;
  timeStrategyId: string;
  scopeId?: string;
  scope: TechRiskRunScope;
  remark?: string;
}
export interface TechRiskRunBatch {
  id: string;
  modelId: string;
  modelName: string;
  modelCode?: string;
  domainName?: string;
  versionNo?: string;
  triggerType?: string;
  timeStrategyName?: string;
  objectCount: number;
  status:
      | "SUCCESS"
      | "PARTIAL_SUCCESS"
      | "FAILED"
      | "PENDING"
      | "RUNNING"
      | "TERMINATING"
      | "TERMINATED";
  progress?: number;
  executeUserNo?: string;
  gmtCreated?: string;
  gmtStarted?: string;
  gmtFinished?: string;
  errorSummary?: string;
}
export interface TechRiskRunStats {
  total: number;
  success: number;
  failed: number;
  running: number;
  terminated?: number;
}
export interface TechRiskRunFilter {
  keyword?: string;
  domainId?: string;
  modelId?: string;
  versionId?: string;
  scheduleId?: string;
  status?: string;
  startTime?: string;
  endTime?: string;
}
export interface TechRiskRunPageQuery extends TechRiskRunFilter {
  pageNum: number;
  pageSize: number;
}
export interface TechRiskRunProgress {
  batchId: string;
  status:
      | "PENDING"
      | "RUNNING"
      | "TERMINATING"
      | "SUCCESS"
      | "PARTIAL_SUCCESS"
      | "FAILED"
      | "TERMINATED";
  progress: number;
  completedCount: number;
  totalCount: number;
  successCount?: number;
  failureCount?: number;
  errorSummary?: string;
  gmtStarted?: string;
  gmtFinished?: string;
}
export interface TechRiskSchedule {
  id: string;
  name: string;
  modelId: string;
  modelName?: string;
  timeStrategyId: string;
  timeStrategyName?: string;
  scopeId: string;
  scope: TechRiskRunScope;
  firstRunTime: string;
  period: "DAILY" | "WEEKLY" | "MONTHLY" | "QUARTERLY" | "YEARLY";
  nextRunTime: string;
  enabled: boolean;
  revision?: number;
}
export interface TechRiskScheduleSave {
  id?: string;
  name: string;
  modelId: string;
  timeStrategyId: string;
  scope: TechRiskRunScope;
  firstRunTime: string;
  period: TechRiskSchedule["period"];
  enabled: boolean;
  revision?: number;
}
export interface TechRiskScheduleResponse {
  id: string;
  modelId: string;
  modelName?: string;
  scheduleName: string;
  timeStrategyId: string;
  timeStrategyName?: string;
  periodType: TechRiskSchedule["period"];
  firstRunTime: string;
  nextRunTime: string;
  scopeId: string;
  scope: TechRiskScopeResponse;
  enabledFlag: "0" | "1";
  revision: number;
}
export interface TechRiskScheduleRequest {
  id?: string;
  modelId: string;
  scheduleName: string;
  timeStrategyId: string;
  periodType: TechRiskSchedule["period"];
  firstRunTime: string;
  scope: TechRiskRunScope;
  revision?: number;
}
export interface TechRiskRatingDistributionItem {
  rating: string;
  colorValue?: string;
  objectCount: number;
}
export interface TechRiskRatingSegmentOption {
  gradeName: string;
  colorValue?: string;
  sortNo?: number;
}
export interface TechRiskBatchDetail extends TechRiskRunBatch {
  averageScore?: number;
  maxScore?: number;
  minScore?: number;
  vetoCount?: number;
  durationSeconds?: number;
  ratingDistribution?: TechRiskRatingDistributionItem[];
  ratingStandardId?: string;
  ratingSegments?: TechRiskRatingSegmentOption[];
  timeStrategyId?: string;
  scopeId: string;
  scope: TechRiskScopeResponse;
  objects: TechRiskRunObject[];
}
export interface TechRiskRerunPayload {
  modelId: string;
  timeStrategyId?: string;
  scopeId: string;
  scope: TechRiskScopeResponse;
}
export interface TechRiskRunObject {
  id: string;
  objectId: string;
  objectName: string;
  objectCode?: string;
  finalScore?: number;
  rawWeightedScore?: number;
  rating?: string;
  gradeColor?: string;
  vetoFlag?: boolean;
}
export interface TechRiskRunScore {
  id: string;
  categoryName?: string;
  metricName: string;
  metricCode?: string;
  rawValue?: string;
  score?: number;
  scoreColor?: string;
  weight?: number;
  weightedScore?: number;
  ruleDescription?: string;
  vetoFlag?: boolean;
  resultStatus?: "SUCCESS" | "FAILED";
  children?: TechRiskRunScore[];
}
export interface TechRiskObjectDetail extends TechRiskRunObject {
  scores: TechRiskRunScore[];
}
export type TechRiskStatisticsScopeType = "ORG" | "CATEGORY" | "ALL" | "REGION" | "INDUSTRY";
export interface TechRiskStatisticsMetric {
  modelMetricId?: string;
  metricCode?: string;
  metricName?: string;
  aggregationType?: TechRiskStatAggType;
  resultValue?: number;
  numeratorValue?: number;
  denominatorValue?: number;
  displayUnit?: string;
  decimalScale?: number;
  sortNo?: number;
  resultStatus: "SUCCESS" | "PARTIAL_SUCCESS" | "FAILED";
  errorMessage?: string;
}
export interface TechRiskStatisticsOrganizationMetric extends TechRiskStatisticsMetric {
  objectCode: string;
  objectName: string;
  categoryCode?: string;
  categoryName?: string;
  regionCode?: string;
  regionName?: string;
}
export interface TechRiskStatisticsResult {
  batchId: string;
  statisticsStatus: "NONE" | "RUNNING" | "SUCCESS" | "PARTIAL_SUCCESS" | "FAILED";
  errorSummary?: string;
  scopeType: TechRiskStatisticsScopeType;
  scopeCode: string;
  scopeName?: string;
  canDrillDown: boolean;
  metrics: TechRiskStatisticsMetric[];
  organizations: TechRiskStatisticsOrganizationMetric[];
}
/** Batch-persisted summary strategy snapshot. Queries must read this snapshot. */
export interface TechRiskStatisticsStrategy {
  id: string;
  batchId: string;
  sourceStrategyId?: string;
  strategyName: string;
  handlerCode?: string;
  sortNo?: number;
  resultStatus?: "SUCCESS" | "PARTIAL_SUCCESS" | "FAILED";
  errorMessage?: string;
}
/** Batch-persisted summary group snapshot. */
export interface TechRiskStatisticsGroup {
  id: string;
  batchId: string;
  summaryStrategyId: string;
  groupCode: string;
  groupName: string;
  groupType?: string;
  memberCount?: number;
  successCount?: number;
  resultStatus?: "SUCCESS" | "PARTIAL_SUCCESS" | "FAILED";
  errorMessage?: string;
}
/** Persisted metric result for one summary strategy and group. */
export interface TechRiskStatisticsSnapshotMetric extends TechRiskStatisticsMetric {
  summaryStrategyId: string;
  summaryGroupId: string;
  categoryName?: string;
  categorySortNo?: number;
  aggregationType?: TechRiskStatAggType;
}
/** Persisted member/detail row returned by group drill-down. */
export interface TechRiskStatisticsGroupObject {
  summaryGroupId?: string;
  runObjectId?: string;
  objectId?: string;
  objectCode: string;
  objectName: string;
  categoryCode?: string;
  categoryName?: string;
  regionCode?: string;
  regionName?: string;
  modelMetricId?: string;
  metricCode?: string;
  metricName?: string;
  rawValue?: string;
  numericValue?: number;
  resultValue?: number;
  numeratorValue?: number;
  denominatorValue?: number;
  displayUnit?: string;
  decimalScale?: number;
  resultStatus: "SUCCESS" | "PARTIAL_SUCCESS" | "FAILED";
  errorMessage?: string;
}
export interface TechRiskStatisticsGroupObjectOption {
  objectId?: string;
  runObjectId?: string;
  objectCode: string;
  objectName: string;
}
export interface TechRiskMatrixQuery {
  batchId: string;
  metricCategory?: string;
  institutionTypeId?: string;
  institutionName?: string;
  ratings?: string[];
  pageNum: number;
  pageSize: number;
}
export interface TechRiskMatrixCategory {
  categoryName: string;
}
export interface TechRiskInstitutionType {
  id: string;
  name: string;
}
export interface TechRiskMatrixMetric {
  metricId: string;
  metricCode?: string;
  metricName: string;
}
export interface TechRiskMatrixScore {
  metricId: string;
  score?: number;
  colorValue?: string;
}
export interface TechRiskMatrixRow {
  runObjectId: string;
  institutionId: string;
  institutionName: string;
  institutionTypeId?: string;
  institutionTypeName?: string;
  rating?: string;
  ratingColor?: string;
  scores: TechRiskMatrixScore[];
}
export interface TechRiskInstitutionRiskMatrix {
  batchId: string;
  metricCategory?: string;
  metricCategories: TechRiskMatrixCategory[];
  institutionTypes: TechRiskInstitutionType[];
  ratingSegments: TechRiskRatingSegmentOption[];
  metrics: TechRiskMatrixMetric[];
  rows: TechRiskMatrixRow[];
  total: number;
}
