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
            label: "文字内容",
            prop: "text",
            setter: "KuiInput",
            setterProps: {
              size: "small",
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
      {
        label: "图标设置",
        setter: "ObjectSetter",
        children: [
          {
            label: "启用",
            prop: "enableIcon",
            setter: "KuiSwitch",
            defaultValue: false,
          },
          {
            label: "图标大小",
            prop: "iconSize",
            setter: "KuiNumber",
            setterProps: {
              size: "small",
            },
            defaultValue: 40,
          },
          {
            label: "图片样式",
            prop: "iconType",
            setter: "KuiRadioGroup",
            setterProps: {
              options: [
                { label: "透亮", value: "light" },
                { label: "纯色", value: "pure" },
              ],
            },
            defaultValue: "none",
          },
          {
            label: "修饰图配置",
            prop: "icons",
            setter: "IconConfig",
            defaultValue: [],
          },
        ],
      },
    ],
    defaultValue: {},
  };
};
