import {
  FORMULA_FUNCTIONS,
  extractMetricReferences,
  translateMetricCodes,
  validateMetricFormula,
} from "../src/projects/audit/views/technology-risk-management/domain-management/metric-formula";

describe("numeric metric formula", () => {
  const codes = ["1020202", "1020201", "A"];

  it("treats exact numeric candidate codes as metric references", () => {
    expect(extractMetricReferences("1020202 / 1020201 + 10", codes)).toEqual([
      "1020202",
      "1020201",
    ]);
  });

  it("treats numeric-leading codes with underscores as complete metric references", () => {
    const mixedCodes = ["1060302_SUM", "1060101_SUM"];

    expect(extractMetricReferences("1060302_SUM * 100 / 1060101_SUM", mixedCodes)).toEqual([
      "1060302_SUM",
      "1060101_SUM",
    ]);
  });

  it("finds the longest candidate code without matching a contained shorter code", () => {
    expect(extractMetricReferences("1060302_sum", ["1060", "1060302_SUM"])).toEqual([
      "1060302_SUM",
    ]);
  });

  it("translates numeric metric codes without replacing numeric constants", () => {
    expect(
      translateMetricCodes("1020202 / 1020201 + 10", [
        { metricCode: "1020202", metricName: "相关人员人数" },
        { metricCode: "1020201", metricName: "委员总人数" },
      ]),
    ).toBe("相关人员人数 / 委员总人数 + 10");
  });

  it("translates numeric-leading codes with underscores as complete metric references", () => {
    expect(
      translateMetricCodes("1060302_SUM * 100 / 1060101_SUM", [
        { metricCode: "1060302_SUM", metricName: "拥有同城灾备的系统数量" },
        { metricCode: "1060101_SUM", metricName: "重要系统数量" },
      ]),
    ).toBe("拥有同城灾备的系统数量 * 100 / 重要系统数量");
  });

  it("validates self references for numeric metric codes", () => {
    expect(validateMetricFormula("1020202 + 1", codes, "1020202")).toEqual({
      valid: false,
      message: "运算公式不能引用指标自身：1020202",
    });
  });

  it("offers decimal handling functions without treating them as metric references", () => {
    expect(
      FORMULA_FUNCTIONS.filter((item) =>
        ["ROUND", "TRUNC", "CEIL", "FLOOR"].includes(item.name),
      ).map((item) => item.name),
    ).toEqual(["ROUND", "TRUNC", "CEIL", "FLOOR"]);
    expect(extractMetricReferences("TRUNC(A / 3, 2) + CEIL(A) + FLOOR(A)", codes)).toEqual(["A"]);
  });
});
