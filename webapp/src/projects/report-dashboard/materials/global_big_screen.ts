import { emitForceRender } from "../utils/useEvents";
import { IComponentMaterial } from "../types";
import Themes from "@/projects/report-dashboard/themes";

export default (t, ctx): IComponentMaterial => {
  return {
    props: [
      {
        label: t("reportDashboard.materials.globalBigScreen.globalStyle"),
        setter: "ObjectSetter",
        setterProps: {
          collapse: false,
        },
        children: [
          {
            label: t("reportDashboard.materials.globalBigScreen.theme"),
            prop: "theme",
            setter: "KuiSelect",
            setterProps: {
              size: "small",
              options: Themes(t),
              onChange: () => {
                emitForceRender("designer");
              },
            },
            defaultValue: "dark-fixed",
          },
          {
            label: t("reportDashboard.materials.globalBigScreen.backgroundColor"),
            prop: "bgColor",
            setter: "ElColorPicker",
            setterProps: {
              size: "small",
            },
            defaultValue: "#060130",
          },
          {
            label: t("reportDashboard.materials.globalBigScreen.pageBackground"),
            prop: "bg",
            setter: "BackgroundSelect",
            defaultValue: {},
          },
        ],
      },
      {
        label: t("reportDashboard.materials.globalBigScreen.customTheme"),
        setter: "ObjectSetter",
        setterProps: {
          collapse: false,
        },
        children: [
          {
            label: "",
            prop: "customTheme",
            setter: "CustomTheme",
            defaultValue: {},
          },
        ],
      },
    ],
    defaultValue: {},
  };
};
