import { defineComponent } from "vue";
import "./index.scss";

export default defineComponent({
  name: "OperatorBtn",
  props: {
    operator: {
      type: Object,
      default: () => ({}),
    },
  },
  emits: ["click"],
  setup(props, { emit }) {
    const onClick = () => {
      emit("click", props.operator.value);
    };
    return () => {
      return (
        <div class="operator-btn" onClick={onClick}>
          {props.operator.label}
        </div>
      );
    };
  },
});
