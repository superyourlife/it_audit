import { readFileSync } from "node:fs";
import { resolve } from "node:path";
import { validateModelConfiguration } from "../src/projects/audit/views/technology-risk-management/model-management/model-validation";
import type { TechRiskModelDraft } from "../src/projects/audit/views/technology-risk-management/model-management/types";

describe("model configuration validation", () => {
  function validDraft(): TechRiskModelDraft {
    return {
      modelId: "model-1",
      modelName: "测试模型",
      modelCode: "MODEL_1",
      domainId: "domain-1",
      versionNo: "v1.0",
      timeStrategyId: "strategy-1",
      summaryStrategyIds: ["summary-all"],
      validated: false,
      metrics: [
        {
          metricId: "metric-1",
          metricUsage: 1,
          metricCode: "CALC_METRIC",
          metricName: "运算指标",
          dataType: "NUMBER",
          formulaContent: "ROUND(MISSING_METRIC, 2)",
          weightValue: 10,
          sortNo: 1,
          emptyEnabled: false,
          emptyVeto: false,
          rules: [
            {
              ruleType: "RANGE",
              lowerInclusive: false,
              upperInclusive: false,
              scoreValue: 100,
              vetoFlag: false,
              sortNo: 1,
            },
          ],
        },
      ],
    };
  }

  it("does not validate missing, self, function, or empty formulas of calculated metrics", () => {
    const formulaDraft = validDraft();
    formulaDraft.metrics[0].formulaContent = "ROUND(CALC_METRIC + MISSING_METRIC, 2)";
    const emptyFormulaDraft = validDraft();
    emptyFormulaDraft.metrics[0].dataType = "FORMULA";
    emptyFormulaDraft.metrics[0].formulaContent = "";

    expect(validateModelConfiguration(formulaDraft)).toEqual({
      valid: true,
      errors: [],
      warnings: [],
    });
    expect(validateModelConfiguration(emptyFormulaDraft).valid).toBe(true);
  });

  it("does not validate calculated metric cycles", () => {
    const draft = validDraft();
    draft.metrics[0].formulaContent = "CALC_METRIC_2 + 1";
    draft.metrics.push({
      ...draft.metrics[0],
      metricId: "metric-2",
      metricCode: "CALC_METRIC_2",
      metricName: "运算指标二",
      formulaContent: "CALC_METRIC + 1",
      rules: draft.metrics[0].rules.map((rule) => ({ ...rule })),
    });

    expect(validateModelConfiguration(draft).valid).toBe(true);
  });

  it("accepts a pure statistics draft without scoring configuration", () => {
    const result = validateModelConfiguration({
      ...validDraft(),
      ratingStandardId: undefined,
      totalScore: undefined,
      metrics: [
        {
          metricId: "M1",
          metricUsage: 2,
          metricCode: "STAT",
          metricName: "统计指标",
          dataType: "NUMBER",
          sortNo: 1,
          statAggType: "SUM",
          displayUnit: "家",
          decimalScale: 0,
          statSortNo: 0,
          rules: [],
        } as TechRiskModelDraft["metrics"][number],
      ],
    });
    expect(result).toEqual({ valid: true, errors: [], warnings: [] });
  });

  it("requires a summary strategy when statistics metrics are configured", () => {
    const result = validateModelConfiguration({
      ...validDraft(),
      metrics: [{
        metricId: "M1", metricUsage: 2, metricCode: "STAT", metricName: "统计指标",
        dataType: "NUMBER", statAggType: "SUM", displayUnit: "家", decimalScale: 0,
        statSortNo: 0, rules: [],
      }],
      summaryStrategyIds: [],
    });

    expect(result.errors.map((issue) => issue.code)).toContain("SUMMARY_STRATEGY_REQUIRED");
  });

  it.each(["AVERAGE", "WEIGHTED_AVERAGE"] as const)(
    "accepts %s statistics aggregation",
    (statAggType) => {
      const metric: TechRiskModelDraft["metrics"][number] = {
        metricId: "M1",
        metricUsage: 2,
        metricCode: "AVG",
        metricName: "平均指标",
        dataType: "NUMBER",
        sortNo: 1,
        statAggType,
        displayUnit: "元",
        decimalScale: 2,
        statSortNo: 0,
        rules: [],
      };
      expect(validateModelConfiguration({ ...validDraft(), metrics: [metric] }).valid).toBe(true);
    },
  );

  it.each(["MAX", "MIN", "MEDIAN"] as const)("accepts %s number aggregation", (statAggType) => {
    const metric: TechRiskModelDraft["metrics"][number] = {
      metricId: "M1",
      metricUsage: 2,
      metricCode: "NUMBER",
      metricName: "数值指标",
      dataType: "NUMBER",
      sortNo: 1,
      statAggType,
      displayUnit: "元",
      decimalScale: 4,
      statSortNo: 0,
      rules: [],
    };
    expect(validateModelConfiguration({ ...validDraft(), metrics: [metric] }).valid).toBe(true);
  });

  it.each([
    [{ statAggType: undefined }, "STAT_AGG_REQUIRED"],
    [{ decimalScale: 9 }, "STAT_SCALE_INVALID"],
  ] as const)("rejects invalid statistics configuration: %s", (change, code) => {
    const metric: TechRiskModelDraft["metrics"][number] = {
      metricId: "M1",
      metricUsage: 2,
      metricCode: "STAT",
      metricName: "统计指标",
      dataType: "NUMBER",
      sortNo: 1,
      statAggType: "SUM",
      displayUnit: "家",
      decimalScale: 0,
      statSortNo: 0,
      rules: [],
      ...change,
    };

    expect(
      validateModelConfiguration({ ...validDraft(), metrics: [metric] }).errors.map(
        (issue) => issue.code,
      ),
    ).toContain(code);
  });

  it("allows an empty display unit", () => {
    const metric: TechRiskModelDraft["metrics"][number] = {
      metricId: "M1",
      metricUsage: 2,
      metricCode: "STAT",
      metricName: "统计指标",
      dataType: "NUMBER",
      statAggType: "SUM",
      displayUnit: "",
      decimalScale: 2,
      statSortNo: 0,
      rules: [],
    };

    expect(validateModelConfiguration({ ...validDraft(), metrics: [metric] }).valid).toBe(true);
  });

  it("labels decimal scale and omits the manual statistics order control", () => {
    const editor = readFileSync(
      resolve(
        __dirname,
        "../src/projects/audit/views/technology-risk-management/model-management/components/StatMetricEditor.vue",
      ),
      "utf8",
    );

    expect(editor).toContain("小数位数");
    expect(editor).not.toContain("metric.statSortNo");
  });

  it("continues to reject invalid scoring configuration", () => {
    const draft = validDraft();
    draft.metrics[0].weightValue = 0;

    expect(validateModelConfiguration(draft).errors.map((issue) => issue.code)).toEqual([
      "METRIC_WEIGHT_INVALID",
    ]);
  });

  it.each([
    [false, false, "RULE_GAP"],
    [true, true, "RULE_OVERLAP"],
  ])(
    "rejects equivalent dynamic boundary with inclusions %s/%s",
    (upperInclusive, lowerInclusive, code) => {
      const draft = validDraft();
      draft.metrics[0].rules = [
        {
          ruleType: "RANGE",
          lowerExpression: "0",
          upperExpression: "AVG * 1.50",
          lowerInclusive: true,
          upperInclusive,
          scoreValue: 0,
          vetoFlag: false,
          sortNo: 1,
        },
        {
          ruleType: "RANGE",
          lowerExpression: "avg*1.5",
          lowerInclusive,
          upperInclusive: false,
          scoreValue: 100,
          vetoFlag: false,
          sortNo: 2,
        },
      ];

      const result = validateModelConfiguration(draft);

      expect(
        result.errors.some((issue) => issue.code === code && issue.message.includes("AVG * 1.5")),
      ).toBe(true);
    },
  );

  it("accepts exactly one inclusive side at an equivalent dynamic boundary", () => {
    const draft = validDraft();
    draft.metrics[0].rules = [
      {
        ruleType: "RANGE",
        lowerExpression: "0",
        upperExpression: "AVG * 1.50",
        lowerInclusive: true,
        upperInclusive: false,
        scoreValue: 0,
        vetoFlag: false,
        sortNo: 1,
      },
      {
        ruleType: "RANGE",
        lowerExpression: "avg*1.5",
        lowerInclusive: true,
        upperInclusive: false,
        scoreValue: 100,
        vetoFlag: false,
        sortNo: 2,
      },
    ];

    expect(validateModelConfiguration(draft).valid).toBe(true);
  });

  it("uses explicit controls after right-side type names for collapsing", () => {
    const editor = readFileSync(
      resolve(
        __dirname,
        "../src/projects/audit/views/technology-risk-management/model-management/components/MetricRuleEditor.vue",
      ),
      "utf8",
    );

    expect(editor).toContain('class="group-heading"');
    expect(editor).toContain('class="child-heading"');
    expect(editor).toContain('class="collapse-button group-collapse"');
    expect(editor).toContain('class="collapse-button child-collapse"');
    expect(editor).toContain(':aria-expanded="isGroupOpen(group.name)"');
    expect(editor).toContain(':aria-expanded="isChildOpen(group.name, child.name)"');
    expect(editor).toContain(':aria-controls="groupRegionId(group.name)"');
    expect(editor).toContain(':aria-controls="childRegionId(group.name, child.name)"');
    expect(editor).not.toContain('class="group-title" @click="toggleGroup(group.name)"');
    expect(editor).not.toContain(
      'class="child-title" @click="toggleChild(group.name, child.name)"',
    );
  });
});
