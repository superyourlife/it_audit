import { defineStore } from "pinia";
import { store } from "@szkingdom.koca/template/store";
import { getAgentInfo, getAgentList } from "../api";
import { INTERNAL_CHAT_TYPE, ALL_COMPONENT_TYPES } from "../types";
import { getCurrentScope } from "vue";
import { injectLocal } from "../utils";

/**
 * Agent数据接口
 */
export interface AgentItem {
  provider: INTERNAL_CHAT_TYPE;
  key: string;
  name: string;
}

export const AGENT_STORE = "AGENT_STORE";

export function createAgentStore(storeId: string) {
  return defineStore(storeId, {
    state: () => ({
      agentList: [] as AgentItem[],
      agentListLoaded: false,
      currentAgent: "" as string,
      currentAgentInfo: null as any,
    }),
    getters: {
      welcomeMessage: (state) => state.currentAgentInfo?.welcomeMessage || "",
      questions: (state) => state.currentAgentInfo?.questions || [],
      meta: (state) => state.currentAgentInfo?.meta || {},
    },
    actions: {
      getMetaByType(type: ALL_COMPONENT_TYPES) {
        return this.meta[`${type}Config`] || {};
      },
      async fetchAgentList() {
        if (this.agentListLoaded) {
          return;
        }
        try {
          const response = await getAgentList();
          if (response?.data) {
            this.agentList = [
              ...response.data,
              {
                provider: "dida",
                key: "sql-assistant",
                name: "dida sql助手",
              },
            ];
            this.agentListLoaded = true;
          }
        } catch (error) {
          // console.error("获取agent列表失败:", error);
        } finally {
        }
      },
      extractAgentProviderAndKey() {
        if (!this.currentAgent) {
          return { provider: "", key: "" };
        }
        const [provider, key] = this.currentAgent.split(":");
        return { provider, key };
      },
      findIndexByProviderAndKey(provider: string, key: string) {
        return this.agentList.findIndex(
          (agent) => agent.provider === provider && agent.key === key,
        );
      },
      async selectAgent(provider: string, key: string) {
        try {
          if (provider === "dida" && key === "sql-assistant") {
            this.currentAgentInfo = {
              provider: "kllpKnowledge",
              key: "456",
              order: 0,
              name: "DIDA SQL助手",
              description: "DIDA SQL助手",
              welcomeMessage: "您好！我是DIDA SQL助手。我可以随时为您解答关于DIDA SQL的问题。",
              questions: ["创建开发任务", "创建测试任务", "创建发布任务"],
              meta: {
                messageListConfig: {
                  supportDocReference: false,
                  supportFeedback: true,
                },
                historyConfig: {
                  enabled: true,
                },
                deepThinkConfig: {
                  enabled: true,
                },
                modelSelectorConfig: {
                  enabled: true,
                  modelList: [
                    {
                      modelId: "gemini-3-pro",
                      name: "gemini-3-pro",
                      description: "gemini-3-pro",
                      temperatureEnabled: true,
                      topPEnabled: false,
                      maxTokensEnabled: true,
                    },
                  ],
                },
              },
            };
            this.currentAgent = `${provider}:${key}`;
            return;
          }
          // 请求获取agent信息
          const response = await getAgentInfo({
            provider,
            key,
          });
          if (response?.data) {
            this.currentAgentInfo = response.data;
            this.currentAgent = `${provider}:${key}`;
          }
        } catch (error) {
          // console.error("获取agent信息失败:", error);
        }
      },
      resetAgent() {
        this.currentAgent = "";
        this.currentAgentInfo = null;
      },
    },
  });
}

export function useAgentStoreWithOut(storeId?: string) {
  const scope = getCurrentScope();

  if (scope) {
    const useStore = injectLocal(AGENT_STORE);
    if (useStore) {
      return (useStore as Function)(store);
    }
  }

  if (storeId) {
    return createAgentStore(storeId);
  }
}
