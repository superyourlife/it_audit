import { defineComponent } from "vue";
import "./index.scss";

export default defineComponent({
  name: "FunctionParams",
  props: {
    title: {
      type: String,
      default: "",
    },
    value: {
      type: String,
      default: "",
    },
  },
  setup(props, { slots }) {
    return () => {
      const { title, value } = props;
      return (
        <div class="formula-function-params">
          <div class="formula-function-params-title">{title}</div>
          <div class="formula-function-params-value">{value || slots.default?.()}</div>
        </div>
      );
    };
  },
});
