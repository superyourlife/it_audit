/** @jest-environment node */
import {
  formatIndicatorValue,
  industryGroups,
} from "../src/projects/workbench/views/regulator-workbench/industry-indicators";
import type {
  IndustryIndicators,
  IndustryMetric,
} from "../src/projects/workbench/services/indicators";

const metric = (overrides: Partial<IndustryMetric> = {}): IndustryMetric => ({
  modelMetricId: "m",
  metricCode: "OV_IT_STAFF_RATIO",
  metricName: "后台真实指标名称",
  categoryName: "其他分类",
  displayValue: "7.8",
  displayUnit: "%",
  resultStatus: "SUCCESS",
  errorMessage: null,
  ...overrides,
});
const data = (metrics: IndustryMetric[]): IndustryIndicators => ({
  batchId: "latest",
  generatedAt: null,
  metrics,
});

test("renders only the requested 22 indicators in the supplied group and row order", () => {
  const groups = industryGroups(
    data([
      metric({ metricCode: "OV_SERVER_GC_RATIO", displayValue: "100.0" }),
      metric({ metricCode: "OV_CPU_GC_RATIO", displayValue: "99.0" }),
      metric({ metricCode: "OV_CLOUD_GC_RATIO", displayValue: "88.0" }),
      metric({ metricCode: "1030101_SUM", displayValue: "7280.60" }),
      metric(),
    ]),
  );
  expect(groups.map((group) => group.title)).toEqual([
    "安全治理",
    "关基安全",
    "运行安全",
    "人工智能安全",
    "网络安全",
    "数据安全",
    "供应链安全",
  ]);
  expect(groups.map((group) => group.metrics.length)).toEqual([3, 3, 3, 3, 3, 3, 4]);
  expect(groups[0].metrics[0]).toMatchObject({ label: "IT人员比例", value: "7.8", unit: "%" });
  expect(groups[2].metrics.map((row) => row.label)).toEqual([
    "外购的重要信息系统比例",
    "开展过压力测试的重要信息系统比例",
    "具备同城or异地灾备的重要信息系统比例",
  ]);
  expect(groups[6].metrics.map((row) => row.label)).toEqual([
    "行业重要信息系统开发商数量",
    "数据库产品国产化率",
    "中间件产品国产化率",
    "服务器国产化率",
  ]);
  expect(groups[6].metrics[3].value).toBe("100.0");
  expect(
    groups
      .flatMap((group) => group.metrics)
      .some((row) => ["OV_CPU_GC_RATIO", "OV_CLOUD_GC_RATIO", "1030101_SUM"].includes(row.code)),
  ).toBe(false);
});
test("maps values by code regardless of backend category/name, and keeps absent rows as placeholders", () => {
  const groups = industryGroups(
    data([
      metric({
        metricCode: "OV_SYS_DR_RATIO",
        metricName: "后台不同命名",
        categoryName: "安全治理",
        displayValue: "100.0",
      }),
    ]),
  );
  expect(groups[2].metrics[2]).toMatchObject({
    label: "具备同城or异地灾备的重要信息系统比例",
    value: "100.0",
  });
  expect(groups[0].metrics[0].value).toBe("--");
  expect(groups.flatMap((group) => group.metrics)).toHaveLength(22);
});
test("preserves units and precision, does not display unsuccessful or legacy values", () => {
  const groups = industryGroups(
    data([
      metric({ metricCode: "OV_CORE_DATA_ORG_COUNT", displayValue: "1366.90", displayUnit: null }),
      metric({ metricCode: "OV_CI_SEC_STAFF_RATIO", resultStatus: "EMPTY", displayValue: "99" }),
      metric({
        metricCode: "OV_CI_SEC_INVEST_RATIO",
        resultStatus: "PARTIAL_SUCCESS",
        displayValue: "99",
      }),
      metric({
        metricCode: "OV_CI_ASSESSED_ORG_RATIO",
        resultStatus: "FAILED",
        displayValue: "99",
      }),
      metric({ metricCode: "RGZN_BA_R_T", displayValue: "99" }),
    ]),
  );
  expect(groups[5].metrics[0]).toMatchObject({ value: "1,366.90", unit: "" });
  expect(groups[1].metrics.every((row) => row.value === "--")).toBe(true);
  expect(groups[3].metrics[1].value).toBe("--");
});
test("formats decimal strings without losing large number precision or grouping decimals", () => {
  expect(formatIndicatorValue("123456789012345678901.12500000")).toBe(
    "123,456,789,012,345,678,901.12500000",
  );
  expect(formatIndicatorValue("0.12345678")).toBe("0.12345678");
  expect(formatIndicatorValue("0")).toBe("0");
  expect(formatIndicatorValue("--")).toBe("--");
});
test("empty data retains all requested labels with placeholders instead of dropping cards or rows", () => {
  const groups = industryGroups(null);
  expect(groups).toHaveLength(7);
  expect(groups.flatMap((group) => group.metrics)).toHaveLength(22);
  expect(
    groups.flatMap((group) => group.metrics).every((row) => row.value === "--" && row.unit === ""),
  ).toBe(true);
});
