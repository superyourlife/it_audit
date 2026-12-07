import { WatermarkService, WatermarkTextBaseConfig } from "@univerjs/watermark";
import { IWatermarkTypeEnum } from "@univerjs/engine-render";

export function showWatermark(univer, workbook) {
  const injector = univer.__getInjector();
  const watermarkService = injector.get(WatermarkService);
  const custom = workbook.getCustomMetadata();

  if (custom?.watermark?.enabled) {
    watermarkService.updateWatermarkConfig({
      type: IWatermarkTypeEnum.Text,
      config: {
        text: {
          ...WatermarkTextBaseConfig,
          ...custom.watermark,
        },
      },
    });
  } else {
    watermarkService.deleteWatermarkConfig();
  }
}
