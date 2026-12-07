export const allOption = { label: "全部", value: "" };

export const eventTypeOptions = [
  allOption,
  { label: "内部故障事件", value: "INTERNAL_FAILURE" },
  { label: "外部故障事件", value: "EXTERNAL_FAILURE" },
  { label: "人为失误事件", value: "HUMAN_ERROR" },
  { label: "人为破坏事件", value: "HUMAN_DAMAGE" },
  { label: "不可抗力事件", value: "FORCE_MAJEURE" },
];

export const eventLevelOptions = [
  allOption,
  { label: "一般事件", value: "GENERAL" },
  { label: "较大事件", value: "MAJOR" },
  { label: "重大事件", value: "SERIOUS" },
  { label: "特别重大事件", value: "CRITICAL" },
];

export const yesNoOptions = [
  allOption,
  { label: "是", value: "YES" },
  { label: "否", value: "NO" },
];

export const eventTypeFormOptions = eventTypeOptions.slice(1);
export const eventLevelFormOptions = eventLevelOptions.slice(1);
export const yesNoFormOptions = yesNoOptions.slice(1);

export const ledgerOrgTypeOptions = [
  { label: "全部机构类型", value: "" },
  { label: "证券公司", value: "证券公司" },
  { label: "基金公司", value: "基金公司" },
  { label: "期货公司", value: "期货公司" },
];

export const ledgerRegionOptions = [
  { label: "全部证监局", value: "" },
  { label: "广东证监局", value: "广东证监局" },
  { label: "江苏证监局", value: "江苏证监局" },
  { label: "北京证监局", value: "北京证监局" },
  { label: "上海证监局", value: "上海证监局" },
];

export const createLedgerYearOptions = (currentYear = new Date().getFullYear(), count = 5) =>
  Array.from({ length: count }, (_, index) => {
    const year = String(currentYear - index);
    return { label: `填报年度：${year}`, value: year };
  });
