import { IComponentMaterial } from "../../types";
import { basicSetters } from "./const";

export default (t: any, ctx: any): IComponentMaterial => {
  return {
    props: [
      basicSetters(t, ctx),
      {
        label: "资源地址",
        prop: "src",
        setter: "BiPicker",
        setterProps: {
          size: "small",
          rootFilter: (data) => {
            return data.filter((i) => i.value.startsWith("dashboard"));
          },
        },
      },
    ],
    defaultValue: {},
  };
};
