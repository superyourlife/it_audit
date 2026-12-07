import { IComponentMaterial } from "../../types";
import { basicSetters } from "./const";

export default (t: any, ctx: any): IComponentMaterial => {
  return {
    props: [
      basicSetters(t, ctx),
      {
        label: t("reportDashboard.settingsPane.stats.switchChart"),
        prop: "componentType",
        setter: "SwitchComponent",
      },
      {
        label: t("reportDashboard.materials.table.title"),
        setter: "ObjectSetter",
        setterProps: {
          collapse: false,
        },
        children: [
          {
            label: t("reportDashboard.materials.table.virtual"),
            prop: "useVirtual",
            setter: "KuiSwitch",
          },
          {
            label: t("reportDashboard.materials.table.stripe"),
            prop: "stripe",
            setter: "KuiSwitch",
          },
          {
            label: t("reportDashboard.materials.table.border"),
            prop: "border",
            setter: "KuiSwitch",
          },
          {
            label: t("reportDashboard.materials.table.size"),
            prop: "size",
            setter: "KuiRadioGroup",
            setterProps: {
              options: [
                { label: t("reportDashboard.materials.table.sizeOptions.large"), value: "large" },
                {
                  label: t("reportDashboard.materials.table.sizeOptions.default"),
                  value: "default",
                },
                { label: t("reportDashboard.materials.table.sizeOptions.small"), value: "small" },
              ],
              size: "small",
            },
            defaultValue: "small",
          },
          {
            label: t("reportDashboard.materials.table.showIndex"),
            prop: "showIndex",
            setter: "KuiSwitch",
          },
        ],
      },
      {
        label: t("reportDashboard.materials.table.columnSettings"),
        setter: "ObjectSetter",
        setterProps: {
          collapse: false,
        },
        children: [
          {
            label: "",
            prop: "items",
            setter: "TableItems",
          },
        ],
      },
      {
        label: t("reportDashboard.materials.table.paginationSettings"),
        setter: "ObjectSetter",
        setterProps: {
          collapse: false,
        },
        children: [
          {
            label: t("reportDashboard.materials.table.enablePagination"),
            prop: "pagi.enable",
            setter: "KuiSwitch",
            defaultValue: true,
          },
          {
            label: t("reportDashboard.materials.table.pageSize"),
            prop: "pagi.pageSize",
            setter: "KuiNumber",
            setterProps: {
              size: "small",
            },
          },
          {
            label: t("reportDashboard.materials.table.paginationLayout"),
            prop: "pagi.layout",
            setter: "KuiInput",
            setterProps: {
              size: "small",
              placeholder: "prev, pager, next",
            },
          },
        ],
      },
      {
        label: t("reportDashboard.materials.common.detailDialog"),
        setter: "ObjectSetter",
        children: [
          {
            label: "",
            prop: "dialog",
            setter: "DetailDialog",
            defaultValue: {},
          },
        ],
      },
    ],
    defaultValue: {},
  };
};
