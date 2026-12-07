import { useAgentStoreWithOut } from "@/projects/admin-ai-common-agent/store/agent";
import { useConversationStoreWithOut } from "@/projects/admin-ai-common-agent/store/conversation";
import { defineComponent } from "vue";

export default defineComponent({
  name: "Wor",
  setup() {
    const agentStore = useAgentStoreWithOut();

    const conversationStore = useConversationStoreWithOut();
    const value = ref();
    const handleChange = (value: string) => {
      conversationStore.setConfig("Wor", value);
    };
    return () => {
      
      const { provider, key } = agentStore.extractAgentProviderAndKey();
      if (provider === "dida" && key === "sql-assistant") {
        return (
          <div class="wor cursor-pointer">
            <el-select
              v-model={value.value}
              placeholder="请选择"
              style="width: 100px;"
              onChange={handleChange}
            >
              <el-option value="数据主题1">数据主题</el-option>
            </el-select>
          </div>
        );
      }
      return null;
    };
  },
});
