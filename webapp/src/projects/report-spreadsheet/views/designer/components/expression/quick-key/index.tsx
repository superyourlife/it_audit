import { defineComponent } from "vue";
import OperatorBtn from "./operator-btn";
import "./index.scss";

export default defineComponent({
  name: "QuickKey",
  emits: ["click"],
  setup(props, { emit }) {
    const quickKeys = [
      [
        { label: "+", value: "+" },
        { label: "-", value: "-" },
        { label: "*", value: "*" },
        { label: "/", value: "/" },
        { label: "%", value: "%" },
      ],
      [
        { label: "and", value: "&&" },
        { label: "or", value: "||" },
        { label: "not", value: "!" },
      ],
      [
        { label: "true", value: "true" },
        { label: "false", value: "false" },
      ],
      [
        { label: "==", value: "==" },
        { label: "!=", value: "!=" },
        { label: ">=", value: ">=" },
        { label: ">", value: ">" },
        { label: "<", value: "<" },
        { label: "<=", value: "<=" },
      ],
      [
        { label: "()", value: "()" },
        { label: "[]", value: "[]" },
        { label: "{}", value: "{}" },
        { label: '""', value: '""' },
      ],
    ];
    const onClick = (value) => {
      emit("click", ` ${value} `);
    };
    return () => {
      return (
        <div class="quick-keys">
          {quickKeys.map((keys) => {
            return (
              <div class="keys-group">
                {keys.map((key) => {
                  return <OperatorBtn operator={key} onClick={onClick} />;
                })}
              </div>
            );
          })}
        </div>
      );
    };
  },
});
