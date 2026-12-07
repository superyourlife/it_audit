import { defineComponent } from "vue";

export const SelectSetter = defineComponent({
  name: "SelectSetter",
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
  emits: ["update:modelValue", "select-change"],
  setup(props, { emit, slots, attrs }) {
    const val = computed({
      get() {
        return props.modelValue;
      },
      set(val) {
        emit("update:modelValue", val);
      },
    });

    const selectChange = (val) => {
      emit("select-change", val);
    };

    return () => {
      return (
        <kui-select
          v-model={val.value}
          options={props.options}
          class="rs-select-setter"
          size="small"
          onSelectChange={selectChange}
          {...attrs}
        >
          {{
            customOption(item) {
              return slots.customOption?.(item);
            },
            label() {
              return slots.label?.();
            },
          }}
        </kui-select>
      );
    };
  },
});
