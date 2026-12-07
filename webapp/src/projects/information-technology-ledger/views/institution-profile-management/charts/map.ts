import type { EChartsOption } from "echarts";
import type { AssetChartProps } from "../types";

export function mapChartOption(props: AssetChartProps): EChartsOption {
  const peopleMap = props.mapTheme === "people";
  const networkMap = props.mapTheme === "network";
  const blueMap = peopleMap || networkMap;
  return {
    textStyle: {
      fontFamily: '"Microsoft YaHei","PingFang SC",Arial,sans-serif',
      fontSize: 11,
      color: "#748399",
    },
    tooltip: {
      trigger: "item",
      confine: true,
      ...(networkMap
        ? {
            renderMode: "richText" as const,
            formatter: (params: unknown) => {
              const name = shortProvince(
                params && typeof params === "object" && "name" in params ? String(params.name) : "",
              );
              const count = (group: string) =>
                Number(
                  props.roomSummary?.data.find((item) => item.name === name && item.group === group)
                    ?.value || 0,
                );
              return `${name}\n机房数：${count("ROOMS")} 个\n自建机房数：${count("SELF")} 个\n托管机房数：${count("HOSTED")} 个\n机柜数：${count("CABINETS")} 个`;
            },
          }
        : {}),
      ...(blueMap
        ? {
            backgroundColor: "rgba(244, 245, 245, 0.9)",
            borderWidth: 0,
            padding: [12, 10],
            textStyle: { color: "#5b5d62", fontSize: 14 },
          }
        : {}),
    },
    visualMap: {
      min: 0,
      max: Math.max(1, ...props.series.data.map((item) => Number(item.value))),
      left: 8,
      bottom: 8,
      calculable: true,
      inRange: {
        color: blueMap ? ["#adc6fb", "#4d84f4", "#0b41b2"] : ["#e5effc", "#82b8ec", "#236aba"],
      },
      ...(blueMap
        ? {
            inverse: true,
            itemWidth: 12,
            itemHeight: networkMap ? 57 : 101,
            textGap: 4,
            textStyle: { color: "#666", fontSize: 12 },
          }
        : {}),
    },
    series: [
      {
        type: "map",
        map: "asset-china",
        // Fit the map proportionally to its container; users cannot zoom or pan it.
        roam: false,
        zoom: 1,
        layoutCenter: ["50%", "50%"],
        layoutSize: peopleMap ? "125%" : networkMap ? "100%" : "92%",
        name: props.year,
        nameMap: provinceNames(),
        ...(networkMap
          ? {
              selectedMode: "single" as const,
              select: { itemStyle: { borderColor: "#174abb", borderWidth: 2 } },
            }
          : {}),
        data: props.series.data.map((item) => ({
          name: item.name,
          value: Number(item.value),
          ...(networkMap ? { selected: item.name === props.province } : {}),
        })),
        ...(blueMap
          ? {
              itemStyle: { areaColor: "#adc6fb", borderColor: "#fff", borderWidth: 1 },
              emphasis: {
                label: { show: false },
                itemStyle: { areaColor: "#3573f3" },
              },
            }
          : { emphasis: { label: { show: true } } }),
      },
    ],
  };
}

export function shortProvince(name: string) {
  return name.replace(/(壮族|回族|维吾尔)?自治区$|特别行政区$|省$|市$/g, "");
}
export function provinceNames() {
  return Object.fromEntries(
    ["北京", "天津", "上海", "重庆"]
      .map((name) => [`${name}市`, name])
      .concat(
        [
          "河北",
          "山西",
          "辽宁",
          "吉林",
          "黑龙江",
          "江苏",
          "浙江",
          "安徽",
          "福建",
          "江西",
          "山东",
          "河南",
          "湖北",
          "湖南",
          "广东",
          "海南",
          "四川",
          "贵州",
          "云南",
          "陕西",
          "甘肃",
          "青海",
          "台湾",
        ].map((name) => [`${name}省`, name]),
      )
      .concat([
        ["内蒙古自治区", "内蒙古"],
        ["广西壮族自治区", "广西"],
        ["西藏自治区", "西藏"],
        ["宁夏回族自治区", "宁夏"],
        ["新疆维吾尔自治区", "新疆"],
        ["香港特别行政区", "香港"],
        ["澳门特别行政区", "澳门"],
      ]),
  );
}
