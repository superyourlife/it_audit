import type { AssetColumn } from "./types";

export const changeCategory = "重大变更计划及记录";

const categoryClasses: Record<string, string> = {
  人员和资金投入: "people-page",
  重要信息系统: "sys-page",
  人工智能: "ai-page",
  重要及核心数据: "data-page",
  网络和基础设施: "net-page",
  安全评估与审计: "audit-page",
  [changeCategory]: "change-page",
};

export function categoryPresentation(category: string) {
  const isChange = category === changeCategory;
  return {
    pageClass: categoryClasses[category] || "",
    isChange,
    collapsibleFields: Boolean(categoryClasses[category]),
    titleSuffix: isChange || ["网络和基础设施", "安全评估与审计"].includes(category) ? "" : "明细",
    toolbarIcons:
      isChange ||
      ["网络和基础设施", "人工智能", "重要及核心数据", "安全评估与审计"].includes(category),
    tableMaxHeight: isChange ? 352 : 580,
    tableMinWidth: ["重要信息系统", "网络和基础设施", "安全评估与审计"].includes(category)
      ? 125
      : 180,
  };
}

export const textFilterCodes = new Set([
  "1010101",
  "1010103",
  "1020301",
  "1020401",
  "1060101",
  "1080101",
  "1080103",
  "PRODUCT_NAME",
  "1090111",
  "1090101",
  "1100101",
  "1120101",
  "1120201",
  "2010102",
  "2010201",
  "2010203",
  "2010301",
  "2020101",
  "2020202",
]);

const unsortableCodes = new Set([
  "1020402",
  "1060602",
  "1060401",
  "1060403",
  "1060405",
  "1060407",
  "1060410",
  "1060411",
  "1060412",
  "1060413",
  "1060414",
  "1060416",
  "1060801",
  "1060802",
  "1100201",
  "1100202",
  "1100205",
  "1100206",
  "1120102",
  "DRILL_COUNT",
]);

export const sortable = (code: string) => !unsortableCodes.has(code);

export function defaultVisibleCodes(columns: AssetColumn[], category: string): string[] {
  return (
    category === changeCategory
      ? columns.filter((column) => !["1010104", "1010107"].includes(column.code))
      : columns.slice(0, 12)
  ).map((column) => column.code);
}

export function filterColumnsFor(
  groupCode: string,
  category: string,
  _columns: AssetColumn[],
  allowedFilters: AssetColumn[],
): AssetColumn[] {
  const common = ["1010101", "1010104", "1010107"];
  const labels: Record<string, string> = {
    "1020301": "领导姓名",
    "1060102": "系统类别",
    "1060111": "业务类别",
    "1060103": "是否关基",
    "1060104": "是否实时信息系统",
    "1060105": "等保级别",
    "1080103": "信息技术服务商",
    "1090106": "应用服务模式",
    "1100203": "数据存储云平台",
    "1100204": "数据存储位置",
    "2010201": "系统名称",
    "2010202": "是否开展密评",
    "2010203": "评估机构",
    "2020202": "变更系统名称",
    PRODUCT_NAME: "产品名称",
  };
  const ordered = (codes: string[]) =>
    codes
      .map((code) => allowedFilters.find((column) => column.code === code))
      .filter((column): column is AssetColumn => Boolean(column))
      .map((column) => ({ ...column, name: labels[column.code] || column.name }));
  if (category === changeCategory) {
    return ordered(
      groupCode === "2020100"
        ? ["1010101", "2020101", "2020102"]
        : ["1010101", "2020202", "2020208", "2020201", "2020205"],
    );
  }
  // 原型按页签定义检索项；列表新增业务列时不自动增加筛选框。
  const businessCodes: Record<string, string[]> = {
    "1010000": ["1010108"],
    "1020100": [],
    "1020200": [],
    "1020300": ["1020301"],
    "1020400": ["1020401", "1020402"],
    "1030000": [],
    "1060100": ["1060101", "1060102", "1060111", "1060103", "1060104", "1060105"],
    "1060200": ["1060101"],
    "1060300": ["1060101", "1060306"],
    "1060400": ["1060101", "PRODUCT_NAME"],
    "1060500": ["1060101"],
    "1060600": ["1060101", "1060601", "1060602"],
    "1060700": ["1060101", "1060701"],
    "1060800": ["1060101"],
    "1120100": ["1120101", "1120102", "1120103"],
    "1120200": ["1120201", "1120202"],
    "1120300": [],
    "1120400": ["1120401"],
    "1080100": ["1080102", "1080103"],
    "1090000": [
      "1090111",
      "1090101",
      "1090102",
      "1090105",
      "1090106",
      "1090108",
      "1090201",
      "1090301",
    ],
    "1100000": ["1100101", "1100102", "1100203", "1100204", "1100301", "1100401"],
    "2010100": ["2010102", "2010104", "2010101"],
    "2010200": ["2010201", "2010202", "2010203"],
    "2010300": ["2010301"],
    "2010400": ["2010401"],
    "2010500": ["2010501", "2010502"],
  };
  return ordered([
    ...common,
    ...(groupCode.startsWith("11205") ? [groupCode] : businessCodes[groupCode] || []),
  ]);
}
