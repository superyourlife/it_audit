import { basicSetters } from "./const";
import { emitUpdateChart } from "../../utils/useEvents";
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
        label: t("reportDashboard.materials.map.regionLabel"),
        setter: "ObjectSetter",
        children: [
          {
            label: "",
            prop: "series",
            setter: "EChartsSeriesMap",
            defaultValue: {},
          },
          {
            label: t("reportDashboard.materials.map.enable3D"),
            prop: "is3D",
            setter: "KuiSwitch",
            setterProps: {
              onChange() {
                emitUpdateChart(ctx.nodeId);
              },
            },
          },
          {
            label: t("reportDashboard.materials.map.viewDistance"),
            prop: "viewControl.distance",
            setter: "KuiNumber",
            setterProps: {
              size: "small",
              onChange() {
                emitUpdateChart(ctx.nodeId);
              },
            },
            defaultValue: 120,
            onShow(model) {
              return !!model.is3D;
            },
          },
          {
            label: t("reportDashboard.materials.map.viewAlpha"),
            prop: "viewControl.alpha",
            setter: "KuiNumber",
            setterProps: {
              size: "small",
              onChange() {
                emitUpdateChart(ctx.nodeId);
              },
            },
            defaultValue: 40,
            onShow(model) {
              return !!model.is3D;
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
