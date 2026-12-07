import dayjs from "dayjs";
import NP from "number-precision";
import { IConditionRule } from "/@/projects/report-bi/types";

interface IFormatConfig {
  type: "text" | "date" | "number";
  prefix?: string;
  suffix?: string;
  // date使用
  format?: string;
  isTimeStamp?: boolean;
  // number使用
  precision?: number;
  isThousands?: boolean;
  ratio?: number;
}

export function formatCell(config: IFormatConfig, value: number | string): string {
  const { type, prefix = "", suffix = "" } = config;

  // 如果值为null或undefined，直接返回空字符串
  if (value === null || value === undefined) {
    return "";
  }

  let formattedValue = "";

  switch (type) {
    case "text":
      // 文本类型直接转为字符串
      formattedValue = String(value);
      break;

    case "date":
      // 日期类型使用dayjs进行格式化
      const { format = "YYYY-MM-DD", isTimeStamp = false } = config;
      try {
        formattedValue = dayjs(isTimeStamp ? +value : value).format(format);
      } catch (error) {
        console.error("日期格式化错误:", error);
        formattedValue = String(value);
      }
      break;

    case "number":
      // 数字类型处理精度、千分位和比率
      const { precision = 2, isThousands = false, ratio = 1 } = config;
      let numValue: number;

      // 确保值是数字
      try {
        numValue = typeof value === "string" ? parseFloat(value) : (value as number);

        // 缩小比率
        if (ratio !== 1) {
          numValue = NP.divide(numValue, Math.pow(10, ratio));
        }

        // 应用精度
        numValue = NP.round(numValue, precision);

        // 转换为字符串
        formattedValue = numValue.toString();

        // 处理千分位
        if (isThousands) {
          const parts = formattedValue.split(".");
          parts[0] = parts[0].replace(/\B(?=(\d{3})+(?!\d))/g, ",");
          formattedValue = parts.join(".");
        }
      } catch (error) {
        console.error("数字格式化错误:", error);
        formattedValue = String(value);
      }
      break;

    default:
      formattedValue = String(value);
  }

  // 添加前缀和后缀
  return `${prefix}${formattedValue}${suffix}`;
}

export function useOperator(t) {
  return [
    {
      label: t("reportBi.settingsPane.conditionRules.operate.equal"),
      value: "EQUAL",
    },
    {
      label: t("reportBi.settingsPane.conditionRules.operate.notEqual"),
      value: "NOT_EQUAL",
    },
    {
      label: t("reportBi.settingsPane.conditionRules.operate.less"),
      value: "LESS",
    },
    {
      label: t("reportBi.settingsPane.conditionRules.operate.lessEqual"),
      value: "LESS_OR_EQUAL",
    },
    {
      label: t("reportBi.settingsPane.conditionRules.operate.greater"),
      value: "GREATER",
    },
    {
      label: t("reportBi.settingsPane.conditionRules.operate.greaterEqual"),
      value: "GREATER_OR_EQUAL",
    },
    {
      label: t("reportBi.settingsPane.conditionRules.operate.isEmpty"),
      value: "IS_EMPTY",
    },
    {
      label: t("reportBi.settingsPane.conditionRules.operate.isNotEmpty"),
      value: "IS_NOT_EMPTY",
    },
  ];
}

export function createStyle(
  p: { dataValue: string },
  rules: IConditionRule[],
  extraStyle: any,
): { color: string; bgColor: string } | null {
  // 如果没有规则或规则数组为空
  if (!rules || rules.length === 0) {
    return extraStyle;
  }

  // 获取数据值
  const { dataValue } = p;

  // 遍历规则数组，查找匹配的规则
  for (const rule of rules) {
    const { op, val, color, bgColor } = rule;

    // 根据操作符类型进行比较
    let isMatch = false;

    switch (op) {
      case "EQUAL":
        isMatch = dataValue == val;
        break;
      case "NOT_EQUAL":
        isMatch = dataValue != val;
        break;
      case "LESS":
        isMatch = parseFloat(dataValue) < parseFloat(val);
        break;
      case "LESS_OR_EQUAL":
        isMatch = parseFloat(dataValue) <= parseFloat(val);
        break;
      case "GREATER":
        isMatch = parseFloat(dataValue) > parseFloat(val);
        break;
      case "GREATER_OR_EQUAL":
        isMatch = parseFloat(dataValue) >= parseFloat(val);
        break;
      case "IS_EMPTY":
        isMatch = dataValue === "" || dataValue === null || dataValue === undefined;
        break;
      case "IS_NOT_EMPTY":
        isMatch = dataValue !== "" && dataValue !== null && dataValue !== undefined;
        break;
      default:
        isMatch = false;
    }

    // 如果匹配，返回规则中定义的样式
    if (isMatch) {
      return {
        ...extraStyle,
        color,
        bgColor,
      };
    }
  }

  // 如果没有匹配的规则
  return extraStyle;
}

export function sortFields(arr: any[]) {
  const left: any[] = [];
  const middle: any[] = [];
  const right: any[] = [];

  for (const item of arr) {
    if (item.fixed === "left") {
      left.push(item);
    } else if (item.fixed === "right") {
      right.push(item);
    } else {
      middle.push(item);
    }
  }

  return {
    columns: [...left, ...middle, ...right],
    rightFrozenColCount: right.length,
    frozenColCount: left.length,
    allowFrozenColCount: left.length + right.length,
  };
}
