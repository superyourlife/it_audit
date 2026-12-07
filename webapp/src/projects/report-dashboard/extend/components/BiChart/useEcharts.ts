import { merge, set } from "lodash-es";
import type { EChartsOption } from "echarts";
import { formatCell, toPercent } from "@/projects/report-dashboard/utils";
import { useTheme } from "@/projects/report-dashboard/utils/useTheme";

const AUTO_DATA_ZOOM_LIMIT = 100;

const builtInConfig = {
  // 布局调整：扩大空间
  grid: new Set([
    "KuiVeFunnel",
    "KuiVeHistogram",
    "KuiVeLine",
    "KuiVeBar",
    "KuiVePie",
    "KuiVeRing",
    "KuiVeScatter",
    "KuiVeWaterfall",
  ]),
  // 横向图表：设置x轴样式，双y轴时对齐
  horizontal: new Set(["KuiVeHistogram", "KuiVeLine", "KuiVeScatter", "KuiVeWaterfall"]),
  // 纵向图表：设置y轴样式，双x轴对齐
  vertical: new Set(["KuiVeBar"]),
  // 不重载tooltip
  noOverwriteTooltip: new Set(["KuiVeMap"]),
  // 不重载legend
  noOverwriteLegend: new Set(["KuiVeMap"]),
  // 支持dataZoom
  dataZoom: new Set(["KuiVeHistogram", "KuiVeLine", "KuiVeScatter", "KuiVeWaterfall", "KuiVeBar"]),
};

export function useECharts() {
  const { getThemeProp } = useTheme();

  function initAxis(config, componentType, chartConfig) {
    forEach(config.xAxis || [], (axis) => {
      if (!builtInConfig.vertical.has(componentType)) {
        set(axis, "axisLine.show", true);
        set(axis, "axisTick.show", false);
      }
      set(axis, "axisLine.lineStyle.color", getThemeProp("palette.axisDomainColor"));
      set(axis, "splitLine.lineStyle.color", getThemeProp("palette.axisGridColor"));
      set(axis, "axisLabel.color", getThemeProp("palette.axisLabelFontColor"));
      // 对于条形图来说，x轴从指标取得formatter
      const key = builtInConfig.vertical.has(componentType) ? "measures" : "dimensions";
      set(axis, "axisLabel.formatter", (val) => {
        return formatCell(chartConfig[key]?.[0]?.formatter, val);
      });
    });
    forEach(config.yAxis || [], (axis) => {
      if (builtInConfig.vertical.has(componentType)) {
        set(axis, "axisLine.show", true);
        set(axis, "axisTick.show", false);
      }
      set(axis, "axisLine.lineStyle.color", getThemeProp("palette.axisDomainColor"));
      set(axis, "splitLine.lineStyle.color", getThemeProp("palette.axisGridColor"));
      set(axis, "axisLabel.color", getThemeProp("palette.axisLabelFontColor"));
      // 对于线/面来说，y轴从指标取得formatter
      const key = builtInConfig.horizontal.has(componentType) ? "measures" : "dimensions";
      set(axis, "axisLabel.formatter", (val) => {
        return formatCell(chartConfig[key]?.[0]?.formatter, val);
      });
    });
  }

  function initLegend(config, componentType, chartConfig) {
    if (builtInConfig.noOverwriteLegend.has(componentType)) {
      return;
    }
    const seriesTypeToIcon = {
      pie: "circle",
      radar: "circle",
      scatter: "circle",
      line: "path://M0 0h6v2h-6z",
      bar: "path://M0 0h6v6h-6z",
      default: "path://M0 0h6v6h-6z",
    };
    let data = [];
    if (config.series?.length) {
      if (["pie", "radar"].includes(config.series[0].type)) {
        data = config.series[0].data.map((i) => ({
          name: i.name,
          icon: seriesTypeToIcon[config.series[0].type],
        }));
      } else {
        data = config.series.map(({ name, type }) => {
          return {
            name,
            icon: seriesTypeToIcon[type] || seriesTypeToIcon.default,
          };
        });
      }
    }
    config.legend = {
      type: "scroll",
      padding: 0,
      itemGap: 16,
      ...config.legend,
      itemHeight: 6,
      itemWidth: 6,
      data,
      textStyle: {
        color: getThemeProp("palette.axisLabelFontColor"),
      },
      ...(chartConfig.legend || {}),
    };
  }

  function initGrid(config, componentType, chartConfig) {
    if (!builtInConfig.grid.has(componentType)) {
      return;
    }
    const rect: any = setGrid(config);
    if (
      (builtInConfig.dataZoom.has(componentType) && chartConfig.showDataZoom === "Y") ||
      (chartConfig.showDataZoom === "A" && chartConfig.limit > AUTO_DATA_ZOOM_LIMIT)
    ) {
      rect.bottom += 50;
    }
    config.grid = {
      // for debug
      // show: true,
      containLabel: true,
      ...rect,
    };
  }

  function initTooltip(config, componentType, chartConfig, preset) {
    if (builtInConfig.noOverwriteTooltip.has(componentType)) {
      return;
    }
    const tooltipTrigger = () => {
      if (config?.series?.[0]?.type === "line" || config?.series?.[0]?.type === "bar") {
        return "axis";
      } else {
        return "item";
      }
    };
    const formatValue = (value, seriesIndex) => {
      const index = !!chartConfig?.pivots?.length ? 0 : seriesIndex;
      const formatterConfig = chartConfig?.measures?.[index]?.formatter;
      if (!formatterConfig) return value;
      return formatCell(formatterConfig, value);
    };
    config.tooltip = {
      trigger: tooltipTrigger(),
      renderMode: "html",
      confine: true,
      appendToBody: true,
      className: "bi-custom-tooltip",
      borderWidth: 0,
      axisPointer: {
        type: "shadow",
        shadowStyle: {
          color: getThemeProp("palette.shadowColor"),
        },
        lineStyle: {
          color: getThemeProp("palette.axisDomainColor"),
        },
      },
      formatter: (data) => {
        const list: any[] = [];
        let title = "";
        if (data.seriesType == "pie") {
          list.push({
            type: "pie",
            index: 0,
            name: data.name,
            percent: data.percent,
            value: data.value,
            color: data.color,
          });
        } else if (data?.seriesType === "radar") {
          const indicators = config?.radar?.indicator || [];
          const values = Array.isArray(data.data?.value) ? data.data.value : [];
          values.forEach((val, idx) => {
            list.push({
              type: "radar",
              index: data.seriesIndex,
              name: indicators[idx]?.name,
              value: val,
              color: data.color,
            });
          });
          title = `<div class="bi-custom-tooltip-title">${
            data.name || data.seriesName || ""
          }</div>`;
        } else if (Array.isArray(data) && data.length) {
          data = data.slice(0, config.series.length);
          data.forEach((item) => {
            list.push({
              index: item.seriesIndex,
              type: item.seriesType,
              name: item.seriesName,
              value: Array.isArray(item.value) ? item.value[item.value.length - 1] : item.value,
              color: item.color,
              formatter:
                (componentType === "KuiVeHistogram" && preset === "percentStack") ||
                (componentType === "KuiVeLine" && preset === "percentStackArea") ||
                (componentType === "KuiVeBar" && preset === "percentStack")
                  ? (val) => {
                      return `${(val * 100).toFixed(2)}%`;
                    }
                  : null,
            });
          });
          title = `<div class="bi-custom-tooltip-title">${data[0].axisValueLabel}</div>`;
        } else {
          // fix for wordCloud / heatmap / sankey
          const name = ["wordCloud", "heatmap", "sankey"].includes(data.seriesType)
            ? data.name || data.seriesName
            : data.seriesName || data.name;
          list.push({
            index: data.seriesIndex,
            type: data.seriesType,
            name: name,
            value: Array.isArray(data.value) ? data.value[data.value.length - 1] : data.value,
            color: data.color,
          });
        }
        const htmlArr = list.map((item) => {
          const value = item.formatter
            ? item.formatter(item.value)
            : formatValue(item.value, item.index);
          return [
            '<div class="bi-custom-tooltip-item">',
            `<span class="bi-custom-tooltip-item-marker ${item.type}" style="background: ${item.color}"></span>`,
            `<span class="bi-custom-tooltip-item-name">${item.name}</span>`,
            item.type === "pie" &&
              `<span class="bi-custom-tooltip-item-percent">${item.percent}%</span>`,
            `<span class="bi-custom-tooltip-item-value">${value}</span>`,
            "</div>",
          ]
            .filter(Boolean)
            .join("");
        });
        return `<div>${title}${htmlArr.join("")}</div>`;
      },
    };
  }

  function initDataZoom(config, componentType, chartConfig) {
    if (
      // 不支持dataZoom的图表
      !builtInConfig.dataZoom.has(componentType) ||
      // 没有配置dataZoom的图表
      !chartConfig.showDataZoom ||
      chartConfig.showDataZoom === "N" ||
      // 数据量不满足自动dataZoom的图表
      (chartConfig.showDataZoom === "A" && chartConfig.limit <= AUTO_DATA_ZOOM_LIMIT)
    ) {
      delete config.dataZoom;
      return;
    }
    const key = builtInConfig.vertical.has(componentType) ? "yAxisIndex" : "xAxisIndex";
    config.dataZoom = [
      {
        type: "slider",
        show: true,
        [key]: [0],
        start: 1,
        end: 20,
        orient: "horizontal",
      },
    ];
  }

  const setKuiVePie = (config, { componentType, width, height, chartConfig }) => {
    const { bestRadius: outerRadius, x, y } = getGridMeta(config, width, height);

    // 设置pie的内径外径
    const innerRadius = componentType === "KuiVeRing" ? outerRadius - 20 : 0;
    config.series[0].radius = [innerRadius, outerRadius];

    // 结合图例位置，设置圆心坐标
    let pos: [any, any] = ["50%", "50%"];
    if (!config.legend?.show) {
      pos = ["50%", "50%"];
    } else if (config.legend?.orient === "horizontal") {
      pos = ["50%", y];
    } else if (config.legend?.orient === "vertical") {
      pos = [x, "50%"];
    }
    config.series[0].center = pos;

    // 设置引导线
    config.series[0].labelLine = {
      smooth: true,
      length: 5,
      length2: 10,
    };

    set(config.series[0], "label.color", getThemeProp("palette.axisLabelFontColor"));
    // // 设置label.formatter
    // let formatter = "{b}";
    // if (componentOptions.labelFormatterConfig?.length) {
    //   if (componentOptions.labelFormatterConfig.includes(`{c}`)) {
    //     formatter += ` {c}`;
    //   }
    //   if (componentOptions.labelFormatterConfig.includes(`{d}`)) {
    //     formatter += ` ({d}%)`;
    //   }
    // }
    // set(config.series[0], "label.formatter", formatter);
    // 环形图中间文字
    if (componentType === "KuiVeRing" && chartConfig?.series?.ringCenterText) {
      // https://github.com/apache/echarts/issues/11889
      set(config, "graphic.elements", [
        {
          type: "group",
          left: config.series[0].center[0],
          top: config.series[0].center[1],
          bounding: "raw", // Notice that this prop is necessary.
          children: [
            {
              type: "text",
              style: {
                text: chartConfig.series.ringCenterText,
                fontSize: 12,
                textVerticalAlign: "middle",
                textAlign: "center",
                ...(chartConfig.series?.ringCenterTextStyle || {}),
                fill:
                  chartConfig.series?.ringCenterTextStyle?.color ||
                  getThemeProp("palette.primaryFontColor"),
              },
            },
          ],
        },
      ]);
    }
  };

  const setKuiVeRadar = (config, { componentType, width, height, chartConfig }) => {
    // TODO：偏下一点，避免默认情况下遮挡图例
    set(config, "radar.center", ["50%", "55%"]);
  };

  // 设置地图样式
  const setKuiVeMap = (config, chartConfig) => {
    // 地图隐藏图例
    set(config, "legend.show", false);
    if (!["map", "map3D"].includes(config.series?.[0]?.type)) {
      return;
    }
    const data = config.series[0].data || [];
    const min = Math.min(...data.map((i) => i.value));
    const max = Math.max(...data.map((i) => i.value));
    config.series[0] = {
      ...config.series[0],
      zoom: 1.2,
      showLegendSymbol: false,
      label: {
        show: false,
        textStyle: {
          color: getThemeProp("palette.primaryFontColor"),
        },
      },
      itemStyle: {
        color: getThemeProp("palette.mapAreaColor"),
        areaColor: getThemeProp("palette.mapAreaColor"),
        borderColor: getThemeProp("palette.mapBorderColor"),
        opacity: 1,
        borderWidth: 1,
      },
      emphasis: {
        itemStyle: {
          color: getThemeProp("palette.mapHighlightAreaColor"),
          areaColor: getThemeProp("palette.mapHighlightAreaColor"),
        },
        label: {
          color: getThemeProp("palette.primaryFontColor"),
        },
      },
      viewControl: {
        distance: chartConfig.viewControl?.distance ?? 120,
        alpha: chartConfig.viewControl?.alpha ?? 40,
      },
      roam: true,
      nameMap: chartConfig?.series?.nameMap || {},
    };
    // fix：数据返回多个series时，地图颜色映射不正确
    config.series = [config.series[0]];
    config.visualMap = {
      show: !!chartConfig.series?.showVisualMap,
      // fix：当只有一条数据时，整个地图的颜色都被填充。
      // 这是因为 visualMap 配置中的 min 和 max 都设置为相同的值，导致所有地区的颜色都映射到相同的颜色范围，从而使地图的所有区域颜色一致。
      // 因此在值一样时额外判断
      min: min === max && min > 0 ? 0 : min,
      max: min === max && max < 0 ? 0 : max,
      text: ["High", "Low"],
      realtime: false,
      calculable: true,
      inRange: {
        color: getThemeProp("colors"),
      },
    };
  };

  const afterConfig = (config: EChartsOption, options: any = {}) => {
    const { width, height, componentType, preset, chartConfig, isMini, color } = options || {};
    try {
      // 移除标题
      delete config.title;
      if (isMini) {
        set(config, "legend.show", false);
        forEach(config.xAxis, (v) => {
          v.show = false;
        });
        forEach(config.yAxis, (v) => {
          v.show = false;
        });
        config.grid = {
          left: 0,
          right: 0,
          top: 0,
          bottom: 0,
          containLabel: false,
        };
        set(config, "axisPointer", {
          show: true,
          label: {
            padding: [2, 4, 2, 4],
            backgroundColor: getThemeProp("palette.primaryFontColor"),
            color: getThemeProp("palette.backgroundColor"),
          },
        });
        set(config, "tooltip", {
          showContent: false,
          trigger: "axis",
          axisPointer: {
            axis: "y",
            type: "line",
          },
        });
      }
      config.textStyle = { color: getThemeProp("palette.primaryFontColor") };
      config.color = color ? [color] : getThemeProp("colors");
      // 图例配置
      initLegend(config, componentType, chartConfig);
      // 坐标轴配置
      initAxis(config, componentType, chartConfig);

      if (!isMini) {
        // Grid配置
        initGrid(config, componentType, chartConfig);
        // Tooltip配置
        initTooltip(config, componentType, chartConfig, preset);
        // dataZoom配置
        initDataZoom(config, componentType, chartConfig);
      }
      // 饼图调整
      if (config?.series?.[0]?.type === "pie") {
        setKuiVePie(config, {
          componentType: componentType,
          width: width,
          height: height,
          chartConfig,
        });
      }
      // 雷达图调整
      if (config?.series?.[0]?.type === "radar") {
        setKuiVeRadar(config, {
          componentType: componentType,
          width: width,
          height: height,
          chartConfig,
        });
      }
      // 设置地图样式
      if (componentType === "KuiVeMap") {
        setKuiVeMap(config, chartConfig);
      }
      // 百分比图调整
      if (componentType === "KuiVeHistogram" && preset === "percentStack") {
        toPercent(config.series || []);
        forEach(config.yAxis, (item) => {
          set(item, "axisLabel.formatter", (val) => {
            return `${val * 100}%`;
          });
        });
      }
      if (componentType === "KuiVeBar" && preset === "percentStack") {
        toPercent(config.series || []);
        forEach(config.xAxis, (item) => {
          set(item, "axisLabel.formatter", (val) => {
            return `${val * 100}%`;
          });
        });
      }
      if (componentType === "KuiVeLine" && preset === "percentStackArea") {
        toPercent(config.series, true);
        forEach(config.yAxis, (item) => {
          set(item, "axisLabel.formatter", (val) => {
            return `${val * 100}%`;
          });
        });
      }
      forEach(config.series || [], (target) => {
        // 考虑混合图
        const t =
          target.type === "line"
            ? chartConfig.seriesLine || chartConfig.series || []
            : chartConfig.series;
        merge(target, t);
      });
      return config;
    } catch (e) {
      console.log(e);
      return config;
    }
  };
  return {
    afterConfig,
  };
}

// px %单位转换为数值
const getPx = (val, relativeVal) => {
  if (typeof val === "number") {
    return val;
  }
  if (typeof val === "string") {
    if (val.indexOf("%") > -1) {
      return (relativeVal / 100) * parseInt(val);
    }
    return parseInt(val);
  }
  return 0;
};

// 获取grid区域渲染宽高
const getGridSize = (width, height, grid) => {
  height -= getPx(grid.top, height);
  height -= getPx(grid.bottom, height);
  width -= getPx(grid.left, width);
  width -= getPx(grid.right, width);
  return {
    width: +width.toFixed(0),
    height: +height.toFixed(0),
  };
};

// 获取grid区域相关信息
const getGridMeta = (config, width, height) => {
  const { height: gridHeight, width: gridWidth } = getGridSize(width, height, config.grid);
  const x = gridWidth / 2 + getPx(config.grid.left, width);
  const y = gridHeight / 2 + getPx(config.grid.top, height);
  const bestRadius = +(Math.min(gridHeight, gridWidth) / 2).toFixed(0) - 25;
  return {
    // canvas宽高
    width,
    height,
    // grid区域宽高
    gridWidth,
    gridHeight,
    // grid中心点x，y坐标
    x,
    y,
    // 最佳半径
    bestRadius,
  };
};

// 根据图例情况，调整grid布局
// orient = horizontal
// 上方中间 = top 0 / left center (默认)
// 下方中间 = bottom 0 / left center
// orient = vertical
// 左边中间 = left 0 / top middle
// 右边中间 = right 0 / top middle
// top至少保留20px，bottom可以为0：坐标轴不会被截断
const setGrid = (config: any) => {
  const { show = true, orient = "horizontal", left, top = 0, right, bottom } = config.legend || {};
  // 不显示图例
  if (!show) {
    return {
      top: 20,
      left: 20,
      right: 20,
      bottom: 0,
    };
  }
  // 图例在下方
  if (orient === "horizontal" && bottom === 0) {
    return {
      top: 20,
      left: 20,
      right: 20,
      bottom: 40,
    };
  }
  // 图例在上方
  if (orient === "horizontal" && top === 0) {
    return {
      top: 40,
      left: 20,
      right: 20,
      bottom: 0,
    };
  }
  // 图例在左侧
  if (orient === "vertical" && left === 0) {
    return {
      top: 20,
      left: 120,
      right: 20,
      bottom: 0,
    };
  }
  // 图例在右侧
  if (orient === "vertical" && right === 0) {
    return {
      top: 20,
      left: 20,
      right: 120,
      bottom: 0,
    };
  }
};

function forEach(target, cb) {
  if (!target) return;
  if (Array.isArray(target)) {
    return target.forEach(cb);
  }
  return cb(target, -1);
}
