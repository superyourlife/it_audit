import { defineComponent } from "vue";
import { formatStyle } from "@/projects/report-dashboard/utils";
import { useRenderIcon } from "@/projects/report-dashboard/utils/useRenderIcon";
import { replaceStr } from "@/projects/report-dashboard/utils/tool";
import { useVarsStoreWithOut } from "@/projects/report-dashboard/store/varsStore";
import "./index.scss";

export default defineComponent({
  name: "BiText",
  props: {
    isDesign: {
      type: Boolean,
      default: false,
    },
    config: {
      type: Object,
      default: () => ({}),
    },
    id: {
      type: String,
      default: "",
    },
    width: {
      type: Number,
      default: 0,
    },
    height: {
      type: Number,
      default: 0,
    },
  },
  setup(props) {
    const varsStore = useVarsStoreWithOut();
    const { renderIcon } = useRenderIcon();

    return () => {
      const enableIcon = props.config.enableIcon ?? false;
      const iconSize = props.config.iconSize ?? 40;
      const IconComp: any = enableIcon ? renderIcon(props.config.icons?.[0], props.config) : null;

      return (
        <div class="bi-text" style={{ height: `${props.height}px`, width: `${props.width}px` }}>
          <div
            class="bi-text-icon"
            style={{
              width: enableIcon ? `${iconSize}px` : "0px",
              marginRight: enableIcon ? `12px` : "0px",
              color: props.config.icons?.[0]?.color,
            }}
          >
            {enableIcon && !!IconComp && <IconComp />}
          </div>
          <div class="bi-text-content" style={formatStyle(props.config.textStyle)}>
            {replaceStr(props.config.text, varsStore.getAllVars)}
          </div>
        </div>
      );
    };
  },
});
