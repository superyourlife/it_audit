import type { EChartsOption } from "echarts";
import type { AssetSeries } from "../types";
import { dashboardStatusLabel, formatAssetNumber } from "../utils/format";
import { customerBands } from "./common";
import { seriesTotal } from "../utils/statistics";

export function aiChartVariant(series: AssetSeries) {
  if (["1090301", "1090108"].includes(series.code)) return "donut";
  return series.code === "1090110" ? "column" : "bar";
}

// Figma 4199:69274。图形使用真实统计值绘制，点击仍返回原始选项名称。
export function aiChartOption(series: AssetSeries, year: string): EChartsOption {
  const textStyle = {
    fontFamily: '"Microsoft YaHei","PingFang SC",Arial,sans-serif',
    fontSize: 12,
    color: "#909298",
  };
  if (aiChartVariant(series) === "donut") {
    const colors = ["#0066ff", "#7f68f2", "#a5acb8"];
    const fills = ["#e5eeff", "#efebfc", "#f0f2f5"];
    const total = seriesTotal(series);
    const colorIndex = (name: string) => (name === "是" ? 0 : name === "否" ? 1 : 2);
    const label = (name: string) =>
      series.code === "1090301" ? dashboardStatusLabel(series, name) : name;
    const data = series.data.map((item) => ({ name: item.name, value: Number(item.value) }));
    return {
      textStyle,
      tooltip: { trigger: "item", confine: true, formatter: "{b}：{c}（{d}%）" },
      legend: {
        type: "scroll",
        bottom: 0,
        icon: "circle",
        itemWidth: 8,
        itemHeight: 8,
        itemGap: 16,
        textStyle: { color: "#666", fontSize: 12 },
        data: data.map((item) => item.name),
        formatter: label,
      },
      series: [
        {
          name: year,
          type: "pie",
          showEmptyCircle: false,
          stillShowZeroSum: false,
          radius: ["65%", "72%"],
          center: ["50%", "46%"],
          startAngle: 120,
          avoidLabelOverlap: true,
          itemStyle: { borderRadius: 8, borderColor: "#fff", borderWidth: 3 },
          label: {
            show: true,
            formatter: (params: { name: string; value: unknown }) =>
              `{percent|${total > 0 ? ((Number(params.value) * 100) / total).toFixed(2) : "0.00"}%}\n{name|${label(params.name)}}  {value|${formatAssetNumber(Number(params.value))}}`,
            lineHeight: 18,
            rich: {
              percent: { color: "#36373a", fontSize: 14, fontWeight: "bold" },
              name: { color: "#5b5d62", fontSize: 12 },
              value: { color: "#5b5d62", fontSize: 12 },
            },
          },
          labelLine: {
            length: 8,
            length2: 8,
            lineStyle: { color: "#c6c9cf", type: "dashed" },
          },
          data: data.map((item) => ({
            ...item,
            itemStyle: { color: colors[colorIndex(item.name)] },
          })),
        },
        {
          name: year,
          type: "pie",
          showEmptyCircle: false,
          stillShowZeroSum: false,
          radius: ["23%", "64%"],
          center: ["50%", "46%"],
          startAngle: 120,
          label: { show: false },
          itemStyle: { borderColor: "#fff", borderWidth: 8 },
          emphasis: { disabled: true },
          // 内层与外圈使用同一份数据，任一扇区均可筛选明细。
          data: data.map((item) => ({
            ...item,
            itemStyle: { color: fills[colorIndex(item.name)] },
          })),
        },
      ],
    };
  }

  const vertical = series.code === "1090110";
  const reportedNames = [...new Set(series.data.map((item) => item.name))];
  const names = vertical
    ? reportedNames
    : [...customerBands, ...(reportedNames.includes("未填报") ? ["未填报"] : [])];
  const categoryAxis = {
    type: "category" as const,
    data: names,
    axisTick: { show: false },
    axisLine: { lineStyle: { color: "#edf0f6" } },
    axisLabel: {
      interval: 0,
      color: "#909298",
      fontSize: 12,
      lineHeight: 17,
      ...(vertical
        ? { formatter: (value: string) => value.replace(/^(\d{4})年?[-\s]?/, "$1\n") }
        : { width: 90, overflow: "truncate" as const }),
    },
    ...(!vertical ? { inverse: true } : {}),
  };
  const valueAxis = {
    type: "value" as const,
    minInterval: 1,
    splitNumber: 4,
    splitLine: { lineStyle: { color: "#edf0f6", type: "dashed" as const } },
  };
  return {
    textStyle,
    tooltip: {
      trigger: "axis",
      confine: true,
      ...(!vertical ? { valueFormatter: (value) => `${value} 个` } : {}),
    },
    grid: { left: 0, top: vertical ? 24 : 6, right: vertical ? 8 : 30, bottom: 0, containLabel: true },
    xAxis: vertical ? categoryAxis : valueAxis,
    yAxis: vertical ? valueAxis : categoryAxis,
    dataZoom:
      names.length > (vertical ? 7 : 8)
        ? [
            {
              type: "inside",
              ...(vertical ? { xAxisIndex: 0 } : { yAxisIndex: 0 }),
              start: 0,
              end: Math.min(100, 700 / names.length),
            },
          ]
        : [],
    series: [
      {
        name: vertical ? year : "应用数",
        type: "bar",
        barMaxWidth: vertical ? 20 : 16,
        showBackground: vertical,
        backgroundStyle: { color: "rgba(57,126,246,0.05)" },
        itemStyle: { color: vertical ? "rgba(73,175,242,0.8)" : "#87b7ff" },
        label: {
          show: true,
          position: vertical ? "top" : "right",
          color: "#5b5d62",
          fontSize: 12,
          formatter: (params: { value: unknown }) =>
            formatAssetNumber(Number(params.value)) + (vertical ? " 个" : ""),
        },
        data: names.map((name) =>
          Number(series.data.find((item) => item.name === name)?.value || 0),
        ),
      },
    ],
  };
}
