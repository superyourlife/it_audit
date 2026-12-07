import { IRenderManagerService, SheetExtension } from "@univerjs/engine-render";
import { getSheetCommandTarget } from "@univerjs/sheets";
import { IUniverInstanceService } from "@univerjs/core";
import { mmToPx } from "/@/projects/report-spreadsheet/utils";

const UNIQUE_KEY = "SignatureExtension";

export default class SignatureExtension extends SheetExtension {
  uKey = UNIQUE_KEY;
  image: any;

  // Must be greater than 50
  get zIndex() {
    return 40;
  }

  constructor() {
    super();
    this.image = new Image();
  }

  draw(ctx, _parentScale, spreadsheetSkeleton) {
    if (!spreadsheetSkeleton) {
      return;
    }

    const config = spreadsheetSkeleton.getWorksheetConfig();
    const signature = config.custom?.signature;

    if (signature?.enabled) {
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
      if (!this.image.src?.endsWith(signature.name?.replace("./", ""))) {
        this.image.src = signature.name;
        const transform = ctx.getTransform();
        this.image.onload = () => {
          // 图片加载成功后，再次执行draw
          ctx.setTransform(transform);
          this.draw(ctx, _parentScale, spreadsheetSkeleton);
          setTimeout(() => {
            this.forceUpdate(spreadsheetSkeleton._injector);
          }, 10);
        };
      } else {
        this.renderSignature(ctx, spreadsheetSkeleton, signature);
      }
    }
  }

  renderSignature(ctx, spreadsheetSkeleton, signature) {
    const { columnTotalWidth, rowTotalHeight } = spreadsheetSkeleton;
    const { type, position, paddingRight, paddingBottom, side, rotate } = signature;
    const { width, height } = this.image;
    let x = 0;
    let y = 0;
    switch (position) {
      case 0:
      case 1:
        y = rowTotalHeight - height - mmToPx(paddingBottom * 10);
        break;
      case 2:
        y = 10;
        break;
      case 3:
        y = rowTotalHeight / 2 - height / 2;
        break;
      case 4:
        y = rowTotalHeight - height - 10;
        break;
    }
    if (type == 2) {
      //骑缝章
      switch (side) {
        case "left":
          x = 0;
          break;
        case "right":
          x = columnTotalWidth - width;
          break;
      }
    } else {
      x = columnTotalWidth - width - mmToPx(paddingRight * 10);
    }

    ctx.save();
    ctx.translate(x + width / 2, y + height / 2);
    ctx.rotate((rotate * Math.PI) / 180);
    ctx.drawImage(this.image, -width / 2, -height / 2, width, height);
    ctx.restore();
  }

  forceUpdate(injector) {
    const univerInstanceService = injector.get(IUniverInstanceService);
    const target = getSheetCommandTarget(univerInstanceService);
    if (!target) {
      return;
    }
    const renderManager = injector.get(IRenderManagerService);
    const render = renderManager.getRenderById(target.unitId);
    render.scene.makeDirty();
  }
}
