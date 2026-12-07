import { useAgentStoreWithOut } from "@/projects/admin-ai-common-agent/store/agent";
import { defineComponent } from "vue";
import { AgentSelectorHot } from "../../../base";
import WelcomeRobot from "@/projects/admin-ai-common-agent/images/welcome-robot.png";

export default defineComponent({
  name: "WelcomeView",
  setup() {
    const agentStore = useAgentStoreWithOut();

    const isSelectAgent = computed(() => {
      return !!agentStore.currentAgent;
    });

    onMounted(async () => {
      await agentStore.fetchAgentList();
      if (agentStore.agentList.length === 1) {
        agentStore.selectAgent(agentStore.agentList[0].provider, agentStore.agentList[0].key);
      }
    });

    return () => {
      return (
        !isSelectAgent.value && (
          <div class="home-welcome max-w-[660px] min-w-[400px] mx-auto px-6 pt-6">
            <div class="text-[#5566BF] text-[24px] font-bold">金口玉言，智慧领航</div>
            <div class="text-[#5566BF] text-[14px]">
              本服务内容由人工智能生成，所提供的信息仅供参考。
            </div>

            <div class="mt-[10px] introduce w-full">
              <img src={WelcomeRobot} class="robot rounded-t-xl w-[180px]" alt="" />
              <div class="list px-[20px] py-[20px] bg-[#ffffff10] rounded-xl">
                <AgentSelectorHot />
              </div>
            </div>
          </div>
        )
      );
    };
  },
});
