import { defineComponent } from "vue";

export const RadioGroupSetter = defineComponent({
  name: "RadioGroupSetter",
  props: {
    modelValue: {
      type: String,
      default: "",
    },
    options: {
      type: Array,
      default: () => [],
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit, attrs, slots }) {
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
        <kui-radio-group v-model={val.value} size="small" {...attrs}>
          {(props.options as { label: string; value: string }[]).map((item) => (
            <kui-radio-button label={item.label} value={item.value}>
              {slots.label?.(item)}
            </kui-radio-button>
          ))}
        </kui-radio-group>
      );
    };
  },
});
