import type { IndustryIndicators } from "../../services/indicators";
import { indicatorDefinitions, indicatorStyles } from "./data";

/** 接口返回十进制文本，只加千分位，不转成Number或换算单位。 */
export function formatIndicatorValue(value: string | null | undefined) {
  if (!value || !/^-?\d+(\.\d+)?$/.test(value)) return "--";
  const [integer, fraction] = value.split(".");
  const grouped = integer.replace(/\B(?=(\d{3})+(?!\d))/g, ",");
  return fraction === undefined ? grouped : `${grouped}.${fraction}`;
}

export function industryGroups(data: IndustryIndicators | null) {
  const byCode = new Map((data?.metrics ?? []).map((metric) => [metric.metricCode, metric]));
  return indicatorDefinitions.map((definition) => ({
    ...indicatorStyles.find((style) => style.title === definition.title),
    title: definition.title,
    metrics: definition.metrics.map(({ code, label }) => {
      const metric = byCode.get(code);
      return {
        code,
        label,
        value:
          metric?.resultStatus === "SUCCESS" ? formatIndicatorValue(metric.displayValue) : "--",
        unit: metric?.displayUnit ?? "",
        description: [label, metric?.resultStatus, metric?.errorMessage]
          .filter(Boolean)
          .join(" · "),
      };
    }),
  }));
}
