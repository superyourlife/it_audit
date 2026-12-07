import { defineComponent } from "vue";
import "./index.scss";

export const ColorPickerSetter = defineComponent({
  name: "ColorPickerSetter",
  props: {
    modelValue: {
      type: String,
      default: "",
    },
  },
  emits: ["update:modelValue", "change"],
  setup(props, { emit }) {
    const val = computed({
      get() {
        return props.modelValue;
      },
      set(val) {
        emit("update:modelValue", val);
        emit("change", val);
      },
    });

    return () => {
      return (
        <div class="color-setter">
          <div class="display-color-block" style={{ backgroundColor: val.value }} />
          <el-color-picker
            v-model={val.value}
            class="color-picker"
            show-alpha={false}
            color-format="rgb"
            size="small"
          />
        </div>
      );
    };
  },
});
