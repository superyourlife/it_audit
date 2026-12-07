import type { DisplayFormat } from "./fields";

/** 十进制字符串加 1（逐位进位），用于金额四舍五入。 */
function incrementDigits(digits: string): string {
  const chars = digits.split("");
  for (let index = chars.length - 1; index >= 0; index -= 1) {
    if (chars[index] !== "9") {
      chars[index] = String(Number(chars[index]) + 1);
      return chars.join("");
    }
    chars[index] = "0";
  }
  return `1${chars.join("")}`;
}

/** 金额展示：补齐两位；超过两位时四舍五入；无法识别的值原样返回。 */
export function formatDisplayAmount(value: string): string {
  const matched = /^(-?)(\d+)(?:\.(\d*))?$/.exec(value.trim());
  if (!matched) return value;
  const [, sign = "", whole = "", decimals = ""] = matched;
  if (decimals.length <= 2) {
    const text = `${sign}${whole}.${decimals.padEnd(2, "0")}`;
    return text === "-0.00" ? "0.00" : text;
  }
  const kept = `${whole}${decimals.slice(0, 2)}`;
  const digits = decimals[2] >= "5" ? incrementDigits(kept) : kept;
  const padded = digits.padStart(3, "0");
  const text = `${sign}${padded.slice(0, -2)}.${padded.slice(-2)}`;
  return text === "-0.00" ? "0.00" : text;
}

function daysInMonth(year: number, month: number): number {
  if (month === 2) return (year % 4 === 0 && year % 100 !== 0) || year % 400 === 0 ? 29 : 28;
  return [4, 6, 9, 11].includes(month) ? 30 : 31;
}

/** 日期展示：统一为 YYYY-MM-DD / YYYY-MM，去掉时间部分；非法值原样返回。 */
export function formatDisplayDate(value: string): string {
  const matched = /^(\d{4})[-/.](\d{1,2})(?:[-/.](\d{1,2}))?(?:[T\s].*)?$/.exec(value.trim());
  if (!matched) return value;
  const [, year = "", monthText = "", dayText] = matched;
  const month = Number(monthText);
  if (month < 1 || month > 12) return value;
  const monthPart = `${year}-${String(month).padStart(2, "0")}`;
  if (dayText === undefined) return monthPart;
  const day = Number(dayText);
  if (day < 1 || day > daysInMonth(Number(year), month)) return value;
  return `${monthPart}-${String(day).padStart(2, "0")}`;
}

/** 只读展示入口：未声明 displayFormat 的字段原样返回。 */
export function formatDisplayText(format: DisplayFormat | undefined, value: string): string {
  if (format === "amount") return formatDisplayAmount(value);
  if (format === "date") return formatDisplayDate(value);
  return value;
}
