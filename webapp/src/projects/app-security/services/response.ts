// 同时兼容框架 Result.body 和 HTTP 客户端外层 data；分页层不能误拆为数据数组。
export function unwrapData<T>(response: unknown): T {
  let value = response;
  for (let i = 0; i < 6 && value && typeof value === "object" && !Array.isArray(value); i++) {
    const record = value as Record<string, unknown>;
    if (record.total !== undefined || record.totalCount !== undefined) break;
    const next = record.body ?? record.data ?? record.result;
    if (next === undefined || next === value) break;
    value = next;
  }
  return value as T;
}

export function readPage<T>(response: unknown): { rows: T[]; total: number } {
  const payload = unwrapData<Record<string, unknown> | T[]>(response);
  if (Array.isArray(payload)) return { rows: payload, total: payload.length };
  const rows = payload?.data ?? payload?.rows ?? payload?.records ?? payload?.list;
  return {
    rows: Array.isArray(rows) ? rows : [],
    total: Number(payload?.total ?? payload?.totalCount ?? (Array.isArray(rows) ? rows.length : 0)),
  };
}

export function errorText(error: unknown): string {
  if (error instanceof Error && error.message) return error.message;
  return "操作失败，请稍后重试";
}
