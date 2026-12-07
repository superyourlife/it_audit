import type { AssetChartEmits, AssetChartProps } from "../types";
import { stackGroups } from "../utils/statistics";
import { shortProvince } from "./map";

interface ChartClick {
  componentType?: string;
  value?: unknown;
  seriesName?: string;
  seriesIndex?: number;
  name?: string;
}

export function chartSelection(
  props: AssetChartProps,
  event: ChartClick,
): AssetChartEmits["select"] | undefined {
  if (
    props.chartTheme === "data" &&
    event.componentType === "yAxis" &&
    typeof event.value === "string"
  ) {
    return [props.series, event.value];
  }
  // 对比年度图形仅提供上下文，不筛选当前年度列表。
  const joint = ["COUNT_STACK", "DATA_STACK"].includes(props.series.kind);
  if (!joint && props.compareYear && event.seriesName === props.compareYear) return;
  if (
    joint &&
    props.comparison &&
    (event.seriesIndex ?? 0) >= stackGroups(props.series, props.comparison).length
  )
    return;
  if (!event.name) return;
  return [
    props.series,
    props.series.kind.startsWith("MAP") ? shortProvince(event.name) : event.name,
    joint ? event.seriesName : undefined,
  ];
}
