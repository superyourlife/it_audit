import type { EChartsOption } from "echarts";
import type { AssetChartProps } from "../types";
import { aiChartOption, aiChartVariant } from "./ai";
import { auditChartOption } from "./audit";
import { changeChartOption, changeChartVariant } from "./change";
import { dataChartOption, dataChartVariant } from "./data";
import { chartVariant, dashboardChartOption } from "./default";
import { mapChartOption } from "./map";

export function assetChartVariant(props: AssetChartProps): string {
  switch (props.chartTheme) {
    case "ai":
      return aiChartVariant(props.series);
    case "data":
      return dataChartVariant(props.series);
    case "change":
      return changeChartVariant(props.series);
    default:
      return chartVariant(props.series);
  }
}

export function assetChartOption(props: AssetChartProps): EChartsOption {
  if (props.series.kind.startsWith("MAP")) return mapChartOption(props);
  switch (props.chartTheme) {
    case "ai":
      return aiChartOption(props.series, props.year);
    case "data":
      return dataChartOption(props.series, props.comparison, props.year, props.compareYear);
    case "audit":
      return auditChartOption(props.series, props.year);
    case "change":
      return changeChartOption(props.series, props.year);
    default:
      return dashboardChartOption(
        props.series,
        props.comparison,
        props.year,
        props.compareYear,
        props.chartTheme,
      );
  }
}
