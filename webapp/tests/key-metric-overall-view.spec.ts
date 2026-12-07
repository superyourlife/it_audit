/** @jest-environment node */

import {
  buildOverallQuery,
  emptyReasonLabel,
  filterByCategory,
  formatResultNumber,
  overallResultView,
  overallRows,
  overallScopeText,
  overallTooltip,
  type OverallRiskMetric,
} from "../src/projects/audit/views/technology-risk-management/key-metric-detail/overall-view";

const metric = (patch: Partial<OverallRiskMetric>): OverallRiskMetric => ({
  modelMetricId: "M",
  metricName: "指标",
  resultStatus: "SUCCESS",
  ...patch,
});

describe("overall risk view", () => {
  test("drops empty filters and never sends the metric category", () => {
    expect(buildOverallQuery("B1", { regionCode: "SH", institutionTypeId: "" })).toEqual({
      batchId: "B1",
      regionCode: "SH",
      institutionTypeId: undefined,
      runObjectId: undefined,
    });
  });

  test("filters rows by category and marks where each category starts", () => {
    const metrics = [
      metric({ modelMetricId: "A", categoryName: "安全治理" }),
      metric({ modelMetricId: "B", categoryName: "安全治理" }),
      metric({ modelMetricId: "C", categoryName: "数据安全" }),
    ];
    expect(filterByCategory(metrics, "数据安全").map((item) => item.modelMetricId)).toEqual(["C"]);
    expect(overallRows(metrics).map((item) => item.categoryStart)).toEqual([true, false, true]);
  });

  test("keeps one decimal for percentages and drops trailing zeros for counts", () => {
    expect(formatResultNumber(25, 1, "%")).toBe("25.0");
    expect(formatResultNumber("16.78", 1, "%")).toBe("16.8");
    expect(formatResultNumber(2418, 2, "家")).toBe("2,418");
    expect(formatResultNumber(null, 1, "%")).toBeUndefined();
  });

  test("shows value with unit, dash for empty scope or zero denominator, red text for failures", () => {
    expect(overallResultView(metric({ resultValue: 17.25, displayUnit: "%", decimalScale: 1 }), "MULTI"))
        .toEqual({ kind: "value", value: "17.3", unit: "%" });
    expect(overallResultView(metric({ resultStatus: "EMPTY" }), "MULTI")).toEqual({
      kind: "missing",
      text: "—",
      failed: false,
    });
    expect(overallResultView(metric({ resultValue: null, errorMessage: "分母为0" }), "MULTI").kind)
        .toBe("missing");
    expect(overallResultView(metric({ resultStatus: "FAILED" }), "MULTI")).toEqual({
      kind: "missing",
      text: "取数失败",
      failed: true,
    });
  });

  test("single institution shows yes / no and its own empty reason", () => {
    expect(overallResultView(metric({ flagValue: "是", resultValue: 1 }), "SINGLE")).toEqual({
      kind: "flag",
      text: "是",
      yes: true,
    });
    expect(
        overallResultView(metric({ resultStatus: "EMPTY", errorMessage: "非关基机构，不适用" }), "SINGLE"),
    ).toEqual({ kind: "missing", text: "不适用", failed: false });
    expect(emptyReasonLabel("没有重要及核心数据，不涉及")).toBe("不涉及");
    expect(emptyReasonLabel("没有最新有效年报，未填报")).toBe("未填报");
    expect(emptyReasonLabel(undefined)).toBe("—");
  });

  test("tooltip lists ratio parts, samples, reason, calculation and compliance", () => {
    const content = overallTooltip(
        metric({
          aggregationType: "RATIO",
          numeratorValue: 138,
          denominatorValue: 800,
          validCount: 3,
          emptyCount: 1,
          resultStatus: "PARTIAL_SUCCESS",
          errorMessage: "部分机构统计失败，结果仅汇总成功机构",
          calcDesc: " ∑分子 ÷ ∑分母 ",
          complianceRequirement: "",
        }),
        "MULTI",
    );
    expect(content.lines.map((line) => line.label)).toEqual([
      "分子合计",
      "分母合计",
      "有效样本",
      "空值 / 不适用 / 未填报",
    ]);
    expect(content.reason).toBe("部分机构统计失败，结果仅汇总成功机构");
    expect(content.calcDesc).toBe("∑分子 ÷ ∑分母");
    expect(content.compliance).toBeUndefined();
    expect(overallTooltip(metric({ validCount: 1 }), "SINGLE").lines).toEqual([]);
  });

  test("scope text combines institution type and region, or names the selected institution", () => {
    const regions = [{ id: "SH", name: "上海证监局" }];
    expect(overallScopeText({ mode: "MULTI", regions, regionCode: "SH" }, "证券公司")).toBe(
        "证券公司 / 上海证监局",
    );
    expect(overallScopeText({ mode: "MULTI", regions }, undefined)).toBe("全部机构");
    expect(
        overallScopeText(
            { mode: "SINGLE", regions, selectedObject: { runObjectId: "R1", objectName: "甲证券" } },
            undefined,
        ),
    ).toBe("甲证券");
  });
});
