type ErrorRecord = Record<string, any>;

function firstText(...values: unknown[]): string {
  return values.find((value): value is string => typeof value === "string" && value.trim() !== "") || "";
}

export function getRequestErrorMessage(error: ErrorRecord, requestUrl = ""): string {
  const responseData =
    error.response?.data && typeof error.response.data === "object"
      ? error.response.data
      : {};

  const message = firstText(
    error.detail,
    responseData.detail,
    error.msg,
    responseData.msg,
    error.message,
    responseData.message,
  );

  // 通知下发的占用明细保留在原始响应及错误日志中，页面只显示操作提示。
  if (
    /(?:^|\/)api\/work-notice\/regulator\/save(?:[?#]|$)/.test(requestUrl) &&
    message.trim().startsWith("同年度存在审核未结束的填报任务")
  ) {
    return "同年度存在审核未结束的填报任务，请重新选择填报项或指定报告期";
  }
  return message;
}
