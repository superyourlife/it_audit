import ApiList from "./url.config";
import type { NoticeForm } from "../custom-form/types";
import type {
  FeedbackPayload,
  NoticePayload,
  Org,
  OrgGroup,
  Profile,
  Remind,
  Summary,
} from "../types";
import { httpClient } from "@szkingdom.koca/template/utils";

export function downloadFormTemplate() {
  return httpClient.post(ApiList.formDownload, {}, { downloadFile: true });
}

export async function parseFormTemplate(file: File): Promise<NoticeForm> {
  const body = new FormData();
  body.append("file", file);
  return unwrapResponseData(await httpClient.post(ApiList.formParse, body, { headers: { contentType: false, processData: false } }));
}

function post<T = any>(url: string, data: Record<string, any> = {}) {
  return httpClient.post<T>(url, data);
}

function get<T = any>(url: string, params: Record<string, any> = {}, options: Record<string, any> = {}) {
  return httpClient.get<T>(url, params, options);
}

export function normalizePageResult(res: any) {
  const payload = unwrapPagePayload(res);
  const rows = Array.isArray(payload)
    ? payload
    : payload.data || payload.list || payload.records || payload.rows || [];
  const normalizedRows = Array.isArray(rows) ? rows : [];
  return {
    rows: normalizedRows,
    total: Number(payload.total || payload.totalCount || normalizedRows.length || 0),
  };
}

export function toKuiPageResult(res: any) {
  const { rows, total } = normalizePageResult(res);
  const pageResult = {
    data: rows,
    rows,
    records: rows,
    list: rows,
    total,
    totalCount: total,
  };
  return {
    ...pageResult,
    body: pageResult,
  };
}

export function unwrapResponseData(res: any): any {
  let current = res;
  for (let i = 0; i < 6; i += 1) {
    if (current == null) {
      return {};
    }
    const next = current.body ?? current.data ?? current.result;
    if (next === undefined || next === current) {
      return current;
    }
    current = next;
  }
  return current ?? {};
}

export function formatDateTimeText(value: any) {
  if (value === undefined || value === null || value === "" || value === 0) {
    return "-";
  }
  if (value instanceof Date && !Number.isNaN(value.getTime())) {
    return formatDate(value);
  }
  const text = String(value).trim();
  const normalized = text.replace("T", " ");
  const matched = normalized.match(/^(\d{4}-\d{2}-\d{2})(?:\s+(\d{2}:\d{2}:\d{2}))?/);
  if (matched) {
    return `${matched[1]} ${matched[2] || "00:00:00"}`;
  }
  const date = new Date(text);
  if (!Number.isNaN(date.getTime())) {
    return formatDate(date);
  }
  return text;
}

function formatDate(date: Date) {
  const pad = (num: number) => String(num).padStart(2, "0");
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`;
}

function unwrapPagePayload(res: any): any {
  if (!res) {
    return {};
  }
  if (Array.isArray(res)) {
    return { data: res, total: res.length };
  }
  if (hasPageShape(res)) {
    return res;
  }
  const payload = res.body ?? res.data ?? res;
  return payload === res ? payload : unwrapPagePayload(payload);
}

function hasPageShape(value: any) {
  return Array.isArray(value?.data)
    || Array.isArray(value?.list)
    || Array.isArray(value?.records)
    || Array.isArray(value?.rows)
    || value?.total !== undefined
    || value?.totalCount !== undefined;
}

/** 精确到分钟，用于列表和详情里的时间。 */
export function formatMinute(value: any) {
  const text = formatDateTimeText(value);
  return text === "-" ? "--" : text.slice(0, 16);
}

async function load<T>(url: string, data: Record<string, any> = {}): Promise<T> {
  return unwrapResponseData(await post(url, data)) as T;
}

/** 列表接口，结果为空时返回空数组。 */
async function loadList<T>(url: string, data: Record<string, any> = {}): Promise<T[]> {
  return normalizePageResult(await post(url, data)).rows as T[];
}

async function loadPage<T = any>(url: string, params: Record<string, any>) {
  return normalizePageResult(await post(url, params)) as { rows: T[]; total: number };
}

export const getProfile = () => load<Profile>(ApiList.profile);

// ===== 监管端 =====

export const queryNoticePage = (params: Record<string, any>) => loadPage(ApiList.regulatorPage, params);
export const saveNoticeDraft = (data: NoticePayload) => load<any>(ApiList.saveDraft, data);
export const deleteNoticeDraft = (noticeId: string) => post(ApiList.deleteDraft, { noticeId });
export const sendNotice = (data: NoticePayload) => load<any>(ApiList.send, data);
export const queryOrgsWithoutAccount = (noticeType: string, targetOrgs: Org[]) =>
  loadList<string>(ApiList.orgsWithoutAccount, { noticeType, targetOrgs });
export const recognizeOrgs = (data: { content?: string; names?: string[] }) =>
  load<{ orgs: Org[]; unmatched: string[] }>(ApiList.recognizeOrgs, data);
export const queryDefaultGroups = () => loadList<OrgGroup>(ApiList.defaultGroups);
export const auditNotice = (noticeId: string, auditResult: string, auditOpinion: string) =>
  post(ApiList.audit, { noticeId, auditResult, auditOpinion });
export const getNoticeDetail = (noticeId: string) => load<any>(ApiList.regulatorDetail, { noticeId });
export const exportNotice = (noticeId: string) =>
  httpClient.post(ApiList.regulatorDetailExport, { noticeId }, { downloadFile: true });
export const queryReceipts = (params: Record<string, any>) => loadPage(ApiList.receiptList, params);
export const getFeedbackDetail = (receiptId: string) => load<any>(ApiList.feedbackDetail, { receiptId });
export const reviewFeedback = (data: {
  noticeId: string;
  receiptIds: string[];
  auditResult: string;
  auditOpinion: string;
  receivers: string[];
}) => post(ApiList.review, data);
export const urgeNotice = (noticeId: string, receiptIds: string[] = []) =>
  load<number>(ApiList.urge, { noticeId, receiptIds });
export const previewWithdraw = (noticeId: string) =>
  load<{ childCount: number; orgCount: number; feedbackCount: number }>(ApiList.withdrawPreview, { noticeId });
export const withdrawNotice = (noticeId: string) => post(ApiList.withdraw, { noticeId });
export const archiveNotice = (noticeId: string) => post(ApiList.archive, { noticeId });

/** 已经收到过这些通报的单位编码，再次下发和转发时不能重复选择。 */
export async function querySentOrgCodes(noticeIds: string[]) {
  const pages = await Promise.all(
    noticeIds.map((noticeId) => queryReceipts({ noticeId, pageNum: 1, pageSize: 5000 })),
  );
  return pages.flatMap((page) => page.rows.map((row) => String(row.orgCode)));
}

// ===== 定时任务 =====

export const querySchedulePage = (params: Record<string, any>) => loadPage(ApiList.schedulePage, params);
export const getScheduleDetail = (scheduleId: string) => load<any>(ApiList.scheduleDetail, { scheduleId });
export const updateSchedule = (scheduleId: string, notice: NoticePayload) =>
  post(ApiList.scheduleUpdate, { scheduleId, notice });
export const terminateSchedule = (scheduleId: string) => post(ApiList.scheduleTerminate, { scheduleId });

// ===== 接收方：机构、证监局 =====

export const queryInstitutionPage = (params: Record<string, any>) => post(ApiList.institutionPage, params);
export const queryInstitutionSummary = () => load<Summary>(ApiList.institutionSummary);
export const queryInstitutionTypeSummary = () =>
  loadList<{ noticeType: string; typeCount: number; todoCount: number }>(ApiList.institutionTypeSummary);
export const queryReminds = () => loadList<Remind>(ApiList.institutionReminds);
export const getInstitutionDetail = (receiptId: string) => load<any>(ApiList.institutionDetail, { receiptId });
export const saveFeedbackDraft = (data: FeedbackPayload) => post(ApiList.feedbackDraft, data);
export const submitFeedback = (data: FeedbackPayload) => post(ApiList.feedbackSubmit, data);
export const forwardNotice = (noticeId: string, targetOrgs: Org[]) =>
  load<any>(ApiList.forward, { noticeId, targetOrgs });
export const queryCcPage = (params: Record<string, any>) => loadPage(ApiList.ccPage, params);
export const getCcDetail = (noticeId: string) => load<any>(ApiList.ccDetail, { noticeId });
export const queryOpinionPage = (params: Record<string, any>) => loadPage(ApiList.opinionPage, params);
export const getOpinionDetail = (opinionId: string) => load<any>(ApiList.opinionDetail, { opinionId });

// ===== 机构分组、机构搜索 =====

export function queryGroupPage(params) {
  return post(ApiList.groupPage, params);
}

export function saveGroup(params) {
  return post(ApiList.saveGroup, params);
}

export function getGroupDetail(groupId: string) {
  return post(ApiList.groupDetail, { groupId });
}

export function deleteGroup(groupId: string) {
  return post(ApiList.deleteGroup, { groupId });
}

export function downloadGroupImportTemplate() {
  return get(ApiList.groupImportTemplate, {}, { downloadFile: true });
}

export function searchOrg(params) {
  return post(ApiList.orgSearch, params);
}

export function searchGroupOrg(params) {
  return post(ApiList.groupOrgSearch, params);
}

export function queryDictItemPage(params) {
  return post("it-authcenter/dict/item/query/page", params);
}
