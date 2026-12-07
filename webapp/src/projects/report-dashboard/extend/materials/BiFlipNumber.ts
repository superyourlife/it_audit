import { IComponentMaterial } from "../../types";
import { basicSetters } from "./const";

export default (t: any, ctx: any): IComponentMaterial => {
  return {
    props: [
      basicSetters(t, ctx),
      {
        label: "翻牌器设置",
        setter: "ObjectSetter",
        setterProps: {
          collapse: false,
        },
        children: [
          {
            label: "展示位数",
            prop: "digitNumber",
            setter: "KuiNumber",
            setterProps: {
              size: "small",
              min: 1,
              max: 15,
            },
          },
          {
            label: "数字颜色",
            prop: "color",
            setter: "ElColorPicker",
            setterProps: {
              size: "small",
            },
            defaultValue: "#fff",
          },
          {
            label: "背景颜色",
            prop: "bgColor",
            setter: "ElColorPicker",
            setterProps: {
              size: "small",
            },
            defaultValue: "#000",
          },
          {
            label: "间隔",
            prop: "digitGap",
            setter: "KuiNumber",
            setterProps: {
              size: "small",
              min: 0,
            },
            defaultValue: 6,
          },
        ],
      },
    ],
    defaultValue: {},
  };
};
