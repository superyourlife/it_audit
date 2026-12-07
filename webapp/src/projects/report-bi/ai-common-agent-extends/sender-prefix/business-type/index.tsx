import { useAgentStoreWithOut } from "@/projects/admin-ai-common-agent/store/agent";
import { useConversationStoreWithOut } from "@/projects/admin-ai-common-agent/store/conversation";
import { defineComponent, onMounted, ref, inject } from "vue";
import { set } from "lodash";

export default defineComponent({
  name: "businessType",
  setup() {
    const agentStore = useAgentStoreWithOut();
    const conversationStore = useConversationStoreWithOut();
    const appConfig: any = (window as any)?.__PRODUCTION__KOCA__CONF__?.APP_CONFIG;
    const assistContext = inject<any>("assistContext");

    const options = [
      ...(appConfig?.ENABLE_REPORT_BI_AI
        ? [
            { label: "即席查询", value: "adhoc" },
            { label: "数据透视", value: "pivot" },
          ]
        : []),
      ...(appConfig?.ENABLE_REPORT_DASHBOARD_AI ? [{ label: "仪表盘", value: "bi" }] : []),
      { label: "数据问答", value: "dataset" },
    ];

    const value = ref();

    const handleChange = (value: string) => {
      set(conversationStore, "config.form.type", value);
    };

    onMounted(() => {
      if (assistContext?.businessType) {
        value.value = assistContext.businessType.value;
        handleChange(value.value);
      }
      set(conversationStore, "config.form.tenantId", localStorage.getItem("tenantId") || -1);
    });

    return () => {
      const { provider, key } = agentStore.extractAgentProviderAndKey();
      if (!!assistContext) return null;
      if (provider === "kllpChatflow" && key === "789") {
        return (
          <div class="wor cursor-pointer">
            <kui-select
              v-model={value.value}
              options={options}
              placeholder="指定业务类型"
              style="width: 120px;"
              onChange={handleChange}
              clearable={true}
              size="small"
            />
          </div>
        );
      }
      return null;
    };
  },
});
