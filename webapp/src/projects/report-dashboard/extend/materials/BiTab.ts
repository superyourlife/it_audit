import { IComponentMaterial } from "../../types";

export default (t: any, ctx: any): IComponentMaterial => {
  return {
    props: [
      {
        label: t("reportDashboard.biTabView.tabsConfig"),
        prop: "tabs",
        setter: "TabList",
        defaultValue: [],
      },
      {
        label: t("reportDashboard.biTabView.flatWhenOnlyOne"),
        prop: "flatWhenOnlyOne",
        setter: "KuiSwitch",
      },
    ],
    defaultValue: {},
  };
};
