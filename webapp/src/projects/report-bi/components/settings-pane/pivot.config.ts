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
  const MeasuresDropDownOptions = [
    {
      label: t("reportBi.settingsPane.aggregationType.title"),
      value: "summarize",
      children: [
        {
          label: t("reportBi.settingsPane.aggregationType.sum"),
          value: "sum",
        },
        {
          label: t("reportBi.settingsPane.aggregationType.max"),
          value: "max",
        },
        {
          label: t("reportBi.settingsPane.aggregationType.min"),
          value: "min",
        },
        {
          label: t("reportBi.settingsPane.aggregationType.avg"),
          value: "avg",
        },
        {
          label: t("reportBi.settingsPane.aggregationType.count"),
          value: "count",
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
        label: t("reportBi.settingsPane.common.rowDimension"),
        setter: "ObjectSetter",
        setterProps: {
          collapse: false,
        },
        children: [
          {
            label: "",
            prop: "rows",
            setter: "FieldDropZone",
            setterProps: {
              type: ["DIMENSION"],
              dropdownOptions: DimensionDropDownOptions,
            },
          },
        ],
      },
      {
        label: t("reportBi.settingsPane.common.colDimension"),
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
              type: ["DIMENSION"],
              dropdownOptions: DimensionDropDownOptions,
            },
          },
        ],
      },
      {
        label: t("reportBi.settingsPane.common.measures"),
        setter: "ObjectSetter",
        setterProps: {
          collapse: false,
        },
        children: [
          {
            label: "",
            prop: "measureList",
            setter: "FieldDropZone",
            setterProps: {
              type: ["METRIC"],
              dropdownOptions: MeasuresDropDownOptions,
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
            label: t("reportBi.settingsPane.common.indicatorsOnCol"),
            prop: "indicatorsAsCol",
            setter: "KuiSwitch",
            defaultValue: true,
          },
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
            defaultValue: "autoWidth",
          },
          {
            label: t("reportBi.settingsPane.common.cornerHeaderTitle"),
            prop: "corner.titleOnDimension",
            setter: "KuiRadioGroup",
            setterProps: {
              options: [
                { label: t("reportBi.settingsPane.common.colDimensionOption"), value: "column" },
                { label: t("reportBi.settingsPane.common.rowDimensionOption"), value: "row" },
                { label: t("reportBi.settingsPane.common.rowColConcatOption"), value: "all" },
                { label: t("reportBi.settingsPane.common.notShowOption"), value: "none" },
              ],
            },
            defaultValue: "all",
          },
          {
            label: t("reportBi.settingsPane.common.rowHeaderStyle"),
            prop: "rowStyle",
            setter: "StyleSettings",
            defaultValue: {},
          },
          {
            label: t("reportBi.settingsPane.common.colHeaderStyle"),
            prop: "colStyle",
            setter: "StyleSettings",
            defaultValue: {},
          },
          {
            label: t("reportBi.settingsPane.common.dataAreaStyle"),
            prop: "bodyStyle",
            setter: "StyleSettings",
            defaultValue: {
              textAlign: "right",
            },
          },
          {
            label: t("reportBi.settingsPane.common.enableTotalRow"),
            prop: "totals.row.showGrandTotals",
            setter: "KuiSwitch",
            defaultValue: false,
          },
          {
            label: t("reportBi.settingsPane.common.customTotalRowText"),
            prop: "totals.row.grandTotalLabel",
            setter: "KuiInput",
            setterProps: {
              size: "small",
            },
            defaultValue: t("reportBi.settingsPane.common.total"),
            onShow(model) {
              return !!get(model, "totals.row.showGrandTotals");
            },
          },
          {
            label: t("reportBi.settingsPane.common.enableSubtotalRow"),
            prop: "totals.row.showSubTotals",
            setter: "KuiSwitch",
            defaultValue: false,
          },
          {
            label: t("reportBi.settingsPane.common.customSubtotalRowText"),
            prop: "totals.row.subTotalLabel",
            setter: "KuiInput",
            setterProps: {
              size: "small",
            },
            defaultValue: t("reportBi.settingsPane.common.subtotal"),
            onShow(model) {
              return !!get(model, "totals.row.showSubTotals");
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
      // {
      //   label: t("reportBi.settingsPane.pivot.pagination"),
      //   prop: "",
      //   setter: "ObjectSetter",
      //   children: [
      //     {
      //       label: t("reportBi.settingsPane.pivot.enablePagination"),
      //       prop: "pagination.enable",
      //       setter: "KuiSwitch",
      //       defaultValue: false,
      //     },
      //     {
      //       label: t("reportBi.settingsPane.pivot.pageSize"),
      //       prop: "pagination.pageSize",
      //       setter: "KuiNumber",
      //       setterProps: {
      //         size: "small",
      //         min: 1,
      //       },
      //       defaultValue: 10,
      //       onShow(model) {
      //         return !!get(model, "pagination.enable");
      //       },
      //     },
      //     {
      //       label: t("reportBi.settingsPane.pivot.paginateByParams"),
      //       prop: "pagination.paginateByParams",
      //       setter: "KuiSwitch",
      //       defaultValue: false,
      //     },
      //     {
      //       label: t("reportBi.settingsPane.pivot.fieldCurrentPage"),
      //       prop: "pagination.filedCurrentPage",
      //       setter: "ParamsSelect",
      //       setterProps: {
      //         size: "small",
      //       },
      //       defaultValue: "pageNum",
      //       onShow(model) {
      //         return !!get(model, "pagination.paginateByParams");
      //       },
      //     },
      //     {
      //       label: t("reportBi.settingsPane.pivot.fieldPageSize"),
      //       prop: "pagination.fieldPageSize",
      //       setter: "ParamsSelect",
      //       setterProps: {
      //         size: "small",
      //       },
      //       defaultValue: "pageSize",
      //       onShow(model) {
      //         return !!get(model, "pagination.paginateByParams");
      //       },
      //     },
      //   ],
      // },
    ] as ISetter[],
  };
};
