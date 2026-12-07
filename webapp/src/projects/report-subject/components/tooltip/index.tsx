import { defineComponent, withDirectives } from "vue";
import { Tooltip } from "@szkingdom.koca/ui";
import "./index.scss";

function encodeJavaScript(str) {
  return str
    .replace(/\\/g, "\\\\")
    .replace(/'/g, "\\'")
    .replace(/"/g, '\\"')
    .replace(/</g, "\\x3C")
    .replace(/>/g, "\\x3E")
    .replace(/&/g, "\\x26")
    .replace(/=/g, "\\x3D")
    .replace(/-/g, "\\x2D")
    .replace(/;/g, "\\x3B");
}

export default defineComponent({
  props: {
    class: {
      type: String,
    },
    content: {
      type: String,
      default: "",
    },
    placement: {
      type: String,
      default: "top",
    },
  },
  setup(props, { slots, attrs }) {
    return () => {
      return withDirectives(
        <div class={["rs-tooltip", props.class]} {...attrs}>
          {slots?.default?.() || props.content}
        </div>,
        [
          [
            Tooltip,
            {
              content: `<div style="max-width: 300px">${encodeJavaScript(
                props.content
              )}</div>`,
              placement: props.placement,
            },
          ],
        ]
      );
    };
  },
});
