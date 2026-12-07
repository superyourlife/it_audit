import type { AssetFilter, AssetFilterDefinition, AssetSeries } from "../types";
import { textFilterCodes } from "../config";

export function mergeAssetFilters(applied: AssetFilter[], drill: AssetFilter[]): AssetFilter[] {
  const merged = new Map(applied.map((filter) => [filter.code, filter]));
  drill.forEach((filter) => merged.set(filter.code, filter));
  return [...merged.values()];
}

export function draftFilters(
  draft: Record<string, string>,
  definitions: Record<string, AssetFilterDefinition> = {},
): AssetFilter[] {
  return Object.entries(draft)
    .filter(([, value]) => value?.trim())
    .map(([code, value]) => ({
      code,
      value: value.trim(),
      match:
        definitions[code] && definitions[code].kind !== "TEXT"
          ? "OPTION"
          : textFilterCodes.has(code) || definitions[code]?.kind === "TEXT"
            ? "LIKE"
            : "EQUAL",
    }));
}

export function chartFilter(series: AssetSeries, name: string): AssetFilter | null {
  if (["MAP", "MAP_SUM", "SUM_FIELDS"].includes(series.kind)) return null;
  if (name === "来源待匹配") return null;
  if (["1060603", "DRILL_COUNT"].includes(series.code) && series.kind !== "POSITIVE")
    return { code: series.code, value: name, match: "COUNT_BUCKET" };
  const match: AssetFilter["match"] = [
    "HALF_YEAR",
    "TRADING",
    "ASSESSMENT_YEAR",
    "AUDIT_TYPE",
    "EXPORT_ASSESSMENT",
    "RECOVERY",
  ].includes(series.kind)
    ? (series.kind as AssetFilter["match"])
    : series.kind === "POSITIVE"
      ? "GT_ZERO"
      : series.kind === "STORAGE_SUM"
        ? "STORAGE_LOCATION"
        : name === "未填报"
          ? "MISSING"
          : series.code === "1080105"
            ? "TAMPER_STATE"
            : "EQUAL";
  return { code: series.code, value: name, match };
}

export function chartDrillFilters(
  series: AssetSeries,
  name: string,
  secondary?: string,
): AssetFilter[] {
  const filter = chartFilter(series, name);
  if (!filter) return [];
  if (series.code === "1060603" && filter.match === "COUNT_BUCKET")
    return [filter, { code: "1060601", value: "是", match: "EQUAL" }];
  const secondaryCode =
    series.kind === "COUNT_STACK" ? "1010104" : series.kind === "DATA_STACK" ? "1100203" : "";
  return secondaryCode && secondary
    ? [
        filter,
        {
          code: secondaryCode,
          value: secondary,
          match: secondary === "未填报" ? "MISSING" : "EQUAL",
        },
      ]
    : [filter];
}
