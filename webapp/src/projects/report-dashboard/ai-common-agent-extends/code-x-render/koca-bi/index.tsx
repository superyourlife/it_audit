import { defineComponent, watch, ref, provide, inject } from "vue";
import { debounce } from "lodash-es";
import { useI18n } from "@szkingdom.koca/template/hooks";
import BiView from "/@/projects/report-dashboard/components/bi-view";
import { INSTANCE_ID_CONTEXT } from "@/projects/admin-ai-common-agent/hooks/useAgent";
import { getBus } from "@/projects/admin-ai-common-agent/utils/bus";
import { useConversationStoreWithOut } from "@/projects/admin-ai-common-agent/store/conversation";
import { SenderEventTypes } from "@/projects/admin-ai-common-agent/components/base/sender/types";
import "./index.scss";

const useAIContent = (props, cb?) => {
  const state = ref();

  const update = () => {
    try {
      const r = JSON.parse(props.content);
      state.value = cb ? cb(r) : r;
      console.debug(state.value);
    } catch (e) {
      state.value = null;
    }
  };
  const debounceUpdate = debounce(update, 200);

  watch(() => props.content, debounceUpdate, { immediate: true });

  return {
    state,
  };
};

export default defineComponent({
  name: "kocaBi",
  props: {
    content: {
      type: String,
      default: "",
    },
  },
  setup(props, { emit }) {
    const assistContext = inject<any>("assistContext");
    const instanceId = inject<string>(INSTANCE_ID_CONTEXT)!;
    const bus = getBus(instanceId);
    const { t } = useI18n();
    const conversationStore = useConversationStoreWithOut();
    const { state } = useAIContent(props, (v) => {
      return v;
    });
    const compRef = ref();

    const aiAnalyze = () => {
      const data = compRef.value.chartData;
      conversationStore.setConfig("form", {
        ...conversationStore.getConfig("form"),
        data: JSON.stringify({
          datasetId: state.value.datasetId,
          componentType: state.value.componentType,
          data: data,
        }),
      });
      bus.emit(SenderEventTypes.START_CONVERSATION, { text: "帮我解读数据" });
      // 立即清理data状态
      conversationStore.setConfig("form", {
        ...conversationStore.getConfig("form"),
        data: undefined,
      });
    };

    const aiApply = () => {
      assistContext?.applyChart?.(state.value);
    };

    provide("t", t);
    provide("settings", ref({}));

    return () => {
      return (
        <div class="koca-bi-wrapper">
          {!state.value ? (
            <kui-loading visible={true} text="数据加载中" />
          ) : (
            <>
              <BiView ref={compRef} config={state.value} style="height: 300px; padding: 0;" />
              <div class="koca-bi-toolbar">
                {!!assistContext && (
                  <kui-button size="small" type="text" onClick={aiApply}>
                    应用到设计器
                  </kui-button>
                )}
                <kui-button size="small" type="text" onClick={aiAnalyze}>
                  智能解读
                </kui-button>
              </div>
            </>
          )}
        </div>
      );
    };
  },
});
