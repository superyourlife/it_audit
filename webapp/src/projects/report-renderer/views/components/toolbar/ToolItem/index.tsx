import { defineComponent } from "vue";
import Pagi from "../pagi";
import Export from "../export";
import Print from "../print";
import ModeSwitch from "../modeSwitch";
import Custom from "../custom";
import "./index.scss";

const ComponetsMap = {
  Pagi,
  Export,
  Print,
  ModeSwitch,
  Custom,
};

export default defineComponent({
  name: "ToolItem",
  props: {
    design: {
      type: Boolean,
      default: false,
    },
    item: {
      type: Object,
      default: () => ({}),
    },
    selected: {
      type: Boolean,
      default: false,
    },
  },
  setup(props) {
    const renderItem = () => {
      const { item } = props;
      const Wrap = ComponetsMap[item.function];
      return <Wrap item={item} />;
    };
    return () => {
      return renderItem();
    };
  },
});
