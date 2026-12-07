import { defineStore } from "pinia";
import { store } from "@szkingdom.koca/template/store";
import {
  ALL_COMPONENT_TYPES,
  AssistantMessage,
  INTERNAL_COMPONENT_TYPE,
  UserMessage,
} from "../types";
import { AGUIEvent, EventType } from "../types";
import ApiList from "../api/url.config";
import { getJWT } from "@szkingdom.koca/template/utils";
import { v4 as uuidv4 } from "uuid";
import { ElMessage } from "element-plus";
import { formatTime } from "../utils/time";
import { hasThinkTag, processThinkTag, injectLocal } from "../utils";

const { AI_COMMON_AGENT_URL_PREFIX = "" } =
  (window as any).__PRODUCTION__KOCA__CONF__?.MODULE_API_PREFIX ?? {};

export const CONVERSATION_STORE = "CONVERSATION_STORE";

export function createConversationStore(storeId: string) {
  return defineStore(storeId, {
    state: () => ({
      query: "" as string,
      messages: [] as any[],
      config: {} as { [key in INTERNAL_COMPONENT_TYPE]?: any },
      stream: true,
      runId: "" as string,
      parentMessageId: "" as string,
      loading: false,
    }),
    getters: {
      deepThink: (state) => state.config[INTERNAL_COMPONENT_TYPE.deepThink],
      modelSelector: (state) => state.config[INTERNAL_COMPONENT_TYPE.modelSelector],
    },
    actions: {
      getConfig(key: ALL_COMPONENT_TYPES) {
        return this.config[key];
      },
      setConfig(key: ALL_COMPONENT_TYPES, val: any) {
        this.config[key] = val;
      },
      setDeepThink(val) {
        if (!this.config[INTERNAL_COMPONENT_TYPE.deepThink]) {
          this.config[INTERNAL_COMPONENT_TYPE.deepThink] = {};
        }
        this.config[INTERNAL_COMPONENT_TYPE.deepThink].enable = val;
      },
      setModelSelector(val) {
        if (!this.config[INTERNAL_COMPONENT_TYPE.modelSelector]) {
          this.config[INTERNAL_COMPONENT_TYPE.modelSelector] = {};
        }
        Object.assign(this.config[INTERNAL_COMPONENT_TYPE.modelSelector], val);
      },
      setMessages(messages: any[]) {
        this.messages = messages;
      },
      setRunId(runId: string) {
        this.runId = runId;
      },
      setParentMessageId(parentMessageId: string) {
        this.parentMessageId = parentMessageId;
      },
      buildUserMessage(content: string, extraInfo: Record<string, any> = {}) {
        return {
          id: uuidv4(),
          role: "user",
          content,
          createdAt: formatTime(new Date().toISOString()),
          ...extraInfo,
        } as UserMessage;
      },
      buildAssistantMessage(content: string, extraInfo: Record<string, any> = {}) {
        return {
          id: extraInfo.id || uuidv4(),
          role: "assistant",
          content,
          createdAt: formatTime(new Date().toISOString()),
          ...extraInfo,
        } as AssistantMessage;
      },
      parseSSEChunk(chunk: string): {
        events: string[];
        remaining: string;
      } {
        const events: string[] = [];

        // 按双换行符分割事件（SSE 标准格式）
        const eventBlocks = chunk.split("\n\n");

        // 如果最后一个块不以 \n\n 结尾，说明事件不完整，需要保留
        const lastBlock = eventBlocks[eventBlocks.length - 1];
        const hasCompleteLastEvent = chunk.endsWith("\n\n");

        // 处理完整的事件（除了最后一个可能不完整的）
        const blocksToProcess = hasCompleteLastEvent ? eventBlocks : eventBlocks.slice(0, -1);

        for (const block of blocksToProcess) {
          if (!block.trim()) continue;

          const lines = block.split("\n");
          let eventData = "";

          for (const line of lines) {
            if (line.startsWith("data:")) {
              const data = line.slice(5); // 移除 "data: " 前缀
              // 如果已经有数据，说明是多行数据，需要拼接
              if (eventData) {
                eventData += "\n" + data;
              } else {
                eventData = data;
              }
            }
          }

          if (eventData) {
            events.push(eventData);
          }
        }

        // 返回剩余的不完整数据
        const remaining = !hasCompleteLastEvent && lastBlock ? lastBlock : "";

        return { events, remaining };
      },
      getPurifyMessages() {
        return this.messages
          .filter((message) => !message.isError)
          .map((message) => ({
            role: message.role,
            content: message.content,
          }));
      },
      async *runAgent({ provider, key }): AsyncGenerator<AGUIEvent, void, unknown> {
        const { runId, parentMessageId, config, query } = this;

        let url;
        if (import.meta.env.DEV) {
          url = `${import.meta.env.VITE_PROXY_API_URL_PREFIX}/${AI_COMMON_AGENT_URL_PREFIX || ""}${ApiList.agentChat}`;
        } else {
          url = `/${AI_COMMON_AGENT_URL_PREFIX || ""}${ApiList.agentChat}`;
        }

        const purifyMessages = this.getPurifyMessages();
        const input = {
          provider,
          key,
          runId,
          query,
          messages: purifyMessages,
          parentMessageId,
          ...config,
        };

        const token = getJWT();
        const headers = {
          "Content-Type": "application/json",
        };
        token && (headers["Authorization"] = `Bearer ${token}`);

        const response = await fetch(url, {
          method: "POST",
          headers,
          body: JSON.stringify(input),
        });

        if (!response.ok) {
          throw new Error(`HTTP error! status: ${response.status}`);
        }

        if (!response.body) {
          throw new Error("Response body is null");
        }

        const reader = response.body.getReader();
        const decoder = new TextDecoder();

        // 重置缓冲区
        let buffer = "";

        try {
          while (true) {
            const { done, value } = await reader.read();

            if (done) {
              // 处理缓冲区中剩余的数据
              if (buffer.trim()) {
                const { events } = this.parseSSEChunk(buffer);
                for (const event of events) {
                  if (event === "[DONE]") {
                    return;
                  }
                  try {
                    const parsedEvent = JSON.parse(event) as AGUIEvent;
                    yield parsedEvent;
                  } catch (e) {}
                }
              }
              break;
            }

            const chunk = decoder.decode(value, { stream: true });

            // 将新数据添加到缓冲区
            buffer += chunk;

            // 解析缓冲区中的完整事件，返回事件和剩余数据
            const { events, remaining } = this.parseSSEChunk(buffer);
            // 更新缓冲区为剩余的不完整数据
            buffer = remaining;

            for (const event of events) {
              if (event === "[DONE]") {
                return;
              }

              try {
                const parsedEvent = JSON.parse(event) as AGUIEvent;

                yield parsedEvent;
              } catch (e) {
                console.warn("Failed to parse event:", event, e);
              }
            }
          }
        } finally {
          reader.releaseLock();
          buffer = ""; // 清理缓冲区
        }
      },
      async runConversation({
        text,
        provider,
        key,
        onRunStarted,
        onTextMessageStart,
        onTextMessageContent,
        onTextMessageEnd,
        onRunFinished,
        onRunError,
      }: {
        text: string;
        provider: string;
        key: string;
        onRunStarted?: (event: AGUIEvent) => void;
        onTextMessageStart?: (event: AGUIEvent) => void;
        onTextMessageContent?: (event: AGUIEvent) => void;
        onTextMessageEnd?: (event: AGUIEvent) => void;
        onRunFinished?: (event: AGUIEvent) => void;
        onRunError?: (event: AGUIEvent) => void;
      }) {
        this.query = text;
        const userMessage = this.buildUserMessage(text);
        this.messages.push(userMessage);

        let message;

        try {
          this.loading = true;
          const eventStream = this.runAgent({ provider, key });

          for await (const event of eventStream) {
            switch (event.type) {
              case EventType.RUN_STARTED:
                this.runId = event.runId;

                onRunStarted?.(event);
                break;
              case EventType.RUN_FINISHED:
                if (message) {
                  message.result = event.result;
                }

                onRunFinished?.(event);
                break;
              case EventType.RUN_ERROR:
                if (message) {
                  message.content = event.message;
                }
                onRunError?.(event);
                break;
              case EventType.TEXT_MESSAGE_START:
                this.parentMessageId = event.messageId || "";
                message = reactive(this.buildAssistantMessage(""));
                message.id = event.messageId || uuidv4();
                this.messages.push(message);
                onTextMessageStart?.(event);
                break;

              case EventType.TEXT_MESSAGE_CONTENT:
                if (message) {
                  message.content += event.delta;
                  // 处理think标签,有\n渲染不出来
                  if (hasThinkTag(message.content)) {
                    message.content = processThinkTag(message.content);
                  }
                }
                onTextMessageContent?.(event);
                break;

              case EventType.TEXT_MESSAGE_END:
                onTextMessageEnd?.(event);
                break;
              case EventType.REASONING_START:
                break;
              case EventType.REASONING_MESSAGE_START:
                break;
              case EventType.REASONING_MESSAGE_CONTENT:
                break;
              case EventType.REASONING_MESSAGE_END:
                break;
              case EventType.CUSTOM:
                break;
              case EventType.STEP_STARTED:
                break;
              case EventType.STEP_FINISHED:
                break;
              default:
                break;
            }
          }
        } catch (error: any) {
          this.messages.push(
            this.buildAssistantMessage(error.message, { isError: true, result: error.result }),
          );
        } finally {
          this.loading = false;
        }
      },
      startNewConversation() {
        if (this.loading) {
          ElMessage.warning("正在对话中，请对话完成后再开始新的对话");
          return;
        }
        this.reset(false);
      },
      reset(clearConfig = true) {
        this.query = "";
        this.messages = [];
        this.stream = true;
        this.runId = "";
        this.parentMessageId = "";
        this.loading = false;

        if (clearConfig) {
          this.config = {};
        }
      },
      findMessageById(id: string) {
        return this.messages.find((message) => message.id === id);
      },
    },
  });
}

export function useConversationStoreWithOut(storeId?: string) {
  const scope = getCurrentScope();
  if (scope) {
    const useStore = injectLocal(CONVERSATION_STORE);
    if (useStore) {
      return (useStore as Function)(store);
    }
  }

  if (storeId) {
    return createConversationStore(storeId);
  }
}
