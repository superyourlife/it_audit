import { Check } from "@szkingdom.koca/icons-vue";
import { defineComponent } from "vue";
import "./theme-card.scss";

export default defineComponent({
  name: "ThemeCard",
  props: {
    item: {
      type: Object,
      default: () => ({}),
    },
    selectName: {
      type: String,
      default: "",
    },
  },
  emits: ["select"],
  setup(props, { emit }) {
    return () => {
      const { item, selectName } = props;
      return (
        <div
          class={["theme-card", selectName == item.themeName ? "sel" : ""]}
          onClick={() => {
            emit("select", item.themeName);
          }}
        >
          <div class="preview-box">
            <img src={item.preview} alt="" />
          </div>
          <div class="name">{item.themeName}</div>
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
