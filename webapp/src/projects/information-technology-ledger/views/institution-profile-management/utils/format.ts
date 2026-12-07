import type { AssetRow, AssetSeries } from "../types";

export const formatAssetNumber = (value?: number | string | null) =>
  value === undefined || value === null || value === "" || !Number.isFinite(Number(value))
    ? "—"
    : Number(value).toLocaleString("zh-CN", { maximumFractionDigits: 2 });

export const share = (part: number, total: number) =>
  total > 0 ? `${((part * 100) / total).toFixed(1)}%` : "—";

export function assetCell(row: AssetRow, code: string): string {
  return row.values[code]?.join("；") || "";
}

const detailFieldNames: Record<string, string> = {
  systemName: "存储系统名称",
  protectionLevel: "等保定级",
  dictValue: "名称",
  actualValue: "其他补充说明",
  version: "版本",
  drillDate: "演练时间",
  drillScope: "演练场景",
  drillScopeValue: "其他场景说明",
  meetingDate: "会议日期",
  meetingTopic: "会议主要议题",
};

export function detailColumns(value: unknown[]): string[] {
  return [
    ...new Set(
      value.flatMap((item) => (item && typeof item === "object" ? Object.keys(item) : [])),
    ),
  ];
}

export function detailFieldName(field: string): string {
  return detailFieldNames[field] || field;
}

export function detailValue(value: unknown): string {
  return Array.isArray(value)
    ? value.map(detailValue).join("；")
    : value && typeof value === "object"
      ? Object.values(value).map(detailValue).join(" / ")
      : String(value ?? "—");
}

export function dashboardStatusLabel(series: AssetSeries, name: string) {
  const labels: Record<string, [string, string]> = {
    "1090301": ["已备案", "未备案"],
    "2010101": ["已覆盖", "未覆盖"],
  };
  const pair = labels[series.code] || ["已开展", "未开展"];
  return name === "是" ? pair[0] : name === "否" ? pair[1] : name;
}

export const segmentWidth = (value: number | string, total: number) =>
  total > 0 ? `${(Math.max(0, Number(value)) * 100) / total}%` : "0%";
