import { defineComponent } from "vue";

export const InputSetter = defineComponent({
  name: "InputSetter",
  props: {
    modelValue: {
      type: String,
      default: "",
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit, slots, attrs }) {
    const val = computed({
      get() {
        return props.modelValue;
      },
      set(val) {
        emit("update:modelValue", val);
      },
    });

    return () => {
      return (
        <kui-input v-model={val.value} class="rs-select-setter" size="small" {...attrs}></kui-input>
      );
    };
  },
});
