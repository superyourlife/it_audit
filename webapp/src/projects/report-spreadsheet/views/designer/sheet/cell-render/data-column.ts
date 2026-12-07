import { isDataColumnCell } from "../utils";

const dataColumnCellRender = () => {
  return {
    drawWith: (ctx, info, skeleton, spreadsheets) => {
      const { data, primaryWithCoord } = info;
      const { startX, startY } = primaryWithCoord;

      if (isDataColumnCell(data)) {
        const { expand } = data.custom;

        if (expand) {
          ctx.font = "normal 12px Arial";
          ctx.fillStyle = "gray";
          ctx.fillText(expand === "h" ? "→" : "↓", startX, startY + 10);
        }
      }
    },
  };
};

export default dataColumnCellRender;
