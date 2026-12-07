import { defineComponent } from "vue";
import "./index.scss";

export const SelectableButton = defineComponent({
  name: "SelectableButton",
  props: {
    selected: {
      type: Boolean,
      default: false,
    },
  },
  emits: ["update:modelValue"],
  setup(props, { slots }) {
    return () => {
      return (
        <kui-button
          type="default"
          size="small"
          class={["selectable-button", props.selected ? "selected" : "unselected"]}
        >
          {slots.default?.()}
        </kui-button>
      );
    };
  },
});
