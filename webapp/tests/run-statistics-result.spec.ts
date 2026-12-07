import {
  formatStatisticValue,
  groupStatisticOrganizations,
} from "../src/projects/audit/views/technology-risk-management/model-management/statistics-result";

describe("run statistics result", () => {
  it("formats precision, unit, failed and zero-denominator values", () => {
    expect(
      formatStatisticValue({ resultValue: 1000, decimalScale: 0, resultStatus: "SUCCESS" }),
    ).toBe("1,000");
    expect(
      formatStatisticValue({ resultValue: 1234.56, decimalScale: 2, resultStatus: "SUCCESS" }),
    ).toBe("1,234.56");
    expect(
      formatStatisticValue({
        resultValue: 12.345,
        decimalScale: 2,
        displayUnit: "万元",
        resultStatus: "SUCCESS",
      }),
    ).toBe("12.35 万元");
    expect(
      formatStatisticValue({ resultValue: 12.345, displayUnit: "", resultStatus: "SUCCESS" }),
    ).toBe("12.35");
    expect(
      formatStatisticValue({
        resultValue: 0,
        decimalScale: 0,
        displayUnit: "家",
        resultStatus: "SUCCESS",
      }),
    ).toBe("0 家");
    expect(
      formatStatisticValue({
        denominatorValue: 0,
        decimalScale: 2,
        displayUnit: "%",
        resultStatus: "SUCCESS",
      }),
    ).toBe("--");
    expect(
      formatStatisticValue({ resultValue: 12, decimalScale: 0, resultStatus: "PARTIAL_SUCCESS" }),
    ).toBe("12");
    expect(formatStatisticValue({ resultStatus: "FAILED" })).toBe("--");
  });

  it("groups flat drill-down cells without mixing organizations", () => {
    const rows = groupStatisticOrganizations([
      {
        objectCode: "ORG-1",
        objectName: "机构一",
        metricCode: "M1",
        metricName: "人数",
        resultValue: 10,
        resultStatus: "SUCCESS",
      },
      {
        objectCode: "ORG-1",
        objectName: "机构一",
        metricCode: "M2",
        metricName: "数量",
        resultValue: 2,
        resultStatus: "SUCCESS",
      },
      {
        objectCode: "ORG-2",
        objectName: "机构二",
        metricCode: "M1",
        metricName: "人数",
        resultValue: 20,
        resultStatus: "SUCCESS",
      },
    ]);

    expect(rows).toHaveLength(2);
    expect(rows[0].metrics).toHaveLength(2);
    expect(rows[1].objectCode).toBe("ORG-2");
  });

});
