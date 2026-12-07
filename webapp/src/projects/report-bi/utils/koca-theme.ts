// doc https://visactor.io/vtable/option/ListTable#theme.bodyStyle.frameStyle
interface IThemeOptions {
  border?: "none" | "row" | "border";
}

function hexToRgba(hex, alpha = 1) {
  // 去掉开头的 #
  hex = hex.replace(/^#/, "");

  // 处理 3 位简写形式（如 #fff）
  if (hex.length === 3) {
    hex = hex
      .split("")
      .map((char) => char + char)
      .join("");
  }

  if (hex.length !== 6) {
    throw new Error("无效的十六进制颜色");
  }

  const r = parseInt(hex.slice(0, 2), 16);
  const g = parseInt(hex.slice(2, 4), 16);
  const b = parseInt(hex.slice(4, 6), 16);

  return `rgba(${r}, ${g}, ${b}, ${alpha})`;
}

export const kocaTheme: any = (options: IThemeOptions = {}) => {
  const { border } = options;
  const borderColor =
    border === "none"
      ? "transparent"
      : border === "row"
        ? ["rgb(237, 240, 246)", "transparent", "rgb(237, 240, 246)", "transparent"]
        : "rgb(237, 240, 246)";
  const styles = getComputedStyle(document.documentElement);
  const mainColor = styles.getPropertyValue("--el-color-primary");
  const hoverColor = styles.getPropertyValue("--kui-color-secondary-l2");
  const headerBg = styles.getPropertyValue("--kui-color-secondary-l1");
  return {
    cellInnerBorder: false,
    headerStyle: {
      bgColor: headerBg,
      color: "rgba(0, 0, 0, 0.8)",
      fontWeight: 600,
      fontSize: 12,
      borderColor,
    },
    rowHeaderStyle: {
      bgColor: headerBg,
      color: "rgba(0, 0, 0, 0.8)",
      fontWeight: 600,
      fontSize: 12,
      borderColor,
    },
    cornerHeaderStyle: {
      bgColor: headerBg,
      color: "rgba(0, 0, 0, 0.8)",
      fontWeight: 600,
      fontSize: 12,
      borderColor,
    },
    bodyStyle: {
      bgColor: "#ffffff",
      borderColor,
      fontSize: 12,
      color: "rgba(0, 0, 0, 0.8)",
      hover: {
        cellBgColor: hoverColor,
        inlineRowBgColor: hoverColor,
      },
    },
    selectionStyle: {
      cellBgColor: hexToRgba(hoverColor, 0.5),
      cellBorderColor: "transparent",
      cellBorderLineWidth: 0,
      selectionFillMode: "replace",
    },
    dragHeaderSplitLine: {
      lineColor: mainColor,
    },
  };
};
