import type {
  AnalyticsOverview,
  AnalyticsValues,
  FillOverviewRow,
  WarningOverview,
} from "../../services/api";
import { noticeStatusOptions, noticeTypeOptions } from "../../../warning-notice/constants/options";

export function formatValue(value: number | undefined, decimals = 0): string {
  return value === undefined
    ? "--"
    : value.toLocaleString("zh-CN", {
        minimumFractionDigits: decimals,
        maximumFractionDigits: decimals,
      });
}

export function comparison(current: number, previous: number) {
  if (previous === 0)
    return { text: current === 0 ? "较前30天 0.0%" : "较前30天 新增", trend: "flat" };
  const percent = ((current - previous) / previous) * 100;
  return {
    text: `较前30天 ${percent > 0 ? "+" : ""}${percent.toFixed(1)}%`,
    trend: percent > 0 ? "up" : percent < 0 ? "down" : "flat",
  };
}

const definitions: { title: string; key: keyof AnalyticsValues; unit: string; decimals: number }[] =
  [
    { title: "页面访问量", key: "loginCount", unit: "次", decimals: 0 },
    { title: "页面访问人数", key: "visitorCount", unit: "人", decimals: 0 },
    { title: "页面平均访问时长", key: "averageVisitMinutes", unit: "分钟", decimals: 2 },
    { title: "页面访问频率", key: "visitFrequency", unit: "次/天", decimals: 2 },
  ];

export function analyticsCards(data: AnalyticsOverview | null) {
  return definitions.map(({ key, title, unit, decimals }) => ({
    title,
    unit,
    value: formatValue(data?.current[key], decimals),
    comparison: data ? comparison(data.current[key], data.previous[key]).text : "",
    trend: data ? comparison(data.current[key], data.previous[key]).trend : "flat",
    bars: data?.daily.map((day) => ({ date: day.date, value: day[key] })) ?? [],
  }));
}

export function todayMetrics(data: AnalyticsOverview | null) {
  const labels = ["访问次数", "访问人数", "平均时长", "访问频率"];
  return definitions.map(({ key, unit, decimals }, index) => ({
    label: labels[index],
    unit,
    value: formatValue(data?.today[key], decimals),
  }));
}

export function formatTime(value: string | null | undefined) {
  return value ? value.replace("T", " ").slice(0, 19) : "--";
}

export function warningRows(data: WarningOverview | null) {
  return (data?.notices ?? []).map((row) => {
    const published = ["PUBLISHED", "COMPLETED"].includes(row.noticeStatus);
    const total = formatValue(row.targetOrgCount);
    return {
      ...row,
      type:
        noticeTypeOptions.find((type) => type.value === row.noticeType)?.label ?? row.noticeType,
      typeTone:
        (
          {
            SOFTWARE_VULN: "vulnerability",
            THREAT_INTEL: "intelligence",
            TRADE_RISK: "operation",
          } as Record<string, string>
        )[row.noticeType] ?? "network",
      deadline: formatTime(row.deadlineTime),
      status:
        (
          { PUBLISHED: "published", AUDIT_REJECTED: "rejected", COMPLETED: "ended" } as Record<
            string,
            string
          >
        )[row.noticeStatus] ?? "pending",
      statusLabel:
        noticeStatusOptions.find((status) => status.value === row.noticeStatus)?.label ??
        row.noticeStatus,
      progress: published
        ? [
            { label: "已读", value: `${formatValue(row.readCount)} / ${total}`, tone: "normal" },
            {
              label: "已反馈",
              value: `${formatValue(row.feedbackCount)} / ${total}`,
              tone: "normal",
            },
            { label: "逾期", value: formatValue(row.overdueCount), tone: "danger" },
          ]
        : [],
    };
  });
}

export function fillRows(rows: FillOverviewRow[]) {
  return rows.map((row) => ({
    ...row,
    period: `${formatTime(row.startTime)} 至 ${formatTime(row.deadlineTime)}`,
    status: row.noticeStatus === "YXF" ? "published" : "ended",
    statusLabel:
      ({ YXF: "已下发", YJZ: "已截止", YFB: "已封板" } as Record<string, string>)[
        row.noticeStatus
      ] ?? row.noticeStatus,
  }));
}

export function barHeight(value: number, values: number[]) {
  const maximum = Math.max(...values, 0);
  return value <= 0 || maximum <= 0 ? "0%" : `${Math.max((value / maximum) * 100, 1)}%`;
}
