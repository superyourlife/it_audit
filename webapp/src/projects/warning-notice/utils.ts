import type { ScheduleSetting } from "./types";

/** 纯文本转成段落，用于预填正文。 */
export function plainToHtml(text: string) {
  if (!text) return "";
  const escape = (line: string) =>
    line.replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;");
  return text
    .split(/\r?\n/)
    .map((line) => `<p>${escape(line) || "<br>"}</p>`)
    .join("");
}

const plus = (first: Date, unit: string, count: number) => {
  const next = new Date(first);
  if (unit === "DAY" || unit === "WEEK") {
    next.setDate(next.getDate() + count * (unit === "WEEK" ? 7 : 1));
    return next;
  }
  const months = count * (unit === "YEAR" ? 12 : 1);
  next.setDate(1);
  next.setMonth(next.getMonth() + months);
  // 当月没有这一天时取最后一天，和后端一致
  const last = new Date(next.getFullYear(), next.getMonth() + 1, 0).getDate();
  next.setDate(Math.min(first.getDate(), last));
  return next;
};

/** 晚于 now 的第一个执行时间，超出结束日期返回 undefined。只用于页面提示，实际时间由后端计算。 */
export function firstRunTime(setting: ScheduleSetting, now = new Date()): Date | undefined {
  const { startDate, endDate, runTime, periodInterval, periodUnit } = setting;
  if (!startDate || !endDate || !runTime || !(periodInterval >= 1)) return undefined;
  const first = new Date(`${startDate}T${runTime}:00`);
  const end = new Date(`${endDate}T23:59:59`);
  let next = first;
  for (let i = 1; next <= now && next <= end; i++)
    next = plus(first, periodUnit, i * periodInterval);
  return next > now && next <= end ? next : undefined;
}

export function frequencyText(setting: ScheduleSetting) {
  const unit = { DAY: "天", WEEK: "周", MONTH: "个月", YEAR: "年" }[setting.periodUnit] || "";
  return `每 ${setting.periodInterval} ${unit} ${setting.runTime}`;
}

export function spanText(milliseconds: number) {
  const minutes = Math.round(milliseconds / 60000);
  const parts: [number, string][] = [
    [Math.floor(minutes / 1440), "天"],
    [Math.floor((minutes % 1440) / 60), "小时"],
    [minutes % 60, "分钟"],
  ];
  return parts
    .filter(([value]) => value)
    .map(([value, unit]) => `${value} ${unit}`)
    .join(" ");
}
