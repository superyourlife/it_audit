/** @jest-environment node */
import {
  analyticsCards,
  todayMetrics,
  comparison,
  barHeight,
  warningRows,
  fillRows,
} from "../src/projects/workbench/views/regulator-workbench/overview";
import type { AnalyticsOverview } from "../src/projects/workbench/services/api";

const values = { loginCount: 20, visitorCount: 3, averageVisitMinutes: 2.25, visitFrequency: 0.67 };
const analytics: AnalyticsOverview = {
  startDate: "2026-10-21",
  endDate: "2026-11-19",
  generatedAt: "2026-11-19T12:00:00",
  current: values,
  previous: { ...values, loginCount: 10 },
  today: { ...values, loginCount: 2 },
  daily: [{ ...values, date: "2026-11-19", loginCount: 2 }],
};

test("dashboard displays backend period values instead of summing duplicate daily visitors", () => {
  const cards = analyticsCards(analytics);
  expect(cards[0]).toMatchObject({
    title: "页面访问量",
    value: "20",
    comparison: "较前30天 +100.0%",
  });
  expect(cards[1].value).toBe("3");
  expect(cards[2].value).toBe("2.25");
  expect(cards[3].value).toBe("0.67");
  expect(todayMetrics(analytics)[0].value).toBe("2");
});

test("zero baseline produces new or zero comparison without Infinity or NaN", () => {
  expect(comparison(2, 0)).toEqual({ text: "较前30天 新增", trend: "flat" });
  expect(comparison(0, 0).text).toBe("较前30天 0.0%");
  expect(comparison(0, 2)).toEqual({ text: "较前30天 -100.0%", trend: "down" });
});

test("missing analytics uses placeholders and zero days have zero height", () => {
  expect(analyticsCards(null).every((card) => card.value === "--" && card.bars.length === 0)).toBe(
    true,
  );
  expect(barHeight(0, [0, 5])).toBe("0%");
  expect(barHeight(0, [0])).toBe("0%");
  expect(barHeight(5, [0, 5])).toBe("100%");
});

test("warning statuses and progress use actual values including forwarded recipients", () => {
  const rows = warningRows({
    categories: [],
    notices: [
      {
        noticeId: "N1",
        title: "通知",
        noticeType: "MINISTRY_NOTICE",
        noticeStatus: "COMPLETED",
        deadlineTime: null,
        targetOrgCount: 5,
        readCount: 4,
        feedbackCount: 2,
        overdueCount: 1,
      },
      {
        noticeId: "N2",
        title: "驳回",
        noticeType: "OTHER",
        noticeStatus: "AUDIT_REJECTED",
        deadlineTime: null,
        targetOrgCount: 0,
        readCount: 0,
        feedbackCount: 0,
        overdueCount: 0,
      },
    ],
  });
  expect(rows[0].type).toBe("其他部委通报事项");
  expect(rows[0].statusLabel).toBe("已完成");
  expect(rows[0].progress[1].value).toBe("2 / 5");
  expect(rows[1].statusLabel).toBe("被驳回");
  expect(rows[1].progress).toEqual([]);
});

test.each([
  ["YXF", "已下发"],
  ["YJZ", "已截止"],
  ["YFB", "已封板"],
])("fill %s displays real dates and status %s", (noticeStatus, label) => {
  const row = fillRows([
    {
      noticeId: "F1",
      title: "填报",
      startTime: "2026-11-01T09:00:00",
      deadlineTime: "2026-12-01T18:00:00",
      noticeStatus,
    },
  ])[0];
  expect(row.period).toBe("2026-11-01 09:00:00 至 2026-12-01 18:00:00");
  expect(row.statusLabel).toBe(label);
});
