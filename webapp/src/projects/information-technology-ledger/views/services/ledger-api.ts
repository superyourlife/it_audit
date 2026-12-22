import { httpClient } from "@szkingdom.koca/template/utils";

const ledgerBaseUrl = "it-situation/api/ledger";

export interface LedgerPageQuery {
  recordId?: string;
  reportYear?: string;
  reportPeriod?: string;
  orgCode?: string;
  orgNameOrCode?: string;
  csrcRegionName?: string;
  orgType?: string;
  keyword?: string;
  pageNum: number;
  pageSize: number;
}

const postPage = (path: string, params: LedgerPageQuery) =>
  httpClient.post(`${ledgerBaseUrl}/${path}/page`, params);

const postExport = (path: string, params: Omit<LedgerPageQuery, "pageNum" | "pageSize">) =>
  httpClient.post(`${ledgerBaseUrl}/${path}/export`, params, { downloadFile: true });

export const queryInstitutionAssetPage = (params: LedgerPageQuery) =>
  postPage("institution-asset", params);
export const exportInstitutionAsset = (params: Omit<LedgerPageQuery, "pageNum" | "pageSize">) =>
  postExport("institution-asset", params);
export const queryRiskManagementPage = (params: LedgerPageQuery) =>
  postPage("risk-management", params);
export const queryRiskManagementDetail = (params: { reportYear: string; orgCode: string }) =>
  httpClient.post(`${ledgerBaseUrl}/risk-management/detail`, params);
export const exportRiskManagementDetail = (params: { reportYear: string; orgCode: string }) =>
  httpClient.post(`${ledgerBaseUrl}/risk-management/detail/export`, params, { downloadFile: true });
export const exportRiskManagement = (params: Omit<LedgerPageQuery, "pageNum" | "pageSize">) =>
  postExport("risk-management", params);
export const queryInternetAssetPage = (params: LedgerPageQuery) =>
  postPage("internet-asset", params);
export const queryInternetAssetDetail = (params: {
  reportYear: string;
  orgCode: string;
}) => httpClient.post(`${ledgerBaseUrl}/internet-asset/detail`, params);
export const exportInternetAsset = (params: Omit<LedgerPageQuery, "pageNum" | "pageSize">) =>
  postExport("internet-asset", params);
export const queryLedgerFilterOptions = () =>
  httpClient.post(`${ledgerBaseUrl}/institution-asset/filter-options`, {});

export interface InternetAssetRow {
  recordId: string | null;
  parentId?: string | null;
  orgCode: string;
  reportYear: string;
  orgName: string | null;
  orgType: string | null;
  csrcRegionName: string | null;
  internetAddressSegment: string | null;
  internetDomain: string | null;
}

export interface InternetAssetDetailRow extends InternetAssetRow {
  recordId: string;
  internetAddressSegments: string[];
  internetDomains: string[];
}

export function normalizeInternetAssetDetail(res: unknown): InternetAssetDetailRow {
  const payload = unwrapResult(res);
  if (
    !Array.isArray(payload?.internetAddressSegments) ||
    !Array.isArray(payload?.internetDomains) ||
    typeof payload?.recordId !== "string" ||
    !/^[1-9]\d*$/.test(payload.recordId) ||
    typeof payload?.orgCode !== "string" ||
    !payload.orgCode.trim() ||
    typeof payload?.reportYear !== "string" ||
    !payload.reportYear.trim()
  )
    throw new Error("互联网资产详情响应无效");
  return payload;
}

export function normalizeLedgerFilterOptions(res: any) {
  const payload = unwrapResult(res);
  const normalizeStrings = (value: any) =>
    (Array.isArray(value) ? value : []).map((item) => String(item ?? "").trim()).filter(Boolean);
  return {
    reportYears: normalizeStrings(payload?.reportYears).sort((left, right) =>
      right.localeCompare(left, undefined, { numeric: true }),
    ),
    csrcRegionNames: normalizeStrings(payload?.csrcRegionNames),
    orgTypes: normalizeStrings(payload?.orgTypes),
  };
}

export function normalizeLedgerPage(res: any) {
  const payload = unwrapPage(res);
  const rows = Array.isArray(payload)
    ? payload
    : payload?.data || payload?.rows || payload?.records || payload?.list || [];
  const normalizedRows = Array.isArray(rows) ? rows : [];
  return {
    rows: normalizedRows,
    total: Number(payload?.total ?? payload?.totalCount ?? normalizedRows.length ?? 0),
  };
}

function unwrapPage(res: any): any {
  if (!res || Array.isArray(res)) return res || {};
  if (
    Array.isArray(res.data) ||
    Array.isArray(res.rows) ||
    Array.isArray(res.records) ||
    Array.isArray(res.list) ||
    res.total !== undefined ||
    res.totalCount !== undefined
  )
    return res;
  const payload = res.body ?? res.data ?? res.result;
  return payload === undefined || payload === res ? res : unwrapPage(payload);
}

function unwrapResult(res: any): any {
  if (!res || typeof res !== "object") return {};
  if (
    Array.isArray(res.reportYears) ||
    Array.isArray(res.csrcRegionNames) ||
    Array.isArray(res.orgTypes)
  )
    return res;
  const payload = res.body ?? res.data?.body ?? res.data ?? res.result;
  return payload === undefined || payload === res ? res : unwrapResult(payload);
}
