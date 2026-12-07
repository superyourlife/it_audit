/** @jest-environment node */
import { overallResultView, type OverallRiskMetric } from "../src/projects/audit/views/technology-risk-management/key-metric-detail/overall-view";

describe("关基保护评估比例", () => {
  const metric: OverallRiskMetric = {
    modelMetricId: "CI",
    metricCode: "OV_CI_ASSESSED_ORG_RATIO",
    metricName: "通过关基保护评估的机构比例",
    resultStatus: "EMPTY",
    displayUnit: "%",
    decimalScale: 1,
  };

  test("没有有效分母时单机构和多机构均显示横线", () => {
    for (const mode of ["SINGLE", "MULTI"] as const) {
      expect(overallResultView({ ...metric, errorMessage: "非关基机构，不适用" }, mode))
        .toEqual({ kind: "missing", text: "—", failed: false });
    }
  });

  test("其他指标仍显示本机构空值原因", () => {
    expect(overallResultView({ ...metric, metricCode: "OV_CI_SEC_STAFF_RATIO", errorMessage: "非关基机构，不适用" }, "SINGLE"))
      .toEqual({ kind: "missing", text: "不适用", failed: false });
  });
});
