// Interface data format used to return a unified format
// 数据请求结构类型
export function resultSuccess<T = Recordable>(result: T, { msg = "ok" } = {}) {
  return {
    code: 0,
    body: result,
    msg,
    type: "success",
  };
}

export function resultPageSuccess<T = any>(
  pageNum: number,
  pageSize: number,
  list: T[],
  { msg = "ok" } = {},
) {
  const pageData = pagination(pageNum, pageSize, list);

  return {
    ...resultSuccess({
      body: pageData,
      total: list.length,
    }),
    msg,
  };
}

export function resultError(msg = "Request failed", { code = -1, result = null } = {}) {
  return {
    code,
    body: result,
    msg,
    type: "error",
  };
}

export function pagination<T = any>(pageNo: number, pageSize: number, array: T[]): T[] {
  const offset = (pageNo - 1) * Number(pageSize);
  const ret =
    offset + Number(pageSize) >= array.length
      ? array.slice(offset, array.length)
      : array.slice(offset, offset + Number(pageSize));
  return ret;
}

export interface requestParams {
  url: string;
  body: any;
  headers?: { authorization?: string };
  query: any;
}

/**
 * @description 本函数用于从request数据中获取token，请根据项目的实际情况修改
 *
 */
export function getRequestToken({ headers }: requestParams): string | undefined {
  return headers?.authorization;
}
