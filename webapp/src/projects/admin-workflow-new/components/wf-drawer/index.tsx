import { defineComponent, Transition } from "vue";
import "./index.scss";
export default defineComponent({
  name: "WfDrawer",
  emits: ["submit", "cancel", "close"],
  props: {
    modelValue: {
      type: Boolean,
      default: false,
    },
    title: {
      type: String,
      default: "",
    },
  },
  setup(props, { emit, slots }) {
    const modelValue = useVModel(props, "modelValue");

    function handleBack() {
      modelValue.value = false;
      emit("close");
    }

    return () => (
      <Transition name="wf-drawer-animation">
        <div v-show={modelValue.value} class="wf-drawer">
          <div class="header">
            <span class={"back-icon"} onClick={handleBack}>
              <i class="kui-icon-left"></i>
            </span>
            <span class="title">{props.title}</span>
          </div>
          <div class="content">{slots.default?.()}</div>
          <div class="footer">
            <kui-button type="default" onClick={() => emit("cancel")}>
              取消
            </kui-button>
            <kui-button onClick={() => emit("submit")}>提交</kui-button>
          </div>
        </div>
      </Transition>
    );
  },
});
