import { postFillData } from "./fillTransport";
import ApiList from "./url.config";
import { httpClient } from "@szkingdom.koca/template/utils";

function get<T = any>(url: string, params: Record<string, any> = {}) {
  return httpClient.get<T>(url, params);
}

export interface ReportFormVo {
  categoryCode: string;
  categoryName: string;
  onlyRead: "Y" | "N" | string;
  isShow: "Y" | "N" | string;
}

export interface RegionTreeVo {
  regionName: string;
  children: RegionTreeVo[];
}

export interface SaveIndicatorRequest {
  categoryCode: string;
  categoryName: string;
  data: unknown;
  noticeId: string | null;
  title?: string;
  reportYear?: string;
}

export interface DataQuery {
  noticeId?: string | null;
  year?: string;
  version?: string;
  categoryCode: string;
  queryType: "save" | "select";
  orgCode?: string;
}

export interface DownloadByCategoryCodeRequest {
  categoryCode: string;
  year?: string;
  noticeId: string | null;
  version: string;
  queryType: string;
  orgCode: string;
}

export interface DownloadReportTemplateRequest {
  noticeId: string;
  versionType: string;
}

export interface DictByCategoryCodeRequest {
  categoryCode: string;
  orgCode?: string;
}

export interface OwnerOrgRequest {
  orgCode?: string;
}

export interface OwnerOrgInfo {
  orgCode?: string;
  orgFullName?: string;
  orgType?: string;
  orgTypeParent?: string;
  isCiUnit?: string;
}

export interface OrgBasicInfoVo {
  orgCode: string;
  orgFullName: string;
  orgShortName: string;
}

export type ReportDataQueryType = "ZJF" | "TCZB" | "DYZB" | "LEVEL3" | "CLOUD";

export interface ReportDataQuery {
  queryType: ReportDataQueryType;
  noticeId?: string | null;
  categoryCode?: string;
  orgCode?: string;
}

export function getReportFormList(noticeId: string | null) {
  return httpClient.post<ReportFormVo[]>(ApiList.reportFormList, { noticeId: noticeId ?? "" });
}

export function needCreateRealtimeTask() {
  return get<boolean>(ApiList.needCreateRealtimeTask);
}

export function getOwnerOrg(params: OwnerOrgRequest = {}) {
  return postFillData<OwnerOrgInfo>(ApiList.ownerOrg, params, "getOwnerOrg");
}

export function getAllOrg() {
  return get<OrgBasicInfoVo[]>(ApiList.allOrg);
}

export function getRegionTree() {
  return get<RegionTreeVo[]>(ApiList.regionTree);
}

export function getReportData(params: ReportDataQuery) {
  const request: ReportDataQuery = { ...params, noticeId: params.noticeId ?? "" };
  return postFillData<string[]>(ApiList.reportData, request, "getReportData");
}

export function saveIndicator(params: SaveIndicatorRequest) {
  const title = params.title?.trim();
  const request: SaveIndicatorRequest = {
    ...params,
    noticeId: params.noticeId ?? "",
    ...(title ? { title } : {}),
    ...(params.reportYear ? { reportYear: params.reportYear } : {}),
  };
  return postFillData<string>(ApiList.save, request, "save");
}

export function selectByCategoryCode<T = unknown>(params: DataQuery) {
  const request: DataQuery = {
    categoryCode: params.categoryCode,
    queryType: params.queryType,
    noticeId: params.noticeId === null ? "" : params.noticeId,
    version: params.version,
    orgCode: params.orgCode,
    ...(params.year ? { year: params.year } : {}),
  };
  return postFillData<T>(ApiList.selectByCategoryCode, request, "selectByCategoryCode");
}

export function downloadByCategoryCode(params: DownloadByCategoryCodeRequest) {
  const request: DownloadByCategoryCodeRequest = { ...params, noticeId: params.noticeId ?? "" };
  return httpClient.post(ApiList.downloadByCategoryCode, request, { downloadFile: true });
}

/**
 * 请求下载填报模板，由 HTTP 客户端按附件响应中的文件名保存 XLSX 或 ZIP。
 * @param params 通知 ID 和报送任务类型
 */
export function downloadReportTemplate(params: DownloadReportTemplateRequest) {
  return httpClient.post(ApiList.downloadReportTemplate, params, { downloadFile: true });
}

export function getDictByCategoryCode<T = unknown>(params: DictByCategoryCodeRequest) {
  const request: DictByCategoryCodeRequest = { categoryCode: params.categoryCode };
  const orgCode = params.orgCode?.trim();
  if (orgCode) {
    request.orgCode = orgCode;
  }
  return httpClient.post<T>(ApiList.dictByCategoryCode, request);
}

/** 通过数据名称（字典名称）查询对应的数据分类，后端返回单个分类名称。 */
export function getDataTypeByName(dataName: string) {
  return postFillData<string>(ApiList.dataTypeByName, { dataName }, "lookupDataType", () =>
    get<string>(`${ApiList.dataTypeByName}/${encodeURIComponent(dataName)}`),
  );
}
