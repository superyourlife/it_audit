import { getPresetPage, getPresetPadding } from "/@/projects/report-spreadsheet/constant/page";
import { mmToPx } from "/@/projects/report-spreadsheet/utils/convert";
import { FIX_ONE_PIXEL_BLUR_OFFSET, getColor, SheetExtension } from "@univerjs/engine-render";
import { BooleanNumber, searchArray } from "@univerjs/presets";

const UNIQUE_KEY = "BreaklineExtension";

export default class BreaklineExtension extends SheetExtension {
  uKey = UNIQUE_KEY;
  image: any;

  // Must be greater than 50
  get zIndex() {
    return 52;
  }

  constructor() {
    super();
  }

  draw(ctx, _parentScale, spreadsheetSkeleton) {
    if (!spreadsheetSkeleton) {
      return;
    }

    const config = spreadsheetSkeleton.getWorksheetConfig();
    const pageBreak = config.custom?.page?.break;

    if (pageBreak == BooleanNumber.TRUE) {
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

      const scale = config.custom?.page?.scale;
      const size = config.custom?.page?.presetSize;

      if (scale == "allPage" || scale == "allRow" || scale == "allCol" || size == "CONTAIN") {
        return;
      }

      const { pageWidth, pageHeight } = this.calcPage(config);

      ctx.save();
      ctx.beginPath();
      ctx.lineWidth = 1;

      ctx.translateWithPrecisionRatio(FIX_ONE_PIXEL_BLUR_OFFSET, FIX_ONE_PIXEL_BLUR_OFFSET);

      ctx.strokeStyle = getColor([0, 0, 0]);
      ctx.setLineDash([10, 5, 3, 5]);

      let widthAcc = pageWidth;

      // 绘制列
      while (widthAcc < columnTotalWidth) {
        const index = searchArray(columnWidthAccumulation, widthAcc, { firstMatch: true });
        if (columnWidthAccumulation[index] <= widthAcc) {
          widthAcc = columnWidthAccumulation[index];
        } else if (index > 0) {
          widthAcc = columnWidthAccumulation[index - 1];
        } else {
          return;
        }
        ctx.moveTo(widthAcc, 0);
        ctx.lineTo(widthAcc, rowTotalHeight);

        ctx.stroke();

        widthAcc += pageWidth;
      }
      // 绘制行
      let heightAcc = pageHeight;
      while (heightAcc < rowTotalHeight) {
        const index = searchArray(rowHeightAccumulation, heightAcc, { firstMatch: true });
        if (rowHeightAccumulation[index] <= heightAcc) {
          heightAcc = rowHeightAccumulation[index];
        } else if (index > 0) {
          heightAcc = rowHeightAccumulation[index - 1];
        } else {
          return;
        }
        ctx.moveTo(0, heightAcc);
        ctx.lineTo(columnTotalWidth, heightAcc);

        ctx.stroke();

        heightAcc += pageHeight;
      }

      // 绘制列前列后分页
      const { columnData, rowData } = config;
      for (const col in columnData) {
        const index = parseInt(col);
        if (columnData[col]?.custom?.colPagiBefore) {
          ctx.moveTo(columnWidthAccumulation[index - 1], 0);
          ctx.lineTo(columnWidthAccumulation[index - 1], rowTotalHeight);
          ctx.stroke();
        }
        if (columnData[col]?.custom?.colPagiAfter) {
          ctx.moveTo(columnWidthAccumulation[index], 0);
          ctx.lineTo(columnWidthAccumulation[index], rowTotalHeight);
          ctx.stroke();
        }
      }
      for (const row in rowData) {
        const index = parseInt(row);
        if (rowData[row]?.custom?.rowPagiBefore) {
          ctx.moveTo(0, rowHeightAccumulation[index - 1]);
          ctx.lineTo(columnTotalWidth, rowHeightAccumulation[index - 1]);
          ctx.stroke();
        }
        if (rowData[row]?.custom?.rowPagiAfter) {
          ctx.moveTo(0, rowHeightAccumulation[index]);
          ctx.lineTo(columnTotalWidth, rowHeightAccumulation[index]);
          ctx.stroke();
        }
      }

      ctx.restore();
    }
  }

  getPageSize(page) {
    if (page?.width && page?.height) {
      return page;
    } else {
      const preset = page?.presetSize || "A4";
      return getPresetPage(preset);
    }
  }

  getPagePadding(page) {
    const preset = page?.presetPadding || "normal";
    if (preset == "custom") {
      return {
        left: page.paddingLeft * 10,
        right: page.paddingRight * 10,
        top: page.paddingTop * 10,
        bottom: page.paddingBottom * 10,
      };
    } else {
      return getPresetPadding(preset);
    }
  }

  calcPage(config) {
    const custom = config?.custom;
    const page = custom?.page;

    const size = this.getPageSize(page);
    const padding = this.getPagePadding(page);
    const isH = custom?.page?.orientation == "h";
    let scale = custom?.page?.scale;
    if (scale == "allPage" || scale == "allRow" || scale == "allCol") {
      return;
    }
    if (scale === undefined || scale == "none") {
      scale = 100;
    }

    const pageWidth =
      (mmToPx((isH ? size.height : size.width) - padding!.left - padding!.right) * 100) / scale;
    const pageHeight =
      (mmToPx((isH ? size.width : size.height) - padding!.top - padding!.bottom) * 100) / scale;

    return { pageWidth, pageHeight };
  }
}
