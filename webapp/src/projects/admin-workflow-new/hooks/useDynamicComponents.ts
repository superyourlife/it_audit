import { h, resolveComponent } from "vue";
import { idTag, rects } from "/@/projects/admin-workflow-new/assets/icons";
import { getFirstCharacter, getColorByFirstChar } from "../utils/common";
export const useDynamicComponents = () => {
  const renderCurrentNode = () =>
    h(
      "div",
      {
        style: {
          width: "80px",
          display: "flex",
          alignItems: "center",
        },
      },
      [
        h(resolveComponent("kui-svg-icon"), {
          data: rects,
          original: true,
          style: { marginRight: "6px" },
        }),
        h("span", "当前节点"),
      ],
    );

  const renderIdTag = (value, showSplit = true) =>
    h(
      "span",
      {
        style: {
          display: "flex",
          // width: "100%",
          position: "relative",
          paddingRight: "12px",
        },
      },
      {
        default: () => {
          const slots = [
            h(resolveComponent("kui-svg-icon"), {
              data: idTag,
              original: true,
              style: { marginRight: "6px" },
            }),
            h(
              "span",
              {
                style: {
                  fontSize: "12px",
                  color: "#a4a9b1",
                  overflow: "hidden",
                  textOverflow: "ellipsis",
                  whiteSpace: "nowrap",
                  maxWidth: "200px",
                  display: "inline-block",
                },
              },
              value,
            ),
          ];
          if (showSplit) {
            slots.push(
              h("span", {
                style: {
                  position: "absolute",
                  right: 0,
                  top: 0,
                  color: "#a4a9b1",
                  width: "1px",
                  height: "100%",
                  backgroundColor: "#e6e9f0",
                },
              }),
            );
          }
          return slots;
        },
      },
    );

  const BG_COLOR_LIST = [
    "linear-gradient(270deg,#2ecae4 0%, #8cdce9)",
    "linear-gradient(270deg,#9a89ff, #b3a5ff 100%)",
    "linear-gradient(270deg,#a2b1d7, #b0bee0 100%)",
  ];
  const renderFirstChar = (value: string, isSmall: boolean = false) =>
    h(
      "span",
      {
        class: `user-char-icon ${isSmall ? "size-small" : ""}`,
        style: {
          background: getColorByFirstChar(value, BG_COLOR_LIST),
        },
      },
      getFirstCharacter(value),
    );

  return {
    renderCurrentNode,
    renderIdTag,
    renderFirstChar,
  };
};
