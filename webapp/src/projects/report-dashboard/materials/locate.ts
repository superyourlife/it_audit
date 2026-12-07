import { IComponentMaterial } from "../types";

export default (t, ctx): IComponentMaterial => {
  return {
    props: [
      {
        label: t("reportDashboard.materials.locate.layoutAndDisplay"),
        setter: "ObjectSetter",
        setterProps: {
          collapse: false,
        },
        children: [
          {
            label: t("reportDashboard.materials.locate.layerDisplayText"),
            prop: "layerTitle",
            setter: "KuiInput",
            setterProps: {
              size: "small",
            },
          },
          {
            label: "",
            prop: "",
            ignoreProp: true,
            setter: "ScreenPosition",
          },
        ],
      },
    ],
    defaultValue: {},
  };
};
