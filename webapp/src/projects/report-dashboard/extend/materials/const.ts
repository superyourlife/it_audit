import { ISetter } from "../../types";

export const basicSetters = (t: any, { isFixed }: { isFixed: boolean }): ISetter => {
  return {
    label: t("reportDashboard.settingsPane.common.viewSettings"),
    setter: "ObjectSetter",
    setterProps: {
      collapse: false,
    },
    children: isFixed
      ? [
          {
            label: t("reportDashboard.settingsPane.common.title"),
            tips: t("reportDashboard.settingsPane.common.titleTips"),
            prop: "title",
            setter: "KuiInput",
            setterProps: {
              size: "small",
            },
          },
        ]
      : [
          {
            label: t("reportDashboard.settingsPane.common.title"),
            tips: t("reportDashboard.settingsPane.common.titleTips"),
            prop: "title",
            setter: "KuiInput",
            setterProps: {
              size: "small",
            },
          },
          {
            label: t("reportDashboard.settingsPane.common.subTitle"),
            prop: "subTitle",
            setter: "KuiInput",
            setterProps: {
              size: "small",
            },
          },
          {
            label: t("reportDashboard.settingsPane.common.hideHeader"),
            prop: "biView.hideHeader",
            setter: "KuiSwitch",
            setterProps: {
              size: "small",
            },
          },
          {
            label: t("reportDashboard.settingsPane.common.hidePadding"),
            prop: "biView.hidePadding",
            setter: "KuiSwitch",
            setterProps: {
              size: "small",
            },
          },
        ],
  };
};

export const getDropdownOptions = (t: any) => {
  const DimensionDropDownOptions = [
    {
      label: t("reportDashboard.settingsPane.common.sortType"),
      value: "sort",
      children: [
        {
          label: t("reportDashboard.settingsPane.common.ascending"),
          value: "ASC",
        },
        {
          label: t("reportDashboard.settingsPane.common.descending"),
          value: "DESC",
        },
      ],
    },
    {
      label: t("reportDashboard.settingsPane.common.dataFormat"),
      value: "format",
      isCmd: true,
    },
    {
      label: t("reportDashboard.settingsPane.common.setDisplayName"),
      value: "displayName",
      isCmd: true,
    },
  ];
  const MeasuresDropDownOptions = [
    {
      label: t("reportDashboard.settingsPane.common.sortType"),
      value: "sort",
      children: [
        {
          label: t("reportDashboard.settingsPane.common.ascending"),
          value: "ASC",
        },
        {
          label: t("reportDashboard.settingsPane.common.descending"),
          value: "DESC",
        },
      ],
    },
    {
      label: t("reportDashboard.settingsPane.aggregationType.title"),
      value: "summarize",
      children: [
        {
          label: t("reportDashboard.settingsPane.aggregationType.sum"),
          value: "sum",
        },
        {
          label: t("reportDashboard.settingsPane.aggregationType.max"),
          value: "max",
        },
        {
          label: t("reportDashboard.settingsPane.aggregationType.min"),
          value: "min",
        },
        {
          label: t("reportDashboard.settingsPane.aggregationType.avg"),
          value: "avg",
        },
        {
          label: t("reportDashboard.settingsPane.aggregationType.count"),
          value: "count",
        },
      ],
    },
    {
      label: t("reportDashboard.settingsPane.common.dataFormat"),
      value: "format",
      isCmd: true,
    },
    {
      label: t("reportDashboard.settingsPane.common.setDisplayName"),
      value: "displayName",
      isCmd: true,
    },
  ];
  return {
    DimensionDropDownOptions,
    MeasuresDropDownOptions,
  };
};
