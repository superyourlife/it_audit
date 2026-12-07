import ApiList from "./url.config";
import { httpClient } from "@szkingdom.koca/template/utils";
import {
  getGroupDetail,
  queryGroupPage,
  searchOrg,
  unwrapResponseData,
} from "/@/projects/warning-notice/services/api";

function post<T = any>(url: string, data: Record<string, any> = {}) {
  return httpClient.post<T>(url, data);
}

function get<T = any>(url: string, params: Record<string, any> = {}) {
  return httpClient.get<T>(url, params);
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

export function queryWorkNoticePage(params: Record<string, any>) {
  return post(ApiList.regulatorPage, params);
}

export function queryRegulatorReportYears() {
  return get(ApiList.regulatorReportYear);
}

export function queryReportFormOptions() {
  return post(ApiList.dataReportQuery, {
    indicatorLevels: ["1", "2"],
  });
}

export interface ReportFormOption {
  label: string;
  value: string;
  parentCode?: string;
  indicatorLevel?: string;
  updateFrequency?: string;
  hasChildren?: boolean;
}

export const OTHER_REPORT_FORM_CODE = "3010000";
const WHOLE_FORM_CODES = new Set([
  "1010000", "1030000", "1060000", "1080000", "1090000", "1100000",
]);
const CHANGE_WHOLE_FORM_CODES = new Set(["1010000", "1080000"]);
export type ReportFormFrequency = "定期" | "变更";

export interface ReportFormGroup {
  code: string;
  label: string;
  options: ReportFormOption[];
  standalone: boolean;
}

export function queryPeriodicNoticeFormOptions() {
  return post(ApiList.dataReportQuery, {
    indicatorLevels: ["1", "2"],
    updateFrequencies: ["定期", "混合"],
  });
}

export function queryNoticeFormOptions() {
  return post(ApiList.dataReportQuery, {
    indicatorLevels: ["1", "2"],
    updateFrequencies: ["定期", "变更", "混合"],
  });
}

export function normalizePeriodicNoticeFormOptions(res: unknown): ReportFormOption[] {
  return normalizePeriodicNoticeFormGroups(res).flatMap((group) => group.options);
}

export function normalizePeriodicNoticeFormGroups(res: unknown): ReportFormGroup[] {
  return normalizeNoticeFormGroups(res, "定期");
}

export function normalizeNoticeFormGroups(
  res: unknown,
  frequency: ReportFormFrequency,
): ReportFormGroup[] {
  const nodes = new Map<string, ReportFormOption>();
  normalizeReportFormOptions(res).forEach((node) => {
    if (!nodes.has(node.value)) nodes.set(node.value, node);
  });
  const children = new Map<string, ReportFormOption[]>();
  nodes.forEach((node) => {
    if (node.indicatorLevel !== "2" || node.updateFrequency !== frequency || !node.parentCode) {
      return;
    }
    if (WHOLE_FORM_CODES.has(node.parentCode)) return;
    const siblings = children.get(node.parentCode) || [];
    siblings.push(node);
    children.set(node.parentCode, siblings);
  });
  const groups: ReportFormGroup[] = [];
  nodes.forEach((node) => {
    if (node.indicatorLevel !== "1") return;
    if (node.value === OTHER_REPORT_FORM_CODE && frequency !== "定期") return;
    if (
      WHOLE_FORM_CODES.has(node.value) &&
      (node.updateFrequency !== frequency ||
        CHANGE_WHOLE_FORM_CODES.has(node.value) !== (frequency === "变更"))
    ) {
      return;
    }
    const options = children.get(node.value) || [];
    const standalone =
      node.value === OTHER_REPORT_FORM_CODE ||
      (node.updateFrequency === frequency &&
        (WHOLE_FORM_CODES.has(node.value) || (node.hasChildren === false && !options.length)));
    if (standalone || options.length) {
      groups.push({
        code: node.value,
        label: node.label,
        options: standalone ? [node] : options,
        standalone,
      });
    }
  });
  // 301继续使用已有附件流程；不伪造普通目录或用编码前缀推断归属。
  if (frequency === "定期" && !groups.some((group) => group.code === OTHER_REPORT_FORM_CODE)) {
    const other = nodes.get(OTHER_REPORT_FORM_CODE) || {
      label: "其他",
      value: OTHER_REPORT_FORM_CODE,
    };
    groups.push({ code: other.value, label: other.label, options: [other], standalone: true });
  }
  return groups;
}

export function selectedReportFormOptions(codes: string[], options: ReportFormOption[]) {
  const labels = new Map(options.map((option) => [option.value, option.label]));
  return [...new Set(codes)].map((value) => ({
    value,
    label: labels.get(value) || (value === OTHER_REPORT_FORM_CODE ? "其他" : value),
  }));
}

export function normalizeSelectedFormCodes(value: unknown): string[] {
  const values = Array.isArray(value) ? value : String(value ?? "").split(/[,，;；]/);
  return [
    ...new Set(
      values
        .map((item) => {
          const code =
            typeof item === "object" && item !== null
              ? (item.categoryCode ?? item.formCode ?? item.code ?? item.value ?? "")
              : item;
          return String(code ?? "").trim();
        })
        .filter(Boolean),
    ),
  ];
}

export function normalizeReportFormOptions(res: any): ReportFormOption[] {
  // 业务错误也可能以HTTP 200返回，不能将错误载荷当成空目录后只补301。
  let response = res;
  for (let index = 0; index < 6 && response && !Array.isArray(response); index += 1) {
    if (response.code !== undefined && String(response.code) !== "0") {
      throw new Error(response.msg || "填报表单目录查询失败");
    }
    const next = response.body ?? response.data ?? response.result;
    if (next === undefined || next === response) break;
    response = next;
  }
  const payload = unwrapResponseData(res);
  const rows = Array.isArray(payload)
    ? payload
    : payload?.records || payload?.rows || payload?.list || payload?.data || [];
  return (Array.isArray(rows) ? rows : [])
    .map((item: any) => {
      const label = String(
        item?.indicatorName ??
          item?.categoryName ??
          item?.itemName ??
          item?.label ??
          item?.name ??
          "",
      ).trim();
      const rawValue = String(
        item?.indicatorCode ??
          item?.categoryCode ??
          item?.itemCode ??
          item?.value ??
          item?.code ??
          item?.id ??
          "",
      ).trim();
      return {
        label,
        value: rawValue,
        ...(item?.parentCode != null ? { parentCode: String(item.parentCode).trim() } : {}),
        ...(item?.indicatorLevel != null
          ? { indicatorLevel: String(item.indicatorLevel).trim() }
          : {}),
        ...(item?.updateFrequency != null
          ? { updateFrequency: String(item.updateFrequency).trim() }
          : {}),
        ...(item?.hasChildren != null
          ? { hasChildren: [true, 1, "1"].includes(item.hasChildren) }
          : {}),
      };
    })
    .filter((item) => item.label && item.value);
}

export function normalizeReportYears(res: any) {
  const payload = res?.body ?? res?.data?.body ?? res?.data ?? [];
  const rows = Array.isArray(payload)
    ? payload
    : payload?.records || payload?.rows || payload?.list || [];
  const years = (Array.isArray(rows) ? rows : [])
    .map((item: any) => String(item?.reportYear ?? item?.year ?? item ?? "").trim())
    .filter(Boolean);
  return [...new Set<string>(years)].sort((left, right) => right.localeCompare(left));
}

export function getWorkNoticeDetail(noticeId: string, orgCode = "") {
  return post(ApiList.regulatorDetail, {
    noticeId,
    ...(orgCode.trim() ? { orgCode: orgCode.trim() } : {}),
  });
}

export function queryWorkNoticeOrgPage(params: Record<string, any>) {
  return post(ApiList.regulatorOrgPage, params);
}

export function queryOrgTypeDict(params: Record<string, any>) {
  return post("it-authcenter/dict/item/query/page", params);
}

export function queryWorkNoticeOrgSearch(params: Record<string, any>) {
  return post("it-situation/api/warning-notice/org/search", params);
}

export function saveWorkNotice(params: Record<string, any>) {
  return post(ApiList.saveNotice, params);
}

export function urgeWorkNotice(params: Record<string, any>) {
  return post(ApiList.urgeNotice, params);
}

export function queryInstitutionWorkNoticePage(params: Record<string, any>) {
  return post(ApiList.institutionPage, params);
}

export function getInstitutionWorkNoticeDetail(noticeId: string, orgCode = "") {
  return post(ApiList.institutionDetail, { noticeId, orgCode });
}

export { getGroupDetail, queryGroupPage, searchOrg, unwrapResponseData };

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
  const payload = res.body ?? res.data ?? res.result ?? res;
  return payload === res ? payload : unwrapPagePayload(payload);
}

function hasPageShape(value: any) {
  return (
    Array.isArray(value?.data) ||
    Array.isArray(value?.list) ||
    Array.isArray(value?.records) ||
    Array.isArray(value?.rows) ||
    value?.total !== undefined ||
    value?.totalCount !== undefined
  );
}
