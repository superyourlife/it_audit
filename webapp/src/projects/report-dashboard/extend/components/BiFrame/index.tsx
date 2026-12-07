import { defineComponent, computed } from "vue";
import { useRedirect } from "@/projects/report-base/redirect";
import { biComponentProps } from "../../../utils/commonProps";
import "./index.scss";

export default defineComponent({
  name: "BiFrame",
  props: biComponentProps,
  setup(props) {
    const { createRedirectUrl } = useRedirect();
    const finalUrl = computed(() => {
      if (!props.config.src) {
        return "";
      }
      if (!["Pivot", "Adhoc", "Dashboard", "Spreadsheet"].includes(props.config.componentType)) {
        return props.config.src;
      }
      const [type, id] = props.config.src.split("_");
      const rendererPath = createRedirectUrl(id, type, { custom: true });
      return `${location.origin}/#${rendererPath}&metalayout=fullcontent`;
    });

    return () => {
      return (
        <div
          class="bi-frame"
          style={{
            height: `${props.height}px`,
            width: `${props.width}px`,
          }}
        >
          <iframe
            class="bi-frame-content"
            src={finalUrl.value}
            style={{ pointerEvents: props.isDesign ? "none" : "unset" }}
          ></iframe>
        </div>
      );
    };
  },
});
