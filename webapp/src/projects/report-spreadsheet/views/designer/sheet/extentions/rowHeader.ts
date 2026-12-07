import {
  DEFAULT_FONTFACE_PLANE,
  FIX_ONE_PIXEL_BLUR_OFFSET,
  getColor,
  MIDDLE_CELL_POS_MAGIC_NUMBER,
  SheetExtension,
  SpreadsheetSkeleton,
  UniverRenderingContext,
} from "@univerjs/engine-render";
import type { IScale } from "@univerjs/core";

class RowHeaderExtension extends SheetExtension {
  override uKey = "RowHeaderExtension";

  // 必须大于 10
  override get zIndex() {
    return 11;
  }

  override draw(
    ctx: UniverRenderingContext,
    parentScale: IScale,
    spreadsheetSkeleton: SpreadsheetSkeleton,
  ) {
    const { rowColumnSegment, rowHeaderWidth = 0 } = spreadsheetSkeleton;
    const { startRow, endRow } = rowColumnSegment;
    if (!spreadsheetSkeleton) {
      return;
    }

    const rowManager = spreadsheetSkeleton.worksheet.getRowManager();

    const { rowHeightAccumulation, columnTotalWidth, columnWidthAccumulation, rowTotalHeight } =
      spreadsheetSkeleton;

    if (
      !rowHeightAccumulation ||
      !columnWidthAccumulation ||
      columnTotalWidth === undefined ||
      rowTotalHeight === undefined
    ) {
      return;
    }

    ctx.fillStyle = getColor([248, 249, 250]);
    ctx.textAlign = "center";
    ctx.textBaseline = "middle";
    ctx.fillStyle = getColor([0, 0, 0])!;
    ctx.beginPath();
    ctx.lineWidth = 1;

    ctx.translateWithPrecisionRatio(FIX_ONE_PIXEL_BLUR_OFFSET, FIX_ONE_PIXEL_BLUR_OFFSET);

    ctx.strokeStyle = getColor([217, 217, 217]);
    ctx.font = `13px ${DEFAULT_FONTFACE_PLANE}`;
    let preRowPosition = 0;
    const rowHeightAccumulationLength = rowHeightAccumulation.length;
    for (let r = startRow - 1; r <= endRow; r++) {
      if (r < 0 || r > rowHeightAccumulationLength - 1) {
        continue;
      }
      const rowEndPosition = rowHeightAccumulation[r];
      if (preRowPosition === rowEndPosition) {
        // Skip hidden rows
        continue;
      }
      const rowCustom = rowManager.getCustomMetadata(r);

      const middleCellPos = preRowPosition + (rowEndPosition - preRowPosition) / 2;
      rowCustom?.repeatHeader &&
        ctx.fillText("(H)", rowHeaderWidth / 2 + 14, middleCellPos + MIDDLE_CELL_POS_MAGIC_NUMBER); // Magic number 1, because the vertical alignment appears to be off by 1 pixel.
      rowCustom?.repeatFooter &&
        ctx.fillText("(F)", rowHeaderWidth / 2 + 14, middleCellPos + MIDDLE_CELL_POS_MAGIC_NUMBER); // Magic number 1, because the vertical alignment appears to be off by 1 pixel.
      preRowPosition = rowEndPosition;
    }
    ctx.stroke();
  }
}

export default RowHeaderExtension;
