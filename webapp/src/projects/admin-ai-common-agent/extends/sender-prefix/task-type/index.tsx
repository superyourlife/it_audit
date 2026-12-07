import { defineComponent } from "vue";
import { useAgentStoreWithOut } from "@/projects/admin-ai-common-agent/store/agent";

export default defineComponent({
  name: "Upload",
  setup() {
    const agentStore = useAgentStoreWithOut();
    const value = ref("");
    return () => {
      const { provider, key } = agentStore.extractAgentProviderAndKey();
      if (provider === "dida" && key === "sql-assistant") {
        return (
          <div class="wor cursor-pointer">
            <el-select
              v-model={value.value}
              placeholder="任务类型"
              style="width: 100px;"
              size="small"
            >
              <el-option label="创建开发任务" value="1" />
              <el-option label="创建测试任务" value="2" />
              <el-option label="创建发布任务" value="3" />
            </el-select>
          </div>
        );
      }
    };
  },
});
