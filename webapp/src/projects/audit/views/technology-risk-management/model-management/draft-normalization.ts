import type { TechRiskModelDraft } from "./types";
import { DEFAULT_SCORE_COLORS, normalizeScoreColor } from "../score-color";

/** Convert database flag representations to the boolean contract used by KOCA controls. */
function flag(value: boolean | "0" | "1" | undefined): boolean {
  return value === true || value === "1";
}

/** Normalize a server draft before it enters reactive editor state. */
export function normalizeDraftForEdit(source: TechRiskModelDraft): TechRiskModelDraft {
  return {
    ...source,
    summaryStrategyIds: [
      ...(source.summaryStrategyIds ||
          source.summaryStrategies?.map((strategy) => strategy.id) ||
          []),
    ],
    metrics: (source.metrics || []).map((metric) => {
      if (metric.metricUsage === 2)
        return {
          ...metric,
          decimalScale: metric.decimalScale ?? 2,
          rules: [],
          weightValue: undefined,
          emptyEnabled: undefined,
          emptyScore: undefined,
          emptyColorValue: undefined,
          emptyVeto: undefined,
        };
      if (metric.metricUsage !== 1) return metric;
      if (metric.scoreMode === "RAW_ONLY")
        return {
          ...metric,
          statAggType: undefined,
          displayUnit: undefined,
          decimalScale: undefined,
          statSortNo: undefined,
          weightValue: undefined,
          emptyEnabled: false,
          emptyScore: undefined,
          emptyColorValue: undefined,
          emptyVeto: false,
          rules: [],
        };
      return {
        ...metric,
        scoreMode: "SCORE",
        statAggType: undefined,
        displayUnit: undefined,
        decimalScale: undefined,
        statSortNo: undefined,
        emptyEnabled: flag(metric.emptyEnabled),
        emptyColorValue: normalizeScoreColor(metric.emptyColorValue) || DEFAULT_SCORE_COLORS[0],
        emptyVeto: flag(metric.emptyVeto),
        rules: (metric.rules || []).map((rule) => ({
          ...rule,
          colorValue: normalizeScoreColor(rule.colorValue) || DEFAULT_SCORE_COLORS[0],
          lowerInclusive: flag(rule.lowerInclusive as boolean | "0" | "1" | undefined),
          upperInclusive: flag(rule.upperInclusive as boolean | "0" | "1" | undefined),
          vetoFlag: flag(rule.vetoFlag as boolean | "0" | "1" | undefined),
        })),
      };
    }),
  };
}

/** Build a save payload whose every flag field is a JSON boolean. */
export function normalizeDraftForSave(source: TechRiskModelDraft): TechRiskModelDraft {
  const normalized = normalizeDraftForEdit(source);
  const saveDraft: TechRiskModelDraft = { ...normalized, summaryStrategies: undefined };
  return {
    ...saveDraft,
    metrics: saveDraft.metrics.map((metric, metricIndex, metrics) => ({
      ...metric,
      sortNo:
          metric.metricUsage === 1
              ? metrics.slice(0, metricIndex + 1).filter((item) => item.metricUsage === 1).length
              : metric.sortNo,
      statSortNo:
          metric.metricUsage === 2
              ? metrics.slice(0, metricIndex + 1).filter((item) => item.metricUsage === 2).length
              : metric.statSortNo,
      rules:
          metric.metricUsage === 1
              ? metric.rules.map((rule, ruleIndex) => ({ ...rule, sortNo: ruleIndex + 1 }))
              : [],
    })),
  };
}
