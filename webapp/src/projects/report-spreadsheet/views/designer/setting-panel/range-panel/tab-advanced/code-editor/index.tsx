import { Codemirror } from "vue-codemirror";
import { defineComponent, computed, PropType } from "vue";
import { javascript } from "@codemirror/lang-javascript";
import "./index.scss";

export default defineComponent({
  name: "CodeEditor",
  props: {
    modelValue: {
      type: String,
      default: "",
    },
    height: {
      type: String,
      default: "",
    },
    extensions: {
      type: Array as PropType<any[]>,
      default: () => [javascript()],
    },
  },
  emits: ["update:modelValue", "change"],
  setup(props, { emit }) {
    const value = computed({
      get() {
        return props.modelValue;
      },
      set(val) {
        emit("update:modelValue", val);
      },
    });
    const height = computed(() => {
      return props.height || "180px";
    });
    return () => {
      return (
        <div class="code-box">
          <Codemirror
            v-model={value.value}
            extensions={props.extensions}
            style={{ height: height.value }}
            onChange={() => {
              emit("change");
            }}
          ></Codemirror>
        </div>
      );
    };
  },
});
