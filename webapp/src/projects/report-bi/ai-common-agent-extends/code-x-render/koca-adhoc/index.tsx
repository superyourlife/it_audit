import { defineComponent, watch, ref, provide } from "vue";
import { debounce } from "lodash-es";
import { useI18n } from "@szkingdom.koca/template/hooks";
import TableRender from "/@/projects/report-bi/components/table-render";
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
  name: "kocaAdhoc",
  props: {
    content: {
      type: String,
      default: "",
    },
  },
  setup(props, { emit }) {
    const assistContext = inject<any>("assistContext");
    const { t } = useI18n();
    const { state } = useAIContent(props, (v) => {
      v.settings.widthMode = assistContext ? "autoWidth" : "adaptive";
      return v;
    });

    const aiApply = () => {
      assistContext?.applyChart?.(state.value);
    };

    provide("t", t);

    return () => {
      return (
        <div class="koca-adhoc-wrapper">
          {!state.value ? (
            <kui-loading visible={true} text="数据加载中" />
          ) : (
            <>
              <TableRender
                type="adhoc"
                state={state.value}
                showToolbar={false}
                style="width: 100%; height: 400px; padding: 0;"
              />
              <div class="koca-adhoc-toolbar">
                {!!assistContext && (
                  <kui-button size="small" type="text" onClick={aiApply}>
                    应用到设计器
                  </kui-button>
                )}
              </div>
            </>
          )}
        </div>
      );
    };
  },
});
