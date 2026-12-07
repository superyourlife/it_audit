import { defineComponent } from "vue";
import { useAgentStoreWithOut } from "../../../store/agent";
import introPic1 from "@/projects/admin-ai-common-agent/images/intro-1.png";
import introPic2 from "@/projects/admin-ai-common-agent/images/intro-2.png";
import introPic3 from "@/projects/admin-ai-common-agent/images/intro-3.png";

export function getIntroPicUrl(index) {
  const picMap = {
    introPic1: introPic1,
    introPic2: introPic2,
    introPic3: introPic3,
  };

  return picMap[`introPic${(index % 3) + 1}`];
}

/**
 * Agent选择器组件
 */
export default defineComponent({
  name: "AgentSelectorHot",
  setup() {
    const agentStore = useAgentStoreWithOut();
    /**
     * 处理选择变化
     */
    const handleChange = (agent) => {
      agentStore.selectAgent(agent.provider, agent.key);
    };

    return () => {
      return (
        <div>
          <div class="text-[#7f7f7f80] text-[20px] font-bold mb-2"> 请选择助手类型</div>
          {agentStore.agentList.map((agent, index) => {
            return (
              <div
                class="card flex items-center cursor-pointer"
                key={agent.key}
                onClick={() => handleChange(agent)}
              >
                <img src={getIntroPicUrl(index)} class="rounded-t-xl w-[60px]" alt="" />
                <div class="mx-2">
                  <div class="text-[#5566BF] text-[16px] font-bold">{agent.name}</div>
                  <div class="text-[#757C9F] text-[12px]">
                    {agent.description || "智能助手，为您解答各种问题"}
                  </div>
                </div>
              </div>
            );
          })}
        </div>
      );
    };
  },
});
