import type { EChartsOption } from "echarts";
import type { AssetSeries } from "../types";
import { dashboardColors, customerBands } from "./common";
import { seriesTotal, stackGroups } from "../utils/statistics";
import { formatAssetNumber } from "../utils/format";

export function chartVariant(series: AssetSeries) {
  if (["1060302", "1060105"].includes(series.code)) return "rose";
  if (series.kind.startsWith("MAP")) return "map";
  if (["COUNT_STACK", "DATA_STACK", "VENDOR_STACK"].includes(series.kind)) return "stack";
  if (series.kind === "HALF_YEAR") return "line";
  if (
    ["STORAGE_SUM", "RECOVERY", "ASSESSMENT_YEAR", "EXPORT_ASSESSMENT"].includes(series.kind) ||
    [
      "1060103",
      "1060104",
      "1060601",
      "1090108",
      "1120103",
      "1120202",
      "1120203",
      "1080102",
      "2010101",
      "2010106",
      "2010202",
      "2020102",
      "2020201",
    ].includes(series.code)
  )
    return "donut";
  if (
    ["DRILLS", "TRADING", "PERSONAL_SUM", "AUDIT_TYPE"].includes(series.kind) ||
    [
      "1060108",
      "1060603",
      "1090110",
      "1080105",
      "2010104",
      "2010401",
      "2020103",
      "2020208",
    ].includes(series.code)
  )
    return "column";
  return "bar";
}

/** Build charts from full-scope statistics only. Never infer joint counts from marginal totals. */
export function dashboardChartOption(
  series: AssetSeries,
  comparison?: AssetSeries,
  year = "",
  compareYear = "",
  theme?: "system" | "network",
): EChartsOption {
  const systemTheme = theme === "system";
  const networkTheme = theme === "network";
  const colors = networkTheme
    ? ["#87b7ff", "#ffc875", "#abdb96", "#9580ff", "#73dcd2", "#c6a8ff"]
    : systemTheme
      ? series.code === "1060105"
        ? ["#ff91aa", "#9b7bff", "#85b4ff", "#ffca76", "#c7a6ff", "#73d9d1"]
        : ["#85b4ff", "#73d9d1", "#c7a6ff", "#79d7f1"]
      : dashboardColors;
  const variant = chartVariant(series);
  const frequency = ["1060603", "DRILL_COUNT"].includes(series.code);
  const tamperDeployment = series.code === "1080105";
  let names = [...new Set([...series.data, ...(comparison?.data || [])].map((item) => item.name))];
  if (series.code === "1060108")
    names = ["完全自主开发", "核心自主开发", "引进后自主开发", "联合开发", "外包开发", "外购"];
  if (frequency) names = ["0", "1", "2", "3及以上"];
  if (tamperDeployment) names = ["部署厂商产品", "自建", "无防篡改"];
  if (series.kind === "HALF_YEAR") names.sort((a, b) => a.localeCompare(b, "zh-CN"));
  if (series.kind === "TRADING")
    names = [...customerBands, ...names.filter((name) => !customerBands.includes(name))];
  if (series.kind === "DRILLS" && !frequency)
    names.sort((a, b) =>
      /^\d+$/.test(a) && /^\d+$/.test(b) ? Number(a) - Number(b) : a.localeCompare(b, "zh-CN"),
    );
  const values = (source?: AssetSeries) =>
    names.map((name) => Number(source?.data.find((item) => item.name === name)?.value || 0));
  const tooltip = { trigger: "axis" as const, confine: true };
  const textStyle = {
    fontFamily: '"Microsoft YaHei","PingFang SC",Arial,sans-serif',
    fontSize: networkTheme ? 12 : 11,
    color: systemTheme || networkTheme ? "#909298" : "#748399",
  };
  if (variant === "donut" || variant === "rose") {
    const rose = variant === "rose";
    return {
      color: colors,
      textStyle,
      tooltip: { trigger: "item", confine: true },
      legend: {
        type: "scroll",
        bottom: 0,
        itemWidth: 10,
        itemHeight: 10,
        textStyle: { fontSize: 11 },
        ...(systemTheme ? { icon: "circle", itemWidth: 8, itemHeight: 8, itemGap: 10 } : {}),
      },
      graphic:
        systemTheme || rose
          ? []
          : [
              {
                type: "text",
                left: "center",
                top: "39%",
                style: {
                  text: formatAssetNumber(seriesTotal(series)),
                  fill: "#24354a",
                  fontSize: 26,
                  fontWeight: 600,
                },
              },
              {
                type: "text",
                left: "center",
                top: "52%",
                style: { text: `${year} · ${series.unit}`, fill: "#8190a2", fontSize: 11 },
              },
            ],
      series: [
        {
          name: year,
          type: "pie",
          radius: systemTheme || rose ? ["22%", "70%"] : ["51%", "70%"],
          center: ["50%", "44%"],
          // 南丁格尔玫瑰图：扇区等角，以半径展示数值大小。
          ...(rose ? { roseType: "area" as const } : {}),
          label:
            systemTheme || rose
              ? {
                  show: true,
                  formatter: "{percent|{d}%}\n{name|{b}}  {value|{c}}",
                  lineHeight: 18,
                  width: 100,
                  overflow: "truncate",
                  rich: {
                    percent: { color: "#36373a", fontSize: 12, fontWeight: "bold" },
                    name: { color: "#5b5d62", fontSize: 11, width: 68 },
                    value: { color: "#5b5d62", fontSize: 11 },
                  },
                }
              : { show: false },
          ...(systemTheme || rose
            ? {
                labelLine: {
                  length: 8,
                  length2: 8,
                  lineStyle: { color: "#c6c9cf", type: "dashed" },
                },
              }
            : {}),
          itemStyle: { borderColor: "#fff", borderWidth: systemTheme ? 4 : 2 },
          data: series.data.map((item) => ({
            name: item.name,
            value: Number(item.value),
            itemStyle: {
              color: colors[names.indexOf(item.name) % colors.length],
            },
          })),
        },
        ...(comparison
          ? [
              {
                name: compareYear,
                type: "pie" as const,
                radius: systemTheme || rose ? ["10%", "18%"] : ["32%", "43%"],
                center: ["50%", "44%"],
                ...(rose ? { roseType: "area" as const } : {}),
                label: { show: false },
                itemStyle: { opacity: 0.45 },
                data: comparison.data.map((item) => ({
                  name: item.name,
                  value: Number(item.value),
                  itemStyle: {
                    color: colors[names.indexOf(item.name) % colors.length],
                  },
                })),
              },
            ]
          : []),
      ],
    };
  }
  const vertical = variant === "column" || variant === "line";
  if (variant === "stack") {
    const groups = stackGroups(series, comparison);
    const vendorStack = series.kind === "VENDOR_STACK";
    if (vendorStack) {
      const total = (source: AssetSeries | undefined, name: string, group?: string) =>
        (source?.data || [])
          .filter((item) => item.name === name && (!group || item.group === group))
          .reduce((sum, item) => sum + Number(item.value), 0);
      names.sort((a, b) => total(series, b) - total(series, a) || a.localeCompare(b, "zh-CN"));
      groups.sort((a, b) => {
        if (a === "其他" || b === "其他") return a === b ? 0 : a === "其他" ? 1 : -1;
        const quantity = (group: string) =>
          series.data
            .filter((item) => item.group === group)
            .reduce((sum, item) => sum + Number(item.value), 0);
        return quantity(b) - quantity(a) || a.localeCompare(b, "zh-CN");
      });
    }
    const visibleRows = systemTheme ? 22 : 8;
    const stacks = (source: AssetSeries, label: string, historical: boolean) =>
      groups.map((group, index) => ({
        name: historical ? `${label} · ${group}` : group,
        type: "bar" as const,
        stack: historical ? "comparison" : "current",
        barMaxWidth: systemTheme ? 10 : 24,
        itemStyle: {
          color: colors[index % colors.length],
          opacity: historical ? 0.45 : 1,
          ...(systemTheme ? { borderColor: "#fff", borderWidth: 1 } : {}),
        },
        data: names.map((name) =>
          source.data
            .filter((item) => item.name === name && (item.group || "未填报") === group)
            .reduce((sum, item) => sum + Number(item.value), 0),
        ),
      }));
    return {
      color: colors,
      textStyle,
      tooltip: vendorStack
        ? { ...tooltip, valueFormatter: (value) => `${value} ${series.unit}` }
        : tooltip,
      legend: {
        type: "scroll",
        top: 0,
        textStyle: { fontSize: 11 },
        ...(systemTheme || vendorStack
          ? { right: 0, icon: "circle", itemWidth: 8, itemHeight: 8 }
          : {}),
      },
      grid: { left: 14, right: 26, top: systemTheme ? 32 : 44, bottom: 16, containLabel: true },
      xAxis: {
        type: "value",
        minInterval: series.kind === "COUNT_STACK" || vendorStack ? 1 : undefined,
        min: vendorStack ? 0 : undefined,
        ...(systemTheme ? { splitLine: { lineStyle: { color: "#edf0f6", type: "dashed" } } } : {}),
      },
      yAxis: {
        type: "category",
        inverse: true,
        data: names,
        axisTick: { show: false },
        axisLabel: { width: vendorStack ? 220 : 175, overflow: "truncate" },
      },
      dataZoom:
        names.length > visibleRows
          ? [
              {
                type: "slider",
                yAxisIndex: 0,
                width: 9,
                right: 0,
                start: 0,
                end: Math.min(100, (visibleRows * 100) / names.length),
              },
            ]
          : [],
      series: [
        ...stacks(series, year, false),
        ...(comparison ? stacks(comparison, compareYear, true) : []),
      ],
    };
  }
  const categoryAxis = {
    type: "category" as const,
    data: names,
    axisTick: { show: false },
    axisLabel: {
      fontSize: networkTheme ? 12 : 11,
      width: vertical ? 85 : 160,
      overflow: "truncate" as const,
      interval: 0,
      ...(systemTheme && ["1060603", "DRILL_COUNT"].includes(series.code)
        ? { formatter: (value: string) => value.replace(/^(\d+)(及以上)?$/, "$1次$2") }
        : {}),
    },
    ...(systemTheme || networkTheme ? { axisLine: { lineStyle: { color: "#edf0f6" } } } : {}),
    ...(!vertical ? { inverse: true } : {}),
  };
  const valueAxis = {
    type: "value" as const,
    ...(frequency
      ? {
          name: "系统数（个）",
          nameGap: 20,
          nameTextStyle: { fontSize: 11, align: "left" as const },
        }
      : {}),
    ...(tamperDeployment ? { min: 0, name: "机构数（家）", nameTextStyle: { fontSize: 11 } } : {}),
    splitLine: {
      lineStyle: {
        color: systemTheme || networkTheme ? "#edf0f6" : "#edf2f7",
        ...(systemTheme || networkTheme ? { type: "dashed" as const } : {}),
      },
    },
    ...(["GB", "万元", "万条"].includes(series.unit) ? {} : { minInterval: 1 }),
  };
  return {
    color: colors,
    textStyle,
    tooltip: frequency
      ? { ...tooltip, formatter: "{b}<br/>{a}：{c} 个" }
      : tamperDeployment
        ? { ...tooltip, valueFormatter: (value) => `${value} 家` }
        : tooltip,
    legend: comparison ? { top: 0 } : { show: false },
    grid: {
      left: 14,
      top: comparison
        ? 40
        : frequency || tamperDeployment
          ? 36
          : systemTheme
            ? 4
            : networkTheme
              ? 0
              : 16,
      bottom: vertical ? (systemTheme ? 8 : 38) : 14,
      right: systemTheme ? 4 : 30,
      containLabel: true,
    },
    xAxis: vertical ? categoryAxis : valueAxis,
    yAxis: vertical ? valueAxis : categoryAxis,
    dataZoom:
      names.length > (vertical ? 7 : 8)
        ? [
            {
              type: "slider",
              ...(vertical
                ? { xAxisIndex: 0, height: 10, bottom: 0 }
                : { yAxisIndex: 0, width: 9, right: 0 }),
              start: 0,
              end: Math.min(100, 700 / names.length),
            },
          ]
        : [],
    series: [
      {
        name: frequency ? (series.code === "1060603" ? "交易结算系统" : "全部系统") : year,
        type: variant === "line" ? "line" : "bar",
        data: values(series).map((value, index) =>
          systemTheme && ["1060603", "DRILL_COUNT"].includes(series.code)
            ? {
                value,
                itemStyle: {
                  color: {
                    type: "linear" as const,
                    x: 0,
                    y: 0,
                    x2: 0,
                    y2: 1,
                    colorStops: [
                      { offset: 0, color: /^0(?:次)?$/.test(names[index]) ? "#f46458" : "#5d9eff" },
                      {
                        offset: 1,
                        color: /^0(?:次)?$/.test(names[index])
                          ? "rgba(244,100,88,0.3)"
                          : "rgba(93,158,255,0.3)",
                      },
                    ],
                  },
                },
              }
            : value,
        ),
        barMaxWidth: systemTheme ? 20 : networkTheme ? 16 : 30,
        ...(systemTheme && series.code === "1060108"
          ? { showBackground: true, backgroundStyle: { color: "rgba(57,126,246,0.05)" } }
          : {}),
        smooth: true,
        ...(variant === "line"
          ? { areaStyle: { opacity: 0.13 }, symbolSize: 7 }
          : {
              itemStyle: {
                borderRadius:
                  systemTheme || networkTheme ? 0 : vertical ? [4, 4, 0, 0] : [0, 4, 4, 0],
                ...(systemTheme ? { color: "#49aff2", opacity: 0.8 } : {}),
              },
              label: { show: !systemTheme, position: vertical ? "top" : "right" },
            }),
      },
      ...(comparison
        ? [
            {
              name: compareYear,
              type: variant === "line" ? ("line" as const) : ("bar" as const),
              data: values(comparison),
              barMaxWidth: 30,
              itemStyle: { color: "#a8c6e6" },
            },
          ]
        : []),
    ],
  };
}
