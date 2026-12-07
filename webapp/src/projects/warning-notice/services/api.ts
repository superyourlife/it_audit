import ApiList from "./url.config";
import type { NoticeForm, FormRow } from "../custom-form/types";
import { httpClient } from "@szkingdom.koca/template/utils";

export async function loadDefaultForm(): Promise<NoticeForm> { return unwrapResponseData(await httpClient.post(ApiList.formDefault, {})); }
export function downloadFormTemplate() { return httpClient.post(ApiList.formDownload, {}, { downloadFile: true }); }
export async function parseFormTemplate(file: File): Promise<NoticeForm> {
  const body = new FormData();
  body.append("file", file);
  return unwrapResponseData(await httpClient.post(ApiList.formParse, body, { headers: { contentType: false, processData: false } }));
}
export function saveFormRows(receiptId: string, revision: number, rows: FormRow[], submit: boolean) {
  return post(submit ? ApiList.formSubmit : ApiList.formDraft, { receiptId, revision, rows });
}
export function reviewForm(receiptId: string, revision: number, decision: string, opinion: string) {
  return post(ApiList.formReview, { receiptId, revision, decision, opinion });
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

export function queryRegulatorPage(params) {
  return post(ApiList.regulatorPage, params);
}

export function searchRegulatorCcInfo(params: Record<string, any> = {}) {
  return get(ApiList.regulatorCcInfoSearch, params);
}

export function queryRegulatorCcList(params: Record<string, any>) {
  return post(ApiList.regulatorCcList, params);
}

export function getRegulatorCcDetail(noticeId: string) {
  return post(ApiList.regulatorCcDetail, { noticeId });
}

export function publishNotice(params) {
  return post(ApiList.publish, params);
}

export function getRegulatorDetail(noticeId: string) {
  return post(ApiList.regulatorDetail, { noticeId });
}

export function exportRegulatorDetail(noticeId: string, isForWard: 0 | 1) {
  return httpClient.post(ApiList.regulatorDetailExport, { noticeId, isForWard }, { downloadFile: true });
}

export function getRegulatorFeedbackDetail(receiptId: string) {
  return post(ApiList.regulatorFeedbackDetail, { receiptId });
}

export function queryRegulatorReceipts(params) {
  return post(ApiList.regulatorReceiptList, params);
}

export function urgeNotice(params) {
  return post(ApiList.urge, params);
}

export function submitAudit(params) {
  return post(ApiList.submitAudit, params);
}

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

export function queryInstitutionPage(params) {
  return post(ApiList.institutionPage, params);
}

export function queryInstitutionTypeSummary(params) {
  return post(ApiList.institutionTypeSummary, params);
}

export function getInstitutionDetail(receiptId: string, orgCode = "") {
  return post(ApiList.institutionDetail, { receiptId, orgCode });
}

export function submitFeedback(params) {
  return post(ApiList.submitFeedback, params);
}

export function submitInstitutionAudit(params: {
  noticeId: string;
  orgCode: string;
  auditResult: string;
  auditOpinion: string;
}) {
  return post(ApiList.institutionAudit, params);
}

export function forwardInstitutionNotice(params: {
  noticeId: string;
  orgCode: string;
  orgName: string;
  orgType: string;
  targetOrgs: Array<Record<string, any>>;
  csrcRegionName: string;
}) {
  return post(ApiList.institutionForward, params);
}

export function queryFeedbackHistory(params) {
  return post(ApiList.institutionPage, { ...params, feedbackStatus: "SUBMITTED" });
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
