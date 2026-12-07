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
    ],
    defaultValue: {},
  };
};
