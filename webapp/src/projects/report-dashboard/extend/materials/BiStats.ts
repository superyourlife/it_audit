import { IComponentMaterial } from "../../types";
import { basicSetters } from "./const";

export default (t: any, ctx: any): IComponentMaterial => {
  return {
    props: [
      basicSetters(t, ctx),
      {
        label: t("reportDashboard.settingsPane.stats.switchChart"),
        prop: "componentType",
        setter: "SwitchComponent",
      },
      {
        label: t("reportDashboard.settingsPane.stats.layout"),
        setter: "ObjectSetter",
        children: [
          {
            label: t("reportDashboard.settingsPane.stats.divider"),
            prop: "divider",
            setter: "KuiRadioGroup",
            setterProps: {
              options: [
                { label: t("reportDashboard.settingsPane.stats.dividerOptions.none"), value: "none" },
                { label: t("reportDashboard.settingsPane.stats.dividerOptions.border"), value: "border" },
                { label: t("reportDashboard.settingsPane.stats.dividerOptions.background"), value: "background" },
              ],
            },
            defaultValue: "none",
          },
          {
            label: t("reportDashboard.settingsPane.stats.colorConfig"),
            prop: "colors",
            setter: "EChartsColor",
            defaultValue: {
              enable: false,
              colors: [],
            },
          },
          {
            label: t("reportDashboard.settingsPane.stats.colNum"),
            prop: "colNum",
            setter: "KuiNumber",
            setterProps: {
              size: "small",
            },
            defaultValue: 3,
          },
          {
            label: t("reportDashboard.settingsPane.stats.minHeight"),
            prop: "minHeight",
            setter: "KuiNumber",
            setterProps: {
              size: "small",
            },
            defaultValue: 120,
          },
          {
            label: t("reportDashboard.settingsPane.stats.gap"),
            prop: "gap",
            setter: "KuiNumber",
            setterProps: {
              size: "small",
            },
            defaultValue: 12,
          },
        ],
      },
      {
        label: t("reportDashboard.settingsPane.stats.content"),
        setter: "ObjectSetter",
        children: [
          {
            label: t("reportDashboard.settingsPane.stats.showDimension"),
            prop: "showDimension",
            setter: "KuiSwitch",
            defaultValue: true,
          },
          {
            label: t("reportDashboard.settingsPane.stats.showMeasure"),
            prop: "showMeasure",
            setter: "KuiSwitch",
            defaultValue: true,
          },
          {
            label: t("reportDashboard.settingsPane.stats.emptyDefault"),
            prop: "defaultVal",
            setter: "KuiInput",
            setterProps: {
              size: "small",
            },
          },
          {
            label: t("reportDashboard.settingsPane.stats.dimensionStyle"),
            prop: "dimensionStyle",
            setter: "StyleSettings",
            defaultValue: {},
          },
          {
            label: t("reportDashboard.settingsPane.stats.measureTextStyle"),
            prop: "measureStyle",
            setter: "StyleSettings",
            defaultValue: {},
          },
          {
            label: t("reportDashboard.settingsPane.stats.measureValueStyle"),
            prop: "measureValueStyle",
            setter: "StyleSettings",
            defaultValue: {},
          },
        ],
      },
      {
        label: t("reportDashboard.settingsPane.stats.decoration.title"),
        setter: "ObjectSetter",
        children: [
          {
            label: t("reportDashboard.settingsPane.common.enable"),
            prop: "enableIcon",
            setter: "KuiSwitch",
            defaultValue: false,
          },
          {
            label: t("reportDashboard.settingsPane.stats.decoration.iconSize"),
            prop: "iconSize",
            setter: "KuiNumber",
            setterProps: {
              size: "small",
            },
            defaultValue: 40,
          },
          {
            label: t("reportDashboard.settingsPane.stats.decoration.imageStyle"),
            prop: "iconType",
            setter: "KuiRadioGroup",
            setterProps: {
              options: [
                { label: t("reportDashboard.settingsPane.stats.decoration.imageStyleOptions.light"), value: "light" },
                { label: t("reportDashboard.settingsPane.stats.decoration.imageStyleOptions.pure"), value: "pure" },
              ],
            },
            defaultValue: "none",
          },
          {
            label: t("reportDashboard.settingsPane.stats.decoration.decorationConfig"),
            prop: "icons",
            setter: "IconConfig",
            defaultValue: [],
          },
        ],
      },
      {
        label: t("reportDashboard.settingsPane.stats.background.title"),
        setter: "ObjectSetter",
        children: [
          {
            label: t("reportDashboard.settingsPane.stats.background.image"),
            prop: "bg.list",
            setter: "BackgroundConfig",
            defaultValue: [],
          },
          {
            label: t("reportDashboard.settingsPane.stats.background.size"),
            prop: "bg.backgroundSize",
            setter: "KuiSelect",
            setterProps: {
              size: "small",
              options: [
                { label: t("reportDashboard.settingsPane.stats.background.sizeOptions.cover"), value: "cover" },
                { label: t("reportDashboard.settingsPane.stats.background.sizeOptions.contain"), value: "contain" },
                { label: t("reportDashboard.settingsPane.stats.background.sizeOptions.auto"), value: "auto" },
              ],
            },
          },
          {
            label: t("reportDashboard.settingsPane.stats.background.position"),
            prop: "bg.backgroundPosition",
            setter: "KuiSelect",
            setterProps: {
              size: "small",
              options: [
                { label: t("reportDashboard.settingsPane.stats.background.positionOptions.leftTop"), value: "left top" },
                { label: t("reportDashboard.settingsPane.stats.background.positionOptions.leftCenter"), value: "left center" },
                { label: t("reportDashboard.settingsPane.stats.background.positionOptions.leftBottom"), value: "left bottom" },
                { label: t("reportDashboard.settingsPane.stats.background.positionOptions.rightTop"), value: "right top" },
                { label: t("reportDashboard.settingsPane.stats.background.positionOptions.rightCenter"), value: "right center" },
                { label: t("reportDashboard.settingsPane.stats.background.positionOptions.rightBottom"), value: "right bottom" },
                { label: t("reportDashboard.settingsPane.stats.background.positionOptions.center"), value: "center" },
              ],
            },
          },
        ],
      },
      {
        label: t("reportDashboard.settingsPane.stats.redirect.title"),
        setter: "ObjectSetter",
        children: [
          {
            label: "",
            prop: "redirects",
            setter: "RedirectRules",
            setterProps: {
              redirectAnchorOptions: [
                { label: t("reportDashboard.settingsPane.stats.redirect.anchorOptions.title"), value: "title" },
                { label: t("reportDashboard.settingsPane.stats.redirect.anchorOptions.statsDimension"), value: "statsDimension" },
              ],
            },
            defaultValue: [],
          },
        ],
      },
      {
        label: t("reportDashboard.settingsPane.stats.linkage.title"),
        setter: "ObjectSetter",
        children: [
          {
            label: "",
            prop: "controls",
            setter: "LinkSetter",
            defaultValue: {},
          },
        ],
      },
    ],
    defaultValue: {},
  };
};
