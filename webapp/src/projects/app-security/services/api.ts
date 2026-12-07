import { httpClient } from "@szkingdom.koca/template/utils";
import { apiUrl, dictUrl, permissionsUrl, departmentUrl } from "./url.config";
import { readPage, unwrapData } from "./response";
import type {
  AppSecurityKind,
  QueryParams,
  SecurityRecord,
  Attachment,
  DatasetSummary,
  ImportResult,
  AppSecurityPermissions,
  UserDepartment,
} from "../types";

export async function queryPermissions() {
  return unwrapData<AppSecurityPermissions>(await httpClient.post(permissionsUrl, {}));
}

export async function queryDepartments(params: QueryParams) {
  return readPage<UserDepartment>(await httpClient.post(`${departmentUrl}/page`, params));
}

export function saveDepartment(userNo: string, departmentCode: string) {
  return httpClient.post(`${departmentUrl}/save`, { userNo, departmentCode });
}

export function removeDepartment(userNo: string) {
  return httpClient.post(`${departmentUrl}/remove`, { userNo });
}

export async function queryPage(kind: AppSecurityKind, params: QueryParams) {
  return readPage<SecurityRecord>(await httpClient.post(apiUrl(kind, "page"), params));
}

export async function queryDetail(kind: AppSecurityKind, id: string) {
  return unwrapData<SecurityRecord>(await httpClient.post(apiUrl(kind, "detail"), { id }));
}

export function saveRecord(
  kind: AppSecurityKind,
  data: Record<string, string | Attachment[]>,
  create = false,
) {
  return httpClient.post(apiUrl(kind, create ? "save" : "update"), data);
}

export function deleteRecord(kind: AppSecurityKind, id: string) {
  return httpClient.post(apiUrl(kind, "delete"), { id });
}

export async function queryDict() {
  return unwrapData<Record<string, string[]>>(await httpClient.post(dictUrl, {}));
}

export async function queryBureaus(kind: Exclude<AppSecurityKind, "news">): Promise<string[]> {
  // 请求适配器会把 body 数组转成 { total, data }，与列表共用数组解析。
  const { rows: names } = readPage<string>(await httpClient.post(apiUrl(kind, "bureaus"), {}));
  return [...new Set(names.filter((name) => name.trim()))];
}

export async function querySummary(kind: AppSecurityKind) {
  return unwrapData<DatasetSummary>(await httpClient.post(apiUrl(kind, "summary"), {}));
}

export function exportRecords(kind: AppSecurityKind, filters: QueryParams) {
  return httpClient.post(apiUrl(kind, "export"), filters, { downloadFile: true });
}

export function downloadTemplate(kind: AppSecurityKind) {
  return httpClient.post(apiUrl(kind, "import-template"), {}, { downloadFile: true });
}

export async function importRecords(kind: AppSecurityKind, file: File) {
  const form = new FormData();
  form.append("file", file);
  const result = await httpClient.post(apiUrl(kind, "import"), form, {
    headers: { contentType: false, processData: false },
    config: { timeout: 120000 },
  });
  return unwrapData<ImportResult>(result);
}
