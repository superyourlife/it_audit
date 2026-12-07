import type { ICellData, CustomData } from "@univerjs/core";
import { merge } from "lodash-es";

export function createDataColumnCustomMetadata(
  subjectId: string,
  fieldId: string,
  fieldName: string,
  extra?: Record<string, any>,
) {
  return merge(
    {
      t: "dataColumn",
      v: `${subjectId}.${fieldId}`,
      label: fieldName,
    },
    extra,
  );
}

export function isDataColumnCell(cell: ICellData | CustomData) {
  return cell?.custom?.t === "dataColumn" || cell?.t === "dataColumn";
}

// 横向扩展
export function isExpandH(cell: CustomData) {
  return cell?.expand == "h";
}

// 纵向扩展
export function isExpandV(cell: CustomData) {
  return cell?.expand == "v";
}

/**
 * 将基于0的列号转换为 Excel 列字母
 * @param colZeroBased - 基于0的列号
 * @returns 对应的 Excel 列字母
 */
export function excelColumnZeroBasedToName(colZeroBased: number): string {
  const colOneBased = colZeroBased + 1;
  let columnName = "";
  let num = colOneBased;

  while (num > 0) {
    num--; // 调整为基于0的索引
    const remainder = num % 26;
    columnName = String.fromCharCode(65 + remainder) + columnName;
    num = Math.floor(num / 26);
  }

  return columnName;
}
/**
 *  将基于0的行号和列号转换为 Excel 单元格地址
 * @param rowZeroBased - 基于0的行号
 * @param colZeroBased - 基于0的列号
 * @returns 对应的 Excel 单元格地址
 */
export function rowColZeroBasedToExcelAddress(rowZeroBased: number, colZeroBased: number): string {
  if (rowZeroBased < 0) {
    throw new Error("行号必须是非负整数");
  }
  const columnLetter = excelColumnZeroBasedToName(colZeroBased);
  return `${columnLetter}${rowZeroBased + 1}`; // Excel 行号从1开始
}

/**
 * * 将单元格坐标（如 A1）转换为行列号
 * @param {string} cellAddress 单元格坐标（如 A1, B2）
 * @returns { row: number, column: number } 行列号（从0开始）
 */
export function convertCellAddressToIndex(cellAddress) {
  // 分离字母部分和数字部分（如 A1 → A 和 1）
  const matches = cellAddress.match(/^([A-Za-z]+)(\d+)$/);
  if (!matches) return;

  const colLetters = matches[1].toUpperCase(); // 列字母（如 A）
  const rowNumber = parseInt(matches[2]); // 行数字（如 1）

  // 计算列号（A=0, B=1, ..., Z=25, AA=26, ...）
  let column = 0;
  for (let i = 0; i < colLetters.length; i++) {
    const charCode = colLetters.charCodeAt(i) - "A".charCodeAt(0);
    column = column * 26 + charCode;
  }

  // 行号从0开始
  const row = rowNumber - 1;

  return { row, column };
}
