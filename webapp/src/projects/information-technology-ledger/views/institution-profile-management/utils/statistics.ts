import type { AssetSeries } from "../types";

export const seriesTotal = (series?: AssetSeries) =>
  (series?.data || []).reduce((sum, item) => sum + Number(item.value || 0), 0);
export const stackGroups = (series: AssetSeries, comparison?: AssetSeries) => [
  ...new Set([...series.data, ...(comparison?.data || [])].map((item) => item.group || "未填报")),
];

export const positiveCount = (series: AssetSeries) =>
  series.data
    .filter((item) => ["是", "有", "已开展", "开展"].includes(item.name))
    .reduce((sum, item) => sum + Number(item.value), 0);
