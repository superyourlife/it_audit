import { defineComponent } from "vue";
import LinkTreeSelect from "../form-items/LinkTreeSelect";

export default defineComponent({
  name: "LinkSetter",
  props: {
    modelValue: {
      type: Object,
      default: () => ({}),
    },
    nodeId: {
      type: String,
      default: "",
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit }) {
    return () => {
      return (
        <div>
          <LinkTreeSelect
            modelValue={{ controls: props.modelValue }}
            onUpdate:modelValue={(v) => emit("update:modelValue", v.controls)}
            exclude={[props.nodeId]}
          />
        </div>
      );
    };
  },
});
