import { emitForceRender } from "../utils/useEvents";
import { IComponentMaterial } from "../types";
import Themes from "@/projects/report-dashboard/themes";

export default (t, ctx): IComponentMaterial => {
  return {
    props: [
      {
        label: t("reportDashboard.materials.global.globalStyle"),
        setter: "ObjectSetter",
        setterProps: {
          collapse: false,
        },
        children: [
          {
            label: t("reportDashboard.materials.global.theme"),
            prop: "theme",
            setter: "KuiSelect",
            setterProps: {
              size: "small",
              options: Themes(t),
              onChange: () => {
                emitForceRender("designer");
              },
            },
            defaultValue: "light",
          },
          {
            label: t("reportDashboard.materials.global.gridColumns"),
            prop: "colNum",
            setter: "KuiNumber",
            setterProps: {
              size: "small",
              onBlur: () => {
                emitForceRender("designer");
              },
            },
            defaultValue: 12,
          },
          {
            label: t("reportDashboard.materials.global.gap"),
            prop: "margin",
            setter: "KuiNumber",
            setterProps: {
              size: "small",
              onBlur: () => {
                emitForceRender("designer");
              },
            },
            defaultValue: 12,
          },
        ],
      },
      {
        label: t("reportDashboard.materials.global.titleArea"),
        setter: "ObjectSetter",
        children: [
          {
            label: t("reportDashboard.materials.global.enableTitle"),
            prop: "title.enable",
            setter: "KuiSwitch",
            setterProps: {
              size: "small",
            },
          },
          {
            label: t("reportDashboard.materials.global.titleText"),
            prop: "title.text",
            setter: "KuiInput",
            setterProps: {
              size: "small",
            },
            onShow(model) {
              return !!model.title?.enable;
            },
          },
          {
            label: t("reportDashboard.materials.global.titleStyle"),
            prop: "title.style",
            setter: "StyleSettings",
            defaultValue: {},
            onShow(model) {
              return !!model.title?.enable;
            },
          },
          {
            label: t("reportDashboard.materials.global.enableSubtitle"),
            prop: "subTitle.enable",
            setter: "KuiSwitch",
            setterProps: {
              size: "small",
            },
            onShow(model) {
              return !!model.title?.enable;
            },
          },
          {
            label: t("reportDashboard.materials.global.subtitleText"),
            prop: "subTitle.text",
            setter: "KuiInput",
            setterProps: {
              size: "small",
            },
            onShow(model) {
              return !!model.subTitle?.enable;
            },
          },
          {
            label: t("reportDashboard.materials.global.subtitleStyle"),
            prop: "subTitle.style",
            setter: "StyleSettings",
            defaultValue: {},
            onShow(model) {
              return !!model.subTitle?.enable;
            },
          },
          {
            label: t("reportDashboard.materials.global.hideBackground"),
            prop: "hideTitleBg",
            setter: "KuiSwitch",
            setterProps: {
              size: "small",
            },
          },
        ],
      },
      {
        label: t("reportDashboard.materials.global.dashboardBackground"),
        setter: "ObjectSetter",
        children: [
          {
            label: t("reportDashboard.materials.global.topBackground"),
            prop: "topBg",
            setter: "BackgroundSelect",
            defaultValue: {},
          },
          {
            label: t("reportDashboard.materials.global.bottomBackground"),
            prop: "bottomBg",
            setter: "BackgroundSelect",
            defaultValue: {},
          },
        ],
      },
      {
        label: t("reportDashboard.materials.global.customTheme"),
        setter: "ObjectSetter",
        setterProps: {
          collapse: false,
        },
        children: [
          {
            label: "",
            prop: "customTheme",
            setter: "CustomTheme",
            defaultValue: {},
          },
        ],
      },
    ],
    defaultValue: {},
  };
};
