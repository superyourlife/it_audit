import { Close, Copy, Edit } from "@szkingdom.koca/icons-vue";
import { defineComponent } from "vue";
import "./index.scss";

export default defineComponent({
  name: "HyperlineItem",
  props: {
    item: {
      type: Object,
      default: () => ({}),
    },
  },
  emits: ["edit", "copy", "remove"],
  setup(props, { emit }) {
    return () => {
      const { item } = props;
      return (
        <div class="hyperlink-item">
          <div class="label">{item.label}</div>
          <div class="tool">
            <kui-icon onClick={() => emit("edit")}>
              <Edit />
            </kui-icon>
            <kui-icon onClick={() => emit("copy")}>
              <Copy />
            </kui-icon>
            <kui-icon onClick={() => emit("remove")}>
              <Close />
            </kui-icon>
          </div>
        </div>
      );
    };
  },
});
