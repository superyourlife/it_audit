export interface ActiveObjectPageQuery {
  domainId: string;
  keyword?: string;
  pageNum: number;
  pageSize: number;
  state: "1";
}

export function buildActiveObjectPageQuery(
  domainId: string,
  keyword: string,
  pageNum = 1,
  pageSize = 50,
): ActiveObjectPageQuery {
  return {
    domainId,
    keyword: keyword.trim() || undefined,
    pageNum: Math.max(1, pageNum),
    pageSize: Math.max(1, pageSize),
    state: "1",
  };
}
