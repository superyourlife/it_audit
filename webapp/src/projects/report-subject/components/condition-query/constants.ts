export enum NodeTypes {
  LOGIC_GROUP,
  CONDITION,
}

export enum LogicGroupTypes {
  AND = "AND",
  OR = "OR",
}

export enum OperatorTypes {
  NONE,
  UNARY,
  BINARY,
}

export const operatorOptions = [
  {
    value: "equal",
    label: "等于",
    expr: "{{fieldName}} = {{value}}",
  },
  {
    value: "not_equal",
    label: "不等于",
    expr: "{{fieldName}} != {{value}}",
  },
  {
    value: "in",
    label: "在列表中",
    expr: "{{fieldName}}在列表{{value}}中",
  },
  {
    value: "not_in",
    label: "不在列表中",
    expr: "{{fieldName}}不在列表{{value}}中",
  },
  {
    value: "less",
    label: "小于",
    expr: "{{fieldName}} < {{value}}",
  },
  {
    value: "less_or_equal",
    label: "小于或等于",
    expr: "{{fieldName}} <= {{value}}",
  },
  {
    value: "greater",
    label: "大于",
    expr: "{{fieldName}} > {{value}}",
  },
  {
    value: "greater_or_equal",
    label: "大于或等于",
    expr: "{{fieldName}} >= {{value}}",
  },
  {
    value: "between",
    label: "在...之间",
    expr: "{{fieldName}}在{{value}}之间",
  },
  {
    value: "not_between",
    label: "不在...之间",
    expr: "{{fieldName}}不在{{value}}之间",
  },
  {
    value: "begins_with",
    label: "以...开始",
    expr: "{{fieldName}}以{{value}}开始",
  },
  {
    value: "not_begins_with",
    label: "不以...开始",
    expr: "{{fieldName}}不以{{value}}开始",
  },
  {
    value: "contains",
    label: "包含",
    expr: "{{fieldName}}包含{{value}}",
  },
  {
    value: "not_contains",
    label: "不包含",
    expr: "{{fieldName}}不包含{{value}}",
  },
  {
    value: "ends_with",
    label: "以...结束",
    expr: "{{fieldName}}以{{value}}结束",
  },
  {
    value: "not_ends_with",
    label: "不以...结束",
    expr: "{{fieldName}}不以{{value}}结束",
  },
  {
    value: "is_empty",
    label: "是空字符串",
    expr: "{{fieldName}}是空字符串",
  },
  {
    value: "is_not_empty",
    label: "不是空字符串",
    expr: "{{fieldName}}不是空字符串",
  },
  {
    value: "is_null",
    label: "是null",
    expr: "{{fieldName}}是null",
  },
  {
    value: "is_not_null",
    label: "不是null",
    expr: "{{fieldName}}不是null",
  },
];
