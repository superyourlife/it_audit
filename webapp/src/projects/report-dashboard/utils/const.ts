// 禁止调整尺寸的组件配置
export const disabledResizeComp = new Set<string>([]);

export const getOperatorOptions = (t) => [
  { label: t("reportDashboard.settingsPane.conditionRules.operate.equal"), value: "equal" },
  { label: t("reportDashboard.settingsPane.conditionRules.operate.notEqual"), value: "not_equal" },
  { label: t("reportDashboard.settingsPane.conditionRules.operate.greater"), value: "greater" },
  {
    label: t("reportDashboard.settingsPane.conditionRules.operate.greaterEqual"),
    value: "greater_or_equal",
  },
  { label: t("reportDashboard.settingsPane.conditionRules.operate.less"), value: "less" },
  {
    label: t("reportDashboard.settingsPane.conditionRules.operate.lessEqual"),
    value: "less_or_equal",
  },
  { label: t("reportDashboard.settingsPane.conditionRules.operate.in"), value: "in" },
  { label: t("reportDashboard.settingsPane.conditionRules.operate.notIn"), value: "not_in" },
  { label: t("reportDashboard.settingsPane.conditionRules.operate.between"), value: "between" },
  {
    label: t("reportDashboard.settingsPane.conditionRules.operate.notBetween"),
    value: "not_between",
  },
  { label: t("reportDashboard.settingsPane.conditionRules.operate.contains"), value: "contains" },
  {
    label: t("reportDashboard.settingsPane.conditionRules.operate.notContains"),
    value: "not_contains",
  },
  { label: t("reportDashboard.settingsPane.conditionRules.operate.isNull"), value: "is_null" },
  {
    label: t("reportDashboard.settingsPane.conditionRules.operate.isNotNull"),
    value: "is_not_null",
  },
];
