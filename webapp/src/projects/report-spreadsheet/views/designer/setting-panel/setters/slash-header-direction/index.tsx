import SvgIcon from "/@/projects/report-spreadsheet/components/svg-icon";
import { defineComponent } from "vue";

export const SlashHeaderDirectionSetter = defineComponent({
  name: "SlashHeaderDirectionSetter",
  props: {
    modelValue: {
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
      set(val) {
        emit("update:modelValue", val);
      },
    });

    return () => {
      return (
        <div>
          <SvgIcon name="image" onClick={() => (val.value = "lt")} />
          <SvgIcon name="image" onClick={() => (val.value = "lb")} />
        </div>
      );
    };
  },
});
