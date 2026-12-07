import { getDropdownOptions } from "./const";
import { IComponentMaterial } from "../../types";

export default (t, { componentType }): IComponentMaterial => {
  const { DimensionDropDownOptions, MeasuresDropDownOptions } = getDropdownOptions(t);
  const compTypeMap = {
    KuiVeHistogram_combine: {
      measureExtendOptions: [
        {
          label: t("reportDashboard.settingsPane.data.renderAsLine"),
          key: "isLine",
          value: true,
        },
        {
          label: t("reportDashboard.settingsPane.data.rightYAxis"),
          key: "isRight",
          value: true,
        },
      ],
    },
    BiProgress: {
      mockData: {
        columns: ["产品名称", "销售额", "销售目标"],
        rows: [{ 产品名称: "产品A", 销售额: 50000, 销售目标: 80000 }],
      },
    },
    KuiVeSankey: {
      mockData: {
        columns: ["页面", "访问量"],
        rows: [
          { 页面: "首页", 访问量: 100000 },
          { 页面: "列表页a", 访问量: 20000 },
          { 页面: "列表页b", 访问量: 80000 },
          { 页面: "内容页a-1", 访问量: 10000 },
          { 页面: "内容页a-2", 访问量: 10000 },
          { 页面: "内容页b-1", 访问量: 60000 },
          { 页面: "内容页b-2", 访问量: 20000 },
        ],
      },
    },
    KuiVeMap: {
      mockData: {
        columns: ["位置", "税收", "人口", "面积"],
        rows: [
          { 位置: "吉林", 税收: 123, 人口: 123, 面积: 92134 },
          { 位置: "北京", 税收: 1223, 人口: 2123, 面积: 29234 },
          { 位置: "上海", 税收: 2123, 人口: 1243, 面积: 94234 },
          { 位置: "浙江", 税收: 4123, 人口: 5123, 面积: 29234 },
          { 位置: "四川", 税收: 41423, 人口: 5123, 面积: 29234 },
          { 位置: "山西", 税收: 41223, 人口: 5123, 面积: 292334 },
          { 位置: "陕西", 税收: 4123, 人口: 51123, 面积: 29234 },
          { 位置: "西藏", 税收: 413, 人口: 5123, 面积: 29234 },
        ],
      },
    },
  };
  return {
    props: [
      {
        label:
          compTypeMap[componentType]?.dimensions ||
          t("reportDashboard.settingsPane.data.dimensionsLabel"),
        prop: "dimensions",
        setter: "FieldDropZone",
        setterProps: {
          type: ["DIMENSION"],
          dropdownOptions: DimensionDropDownOptions,
        },
      },
      {
        label:
          compTypeMap[componentType]?.measures ||
          t("reportDashboard.settingsPane.data.measuresLabel"),
        prop: "measures",
        setter: "FieldDropZone",
        setterProps: {
          type: ["METRIC"],
          dropdownOptions: [
            ...MeasuresDropDownOptions,
            ...(compTypeMap[componentType]?.measureExtendOptions || []),
          ],
        },
      },
      {
        label:
          compTypeMap[componentType]?.pivots || t("reportDashboard.settingsPane.data.pivotsLabel"),
        prop: "pivots",
        setter: "FieldDropZone",
        setterProps: {
          type: ["DIMENSION"],
          limitCheck: (v) => {
            return {
              valid: v.length <= 1,
              msg: `${compTypeMap[componentType]?.pivots || t("reportDashboard.settingsPane.data.pivotsLabel")}${t("reportDashboard.settingsPane.data.oneItemLimit")}`,
            };
          },
        },
      },
      {
        label: t("reportDashboard.settingsPane.data.drillDown"),
        prop: "drillList",
        setter: "FieldDropZone",
        setterProps: {
          type: ["DIMENSION"],
        },
      },
      {
        label: t("reportDashboard.settingsPane.data.limit"),
        setter: "KuiNumber",
        prop: "limit",
        defaultValue: 20,
        setterProps: {
          min: -1,
          size: "small",
        },
      },
      {
        label: t("reportDashboard.settingsPane.data.autoRefresh"),
        setter: "AutoRefresh",
        prop: "interval",
        defaultValue: {},
      },
      {
        label: t("reportDashboard.settingsPane.data.customFilter"),
        setter: "CustomParamsDialog",
        prop: "customParams",
        defaultValue: {},
      },
      {
        label: t("reportDashboard.settingsPane.data.mockData"),
        setter: "JsonEditor",
        prop: "mockData",
        setterProps: {
          btnText: t("reportDashboard.settingsPane.data.editJson"),
          defaultValue: compTypeMap[componentType]?.mockData,
        },
        defaultValue: {},
      },
    ],
    defaultValue: {},
  };
};
