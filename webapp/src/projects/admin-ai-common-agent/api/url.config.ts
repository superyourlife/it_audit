const { AI_COMMON_AGENT_URL_PREFIX = "" } =
  (window as any).__PRODUCTION__KOCA__CONF__?.MODULE_API_PREFIX ?? {};

const ApiList = {
  agentList: "ai-assist/agent/list",
  agentInfo: "ai-assist/agent/info",
  agentHistory: "ai-assist/agent/history",
  agentHistoryMessages: "ai-assist/agent/history/messages",
  agentHistoryDelete: "ai-assist/agent/history/delete",
  agentFileDownload: "ai-assist/agent/file",
  agentFeedback: "ai-assist/agent/feedback",
  agentChat: "ai-assist/agent/chat",
};

for (const key in ApiList) {
  ApiList[key] = AI_COMMON_AGENT_URL_PREFIX + ApiList[key];
}

export default ApiList;
