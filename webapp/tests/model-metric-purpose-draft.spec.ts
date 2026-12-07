import {
  normalizeDraftForEdit,
  normalizeDraftForSave,
} from "../src/projects/audit/views/technology-risk-management/model-management/draft-normalization";
import type { TechRiskModelDraft } from "../src/projects/audit/views/technology-risk-management/model-management/types";

function draft(metrics: TechRiskModelDraft["metrics"]): TechRiskModelDraft {
  return {
    modelId: "model-1",
    modelName: "测试模型",
    modelCode: "MODEL_1",
    domainId: "domain-1",
    versionNo: "v1.0",
    timeStrategyId: "strategy-1",
    validated: false,
    summaryStrategyIds: [],
    metrics,
  };
}

test("按用途保留同一指标的两条草稿记录", () => {
  const source = draft([
    {
      metricId: "M1",
      metricCode: "SCORE",
      metricName: "跑分指标",
      dataType: "NUMBER",
      metricUsage: 1,
      weightValue: 10,
      sortNo: 4,
      emptyEnabled: "1",
      emptyVeto: "0",
      statAggType: "SUM",
      displayUnit: "个",
      decimalScale: 2,
      statSortNo: 6,
      rules: [
        {
          ruleType: "RANGE",
          scoreValue: 80,
          vetoFlag: false,
          sortNo: 8,
        },
      ],
    },
    {
      metricId: "M1",
      metricCode: "STAT",
      metricName: "统计指标",
      dataType: "NUMBER",
      metricUsage: 2,
      weightValue: 99,
      sortNo: 9,
      emptyEnabled: "1",
      emptyVeto: "1",
      statAggType: "RATIO",
      displayUnit: "%",
      decimalScale: 2,
      statSortNo: 7,
      rules: [],
    },
  ]);

  const normalized = normalizeDraftForEdit(source);
  expect(normalized.metrics).toHaveLength(2);
  expect(normalized.metrics[0].rules[0].sortNo).toBe(8);
  expect(normalized.metrics[0].statAggType).toBeUndefined();
  expect(normalized.metrics[1].rules).toEqual([]);
  expect(normalized.metrics[1].weightValue).toBeUndefined();
  expect(normalized.metrics[1].emptyColorValue).toBeUndefined();

  const saved = normalizeDraftForSave(source);
  expect(saved.metrics.map((metric) => [metric.metricId, metric.metricUsage])).toEqual([
    ["M1", 1],
    ["M1", 2],
  ]);
  expect(saved.metrics.map((metric) => metric.sortNo)).toEqual([1, 9]);
  expect(saved.metrics.map((metric) => metric.statSortNo)).toEqual([undefined, 1]);
});

test("统计指标缺少小数位时默认使用 2 位", () => {
  const normalized = normalizeDraftForEdit(
    draft([
      {
        metricId: "M2",
        metricCode: "STAT",
        metricName: "统计指标",
        dataType: "NUMBER",
        metricUsage: 2,
        statAggType: "SUM",
        displayUnit: "",
        rules: [],
      },
    ]),
  );

  expect(normalized.metrics[0].decimalScale).toBe(2);
});
