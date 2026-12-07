import { get } from "lodash-es";
import { ISetter } from "/@/projects/report-bi/types";

export default (t) => {
  const DimensionDropDownOptions = [
    {
      label: t("reportBi.settingsPane.common.sortType"),
      value: "sort",
      children: [
        {
          label: t("reportBi.settingsPane.common.ascending"),
          value: "ASC",
        },
        {
          label: t("reportBi.settingsPane.common.descending"),
          value: "DESC",
        },
      ],
    },
    {
      label: t("reportBi.settingsPane.common.dataFormat"),
      value: "format",
      isCmd: true,
    },
    {
      label: t("reportBi.settingsPane.common.setDisplayName"),
      value: "displayName",
      isCmd: true,
    },
  ];
  return {
    // 数据
    data: [
      {
        label: t("reportBi.settingsPane.common.tableColumns"),
        setter: "ObjectSetter",
        setterProps: {
          collapse: false,
        },
        children: [
          {
            label: "",
            prop: "columns",
            setter: "FieldDropZone",
            setterProps: {
              type: ["DIMENSION", "METRIC"],
              dropdownOptions: DimensionDropDownOptions,
            },
          },
        ],
      },
      {
        label: t("reportBi.settingsPane.common.filterCondition"),
        setter: "ObjectSetter",
        setterProps: {
          collapse: false,
        },
        children: [
          {
            label: "",
            prop: "filterForm",
            setter: "FormDesign",
          },
        ],
      },
    ] as ISetter[],
    // 设置
    props: [
      {
        label: t("reportBi.settingsPane.pivot.table"),
        setter: "ObjectSetter",
        children: [
          {
            label: t("reportBi.settingsPane.common.widthMode"),
            prop: "widthMode",
            setter: "KuiRadioGroup",
            setterProps: {
              options: [
                { label: t("reportBi.settingsPane.common.standardMode"), value: "standard" },
                { label: t("reportBi.settingsPane.common.adaptiveMode"), value: "adaptive" },
                { label: t("reportBi.settingsPane.common.autoWidth"), value: "autoWidth" },
              ],
            },
            defaultValue: "adaptive",
          },
          {
            label: t("reportBi.settingsPane.common.colHeaderStyle"),
            prop: "colStyle",
            setter: "StyleSettings",
            defaultValue: {
              textAlign: "center",
            },
          },
          {
            label: t("reportBi.settingsPane.common.dataAreaStyle"),
            prop: "bodyStyle",
            setter: "StyleSettings",
            defaultValue: {
              textAlign: "center",
            },
          },
          {
            label: t("reportBi.settingsPane.common.showDropDown"),
            prop: "showDropDown",
            setter: "KuiSwitch",
            defaultValue: true,
          },
          {
            label: t("reportBi.settingsPane.common.showRowIndex"),
            prop: "rowIndex",
            setter: "KuiSwitch",
            defaultValue: false,
          },
        ],
      },
      {
        label: t("reportBi.settingsPane.pivot.conditionalFormat"),
        setter: "ObjectSetter",
        children: [
          {
            label: "",
            prop: "conditionRules",
            setter: "ConditionRules",
            defaultValue: [],
          },
        ],
      },
      {
        label: t("reportBi.settingsPane.common.jumpRules"),
        setter: "ObjectSetter",
        children: [
          {
            label: "",
            prop: "redirectRules",
            setter: "RedirectRules",
            defaultValue: [],
          },
        ],
      },
      {
        label: t("reportBi.settingsPane.pivot.pagination"),
        prop: "",
        setter: "ObjectSetter",
        children: [
          {
            label: t("reportBi.settingsPane.pivot.enablePagination"),
            prop: "pagination.enable",
            setter: "KuiSwitch",
            defaultValue: false,
          },
          {
            label: t("reportBi.settingsPane.pivot.pageSize"),
            prop: "pagination.pageSize",
            setter: "KuiNumber",
            setterProps: {
              size: "small",
              min: 1,
            },
            defaultValue: 10,
            onShow(model) {
              return !!get(model, "pagination.enable");
            },
          },
          {
            label: t("reportBi.settingsPane.pivot.paginateByParams"),
            prop: "pagination.paginateByParams",
            setter: "KuiSwitch",
            defaultValue: false,
          },
          {
            label: t("reportBi.settingsPane.pivot.fieldCurrentPage"),
            prop: "pagination.filedCurrentPage",
            setter: "ParamsSelect",
            setterProps: {
              size: "small",
            },
            defaultValue: "pageNum",
            onShow(model) {
              return !!get(model, "pagination.paginateByParams");
            },
          },
          {
            label: t("reportBi.settingsPane.pivot.fieldPageSize"),
            prop: "pagination.fieldPageSize",
            setter: "ParamsSelect",
            setterProps: {
              size: "small",
            },
            defaultValue: "pageSize",
            onShow(model) {
              return !!get(model, "pagination.paginateByParams");
            },
          },
        ],
      },
    ] as ISetter[],
  };
};
