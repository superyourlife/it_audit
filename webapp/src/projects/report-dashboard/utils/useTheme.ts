import { inject, computed } from "vue";
import { get } from "lodash-es";
import Themes from "@/projects/report-dashboard/themes";

export function useTheme() {
  const t = inject("t");
  const settings = inject<MaybeRef<any>>(
    "settings",
    computed(() => ({})),
  );
  const themes = Themes(t);

  const currentTheme = computed(() => {
    const t = settings.value?.theme || "light";
    return themes.find((theme) => theme.value === t);
  });

  const finalTheme = computed(() => {
    if (settings.value?.customTheme?.enable) {
      return settings.value?.customTheme?.config;
    }
    return currentTheme.value;
  });

  const getThemeProp = (key) => {
    return get(finalTheme.value, key);
  };

  const getColorConfig = (echartsColorSetterConfig: any) => {
    if (echartsColorSetterConfig?.enable) {
      return echartsColorSetterConfig.colors;
    }
    return get(finalTheme.value, "colors");
  };

  return {
    finalTheme,
    currentTheme,
    getThemeProp,
    getColorConfig,
  };
}

export function loadTheme(settings: any, dom: any) {
  if (!dom) {
    return;
  }
  const themes = Themes();
  let themeTarget: any = null;
  if (settings?.customTheme?.enable) {
    themeTarget = settings?.customTheme?.config;
  } else {
    themeTarget = themes.find((t) => t.value === settings.theme);
    if (!themeTarget) {
      themeTarget = themes.find((t) => t.value === "light");
    }
  }
  // 设置css变量
  Object.keys(themeTarget.palette).forEach((key) => {
    const prop = key.startsWith("--")
      ? key
      : `--bi-${key.replace(/([a-z])([A-Z])/g, "$1-$2").toLowerCase()}`;
    if (!themeTarget.palette[key]) {
      return;
    }
    dom.style.setProperty(prop, themeTarget.palette[key]);
  });
}
