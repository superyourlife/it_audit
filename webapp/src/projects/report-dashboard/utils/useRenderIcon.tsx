import { Component } from "vue";
import Color from "color";

const IconMap = Object.values(
  import.meta.glob("../extend/icons/*.(tsx|ts)", { eager: true }),
).reduce((m: any, module: any) => {
  m[module.default.namespace] = module.default.icons;
  return m;
}, {}) as Record<string, Record<string, Component>>;

export function useRenderIcon() {
  const renderIcon = (target, options) => {
    if (!target) return null;
    const Comp = IconMap[target.namespace]?.[target.name];
    if (!Comp) return null;
    const basicColor = target.color ?? "#0066ff";
    return (
      <div
        style={{
          color: options?.iconType === "pure" ? "#fff" : basicColor,
          backgroundColor:
            options?.iconType === "pure" ? basicColor : Color(basicColor).lighten(0.6).string(),
          borderRadius: "50%",
          padding: "20%",
          fontSize: `${options.iconSize * 0.6}px`,
        }}
      >
        <Comp />
      </div>
    );
  };

  return {
    renderIcon,
    iconMap: IconMap,
  };
}
