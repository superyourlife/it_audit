import { defineComponent } from "vue";
import { DragHor, CircleMinus } from "@szkingdom.koca/icons-vue";
import { useI18n } from "@szkingdom.koca/template/hooks";
import "./index.scss";

export default defineComponent({
  props: {
    item: {
      type: Object,
      default: () => {},
    },
    labelKey: {
      type: String,
      default: "name",
    },
  },
  emits: ["remove", "click"],
  setup(props, { emit }) {
    const { t } = useI18n();
    const defaultTransformLabel = (item, key) => {
      const val = item[key];
      return val;
    };

    return () => {
      const { item, labelKey } = props;
      const key = labelKey || "name";
      const label = defaultTransformLabel(item, key);

      return (
        <div class="lc-list-item">
          <kui-icon
            style={{ fontSize: "14px", marginRight: "7px", cursor: "pointer" }}
            onClick={() => emit("remove", label)}
          >
            <CircleMinus />
          </kui-icon>
          <div class={["label", label === "" ? "empty" : ""]} onClick={() => emit("click", item)}>
            {label === "" ? t("reportDashboard.setters.list.pleaseInput") : label}
          </div>
          <kui-icon size={16} style="cursor: grab">
            <DragHor />
          </kui-icon>
        </div>
      );
    };
  },
});
