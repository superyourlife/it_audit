import type { BarSeriesOption, EChartsOption } from "echarts";
import type { AssetSeries } from "../types";
import { dashboardStatusLabel, formatAssetNumber } from "../utils/format";
import { chartVariant, dashboardChartOption } from "./default";
import { seriesTotal } from "../utils/statistics";

// Figma 4230:73016。图形和标签使用接口原值，点击仍返回原始分类名称。
export function auditChartOption(series: AssetSeries, year: string): EChartsOption {
  const textStyle = {
    fontFamily: '"Microsoft YaHei","PingFang SC",Arial,sans-serif',
    fontSize: 12,
    color: "#909298",
  };
  if (series.code === "2010502") {
    const names = [
      "全面审计",
      "专项审计",
      "信息技术治理",
      "信息技术合规与风险管理",
      "信息技术安全管理",
      "应急管理",
      "其他",
    ];
    const extra = series.data.map((item) => item.name).filter((name) => !names.includes(name));
    names.push(...new Set(extra));
    return {
      textStyle,
      tooltip: {
        trigger: "axis",
        confine: true,
        renderMode: "richText",
        valueFormatter: (value) => `${value} 家`,
      },
      grid: { left: 0, right: 38, top: 8, bottom: 18, containLabel: true },
      xAxis: {
        type: "value",
        min: 0,
        minInterval: 1,
        name: "家",
        nameGap: 12,
        axisLine: { show: false },
        splitLine: { lineStyle: { color: "#edf0f6", type: "dashed" } },
      },
      yAxis: {
        type: "category",
        inverse: true,
        data: names,
        axisLine: { show: false },
        axisTick: { show: false },
        axisLabel: { interval: 0, fontSize: 11 },
      },
      series: [
        {
          name: "覆盖机构数",
          type: "bar",
          barMaxWidth: 16,
          itemStyle: { color: "#87b7ff" },
          label: { show: true, position: "right", color: "#36373a", fontSize: 11 },
          data: names.map((name) =>
            Number(series.data.find((item) => item.name === name)?.value || 0),
          ),
        },
      ],
    };
  }
  if (chartVariant(series) === "donut") {
    const colors = ["#0066ff", "#7f68f2", "#a5acb8"];
    const fills = ["#e5eeff", "#efebfc", "#f0f2f5"];
    const total = seriesTotal(series);
    const colorIndex = (name: string) =>
      ["是", "有", "已开展", "开展"].includes(name)
        ? 0
        : ["否", "无", "未开展"].includes(name)
          ? 1
          : 2;
    const label = (name: string) =>
      series.code === "2010101" ? name : dashboardStatusLabel(series, name);
    const data = series.data
      .map((item) => ({ name: item.name, value: Number(item.value) }))
      .sort((a, b) => colorIndex(a.name) - colorIndex(b.name));
    // 将首个状态的标签朝向右上方，扇区大小仍按真实占比绘制。
    const startAngle = total > 0 ? 45 + (Number(data[0]?.value || 0) / total) * 180 : 125;
    return {
      textStyle,
      tooltip: { trigger: "item", confine: true, renderMode: "richText" },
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
          radius: ["70%", "80%"],
          center: ["50%", "44%"],
          startAngle,
          avoidLabelOverlap: true,
          itemStyle: { borderRadius: 8, borderColor: "#fff", borderWidth: 1 },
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
          radius: ["22%", "70%"],
          center: ["50%", "44%"],
          startAngle,
          label: { show: false },
          itemStyle: { borderColor: "#fff", borderWidth: 4 },
          emphasis: { disabled: true },
          data: data.map((item) => ({
            ...item,
            itemStyle: { color: fills[colorIndex(item.name)] },
          })),
        },
      ],
    };
  }

  const levels = ["一级", "二级", "三级", "四级", "五级", "未定级"];
  const orderedSeries =
    series.code === "2010104"
      ? {
          ...series,
          data: [...series.data].sort((a, b) => {
            const rank = (name: string) =>
              levels.includes(name) ? levels.indexOf(name) : levels.length;
            return rank(a.name) - rank(b.name);
          }),
        }
      : series;
  const option = dashboardChartOption(orderedSeries, undefined, year, "", "system");
  const colors = ["#ff92a3", "#9580ff", "#87b7ff", "#fec775", "#c5a8fe", "#75dad2"];
  const levelColors: Record<string, string> = {
    一级: colors[0],
    二级: colors[1],
    三级: colors[2],
    四级: colors[3],
    五级: colors[4],
    未定级: colors[5],
  };
  const names = [...new Set(orderedSeries.data.map((item) => item.name))];
  return {
    ...option,
    textStyle,
    grid: { left: 0, right: 0, top: 8, bottom: 0, containLabel: true },
    series: (option.series as BarSeriesOption[]).map((item) => ({
      ...item,
      barMaxWidth: 20,
      showBackground: true,
      backgroundStyle: { color: "rgba(57,126,246,0.05)" },
      itemStyle: {
        opacity: 0.8,
        color: (params: { dataIndex: number }) =>
          series.code === "2010104"
            ? levelColors[names[params.dataIndex]] || "#a5acb8"
            : colors[params.dataIndex % colors.length],
      },
    })),
  };
}
