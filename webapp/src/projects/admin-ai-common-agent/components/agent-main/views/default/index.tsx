import { useAgentStoreWithOut } from "@/projects/admin-ai-common-agent/store/agent";
import { useConversationStoreWithOut } from "@/projects/admin-ai-common-agent/store/conversation";
import { defineComponent } from "vue";
import {
  AgentSelector,
  MessageList,
  Sender,
  WelcomeArea,
  NewConversation,
  History,
} from "../../../base";
import WelcomeView from "./welcome";
import TOOLS_BAR_RENDER_MAP from "./extends/tools-bar/map";
import BgImg from "@/projects/admin-ai-common-agent/images/bg.png";
import "./index.scss";

export default defineComponent({
  name: "DefaultView",
  setup() {
    const agentStore = useAgentStoreWithOut();
    const conversationStore = useConversationStoreWithOut();

    const isSelectAgent = computed(() => {
      return !!agentStore.currentAgent;
    });

    const isFirstConversation = computed(() => {
      return !conversationStore.messages.length;
    });

    return () => {
      return (
        <div
          class={[
            "default-view-container h-full w-full relative",
            isSelectAgent.value ? "flex flex-col items-center justify-center gap-4" : "",
          ]}
        >
          <div
            id="image-wrapper"
            class={[
              "flex-1",
              !isSelectAgent.value ? "max-w-[660px] mx-auto" : "w-full",
              isSelectAgent.value && isFirstConversation.value ? "relative" : "",
              isSelectAgent.value && !isFirstConversation.value ? "overflow-y-auto" : "",
            ]}
          >
            {isFirstConversation.value && <img class="bg-img" src={BgImg} />}

            {!isSelectAgent.value && <WelcomeView />}

            {isSelectAgent.value ? (
              isFirstConversation.value ? (
                <WelcomeArea class="flex-1" />
              ) : (
                <MessageList />
              )
            ) : null}
          </div>

          {isSelectAgent.value ? (
            <div class="w-full px-2 pb-2">
              <div class="mb-2 flex items-center justify-between">
                <div class="left flex items-center gap-2">
                  <AgentSelector />
                  {Object.values(TOOLS_BAR_RENDER_MAP).map((ToolsBarRender) => {
                    // @ts-ignore
                    return <ToolsBarRender />;
                  })}
                </div>
                <div class="right flex items-center justify-end gap-2">
                  <History />
                  <NewConversation />
                </div>
              </div>
              <Sender />
            </div>
          ) : null}
        </div>
      );
    };
  },
});
