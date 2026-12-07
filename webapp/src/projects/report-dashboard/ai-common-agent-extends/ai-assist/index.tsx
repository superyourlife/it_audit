import { defineComponent, watch, onMounted, provide, inject, computed, ref } from "vue";
import { cloneDeep, set } from "lodash-es";
import { useAgent } from "@/projects/admin-ai-common-agent/hooks/useAgent";
import { useAgentStoreWithOut } from "@/projects/admin-ai-common-agent/store/agent";
import { useConversationStoreWithOut } from "@/projects/admin-ai-common-agent/store/conversation";
import { getAgentHistoryMessages } from "@/projects/admin-ai-common-agent/api";
import { formatTime, processThinkTag } from "@/projects/admin-ai-common-agent/utils";
import MessageList from "@/projects/admin-ai-common-agent/components/base/message-list";
import Sender from "@/projects/admin-ai-common-agent/components/base/sender";
import NewConversation from "@/projects/admin-ai-common-agent/components/base/new-conversation";
import "./index.scss";

export function useCommonAgent({ getInitRunId, onRunIdChange, onInitEmptyTalk }) {
  const appConfig: any = (window as any)?.__PRODUCTION__KOCA__CONF__?.APP_CONFIG;
  const provider = appConfig?.BI_ASSIST_PROVIDER;
  const agentKey = appConfig?.BI_ASSIST_KEY;
  const loading = ref(false);
  let hasInit = false;

  useAgent("bi");
  const agentStore = useAgentStoreWithOut();
  const conversationStore = useConversationStoreWithOut();

  const normalizeMessages = (messages: any[]) => {
    return messages.map((message) => {
      if (message.role === "user") {
        return conversationStore.buildUserMessage(message.message, {
          createdAt: formatTime(message.createdAt),
          rating: message.rating,
        });
      } else {
        return conversationStore.buildAssistantMessage(processThinkTag(message.message), {
          id: message.messageId,
          createdAt: formatTime(message.createdAt),
          rating: message.rating,
          result: {
            docs: message.resources || [],
          },
        });
      }
    });
  };

  watch(
    () => conversationStore?.runId,
    () => {
      if (!hasInit) return;
      if (conversationStore?.runId) {
        onRunIdChange(conversationStore.runId);
      }
    },
  );

  const init = async (runId) => {
    // Ensure modules are loaded
    if (!conversationStore) return;

    conversationStore.reset(false);
    if (!runId) {
      onInitEmptyTalk?.();
      return;
    }
    try {
      loading.value = true;
      const response = await getAgentHistoryMessages({
        provider: provider,
        key: agentKey,
        runId: runId,
      });
      const data = response?.data || [];
      conversationStore.setMessages(normalizeMessages(data));
      conversationStore.setRunId(runId);
      // 获取最后一条Assistant消息的messageId作为父消息id
      const lastMessage = data.reverse().find((message) => message.role === "assistant");
      if (lastMessage) {
        conversationStore.setParentMessageId(lastMessage.messageId);
      }
      conversationStore.setRunId(runId);
    } catch (e) {
      console.error(e);
    } finally {
      loading.value = false;
    }
  };

  onMounted(async () => {
    try {
      loading.value = true;
      agentStore.selectAgent(provider, agentKey);
      await init(getInitRunId());
    } catch (e) {
      console.error("Failed to load AI agent modules:", e);
    } finally {
      hasInit = true;
      loading.value = false;
    }
  });

  return {
    loading,
    agentStore,
    conversationStore,
  };
}

export default defineComponent({
  name: "ai",
  props: {
    pickId: {
      type: String,
      default: "",
    },
  },
  setup(props) {
    const layout = inject<any>("layout");

    const currentTarget = computed(() => {
      return layout.value.find((i) => i.i === props.pickId);
    });

    const datasetId = computed(() => {
      return currentTarget.value?.config?.datasetId;
    });

    const businessType = computed(() => "bi");
    const { loading, conversationStore } = useCommonAgent({
      onRunIdChange(id) {
        if (currentTarget.value && currentTarget.value.config) {
          currentTarget.value.config.runId = id;
        }
      },
      getInitRunId: () => currentTarget.value?.config?.runId,
      onInitEmptyTalk: () => setInitConfig(),
    });

    const applyChart = (data) => {
      if (!currentTarget.value) return;
      currentTarget.value.config = cloneDeep(data);
    };

    const setInitConfig = () => {
      set(conversationStore.config, "form.initConfig", JSON.stringify(currentTarget.value.config));
    };

    const newConversation = () => {
      if (currentTarget.value && currentTarget.value.config) {
        currentTarget.value.config.runId = null;
        setInitConfig();
      }
    };

    provide("assistContext", {
      datasetId,
      applyChart,
      businessType,
    });

    return () => {
      return (
        <div class="bi-ai-assist" style="--agent-drawer-width: 500px" v-loading={loading.value}>
          <MessageList />
          <div class="bi-ai-assist__toolbar">
            <NewConversation onClick={newConversation} />
          </div>
          <Sender />
        </div>
      );
    };
  },
});
