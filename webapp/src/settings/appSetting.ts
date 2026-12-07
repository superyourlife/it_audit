const { LOCALE } =
  (window as any).__PRODUCTION__KOCA__CONF__?.APP_CONFIG ?? {};

export const appSetting = {
  localeSetting: {
    locale: LOCALE || "zh-CN",
  },
}