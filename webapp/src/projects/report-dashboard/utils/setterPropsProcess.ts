import Color from "color";
import apiList from "@/projects/report-dashboard/api";

export function getUrl(bgConfig: string | { enable: boolean; imgCode: string }): string {
  if (typeof bgConfig === "object" && !bgConfig?.enable) {
    return "";
  }
  const imgCode = typeof bgConfig === "object" ? bgConfig?.imgCode : bgConfig;
  if (!imgCode) {
    return "";
  }
  // 从public目录下获取资源：需要取资源公共路径VITE_PUBLIC_PATH的值，该值需要以 / 开头和结尾
  if (imgCode.startsWith("static:")) {
    const path = `${import.meta.env.VITE_PUBLIC_PATH || "/"}dashboard-resource/img/`;
    return imgCode.replace("static:", path);
  }
  // 从后端接口获取资源：本地需要取VITE_PROXY_API_URL_PREFIX，该值通常在本地为/api，部署环境为空
  // 出现双斜杠后端可能报错，例如 prefix//report/dashboard/img/download
  const localPrefix = import.meta.env.VITE_PROXY_API_URL_PREFIX;
  return (
    (localPrefix ? `${localPrefix}/` : "") +
    apiList.getBackgroundImage.replace("#{fileCode}", imgCode)
  );
}

export function processBackground(bgConfig, index) {
  if (!bgConfig) {
    return {};
  }
  const result: any = {
    backgroundRepeat: "no-repeat",
  };
  const target = bgConfig.list?.[index];
  if (!target) {
    return {};
  }
  if (target.imgCode) {
    result.backgroundImage = `url("${getUrl({ enable: true, imgCode: target.imgCode })}")`;
  }
  if (bgConfig.backgroundPosition) {
    result.backgroundPosition = bgConfig.backgroundPosition;
  }
  if (bgConfig.backgroundSize) {
    result.backgroundSize = bgConfig.backgroundSize;
  }
  return result;
}

export const formatStyle = (styleSetterConfig) => {
  if (!styleSetterConfig) {
    return {};
  }
  return {
    ...styleSetterConfig,
    fontSize: `${styleSetterConfig.fontSize}px`,
    lineHeight: `${styleSetterConfig.lineHeight}px`,
  };
};

/**
 * 根据背景颜色计算合适的文字颜色
 */
function getTextColorByBg(backgroundColor: string): string | undefined {
  if (!backgroundColor) return undefined;

  try {
    const normalized = Color(backgroundColor).hex().replace("#", "");
    const r = parseInt(normalized.substring(0, 2), 16);
    const g = parseInt(normalized.substring(2, 4), 16);
    const b = parseInt(normalized.substring(4, 6), 16);

    const luminosity = (0.299 * r + 0.587 * g + 0.114 * b) / 255;
    return luminosity > 0.5 ? "#333333" : "#ffffff";
  } catch {
    return undefined;
  }
}

/**
 * 带背景色自适应的样式格式化
 * 当设置了 bgColor 且样式中没有设置 color 时，会自动计算合适的文字颜色
 */
export const formatStyleWithBg = (styleSetterConfig, bgColor?: string) => {
  if (!styleSetterConfig && !bgColor) {
    return {};
  }

  if (!styleSetterConfig) {
    return bgColor ? { color: getTextColorByBg(bgColor) } : {};
  }

  const style = formatStyle(styleSetterConfig);

  // 如果没有设置color且提供了背景色，则自动计算文字颜色
  if (!styleSetterConfig.color && bgColor) {
    style.color = getTextColorByBg(bgColor);
  }

  return style;
};
