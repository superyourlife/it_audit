import { defineComponent } from "vue";
import { translateLinkageRules } from "../../utils";
import "./index.scss";
import type { Rule } from "../../type";
import type { PropType } from "vue";
export default defineComponent({
  name: "LogicTranslate",
  props: {
    rule: {
      type: Object as PropType<Rule>,
      default: () => ({}),
    },
  },
  setup(props) {
    return () => (
      <div class={"logic-translate"}>
        <pre>{translateLinkageRules(props.rule)}</pre>
      </div>
    );
  },
});
