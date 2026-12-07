import { IComponentMaterial } from "../../types";
import { basicSetters } from "./const";

export default (t: any, ctx: any): IComponentMaterial => {
  return {
    props: [
      basicSetters(t, ctx),
      {
        label: "进度条设置",
        setter: "ObjectSetter",
        setterProps: {
          collapse: false,
        },
        children: [
          {
            label: "进度条类型",
            prop: "type",
            setter: "KuiRadioGroup",
            setterProps: {
              size: "small",
              isButton: true,
              options: [
                {
                  label: "直线",
                  value: "line",
                },
                {
                  label: "环形",
                  value: "circle",
                },
                {
                  label: "仪表盘",
                  value: "dashboard",
                },
              ],
            },
            defaultValue: "circle",
          },
          {
            label: "进度条颜色",
            prop: "color",
            setter: "ElColorPicker",
            defaultValue: "",
          },
          {
            label: "进度条线条宽度",
            prop: "strokeWidth",
            setter: "KuiNumber",
            setterProps: {
              size: "small",
            },
            defaultValue: 20,
          },
          {
            label: "circle/dashboard 类型路径两端的形状",
            prop: "strokeLinecap",
            setter: "KuiRadioGroup",
            setterProps: {
              size: "small",
              isButton: true,
              options: [
                {
                  label: "平行边缘",
                  value: "butt",
                },
                {
                  label: "半圆形",
                  value: "round",
                },
                {
                  label: "正方形",
                  value: "square",
                },
              ],
            },
            defaultValue: "butt",
            onShow(model) {
              return ["circle", "dashboard"].includes(model.type);
            },
          },
          {
            label: "展示标题",
            prop: "showTitle",
            setter: "KuiSwitch",
            setterProps: {
              size: "small",
            },
            defaultValue: true,
          },
          {
            label: "标题样式",
            prop: "titleStyle",
            setter: "StyleSettings",
            defaultValue: {},
            onShow(model) {
              return !!model.showTitle;
            },
          },
          {
            label: "展示副标题",
            prop: "showSubTitle",
            setter: "KuiSwitch",
            setterProps: {
              size: "small",
            },
            defaultValue: true,
          },
          {
            label: "副标题样式",
            prop: "subTitleStyle",
            setter: "StyleSettings",
            defaultValue: {},
            onShow(model) {
              return !!model.showTitle;
            },
          },
          {
            label: "展示百分比",
            prop: "showPercentage",
            setter: "KuiSwitch",
            setterProps: {
              size: "small",
            },
            defaultValue: true,
          },
          {
            label: "展示在进度条内",
            prop: "textInside",
            setter: "KuiSwitch",
            setterProps: {
              size: "small",
            },
            defaultValue: false,
          },
          {
            label: "精度",
            prop: "precision",
            setter: "KuiNumber",
            setterProps: {
              size: "small",
            },
            defaultValue: 2,
          },
        ],
      },
    ],
    defaultValue: {},
  };
};
