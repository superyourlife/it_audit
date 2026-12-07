import ApiList from "../url.config";
import { httpClient } from "@szkingdom.koca/template/utils";

export function buildSlashHeader(data) {
  return httpClient?.post(ApiList.buildSlashHeader, data);
}

export function uploadImg2Oss(formData) {
  return httpClient?.post(ApiList.uploadImg2Oss, formData);
}

export function queryDataSubjectTree() {
  return httpClient?.get(ApiList.queryDataSubjectTree, {});
}

export function queryDataSubjectParamList(id) {
  return httpClient?.get(ApiList.queryDataSubjectParamList, { id });
}

export function queryDataSubjectFieldList(data) {
  return httpClient?.get(ApiList.queryDataSubjectFieldList, data);
}

export function queryReportMeta(id) {
  return httpClient?.get(ApiList.queryReportMeta, { id });
}

export function saveReportMeta(data) {
  return httpClient?.post(ApiList.saveReportMeta, data);
}

export function querySysParamList() {
  return httpClient?.post(ApiList.querySysParamList, {});
}

export function queryDictList() {
  return httpClient?.get(ApiList.queryDictList, {});
}

export function changeReportName(data) {
  return httpClient?.post(ApiList.editReport, data);
}

export function uploadFile(formData) {
  return httpClient?.post(ApiList.uploadImg, formData);
}

export function queryImagePage(data) {
  return httpClient?.post(ApiList.imgList, data);
}

export function querySignList() {
  return httpClient?.get(ApiList.signList, {});
}

export function getFontFileList() {
  return httpClient?.post(ApiList.fontFileList, {});
}
