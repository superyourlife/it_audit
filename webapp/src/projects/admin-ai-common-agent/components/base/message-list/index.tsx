import { defineComponent } from "vue";
import { useConversationStoreWithOut } from "@/projects/admin-ai-common-agent/store/conversation";
import DEFAULT_AI_AVATAR_IMG from "@/projects/admin-ai-common-agent/images/assistant.svg";
import DocReference from "../doc-reference";
import CODE_X_RENDER_MAP from "@/projects/admin-ai-common-agent/extends/code-x-render/map";
import FOOTER_MAP from "@/projects/admin-ai-common-agent/extends/message-list-footer/map";
import HTML_TAG_MAP from "@/projects/admin-ai-common-agent/extends/html-tag/map";
import "./index.scss";

export default defineComponent({
  name: "MessageList",
  setup() {
    const conversationStore = useConversationStoreWithOut();
    const normalizedMessages = computed(() => {
      return (conversationStore.messages || []).map((message) => {
        return {
          ...message,
          placement: message.role === "assistant" ? "start" : "end",
          noStyle: message.role === "assistant" ? true : true,
          maxWidth: "100%",
        };
      });
    });
    const codeXRenderMap = computed(() => {
      return Object.entries(CODE_X_RENDER_MAP).reduce((acc, [key, CodeXRender]) => {
        // @ts-ignore
        acc[key] = (props) => <CodeXRender content={props.raw?.content} />;
        return acc;
      }, {});
    });

    const slotsRenderMap = {
      avatar({ item }) {
        return item.role === "assistant" ? (
          <img
            class="w-[30px] h-[30px] max-w-[30px]! max-h-[30px]!"
            src={item.avatar || DEFAULT_AI_AVATAR_IMG}
          />
        ) : null;
      },
      content({ item }) {
        return (
          <div
            class={[
              "message-content",
              item.role === "assistant"
                ? "bg-white rounded-lg p-2"
                : "bg-[#55acfffe] rounded-lg p-2 text-[#fff]",
            ]}
          >
            {item.isError && <div class="text-[#f56c6c] text-[14px] mb-2">错误：{item.result}</div>}
            <x-markdown
              markdown={item.content}
              allowHtml
              enableLatex
              enableBreaks
              codeXRender={codeXRenderMap.value}
              class={item.role === "assistant" ? "" : "text-[#fff]!"}
            >
              {{
                ...Object.entries(HTML_TAG_MAP).reduce((acc, [key, HtmlTagRender]) => {
                  acc[key] = ({ ...props }) => {
                    // @ts-ignore
                    return <HtmlTagRender message={item} {...props} />;
                  };
                  return acc;
                }, {}),
              }}
            </x-markdown>

            <DocReference message={item} />
          </div>
        );
      },
      footer({ item }) {
        return (
          <div class="message-footer">
            {Object.values(FOOTER_MAP).map((FooterRender) => {
              // @ts-ignore
              return <FooterRender message={item} />;
            })}

            <div class="footer-time">{item.createdAt}</div>
          </div>
        );
      },
    };

    return () => {
      return (
        <div class="messages-container w-full px-2 h-full">
          <bubble-list list={normalizedMessages.value} maxHeight="100%">
            {{
              ...slotsRenderMap,
            }}
          </bubble-list>
        </div>
      );
    };
  },
});
