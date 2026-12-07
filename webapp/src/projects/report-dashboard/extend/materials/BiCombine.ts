import { IComponentMaterial } from "../../types";

export default (t: any, ctx: any): IComponentMaterial => {
  return {
    props: [
      {
        label: t("reportDashboard.settingsPane.common.title"),
        tips: t("reportDashboard.settingsPane.common.titleTips"),
        prop: "title",
        setter: "KuiInput",
        setterProps: {
          size: "small",
        },
      },
      {
        label: t("reportDashboard.settingsPane.common.subTitle"),
        prop: "subTitle",
        setter: "KuiInput",
        setterProps: {
          size: "small",
        },
      },
      {
        label: t("reportDashboard.biCombineView.viewsConfig"),
        prop: "tabs",
        setter: "TabList",
        defaultValue: [],
      },
    ],
    defaultValue: {},
  };
};
