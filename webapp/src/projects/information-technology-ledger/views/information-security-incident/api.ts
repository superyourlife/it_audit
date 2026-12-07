import { httpClient } from "@szkingdom.koca/template/utils";

const baseUrl = "it-situation/api/ledger/security-event";

export interface SecurityEventQuery {
  eventType?: string;
  eventLevel?: string;
  aiModelRelated?: string;
  changeRelated?: string;
  occurredStart?: string;
  occurredEnd?: string;
  keyword?: string;
  pageNum: number;
  pageSize: number;
}

export const querySecurityEventPage = (params: SecurityEventQuery) =>
  httpClient.post(`${baseUrl}/page`, params);

export const saveSecurityEvent = (params: Record<string, any>) =>
  httpClient.post(`${baseUrl}/save`, params);

export const updateSecurityEvent = (params: Record<string, any>) =>
  httpClient.post(`${baseUrl}/update`, params);

export const deleteSecurityEvent = (id: string) =>
  httpClient.post(`${baseUrl}/delete`, { id });

export const batchDeleteSecurityEvents = (ids: string[]) =>
  httpClient.post(`${baseUrl}/batch-delete`, { ids });

export const querySecurityEventDict = () => httpClient.post(`${baseUrl}/dict`, {});

export const exportSecurityEvents = (params: SecurityEventQuery) =>
  httpClient.post(`${baseUrl}/export`, params, { downloadFile: true });

export function normalizePageResult(res: any) {
  const payload = unwrapPayload(res);
  const rows = Array.isArray(payload)
    ? payload
    : payload?.data || payload?.list || payload?.records || payload?.rows || [];
  const normalizedRows = Array.isArray(rows) ? rows : [];
  return {
    rows: normalizedRows,
    total: Number(payload?.total ?? payload?.totalCount ?? normalizedRows.length ?? 0),
  };
}

export function normalizeDictResult(res: any) {
  const payload = unwrapPayload(res);
  return payload && !Array.isArray(payload) ? payload : {};
}

function unwrapPayload(res: any): any {
  if (!res || Array.isArray(res)) return res || {};
  if (hasBusinessShape(res)) return res;
  const payload = res.body ?? res.data ?? res.result;
  return payload === undefined || payload === res ? res : unwrapPayload(payload);
}

function hasBusinessShape(value: any) {
  return Array.isArray(value?.data)
    || Array.isArray(value?.list)
    || Array.isArray(value?.records)
    || Array.isArray(value?.rows)
    || value?.total !== undefined
    || value?.totalCount !== undefined
    || value?.SEC_EVENT_TYPE !== undefined
    || value?.SEC_EVENT_LEVEL !== undefined;
}
