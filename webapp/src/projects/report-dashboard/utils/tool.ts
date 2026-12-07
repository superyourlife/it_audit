import dayjs from "dayjs";
import { omit } from "lodash-es";
import NP from "number-precision";
import LocateData from "/@/projects/report-dashboard/assets/data/pca-code.json";

export interface IFormatConfig {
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
  if (!config) return String(value ?? "");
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
        console.error("日期格式化错误：", error);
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
        console.error("数字格式化错误：", error);
        formattedValue = String(value);
      }
      break;

    default:
      formattedValue = String(value);
  }

  // 添加前缀和后缀
  return `${prefix}${formattedValue}${suffix}`;
}

export function isEmpty(v) {
  if (Array.isArray(v)) {
    return v.length === 0;
  }
  return [null, undefined, ""].includes(v);
}

export function passProps(obj, otherKeys: string[] = []) {
  return omit(obj, [
    "title",
    "componentType",
    "limit",
    "datasetId",
    "datasetName",
    "dimensions",
    "measures",
    "drillList",
    "refresh",
    ...otherKeys,
  ]);
}

/**
 * 长表转宽表
 * @param rows 数据行数组
 * @param pivotColumn 透视列名（需要转换为列的字段）
 * @param valueColumn 值列名（需要填充的数值字段）
 * @param indexColumns 索引列名数组（保持不变的维度字段）
 * @param valueFormatter 值列格式化配置
 * @returns 转换后的宽表数据
 */
export function pivotTable({
  rows,
  pivotColumn,
  valueColumn,
  indexColumns,
  valueFormatter,
}: {
  rows: Record<string, any>[];
  pivotColumn: string;
  valueColumn: string;
  indexColumns: string[];
  valueFormatter?: IFormatConfig;
}) {
  if (!rows || rows.length === 0) {
    return { columns: indexColumns, rows: [] };
  }

  // 获取所有唯一的透视值
  const pivotValues = [...new Set(rows.map((row) => row[pivotColumn]))];

  // 构建新的列名：索引列 + 透视值列
  const newColumns = [...indexColumns, ...pivotValues];

  // 按索引列分组数据
  const groupedData = new Map();

  rows.forEach((row) => {
    // 创建索引键
    const indexKey = indexColumns.map((col) => row[col]).join("|");

    if (!groupedData.has(indexKey)) {
      // 初始化分组数据
      const groupRow = {};
      indexColumns.forEach((col) => {
        groupRow[col] = row[col];
      });
      pivotValues.forEach((val) => {
        // 如果有格式化配置，初始化为0时也进行格式化
        groupRow[val] = valueFormatter ? formatCell(valueFormatter, 0) : 0;
      });
      groupedData.set(indexKey, groupRow);
    }

    // 填充透视值
    const groupRow = groupedData.get(indexKey);
    const value = row[valueColumn];
    groupRow[row[pivotColumn]] = valueFormatter ? formatCell(valueFormatter, value) : value;
  });

  // 转换为数组
  const newRows = Array.from(groupedData.values());

  return {
    columns: newColumns,
    rows: newRows,
  };
}

export const getGeoValueByName = (label, treeData = LocateData) => {
  for (const node of treeData) {
    // 模糊匹配
    if (node.label === label || node.label.startsWith(label)) {
      return node.value;
    }
    const r = getGeoValueByName(label, node.children || []);
    if (r) {
      return r;
    }
  }
  return undefined;
};

export const toPercent = (series: any, withDimension = false) => {
  const data = series.map((i: any) => i.data);
  if (!data || !Array.isArray(data) || data.length === 0) {
    return;
  }
  const sumArr: any[] = [];
  for (let i = 0; i < data[0].length; i++) {
    let sum = 0;
    for (let j = 0; j < data.length; j++) {
      sum = NP.plus(sum, withDimension ? data[j][i][1] : data[j][i]);
    }
    sumArr[i] = sum;
  }
  series.forEach((item: any) => {
    item.stack = "total";
    item.data = item.data.map((val, i) => {
      return withDimension
        ? [val[0], NP.divide(val[1], sumArr[i]).toFixed(2)]
        : NP.divide(val, sumArr[i]).toFixed(2);
    });
  });
};

export const replaceStr = (str, target = {}) => {
  if (!str) return str;
  if (typeof str === "number") return str;
  return str.replace(/#{([^#{}]+)}/g, (_, key) => {
    if (!(key in target)) return "";
    return target[key] || "";
  });
};
