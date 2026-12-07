import { IComponentMaterial } from "../../types";
import { basicSetters } from "./const";

export default (t: any, ctx: any): IComponentMaterial => {
  return {
    props: [
      basicSetters(t, ctx),
      {
        label: "图片",
        prop: "img",
        setter: "BackgroundSelect",
        setterProps: {
          needEnable: false,
        },
        defaultValue: {
          enable: true,
          imgCode: "static:border4.png",
        },
      },
    ],
    defaultValue: {},
  };
};
