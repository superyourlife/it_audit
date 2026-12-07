import ApiList from "./url.config";
import { httpClient } from "@szkingdom.koca/template/utils";

export function getAgentList() {
  return httpClient?.post(ApiList.agentList, {});
}

export function getAgentInfo(data: any) {
  return httpClient?.post(ApiList.agentInfo, data);
}

export function getAgentHistory(data) {
  return httpClient?.post(ApiList.agentHistory, data);
}

export function getAgentHistoryMessages(data: any) {
  return httpClient?.post(ApiList.agentHistoryMessages, data);
}

export function deleteAgentHistory(data: any) {
  return httpClient?.post(ApiList.agentHistoryDelete, data);
}

export function downloadAgentFile(data: any) {
  // @ts-ignore
  return httpClient?.request(
    {
      method: "POST",
      url: ApiList.agentFileDownload,
      data: data,
      responseType: "arraybuffer",
    },
    {
      timeout: 5 * 60 * 1000,
    },
  );
}

export function feedbackAgent(data: any) {
  return httpClient?.post(ApiList.agentFeedback, data);
}

export function chatAgent(data) {
  return httpClient?.post(ApiList.agentChat, data);
}
