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
        label: "流向关系",
        prop: "links",
        setter: "JsonEditor",
        setterProps: {
          btnText: "编辑流向关系",
          defaultValue: [
            { source: "首页", target: "列表页a", value: 0.5 },
            { source: "首页", target: "列表页b", value: 0.5 },
            { source: "列表页a", target: "内容页a-1", value: 0.1 },
            { source: "列表页a", target: "内容页a-2", value: 0.4 },
            { source: "列表页b", target: "内容页b-1", value: 0.2 },
            { source: "列表页b", target: "内容页b-2", value: 0.3 },
          ],
        },
        defaultValue: {},
      },
    ],
    defaultValue: {},
  };
};
