import { defineComponent } from "vue";
import { Link } from "@element-plus/icons-vue";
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
            <el-button plain color="#626aef" size="small">
              <el-icon>
                <Link />
              </el-icon>
              45 dida mysql
            </el-button>
          </div>
        );
      }
      return null;
    };
  },
});
