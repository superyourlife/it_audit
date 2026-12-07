/** @jest-environment node */

import {
  binRanges,
  buildDetailQuery,
  formatNumber,
  institutionTypeOptions,
  keepSelectedInstitution,
  resultView,
  metricGroups,
  tooltipContent,
  type DetailMetric,
} from "../src/projects/audit/views/technology-risk-management/institution-risk/detail-view";

const metric = (patch: Partial<DetailMetric>): DetailMetric => ({
  modelMetricId: "M",
  metricName: "指标",
  ...patch,
});

describe("institution risk detail view", () => {
  test("single minimum uses a plain value and keeps permanent retention and frequency labels", () => {
    const base = { currentStatus: "VALID" as const, displayUnit: "月" };
    for (const [singleValue, text] of [["0", "0 月"], ["永久留存", "永久留存"], ["每周", "每周"]]) {
      expect(resultView(metric({ ...base, singleValue }), "SINGLE")).toEqual({ kind: "single", text });
    }
  });

  test.each(["", "  "])("empty minimum preserves the institution result", (singleValue) => {
    const numeric = metric({ currentStatus: "VALID", singleValue, currentValue: "0", percentile: 25 });
    expect(resultView(numeric, "SINGLE")).toEqual({ kind: "percentile", current: "0", percentile: 25 });
    expect(tooltipContent(numeric, "SINGLE").note).toContain("百分位");
    const binary = metric({ currentStatus: "VALID", singleValue, resultType: "BOOLEAN", currentValue: "否" });
    expect(resultView(binary, "SINGLE")).toMatchObject({ kind: "binary", current: "否" });
  });

  test("drops empty filters from the query", () => {
    expect(buildDetailQuery("B1", { metricCategory: "", regionCode: "SH" })).toEqual({
      batchId: "B1",
      metricCategory: undefined,
      institutionTypeId: undefined,
      regionCode: "SH",
      runObjectId: undefined,
    });
  });

  test("indents institution type options by tree depth", () => {
    const options = institutionTypeOptions([
      { id: "A", name: "证券公司" },
      { id: "B", name: "综合类", parentId: "A" },
    ]);
    expect(options.map((option) => option.label)).toEqual(["证券公司", "　综合类"]);
  });

  test("clears the selected institution when it leaves the current scope", () => {
    expect(keepSelectedInstitution("R1", [{ runObjectId: "R2", objectName: "x" }])).toBe("");
    expect(keepSelectedInstitution("R2", [{ runObjectId: "R2", objectName: "x" }])).toBe("R2");
  });

  test("formats numbers with at most two decimals and the display unit", () => {
    expect(formatNumber("12.345", "%")).toBe("12.35%");
    expect(formatNumber(1234.5, "次")).toBe("1,234.5 次");
    expect(formatNumber(undefined)).toBe("—");
  });

  test("single institution numbers show the value and industry percentile", () => {
    expect(
      resultView(
        metric({ currentStatus: "VALID", currentValue: "30", percentile: "62.5", displayUnit: "%" }),
        "SINGLE",
      ),
    ).toEqual({ kind: "percentile", current: "30%", percentile: 62.5 });
    expect(resultView(metric({ currentStatus: "FAILED" }), "SINGLE")).toEqual({
      kind: "missing",
      text: "取数失败",
    });
  });

  test("multi institution numbers map five statistics onto the bar", () => {
    const view = resultView(
      metric({ validCount: 4, min: 10, q1: 17.5, median: 25, q3: 32.5, max: 40 }),
      "MULTI",
    );
    expect(view.kind).toBe("distribution");
    if (view.kind === "distribution") expect(view.points).toEqual([0, 250, 500, 750, 1000]);
    const same = resultView(metric({ validCount: 2, min: 5, q1: 5, median: 5, q3: 5, max: 5 }), "MULTI");
    if (same.kind === "distribution") expect(same.equal).toBe(true);
  });

  test("binary shares are hidden when the server omits industry counts", () => {
    const binary = resultView(
      metric({ resultType: "BOOLEAN", validCount: 4, yesCount: 3, noCount: 1 }),
      "MULTI",
    );
    expect(binary.kind === "binary" && binary.yesPercent).toBe(75);
    const own = resultView(
      metric({ resultType: "BOOLEAN", currentStatus: "VALID", currentValue: "是" }),
      "SINGLE",
    );
    expect(own.kind === "binary" && own.hasShare).toBe(false);
  });

  test("enum counts keep server order and compute shares", () => {
    const view = resultView(
      metric({ resultType: "ENUM", validCount: 2, enumCounts: { 每日: 3, 每周: 1 } }),
      "MULTI",
    );
    expect(view.kind === "enum" && view.entries.map((entry) => entry.percent)).toEqual([75, 25]);
  });

  test("binned metrics describe left-closed ranges in the tooltip", () => {
    expect(binRanges([1, 2, 3, 4, 5], "月")).toEqual([
      "[1, 2) 月",
      "[2, 3) 月",
      "[3, 4) 月",
      "[4, 5] 月",
    ]);
    const tip = tooltipContent(
      metric({
        resultType: "NUMBER_BINNED",
        validCount: 8,
        min: 1,
        q1: 2,
        median: 3,
        q3: 4,
        max: 5,
        binCounts: [2, 2, 2, 2],
        emptyCount: 1,
      }),
      "MULTI",
    );
    expect(tip.subtitle).toBe("当前范围参照 · 8 家有效样本");
    expect(tip.lines).toHaveLength(5);
    expect(tip.compliance).toBeUndefined();
  });

  test("groups by both categories and preserves batch order within each group", () => {
    const groups = metricGroups([
      metric({ parentCategoryName: "A", categoryName: "X", metricName: "第一项" }),
      metric({ parentCategoryName: "B", categoryName: "X" }),
      metric({ parentCategoryName: "A", categoryName: "Y" }),
      metric({ parentCategoryName: "A", categoryName: "X", metricName: "第四项" }),
    ], "MULTI");
    expect(groups.map((group) => group.title)).toEqual(["A / X", "B / X", "A / Y"]);
    expect(groups[0].metrics.map((row) => row.metricName)).toEqual(["第一项", "第四项"]);
  });
});
