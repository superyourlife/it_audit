// 操作符选项
export const operatorOptions = [
  { value: "equal", label: "等于", expr: "{{fieldName}} = {{value}}" },
  { value: "not_equal", label: "不等于", expr: "{{fieldName}} != {{value}}" },
  { value: "in", label: "在列表中", expr: "{{fieldName}}在列表{{value}}中" },
  { value: "not_in", label: "不在列表中", expr: "{{fieldName}}不在列表{{value}}中" },
  { value: "less", label: "小于", expr: "{{fieldName}} < {{value}}" },
  { value: "less_or_equal", label: "小于或等于", expr: "{{fieldName}} <= {{value}}" },
  { value: "greater", label: "大于", expr: "{{fieldName}} > {{value}}" },
  { value: "greater_or_equal", label: "大于或等于", expr: "{{fieldName}} >= {{value}}" },
  { value: "between", label: "在...之间", expr: "{{fieldName}}在{{value}}之间" },
  { value: "not_between", label: "不在...之间", expr: "{{fieldName}}不在{{value}}之间" },
  { value: "begins_with", label: "以...开始", expr: "{{fieldName}}以{{value}}开始" },
  { value: "not_begins_with", label: "不以...开始", expr: "{{fieldName}}不以{{value}}开始" },
  { value: "contains", label: "包含", expr: "{{fieldName}}包含{{value}}" },
  { value: "not_contains", label: "不包含", expr: "{{fieldName}}不包含{{value}}" },
  { value: "ends_with", label: "以...结束", expr: "{{fieldName}}以{{value}}结束" },
  { value: "not_ends_with", label: "不以...结束", expr: "{{fieldName}}不以{{value}}结束" },
  { value: "is_empty", label: "是空字符串", expr: "{{fieldName}}是空字符串" },
  { value: "is_not_empty", label: "不是空字符串", expr: "{{fieldName}}不是空字符串" },
  { value: "is_null", label: "是null", expr: "{{fieldName}}是null" },
  { value: "is_not_null", label: "不是null", expr: "{{fieldName}}不是null" },
];

import { isArray } from "lodash-es";

// 转换规则为自然语言
export function translateRules(rules: any, fields: any[] = [], sysOptions: any[] = []) {
  if (rules && rules.rules && rules.rules.length > 0) {
    return translateGroup(rules, fields, sysOptions);
  }
  return "";
}

const translateGroup = (node: any, fields: any[], sysOptions: any[]) => {
  const rules = node.rules.map((item: any) => {
    if (item.condition) {
      return translateGroup(item, fields, sysOptions);
    } else {
      return translateRule(item, fields, sysOptions);
    }
  });
  return `${node.not ? "非" : ""}(${rules.join(node.condition === "AND" ? " 且 " : " 或 ")})`;
};

const translateRule = (node: any, fields: any[], sysOptions: any[]) => {
  const operator = operatorOptions.find((op) => op.value === node.operator);
  let value = node.value;
  if (isArray(value)) {
    value = value.join(" - ");
  }
  const sysField = sysOptions.find((sys: any) => sys.value === value);
  const field = fields.find((f: any) => f.value === node.field);
  const expr = operator?.expr
    .replaceAll("{{fieldName}}", field?.label || node.field)
    .replaceAll("{{value}}", sysField?.label || value);
  return expr;
};
