import { httpClient } from "@szkingdom.koca/template/utils";
import type {
  AssetCatalog,
  AssetMetadata,
  AssetPage,
  AssetQuery,
  AssetRow,
  AssetStatistics,
  AssetFilterDefinitions,
} from "../types";

const baseUrl = "it-situation/api/ledger/asset-classification";

/** Only unwrap transport envelopes; a page/DTO's own data must not be discarded. */
export function assetPayload<T>(response: unknown): T {
  let value = response;
  for (
    let depth = 0;
    depth < 6 && value && typeof value === "object" && !Array.isArray(value);
    depth++
  ) {
    const object = value as Record<string, unknown>;
    if (
      "total" in object ||
      "groups" in object ||
      "columns" in object ||
      "series" in object ||
      "recordId" in object
    )
      break;
    if ("body" in object) value = object.body;
    else if ("result" in object) value = object.result;
    else if ("data" in object) value = object.data;
    else break;
  }
  return value as T;
}

const post = async <T>(path: string, params: unknown = {}): Promise<T> =>
  assetPayload<T>(await httpClient.post(`${baseUrl}/${path}`, params));
export const assetCatalog = () => post<AssetCatalog>("catalog");
export const assetMetadata = (query: AssetQuery) => post<AssetMetadata>("metadata", query);
export const assetFilterDefinitions = (query: AssetQuery) =>
  post<AssetFilterDefinitions>("filters", { groupCode: query.groupCode });
export const assetPage = (query: AssetQuery) => post<AssetPage>("page", query);
export const assetStatistics = (query: AssetQuery) => post<AssetStatistics>("statistics", query);
export const assetOptions = async (query: AssetQuery, code: string): Promise<string[]> => {
  // KOCA 将 body 数组映射为 data 并附加 total，直接取 data，避免被当成分页对象。
  const { data } = await httpClient.post<string[]>(
    `${baseUrl}/options?code=${encodeURIComponent(code)}`,
    query,
  );
  return data;
};
export async function downloadRectificationFile(fileCode: string) {
  const { default: fileApi } = await import(
    "../../../../admin-file-manage/views/file/url.config"
  );
  return httpClient.post(fileApi.fileDownload, { fileCode }, { downloadFile: true });
}

export const assetDetail = (query: AssetQuery) => post<AssetRow>("detail", query);
export const assetExport = (query: AssetQuery) =>
  httpClient.post(`${baseUrl}/export`, query, { downloadFile: true });
