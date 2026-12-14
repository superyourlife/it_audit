/** @jest-environment node */
import { dashboardChartOption } from "../src/projects/information-technology-ledger/views/institution-profile-management/charts/default";
import { chartDrillFilters } from "../src/projects/information-technology-ledger/views/institution-profile-management/utils/query";
import type { AssetSeries } from "../src/projects/information-technology-ledger/views/institution-profile-management/types";

test.each(["1060603", "DRILL_COUNT"])("%s displays four ordered frequency buckets", (code) => {
  const series: AssetSeries = {
    code,
    title: "次数分布",
    unit: "个",
    kind: code === "DRILL_COUNT" ? "DRILLS" : "COUNT",
    data: [
      { name: "3及以上", value: 5 },
      { name: "0", value: 2 },
      { name: "来源待匹配", value: 1 },
    ],
  };
  const option = dashboardChartOption(series, undefined, "2026", "", "system");
  const axis = option.xAxis as {
    data: string[];
    axisLabel: { formatter: (name: string) => string };
  };
  expect(axis.data).toEqual(["0", "1", "2", "3及以上"]);
  expect(axis.data.map(axis.axisLabel.formatter)).toEqual(["0次", "1次", "2次", "3次及以上"]);
  const bars = option.series as Array<{
    type: string;
    name: string;
    data: Array<{ value: number; itemStyle: { color: { colorStops: Array<{ color: string }> } } }>;
  }>;
  expect(bars[0].type).toBe("bar");
  expect(bars[0].data.map((item) => item.value)).toEqual([2, 0, 0, 5]);
  expect(bars[0].data[0].itemStyle.color.colorStops[0].color).toBe("#f46458");
  expect(bars[0].data[3].itemStyle.color.colorStops[0].color).toBe("#5d9eff");
  expect(bars[0].name).toBe(code === "1060603" ? "交易结算系统" : "全部系统");
  expect(chartDrillFilters(series, "3及以上")).toEqual([
    { code, value: "3及以上", match: "COUNT_BUCKET" },
    ...(code === "1060603" ? [{ code: "1060601", value: "是", match: "EQUAL" }] : []),
  ]);
});

test("开发模式在空数据和跨年对比时保持六类固定顺序", () => {
  const series: AssetSeries = {
    code: "1060108", title: "开发模式分布", kind: "COUNT", unit: "个", data: [],
  };
  const comparison = { ...series, data: [
    { name: "外购", value: 1 }, { name: "联合开发", value: 3 }, { name: "未填报", value: 2 },
  ] };
  const option = dashboardChartOption(series, comparison, "2026", "2025", "system");
  expect(option.xAxis).toMatchObject({
    type: "category",
    data: ["完全自主开发", "核心自主开发", "引进后自主开发", "联合开发", "外包开发", "外购"],
    axisLabel: { interval: 0 },
  });
  expect(option.series).toMatchObject([
    { type: "bar", data: [0, 0, 0, 0, 0, 0] },
    { type: "bar", data: [0, 0, 0, 3, 0, 1] },
  ]);
});