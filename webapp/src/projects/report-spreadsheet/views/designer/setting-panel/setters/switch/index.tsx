import { defineComponent } from "vue";

export const SwitchSetter = defineComponent({
  name: "SwitchSetter",
  props: {
    modelValue: {
      type: String,
      default: "",
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit, attrs }) {
    const val = computed({
      get() {
        return props.modelValue;
      },
      set(val) {
        emit("update:modelValue", val);
      },
    });

    return () => {
      return <kui-switch v-model={val.value} class="rs-switch-setter" size="small" {...attrs} />;
    };
  },
});
