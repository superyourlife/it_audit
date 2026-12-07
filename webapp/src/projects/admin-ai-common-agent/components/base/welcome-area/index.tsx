import { defineComponent, computed } from "vue";
import { useAgentStoreWithOut } from "../../../store/agent";
import { useConversationStoreWithOut } from "../../../store/conversation";
import { SenderEventTypes } from "../sender/types";
import { getIntroPicUrl } from "../agent-selector/hot";
import RightArrow from "../../../images/right-arrow.svg";
import { INSTANCE_ID_CONTEXT } from "@/projects/admin-ai-common-agent/hooks/useAgent";
import "./index.scss";
import { getBus } from "@/projects/admin-ai-common-agent/utils";

/**
 * 欢迎区域组件
 * 显示知识库的标题和描述信息
 */
export default defineComponent({
  name: "WelcomeArea",
  setup() {
    const agentStore = useAgentStoreWithOut();
    const conversationStore = useConversationStoreWithOut();
    const instanceId = inject(INSTANCE_ID_CONTEXT);

    const bus = getBus(instanceId as string);
    const title = computed(() => {
      return agentStore.currentAgentInfo?.name || "";
    });

    const description = computed(() => {
      return agentStore?.currentAgentInfo?.description || "";
    });

    const welcomeMessage = computed(() => {
      return agentStore.welcomeMessage || "您可以这样问：";
    });


    const handleItemClick = (item: string) => {
      if (!bus) return;
      bus.emit(SenderEventTypes.SET_TEXT, item);
    };

    const getLogoURL = () => {
      const { provider, key } = agentStore.extractAgentProviderAndKey();
      const index = agentStore.findIndexByProviderAndKey(provider, key);
      return getIntroPicUrl(index);
    };

    const handleReturnHome = () => {
      conversationStore.reset();
      agentStore.resetAgent();
    };

    return () => {
      const imgURL = getLogoURL();
      const questions = agentStore?.questions || [];

      return (
        <div class="welcome-area">
          <welcome
            class="w-full"
            icon={imgURL}
            title={title.value}
            extra=""
            description={description.value}
            style={{
              background: "#fff",
            }}
          >
            {{
              extra() {
                return (
                  <span
                    class="text-[#626aef] text-[14px] font-bold cursor-pointer hover:text-[#626aef]"
                    onClick={handleReturnHome}
                  >
                    返回首页
                  </span>
                );
              },
            }}
          </welcome>
          {questions.length > 0 && (
            <div class="question-list text-[#5566BF] text-[14px] mt-3 px-4 py-4 rounded-xl mt-[123px] w-full">
              <div class="text-[#AAA] text-[14px] font-bold mb-3">{welcomeMessage.value}</div>
              {questions.map((item, index) => (
                <div
                  key={index}
                  class="question-item cursor-pointer text-[#5566BF] mt-2 font-medium"
                  onClick={() => handleItemClick(item)}
                >
                  <div class="flex item-center justify-between">
                    <div>{item}</div>
                    <div class="mr-2">
                      <img src={RightArrow} alt="" class="w-[6px]" />
                    </div>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      );
    };
  },
});
