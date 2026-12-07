import { defineComponent } from "vue";
import Pagi from "../pagi";
import Export from "../export";
import Print from "../print";
import ModeSwitch from "../modeSwitch";
import Custom from "../custom";
import "./index.scss";
import { CircleClose } from "@szkingdom.koca/icons-vue";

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
    item: {
      type: Object,
      default: () => ({}),
    },
    selected: {
      type: Boolean,
      default: false,
    },
  },
  emits: ["delete"],
  setup(props, { emit }) {
    const renderItem = () => {
      const { item } = props;
      const Wrap = ComponetsMap[item.function];
      return <Wrap item={item} />;
    };
    const handleDelete = () => {
      emit("delete");
    };
    return () => {
      return (
        <div class={["tool-item", props.selected ? "sel" : "", "design"]}>
          {renderItem()}
          <div class="delete-btn" onClick={handleDelete}>
            <kui-icon>
              <CircleClose />
            </kui-icon>
          </div>
        </div>
      );
    };
  },
});
