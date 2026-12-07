/** @jest-environment node */

import { normalizeDraftForSave } from "../src/projects/audit/views/technology-risk-management/model-management/draft-normalization";
import { validateModelConfiguration } from "../src/projects/audit/views/technology-risk-management/model-management/model-validation";
import type {
  TechRiskModelDraft,
  TechRiskModelMetricDraft,
} from "../src/projects/audit/views/technology-risk-management/model-management/types";

describe("model metric score mode", () => {
  function rawOnlyMetric(): TechRiskModelMetricDraft {
    return {
      metricId: "metric-raw",
      metricUsage: 1,
      scoreMode: "RAW_ONLY",
      metricCode: "1030101",
      metricName: "信息技术投入",
      dataType: "NUMBER",
      weightValue: 10,
      emptyEnabled: true,
      emptyScore: 0,
      emptyVeto: false,
      rules: [
        { ruleType: "RANGE", lowerValue: 0, upperValue: 5, scoreValue: 0, vetoFlag: false, sortNo: 1 },
      ],
    };
  }

  function draft(metrics: TechRiskModelMetricDraft[]): TechRiskModelDraft {
    return {
      modelId: "model-1",
      modelName: "机构风险详情",
      modelCode: "MODEL_1",
      domainId: "domain-1",
      versionNo: "v1.0",
      timeStrategyId: "strategy-1",
      validated: false,
      metrics,
    } as TechRiskModelDraft;
  }

  test("raw-only metrics skip weight and rule validation", () => {
    const metric = { ...rawOnlyMetric(), weightValue: undefined, rules: [] };
    const result = validateModelConfiguration(draft([metric]));
    expect(result.errors.filter((issue) => issue.target === "metric:metric-raw")).toEqual([]);
  });

  test("scoring metrics still require a positive weight and rules", () => {
    const metric = { ...rawOnlyMetric(), scoreMode: "SCORE" as const, weightValue: 0, rules: [] };
    const codes = validateModelConfiguration(draft([metric])).errors.map((issue) => issue.code);
    expect(codes).toContain("METRIC_WEIGHT_INVALID");
    expect(codes).toContain("RULE_REQUIRED");
  });

  test("saving a raw-only metric drops weight, empty-value scoring and rules", () => {
    const [saved] = normalizeDraftForSave(draft([rawOnlyMetric()])).metrics;
    expect(saved.scoreMode).toBe("RAW_ONLY");
    expect(saved.weightValue).toBeUndefined();
    expect(saved.emptyEnabled).toBe(false);
    expect(saved.rules).toEqual([]);
  });

  test("metrics without a score mode are saved as scoring metrics", () => {
    const metric = { ...rawOnlyMetric(), scoreMode: undefined };
    const [saved] = normalizeDraftForSave(draft([metric])).metrics;
    expect(saved.scoreMode).toBe("SCORE");
    expect(saved.weightValue).toBe(10);
  });
});
