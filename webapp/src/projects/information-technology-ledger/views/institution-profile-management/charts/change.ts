import type { BarSeriesOption, EChartsOption } from "echarts";
import type { AssetSeries } from "../types";
import { formatAssetNumber } from "../utils/format";
import { dashboardChartOption } from "./default";
import { seriesTotal } from "../utils/statistics";

const statusCodes = ["2020102", "2020208", "2020205"];

export function changeChartVariant(series: AssetSeries) {
  return series.code === "2020103" ? "column" : "donut";
}

// 只调整图形表现；标签、数量和点击筛选沿用接口原值。
export function changeChartOption(series: AssetSeries, year: string): EChartsOption {
  const textStyle = {
    fontFamily: '"Microsoft YaHei","PingFang SC",Arial,sans-serif',
    fontSize: 12,
    color: "#909298",
  };
  if (changeChartVariant(series) === "column") {
    const option = dashboardChartOption(series, undefined, year, "", "system");
    return {
      ...option,
      textStyle,
      grid: { left: 16, right: 0, top: 4, bottom: 0, containLabel: true },
      series: (option.series as BarSeriesOption[]).map((item) => ({
        ...item,
        barMaxWidth: 20,
        label: { show: false },
        showBackground: true,
        backgroundStyle: { color: "rgba(57,126,246,0.05)" },
        itemStyle: { color: "#49aff2", opacity: 0.8 },
      })),
    };
  }

  const status = statusCodes.includes(series.code);
  const reports = series.kind === "ORG_REPORTS";
  const colors = status
    ? ["#0066ff", "#7f68f2", "#a5acb8"]
    : ["#ff92a3", "#87b7ff", "#fec775", "#9580ff", "#c5a8fe", "#75dad2"];
  const fills = ["#e5eeff", "#efebfc", "#f0f2f5"];
  const colorIndex = (name: string) => (name === "是" ? 0 : name === "否" ? 1 : 2);
  const items = status
    ? [...series.data].sort((a, b) => colorIndex(a.name) - colorIndex(b.name))
    : series.data;
  const data = items.map((item, index) => ({
    name: item.name,
    value: Number(item.value),
    itemStyle: { color: colors[status ? colorIndex(item.name) : index % colors.length] },
  }));
  const total = seriesTotal(series);
  return {
    textStyle,
    tooltip: {
      trigger: "item",
      confine: true,
      renderMode: "richText",
      ...(reports ? { valueFormatter: (value) => `${value} 条` } : {}),
    },
    legend: {
      type: "scroll",
      bottom: 0,
      icon: "circle",
      itemWidth: 8,
      itemHeight: 8,
      itemGap: 16,
      textStyle: { color: "#666", fontSize: 12 },
      data: data.map((item) => item.name),
      ...(reports
        ? {
            left: 8,
            right: 8,
            itemGap: 10,
            textStyle: { color: "#666", fontSize: 11 },
            tooltip: { show: true },
          }
        : {}),
    },
    series: [
      {
        name: year,
        type: "pie",
        showEmptyCircle: false,
        stillShowZeroSum: false,
        radius: status ? ["72%", "80%"] : ["24%", "72%"],
        center: ["50%", "44%"],
        ...(reports
          ? {
              roseType: "radius" as const,
              top: 20,
              bottom: 48,
              radius: ["22%", "65%"],
              center: ["50%", "50%"],
            }
          : {}),
        startAngle: 180,
        avoidLabelOverlap: true,
        itemStyle: { borderRadius: status ? 8 : 0, borderColor: "#fff", borderWidth: 4 },
        label: {
          show: true,
          ...(reports ? { alignTo: "edge" as const, edgeDistance: 6, bleedMargin: 2 } : {}),
          formatter: (params: { name: string; value: unknown }) => {
            const name = reports
              ? (params.name.match(/.{1,8}/gu) || [params.name])
                  .map((line) => `{name|${line}}`)
                  .join("\n")
              : `{name|${params.name}}`;
            return `{percent|${total > 0 ? ((Number(params.value) * 100) / total).toFixed(2) : "0.00"}%}\n${name}  {value|${formatAssetNumber(Number(params.value))}}`;
          },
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
        data,
      },
      ...(status
        ? [
            {
              name: year,
              type: "pie" as const,
              showEmptyCircle: false,
              stillShowZeroSum: false,
              radius: ["24%", "71%"],
              center: ["50%", "44%"],
              startAngle: 180,
              label: { show: false },
              itemStyle: { borderColor: "#fff", borderWidth: 8 },
              emphasis: { disabled: true },
              data: data.map((item) => ({
                ...item,
                itemStyle: { color: fills[colorIndex(item.name)] },
              })),
            },
          ]
        : []),
    ],
  };
}
