import type { BarSeriesOption, EChartsOption } from "echarts";
import type { AssetSeries } from "../types";
import { dashboardStatusLabel, formatAssetNumber } from "../utils/format";
import { chartVariant, dashboardChartOption } from "./default";
import { seriesTotal, stackGroups } from "../utils/statistics";

const cloudColors: Record<string, string> = {
  私有云: "#87b7ff",
  公有云: "#ffc875",
  混合云: "#abdb96",
  政务云: "#9580ff",
  行业云: "#73dcd2",
  非云计算平台: "#c6a8ff",
};

export function dataChartVariant(series: AssetSeries) {
  return ["1100401", "1100302", "1100204"].includes(series.code) ? "donut" : chartVariant(series);
}

// Figma 4200:69748。保留原始分类、统计口径和点击参数，只调整图形表现。
export function dataChartOption(
  series: AssetSeries,
  comparison?: AssetSeries,
  year = "",
  compareYear = "",
): EChartsOption {
  const textStyle = {
    fontFamily: '"Microsoft YaHei","PingFang SC",Arial,sans-serif',
    fontSize: 12,
    color: "#909298",
  };
  const variant = dataChartVariant(series);
  if (variant === "donut") {
    const storage = series.code === "1100204";
    const total = seriesTotal(series);
    const totalText = formatAssetNumber(total);
    const colors = ["#0066ff", "#7f68f2", "#73dcd2", "#a5acb8"];
    const fills = ["#e5eeff", "#efebfc", "#e5f6f4", "#f0f2f5"];
    const colorIndex = (name: string) =>
      ["是", "有", "已开展", "开展", "境内"].includes(name)
        ? 0
        : ["否", "无", "未开展", "境外"].includes(name)
          ? 1
          : name === "境内外混合"
            ? 2
            : 3;
    const label = (name: string) =>
      storage ? name : name === "开展" ? "已开展" : dashboardStatusLabel(series, name);
    const data = series.data.map((item) => ({ name: item.name, value: Number(item.value) }));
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
      graphic: [
        {
          type: "text",
          z: 10,
          left: "center",
          top: "37%",
          silent: true,
          style: {
            text: storage ? "数据总量" : series.code === "1100401" ? "数据条目" : "已申报机构",
            fill: "#909298",
            fontSize: 14,
          },
        },
        {
          type: "text",
          z: 10,
          left: "center",
          top: "46%",
          silent: true,
          style: {
            text: totalText,
            fill: "#36373a",
            fontFamily: "DIN,Arial,sans-serif",
            fontSize: Math.max(12, Math.min(20, Math.floor(180 / totalText.length))),
            fontWeight: "bold",
          },
        },
      ],
      series: [
        {
          name: year,
          type: "pie",
          showEmptyCircle: false,
          stillShowZeroSum: false,
          radius: ["68%", "76%"],
          center: ["50%", "44%"],
          startAngle: 180,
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
          radius: [storage ? "44%" : "34%", "67%"],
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
      ],
    };
  }

  if (variant === "stack") {
    const names = [
      ...new Set([...series.data, ...(comparison?.data || [])].map((item) => item.name)),
    ];
    const groups = stackGroups(series, comparison);
    const stacks = (source: AssetSeries, historical: boolean): BarSeriesOption[] =>
      groups.map((group, index) => ({
        name: historical ? `${compareYear} · ${group}` : group,
        type: "bar",
        stack: historical ? "comparison" : "current",
        barMaxWidth: 16,
        itemStyle: {
          color: cloudColors[group] || "#a5acb8",
          opacity: historical ? 0.45 : 1,
          borderColor: "#fff",
          borderWidth: 1,
        },
        label: {
          show: index === groups.length - 1,
          position: "right",
          color: "#5b5d62",
          formatter: (params: { name: string }) =>
            formatAssetNumber(
              source.data
                .filter((item) => item.name === params.name)
                .reduce((sum, item) => sum + Number(item.value), 0),
            ),
        },
        data: names.map((name) =>
          source.data
            .filter((item) => item.name === name && (item.group || "未填报") === group)
            .reduce((sum, item) => sum + Number(item.value), 0),
        ),
      }));
    return {
      textStyle,
      tooltip: { trigger: "axis", confine: true },
      legend: {
        type: "scroll",
        bottom: 0,
        left: 0,
        right: 0,
        icon: "circle",
        itemWidth: 8,
        itemHeight: 8,
        itemGap: 16,
        textStyle: { color: "#666", fontSize: 12 },
      },
      grid: { left: 0, right: 55, top: 8, bottom: 36, containLabel: true },
      xAxis: {
        type: "value",
        splitLine: { lineStyle: { color: "#eceaf3", type: "dashed" } },
      },
      yAxis: {
        type: "category",
        triggerEvent: true,
        inverse: true,
        data: names,
        axisTick: { show: false },
        axisLine: { show: false },
        axisLabel: { width: 84, overflow: "truncate" },
      },
      dataZoom:
        names.length > 8
          ? [
              {
                type: "slider",
                yAxisIndex: 0,
                width: 8,
                right: 0,
                start: 0,
                end: 800 / names.length,
              },
            ]
          : [],
      series: [...stacks(series, false), ...(comparison ? stacks(comparison, true) : [])],
    };
  }

  const option = dashboardChartOption(series, comparison, year, compareYear, "system");
  return {
    ...option,
    textStyle,
    grid: { left: 0, right: 0, top: 8, bottom: 0, containLabel: true },
    series: (option.series as BarSeriesOption[]).map((item) => ({
      ...item,
      showBackground: true,
      backgroundStyle: { color: "rgba(57,126,246,0.05)" },
    })),
  };
}
