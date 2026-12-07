import { defineComponent, computed } from "vue";

export default defineComponent({
  // 关键：在收集Setter时使用组件名称作为唯一标识
  name: "ExampleSetter",
  props: {
    modelValue: {
      type: String,
      default: "",
    },
    nodeId: {
      type: String,
      default: "",
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit }) {
    const val = computed({
      get() {
        return props.modelValue;
      },
      set(value) {
        emit("update:modelValue", value);
      },
    });
    return () => {
      return (
        <>
          <kui-input v-model={val.value} size="small" />
          <span>自定义setter提示文字</span>
        </>
      );
    };
  },
});
