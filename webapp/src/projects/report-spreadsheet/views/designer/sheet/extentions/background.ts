import { getPresetPadding, getPresetPage } from "/@/projects/report-spreadsheet/constant/page";
import { mmToPx } from "/@/projects/report-spreadsheet/utils/convert";
import { isNumber } from "lodash-es";
import { IRenderManagerService, SheetExtension } from "@univerjs/engine-render";
import { getSheetCommandTarget } from "@univerjs/sheets";
import { IUniverInstanceService } from "@univerjs/core";

const UNIQUE_KEY = "BackgroundExtension";

export default class BackgroundExtension extends SheetExtension {
  uKey = UNIQUE_KEY;
  image: any;

  // Must be greater than 50
  get zIndex() {
    return 51;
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
    const background = config.custom?.background;

    if (background?.image) {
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
      if (!this.image.src?.endsWith(background.image?.replace("./", ""))) {
        this.image.src = background.image;
        const transform = ctx.getTransform();
        this.image.onload = () => {
          // 图片加载成功后，再次执行draw
          ctx.setTransform(transform);
          this.draw(ctx, _parentScale, spreadsheetSkeleton);
          setTimeout(() => {
            this.forceUpdate(spreadsheetSkeleton._injector);
          }, 10);
        };
      } else if (this.image.width > 0 && this.image.height > 0) {
        this.renderBackground(
          ctx,
          spreadsheetSkeleton,
          config.custom?.page,
          config.custom?.background,
        );
      }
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
      return { ...getPresetPadding(preset) };
    }
  }

  getPage(pageConfig) {
    const isH = pageConfig?.orientation == "h";
    const scale = this.translateScale(pageConfig?.scale);
    const pageObj: any = {};
    let page: any;
    if (pageConfig?.width && pageConfig?.height) {
      page = pageConfig;
    } else {
      const preset = pageConfig?.presetSize || "A4";
      page = getPresetPage(preset);
    }
    const padding = this.getPagePadding(pageConfig)!;
    padding.left = (mmToPx(padding.left) * 100) / scale;
    padding.right = (mmToPx(padding.right) * 100) / scale;
    padding.top = (mmToPx(padding.top) * 100) / scale;
    padding.bottom = (mmToPx(padding.bottom) * 100) / scale;
    pageObj.padding = padding;
    pageObj.scale = scale / 100;

    pageObj.width =
      (mmToPx(isH ? page.height : page.width) * 100) / scale - padding.left - padding.right;
    pageObj.height =
      (mmToPx(isH ? page.width : page.height) * 100) / scale - padding.top - padding.bottom;
    return pageObj;
  }

  getImageSize(pageConfig) {
    const scale = this.translateScale(pageConfig?.scale);
    const { width, height } = this.image;
    return {
      width: (width * 100) / scale,
      height: (height * 100) / scale,
    };
  }

  translateScale(scale) {
    if (!isNumber(scale)) {
      return 100;
    }
    return scale;
  }

  renderBackground(ctx, spreadsheetSkeleton, pageConfig, bgConfig) {
    const page = this.getPage(pageConfig);
    const image = this.getImageSize(pageConfig);
    const { renderType, opacity } = bgConfig;
    const renderer = this.getRenderer(renderType);
    const { columnTotalWidth, rowTotalHeight } = spreadsheetSkeleton;
    let startX = 0;
    let startY = 0;
    let widthAcc = page.width;
    let heightAcc = page.height;
    ctx.save();
    ctx.globalAlpha = opacity;
    while (startY < rowTotalHeight) {
      // 先找行高
      let height = page.height;
      if (heightAcc > rowTotalHeight) {
        height = rowTotalHeight - startY;
      }

      while (startX < columnTotalWidth) {
        let width = page.width;
        if (widthAcc > columnTotalWidth) {
          width = columnTotalWidth - startX;
        }
        renderer(
          ctx,
          {
            width,
            height,
            x: startX,
            y: startY,
            padding: page.padding,
            realWidth: page.width,
            realHeight: page.height,
            scale: page.scale,
          },
          { ...image },
        );
        startX = widthAcc;
        widthAcc += page.width;
      }
      widthAcc = page.width;
      startX = 0;
      startY = heightAcc;
      heightAcc += page.height;
    }
    ctx.restore();
  }

  getRenderer(renderType) {
    switch (renderType) {
      case "default":
        return this.renderBackgroundDefault.bind(this);
      case "repeat":
        return this.renderBackgroundRepeat.bind(this);
      case "contain":
        return this.renderBackgroundContain.bind(this);
      case "cover":
        return this.renderBackgroundCover.bind(this);
      default:
        return this.renderBackgroundDefault.bind(this);
    }
  }

  renderBackgroundDefault(ctx, page, image) {
    const { width, height, x, y, padding, scale } = page;
    ctx.drawImage(
      this.image,
      padding.left,
      padding.top,
      width * scale,
      height * scale,
      x,
      y,
      width,
      height,
    );
  }
  renderBackgroundRepeat(ctx, page, image) {
    let offsetX = page.padding.left;
    let offsetY = page.padding.top;
    let widthAcc = page.x;
    let heightAcc = page.y;
    const { scale } = page;
    const edge = {
      x: page.x + page.width,
      y: page.y + page.height,
    };
    while (heightAcc < edge.y) {
      let height = image.height;
      if (heightAcc + image.height > edge.y) {
        height = edge.y - heightAcc;
      }
      while (widthAcc < edge.x) {
        let width = image.width;
        if (widthAcc + image.width > edge.x) {
          width = edge.x - widthAcc;
        }
        ctx.drawImage(
          this.image,
          offsetX,
          offsetY,
          width * scale,
          height * scale,
          widthAcc,
          heightAcc,
          width,
          height,
        );
        widthAcc += image.width - offsetX;
        offsetX = 0;
      }

      widthAcc = page.x;
      heightAcc += image.height - offsetY;
      offsetY = 0;
      offsetX = page.padding.left;
    }
  }

  renderBackgroundContain(ctx, page, image) {
    const { scale } = page;
    const realPageWidth = page.realWidth + page.padding.left + page.padding.right;
    const realPageHeight = page.realHeight + page.padding.top + page.padding.bottom;
    const ry = image.height / realPageHeight;
    const rx = image.width / realPageWidth;
    const r = Math.max(rx, ry);
    const flag = rx > ry; // 标记哪个缩放比例大，
    const offsetX = flag ? 0 : (realPageWidth - image.width / r) / 2;
    const offsetY = flag ? (realPageHeight - image.height / r) / 2 : 0;
    let sx = (page.padding.left - offsetX) * r;
    let sy = (page.padding.top - offsetY) * r;
    let w = page.realWidth * r;
    let h = page.realHeight * r;
    if (sx < 0) {
      w += sx;
      w = Math.min(image.width, w);
      sx = 0;
    } else if (sx > 0) {
      w = Math.min(image.width - sx, w);
    }

    if (sy < 0) {
      h += sy;
      h = Math.min(image.height, h);
      sy = 0;
    } else if (sy > 0) {
      h = Math.min(image.height - sy, h);
    }

    const startX = page.x + (flag ? offsetX : Math.max(0, offsetX - page.padding.left));
    const startY = page.y + (flag ? Math.max(0, offsetY - page.padding.top) : offsetY);

    ctx.drawImage(this.image, sx, sy, w * scale, h * scale, startX, startY, w / r, h / r);
  }

  renderBackgroundCover(ctx, page, image) {
    const { scale } = page;
    const realPageWidth = page.realWidth + page.padding.left + page.padding.right;
    const realPageHeight = page.realHeight + page.padding.top + page.padding.bottom;
    const rx = image.width / realPageWidth;
    const ry = image.height / realPageHeight;
    const sx = page.padding.left * rx;
    const sy = page.padding.right * ry;
    const w = page.realWidth * rx;
    const h = page.realHeight * ry;
    ctx.drawImage(
      this.image,
      sx,
      sy,
      w * scale,
      h * scale,
      page.x,
      page.y,
      page.realWidth,
      page.realHeight,
    );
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
