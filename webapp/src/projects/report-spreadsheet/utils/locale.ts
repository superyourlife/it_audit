import { LocaleType } from "@univerjs/presets"
const { LOCALE } =
  (window as any).__PRODUCTION__KOCA__CONF__?.APP_CONFIG ?? {};

export const currentLocale = () => {
  const localeStr = localStorage.getItem("LOCALE__");
  try {
    const locale = JSON.parse(localeStr || "{}");
    return locale?.value?.locale || LOCALE || "zh-CN";
  }
  catch {
    return "zh-CN";
  }
}


export const localeMap = {
  "zh-CN": LocaleType.ZH_CN,
  "en": LocaleType.EN_US,
}
