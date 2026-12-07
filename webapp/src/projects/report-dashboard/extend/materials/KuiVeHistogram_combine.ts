import { basicSetters } from "./const";
import { IComponentMaterial } from "../../types";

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
        label: t("reportDashboard.materials.line.regionLabel"),
        setter: "ObjectSetter",
        children: [
          {
            label: "",
            prop: "seriesLine",
            setter: "EChartsSeriesLine",
            defaultValue: {},
          },
        ],
      },
      {
        label: t("reportDashboard.materials.bar.regionLabel"),
        setter: "ObjectSetter",
        children: [
          {
            label: "",
            prop: "series",
            setter: "EChartsSeriesBar",
            defaultValue: {},
          },
        ],
      },
      {
        label: t("reportDashboard.materials.common.legend"),
        setter: "ObjectSetter",
        children: [
          {
            label: "",
            prop: "legend",
            setter: "EChartsLegend",
            defaultValue: {},
          },
        ],
      },
      {
        label: t("reportDashboard.materials.common.assistDisplay"),
        prop: "",
        setter: "ObjectSetter",
        children: [
          {
            label: t("reportDashboard.materials.common.showDataZoom"),
            prop: "showDataZoom",
            setter: "KuiRadioGroup",
            setterProps: {
              isButton: true,
              size: "small",
              options: [
                {
                  label: t("reportDashboard.materials.common.enable"),
                  value: "Y",
                },
                {
                  label: t("reportDashboard.materials.common.disable"),
                  value: "N",
                },
                {
                  label: t("reportDashboard.materials.common.auto"),
                  value: "A",
                },
              ],
            },
            defaultValue: "N",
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
                {
                  label: t("reportDashboard.settingsPane.stats.redirect.anchorOptions.title"),
                  value: "title",
                },
                {
                  label: t("reportDashboard.settingsPane.stats.redirect.anchorOptions.chart"),
                  value: "chart",
                },
              ],
            },
            defaultValue: [],
          },
        ],
      },
      {
        label: t("reportDashboard.materials.common.linkageConfig"),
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
      {
        label: t("reportDashboard.materials.common.detailDialog"),
        setter: "ObjectSetter",
        children: [
          {
            label: "",
            prop: "dialog",
            setter: "DetailDialog",
            defaultValue: {},
          },
        ],
      },
    ],
    defaultValue: {},
  };
};
