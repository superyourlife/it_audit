import ApiList from "../url.config";
import { http } from "/@/projects/report-base/http";

export function queryReportSchema(id, params) {
  return http?.post(ApiList.queryReportSchema.replace("{id}", id), params);
}

export function exportFile(id, params, options) {
  return http?.post(
    ApiList.export,
    {
      idList: [id],
      ...params,
    },
    options,
  );
}

export function queryReportMeta(id) {
  return http?.get(ApiList.queryReportMeta, { id });
}

export function queryReportParams(id) {
  return http?.post(ApiList.queryReportParamDefault.replace("{id}", id), {});
}
