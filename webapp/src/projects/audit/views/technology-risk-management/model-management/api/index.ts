import { useRootSetting } from "@szkingdom.koca/template/hooks/setting/useRootSetting";
import { httpClient } from "@szkingdom.koca/template/utils";
import type {
  TechRiskBatchDetail,
  TechRiskDomainOption,
  TechRiskInstitutionRiskMatrix,
  TechRiskMatrixQuery,
  TechRiskModelAdd,
  TechRiskModelChangeLog,
  TechRiskModelDraft,
  TechRiskModelQuery,
  TechRiskModelMetricDraft,
  TechRiskModelMetricPurpose,
  TechRiskModelVersion,
  TechRiskObjectDetail,
  TechRiskResourceOption,
  TechRiskRunBatch,
  TechRiskRunFilter,
  TechRiskRunObject,
  TechRiskRunOption,
  TechRiskRunPageQuery,
  TechRiskRunProgress,
  TechRiskRunStats,
  TechRiskRunSubmit,
  TechRiskScheduleRequest,
  TechRiskScheduleResponse,
  TechRiskStatisticsGroup,
  TechRiskStatisticsGroupObject,
  TechRiskStatisticsGroupObjectOption,
  TechRiskStatisticsResult,
  TechRiskStatisticsSnapshotMetric,
  TechRiskStatisticsStrategy,
  TechRiskSummaryStrategy,
  TechRiskValidationResult,
  RiskModel,
  TechRiskModelVersionDetail,
} from "../types";
export { buildModelMetricQuery } from "../metric-query";
import { buildModelMetricQuery } from "../metric-query";
import type {
  InstitutionRiskDetail,
  InstitutionRiskDetailQuery,
} from "../../institution-risk/detail-view";
import type { OverallRisk, OverallRiskQuery } from "../../key-metric-detail/overall-view";

const base = `${useRootSetting().getApiPrefix.value.AUDIT_URL_PREFIX}techRisk/model`;

export const queryModels = (query: TechRiskModelQuery = {}) =>
    httpClient.post<RiskModel[]>(`${base}/query`, query);
export const queryModelDraft = (modelId: string) =>
    httpClient.post<TechRiskModelDraft>(`${base}/queryDraft`, { modelId });
export const addModel = (body: TechRiskModelAdd) => httpClient.post<string>(`${base}/add`, body);
export const saveModelDraft = (body: TechRiskModelDraft) =>
    httpClient.post<void>(`${base}/saveDraft`, body);
export const validateModelDraftByServer = (body: { modelId: string; versionId: string }) =>
    httpClient.post<TechRiskValidationResult>(`${base}/validateDraft`, body);
export const publishModel = (body: { modelId: string; versionId: string }) =>
    httpClient.post<void>(`${base}/publish`, body);
export const queryModelVersions = (modelId: string) =>
    httpClient.post<TechRiskModelVersion[]>(`${base}/queryVersions`, { modelId });
export const queryModelVersionsPage = (body: {
  modelId: string;
  versionNo?: string;
  versionName?: string;
  pageNum: number;
  pageSize: number;
}) => httpClient.post<TechRiskModelVersion[]>(`${base}/queryVersionsPage`, body);
export const queryModelVersionDetail = (modelId: string, versionId: string) =>
    httpClient.post<TechRiskModelVersionDetail>(`${base}/queryVersionDetail`, { modelId, versionId });
export const cloneModelDraft = (body: {
  modelId: string;
  sourceVersionId: string;
  versionName?: string;
  versionType: "MAJOR" | "MINOR";
}) => httpClient.post<string>(`${base}/cloneDraft`, body);
export const activateModelVersion = (body: { modelId: string; versionId: string }) =>
    httpClient.post<void>(`${base}/activate`, body);
export const queryModelChangeLogs = (modelId: string) =>
    httpClient.post<TechRiskModelChangeLog[]>(`${base}/queryChangeLogs`, { modelId });
const prefix = useRootSetting().getApiPrefix.value.AUDIT_URL_PREFIX;
export const queryModelMetrics = (domainId: string, usageMask: TechRiskModelMetricPurpose) =>
    httpClient.post<TechRiskModelMetricDraft[]>(
        `${prefix}techRisk/metric/query`,
        buildModelMetricQuery(domainId, usageMask),
    );
export const queryModelMetricTypes = (domainId: string, typeUsage: TechRiskModelMetricPurpose) =>
    httpClient.post<Array<{ id: string; parentId?: string; typeName: string }>>(
        `${prefix}techRisk/metricType/query`,
        { domainId, state: "1", typeUsage },
    );
export const queryModelDomains = () =>
    httpClient.post<TechRiskDomainOption[]>(`${prefix}techRisk/domain/query`, { state: "1" });
export const queryModelTimeStrategies = (domainId: string) =>
    httpClient.post<TechRiskResourceOption[]>(`${prefix}techRisk/timeStrategy/query`, {
      domainId,
      state: "1",
    });
export const queryModelRatingStandards = (domainId: string) =>
    httpClient.post<TechRiskResourceOption[]>(`${prefix}techRisk/ratingStandard/query`, {
      domainId,
      state: "1",
    });
export const querySummaryStrategies = (domainId: string) =>
    httpClient.post<TechRiskSummaryStrategy[]>(`${prefix}techRisk/summaryStrategy/query`, {
      domainId,
      state: "1",
    });
export const queryRunCategories = (domainId: string) =>
    httpClient.post<any[]>(`${prefix}techRisk/objectCategory/query`, { domainId, state: "1" });
export const queryRunScenes = (domainId: string) =>
    httpClient.post<any[]>(`${prefix}techRisk/scene/query`, { domainId, state: "1" });
export const queryRunSceneObjects = (sceneId: string) =>
    httpClient.post<Array<{ objectId: string }>>(`${prefix}techRisk/scene/queryObjects`, {
      id: sceneId,
    });
export const queryActiveObjectPage = (query: {
  domainId: string;
  keyword?: string;
  pageNum: number;
  pageSize: number;
}) =>
    httpClient.post<any[]>(`${prefix}techRisk/object/queryPage`, {
      ...query,
      state: "1",
    });

const runBase = `${prefix}techRisk/run`;
const scheduleBase = `${prefix}techRisk/schedule`;
export const queryRunOptions = (modelId: string) =>
    httpClient.post<TechRiskRunOption[]>(`${runBase}/queryOptions`, { modelId });
export const submitTrialRun = (body: TechRiskRunSubmit) =>
    httpClient.post<string>(`${runBase}/submitTrial`, body);
export const submitRun = (body: TechRiskRunSubmit) =>
    httpClient.post<string>(`${runBase}/submit`, body);
export const queryRunProgress = (batchId: string) =>
    httpClient.post<TechRiskRunProgress>(`${runBase}/queryProgress`, { batchId });
export const terminateRun = (batchId: string) =>
    httpClient.post<void>(`${runBase}/terminate`, { batchId });
export const queryRunBatches = (body: TechRiskRunFilter) =>
    httpClient.post<TechRiskRunBatch[]>(`${runBase}/query`, body);
export const queryRunBatchPage = (body: TechRiskRunPageQuery) =>
    httpClient.post<TechRiskRunBatch[]>(`${runBase}/queryPage`, body);
export const queryRunStats = (body: TechRiskRunFilter) =>
    httpClient.post<TechRiskRunStats>(`${runBase}/queryStats`, body);
export const queryRunBatchDetail = (body: { batchId: string; includeObjects?: boolean }) =>
    httpClient.post<TechRiskBatchDetail>(`${runBase}/queryBatchDetail`, body);
export const queryRunStatisticsResult = (batchId: string) =>
    httpClient.post<TechRiskStatisticsResult>(`${runBase}/queryStatisticsResult`, { batchId });
/** Read-only batch snapshot APIs. They never invoke a summary handler or aggregate on the client. */
export const queryRunStatisticsStrategies = (batchId: string) =>
    httpClient.post<TechRiskStatisticsStrategy[]>(`${runBase}/queryStatisticsStrategies`, {
      batchId,
    }).then((response) => ({ ...response, data: [...(response.data || [])].sort((a, b) => (a.sortNo ?? Number.MAX_SAFE_INTEGER) - (b.sortNo ?? Number.MAX_SAFE_INTEGER)) }));
export const queryRunStatisticsGroups = (batchId: string, strategyId: string) =>
    httpClient.post<TechRiskStatisticsGroup[]>(`${runBase}/queryStatisticsGroups`, {
      batchId,
      strategyId,
    });
export const queryRunStatisticsResults = (batchId: string, strategyId: string, groupId: string) =>
    httpClient.post<TechRiskStatisticsSnapshotMetric[]>(`${runBase}/queryStatisticsResults`, {
      batchId,
      strategyId,
      groupId,
    });
export const queryRunStatisticsGroupObjects = (body: {
  batchId: string;
  strategyId: string;
  groupId: string;
  keyword?: string;
  pageNum: number;
  pageSize: number;
}) =>
    httpClient.post<TechRiskStatisticsGroupObject[]>(`${runBase}/queryStatisticsGroupObjects`, body);
export const queryRunStatisticsGroupObjectOptions = (batchId: string, strategyId: string, groupId: string) =>
    httpClient.post<TechRiskStatisticsGroupObjectOption[]>(`${runBase}/queryStatisticsGroupObjectOptions`, { batchId, strategyId, groupId });
export const queryRunObjectPage = (body: {
  batchId: string;
  keyword?: string;
  vetoFlag?: boolean;
  ratings?: string[];
  pageNum: number;
  pageSize: number;
}) => httpClient.post<TechRiskRunObject[]>(`${runBase}/queryObjectPage`, body);
export const queryRunObjectDetail = (batchId: string, objectId: string) =>
    httpClient.post<TechRiskObjectDetail>(`${runBase}/queryObjectDetail`, { batchId, objectId });
export const queryInstitutionRiskMatrix = (body: TechRiskMatrixQuery) =>
    httpClient.post<TechRiskInstitutionRiskMatrix>(`${runBase}/queryInstitutionRiskMatrix`, body);
/** 机构风险详情：指标 × 结果的原始值统计视图，账号范围由服务端裁剪。 */
export const queryInstitutionRiskDetail = (body: InstitutionRiskDetailQuery) =>
    httpClient.post<InstitutionRiskDetail>(`${runBase}/queryInstitutionRiskDetail`, body);
/** 整体风险情况：按证监局、机构类型、机构任意组合重算行业关键指标，账号范围由服务端裁剪。 */
export const queryOverallRisk = (body: OverallRiskQuery) =>
    httpClient.post<OverallRisk>(`${runBase}/queryOverallRisk`, body);
export const exportRunBatch = (batchId: string) =>
    httpClient.post(`${runBase}/exportBatch`, { batchId }, { downloadFile: true });
export const exportRunObject = (batchId: string, objectId: string) =>
    httpClient.post(`${runBase}/exportObject`, { batchId, objectId }, { downloadFile: true });
export const querySchedules = (body: { modelId?: string } = {}) =>
    httpClient.post<TechRiskScheduleResponse[]>(`${scheduleBase}/query`, body);
export const addSchedule = (body: TechRiskScheduleRequest) =>
    httpClient.post<string>(`${scheduleBase}/add`, body);
export const modifySchedule = (body: TechRiskScheduleRequest) =>
    httpClient.post<void>(`${scheduleBase}/modify`, body);
export const toggleSchedule = (id: string, enabled: boolean) =>
    httpClient.post<void>(`${scheduleBase}/toggle`, { id, enabled });
