import Color from "color";

export const getChartColorByBg = (backgroundColor: string) => {
  if (!backgroundColor) return undefined;
  return Color(backgroundColor).darken(0.3).string();
};

/**
 * 根据背景颜色计算合适的文字颜色
 * @param backgroundColor 背景颜色（支持十六进制格式）
 * @returns 返回适合的文字颜色（深色或浅色）
 */
export const getTextColorByBg = (backgroundColor: string): string | undefined => {
  if (!backgroundColor) return undefined;

  return Color(backgroundColor).luminosity() > 0.5 ? "#333333" : "#ffffff";
};
