import { useConversationStoreWithOut } from "@/projects/admin-ai-common-agent/store/conversation";
import { defineComponent } from "vue";
import { ElementPlus } from "@element-plus/icons-vue";
import "./index.scss";

/**
 * 深度思考开关组件
 */
export default defineComponent({
  name: "DeepThink",
  setup() {
    const conversationStore = useConversationStoreWithOut();

    const handleDeepThink = (value: boolean) => {
      if (conversationStore.loading) return;
      conversationStore.setDeepThink(value);
    };

    return () => {
      const deepThinkEnable = conversationStore.deepThink?.enable;
      return (
        <div
          class={deepThinkEnable ? "isSelect" : ""}
          style="
            display: flex;
            align-items: center;
            gap: 4px;
            padding: 2px 12px;
            border: 1px solid silver;
            border-radius: 15px;
            cursor: pointer;
            font-size: 12px;
          "
          onClick={() => handleDeepThink(!deepThinkEnable)}
        >
          <el-icon>
            <ElementPlus />
          </el-icon>
          <span>深度思考</span>
        </div>
      );
    };
  },
});
