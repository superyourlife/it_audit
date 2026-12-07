import ApiList from "/@/projects/report-bi/api";
import { httpClient } from "@szkingdom.koca/template/utils";

export async function getGroupTree(data) {
  return httpClient?.get(ApiList.groupTree, data);
}

export async function createGroupTree(data) {
  return httpClient?.post(ApiList.groupCreate, data);
}

export async function updateGroupTree(data) {
  return httpClient?.post(ApiList.groupUpdate, data);
}

export async function deleteGroupTree(data) {
  return httpClient?.post(ApiList.groupDelete, data);
}

export async function queryTableList(data) {
  return httpClient?.post(ApiList.tableList, data);
}

export async function createTable(data, option) {
  return httpClient?.post(ApiList.tableCreate, data, option);
}

export async function updateTable(data) {
  return httpClient?.post(ApiList.tableUpdate, data);
}

export async function deleteTable(data) {
  return httpClient?.post(ApiList.tableDelete, data);
}

export function copyReport(data) {
  return httpClient?.post(ApiList.tableCopy, data);
}

export async function exportTables(data) {
  return httpClient?.post(ApiList.getTableFiles, data, { downloadFile: true });
}

export async function printTables(data) {
  return httpClient?.post(ApiList.getTableFiles, data, {
    config: {
      responseType: "arraybuffer",
    },
  });
}

export function queryHeaderConfig(reportId) {
  return httpClient?.get(ApiList.queryHeaderConfig.replace("{id}", reportId), {});
}

export function saveHeaderConfig(data) {
  return httpClient?.post(ApiList.saveHeaderConfig, data);
}
