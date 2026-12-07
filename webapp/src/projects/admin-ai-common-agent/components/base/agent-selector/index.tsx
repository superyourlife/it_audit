import { defineComponent, onMounted } from "vue";
import { useAgentStoreWithOut } from "../../../store/agent";
import { useConversationStoreWithOut } from "@/projects/admin-ai-common-agent/store/conversation";

/**
 * Agent选择器组件
 */
export default defineComponent({
  name: "AgentSelector",
  setup() {
    const agentStore = useAgentStoreWithOut();
    const conversationStore = useConversationStoreWithOut();

    /**
     * 生成唯一标识值 (provider:key)
     */
    const generateUniqueValue = (provider: string, key: string): string => {
      return `${provider}:${key}`;
    };

    const parseUniqueValue = (value: string): { provider: string; key: string } => {
      const [provider, key] = value.split(":");
      return { provider, key };
    };

    /**
     * 处理选择变化
     */
    const handleChange = (value: string) => {
      if (!value) {
        agentStore.resetAgent();
        conversationStore.reset();
        return;
      }

      const { provider, key } = parseUniqueValue(value);
      agentStore.selectAgent(provider, key);
      conversationStore.reset();
    };

    onMounted(() => {
      agentStore.fetchAgentList();
    });

    return () => {
      const hasOnlyOneAgent = agentStore.agentList.length === 1;
      if (hasOnlyOneAgent) return null;

      return (
        <el-select
          modelValue={agentStore.currentAgent}
          placeholder="请选择智能体"
          loading={!agentStore.agentListLoaded}
          clearable
          onChange={handleChange}
          style="width: 200px"
        >
          {(agentStore.agentList || []).map((agent) => (
            <el-option
              key={agent.key}
              label={agent.name}
              value={generateUniqueValue(agent.provider, agent.key)}
            >
              {agent.name}
            </el-option>
          ))}
        </el-select>
      );
    };
  },
});
