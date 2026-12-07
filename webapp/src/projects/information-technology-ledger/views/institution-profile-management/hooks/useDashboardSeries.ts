import type { AssetChartProps, AssetDashboardProps, AssetSeries } from "../types";

type DashboardSeriesProps = Pick<
  AssetDashboardProps,
  "statistics" | "comparison" | "year" | "compareYear"
>;

export function useDashboardSeries(props: DashboardSeriesProps) {
  const find = (code: string) => props.statistics.series.find((series) => series.code === code);
  const previous = (code: string) =>
    props.comparison?.series.find((series) => series.code === code);
  const chartProps = (series: AssetSeries): AssetChartProps => ({
    series,
    comparison: previous(series.code),
    year: props.year,
    compareYear: props.compareYear,
  });
  return { find, previous, chartProps };
}
