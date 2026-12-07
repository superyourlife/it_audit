import { defineComponent } from "vue";
import { useAnchorRedirect } from "@/projects/report-dashboard/utils/useAnchorRedirect";
import "./index.scss";

export default defineComponent({
  name: "LinkText",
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
    target: {
      type: Object,
      default: () => ({}),
    },
  },
  setup(props, { attrs, slots }) {
    const { hasRedirectAnchor, handleRedirect } = useAnchorRedirect(props.config, props.isDesign);

    const handleClick = (e) => {
      e.preventDefault();
      handleRedirect(props.id, {});
    };

    return () => {
      if (hasRedirectAnchor(props.id)) {
        return (
          <span class="bi-link" {...attrs} onClick={handleClick}>
            {slots.default?.()}
          </span>
        );
      }
      return <span {...attrs}>{slots.default?.()}</span>;
    };
  },
});
