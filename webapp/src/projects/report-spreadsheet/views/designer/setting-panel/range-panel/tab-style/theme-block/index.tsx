import { Check } from "@szkingdom.koca/icons-vue";
import { defineComponent } from "vue";
import { univerStyle2CssStyle } from "../../../../utils/cell";
import "./index.scss";

export default defineComponent({
  name: "ThemeBlock",
  props: {
    block: {
      type: Object,
      default: () => ({}),
    },
    selBlock: {
      type: String,
      default: "",
    },
  },
  emits: ["select"],
  setup(props, { emit }) {
    const styleObj = computed(() => {
      return univerStyle2CssStyle(props.block.style);
    });

    return () => {
      const { block, selBlock } = props;

      return (
        <div
          class={["theme-block", block.label == selBlock ? "sel" : ""]}
          onClick={() => {
            emit("select", block.label);
          }}
        >
          <div class="card" style={styleObj.value}>
            {block.label}
          </div>
          <div class="sel-box"></div>
          <div class="sel-icon">
            <kui-icon>
              <Check />
            </kui-icon>
          </div>
        </div>
      );
    };
  },
});
