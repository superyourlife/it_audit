import { IComponentMaterial } from "../../types";
import { basicSetters } from "./const";

export default (t: any, ctx: any): IComponentMaterial => {
  return {
    props: [
      basicSetters(t, ctx),
      {
        label: "文本设置",
        setter: "ObjectSetter",
        setterProps: {
          collapse: false,
        },
        children: [
          {
            label: "Dayjs格式化配置",
            prop: "format",
            setter: "KuiInput",
            setterProps: {
              size: "small",
              placeholder: "YYYY-MM-DD HH:mm:ss",
            },
          },
          {
            label: "文字样式",
            prop: "textStyle",
            setter: "StyleSettings",
            defaultValue: {},
          },
        ],
      },
    ],
    defaultValue: {},
  };
};
