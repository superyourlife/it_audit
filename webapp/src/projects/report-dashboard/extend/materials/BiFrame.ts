import { IComponentMaterial } from "../../types";
import { basicSetters } from "./const";

export default (t: any, ctx: any): IComponentMaterial => {
  return {
    props: [
      basicSetters(t, ctx),
      {
        label: "资源地址",
        prop: "src",
        setter: "KuiInput",
        setterProps: {
          size: "small",
        },
      },
    ],
    defaultValue: {},
  };
};
