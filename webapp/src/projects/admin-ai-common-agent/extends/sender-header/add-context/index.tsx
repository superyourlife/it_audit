import { defineComponent } from "vue";
import { Plus } from "@element-plus/icons-vue";
import { useAgentStoreWithOut } from "@/projects/admin-ai-common-agent/store/agent";

export default defineComponent({
  name: "Upload",
  setup() {
    const agentStore = useAgentStoreWithOut();
    return () => {
      const { provider, key } = agentStore.extractAgentProviderAndKey();
      if (provider === "dida" && key === "sql-assistant") {
        return (
          <div class="wor cursor-pointer">
            <el-tooltip content="添加上下文" placement="top">
              <el-button round plain color="#626aef" size="small">
                <el-icon>
                  <Plus />
                </el-icon>
              </el-button>
            </el-tooltip>
          </div>
        );
      }
    };
  },
});
