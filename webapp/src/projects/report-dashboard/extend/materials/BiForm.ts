import { IComponentMaterial } from "../../types";
import { emitForceRender } from "../../utils/useEvents";
import { basicSetters } from "./const";

export default (t: any, ctx: any): IComponentMaterial => {
  return {
    props: [
      basicSetters(t, ctx),
      {
        label: "查询条件设置",
        prop: "items",
        setter: "FormItems",
        setterProps: {
          onChange() {
            emitForceRender("designer");
          },
        },
      },
      {
        label: "控件尺寸",
        prop: "size",
        setter: "KuiRadioGroup",
        setterProps: {
          options: [
            { label: "默认", value: "default" },
            { label: "小", value: "small" },
          ],
          size: "small",
        },
        defaultValue: "small",
      },
      {
        label: "按钮显示",
        prop: "btnDisplay",
        setter: "KuiCheckboxGroup",
        setterProps: {
          options: [
            { label: "查询", value: "search" },
            { label: "重置", value: "reset" },
          ],
          size: "small",
        },
        defaultValue: ["search"],
      },
    ],
    defaultValue: {},
  };
};
