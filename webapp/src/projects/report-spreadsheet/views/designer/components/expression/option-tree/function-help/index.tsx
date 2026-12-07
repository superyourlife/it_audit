import { defineComponent } from "vue";
import { generateParam } from "../../utils";
export default defineComponent({
  name: "FunctionHelp",
  props: {
    prefix: {
      type: String,
    },
    value: {
      type: Array,
      default: () => [],
    },
  },
  setup(props) {
    return () => {
      const { prefix, value } = props;
      return (
        <div>
          <span>{prefix}(</span>
          {value &&
            value.map((item, i) => (
              <span key={i}>
                <span>{generateParam(item)}</span>
                {i === value.length - 1 ? "" : ","}
              </span>
            ))}
          )
        </div>
      );
    };
  },
});
