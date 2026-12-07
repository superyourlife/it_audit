import { readFileSync } from "node:fs";
import { resolve } from "node:path";

import {
  buildMetricDataTestRows,
  buildMetricImpactMessage,
  canRunMetricDataTest,
  buildMetricPurposeViews,
  mergeMetricDataTestResults,
  metricStatus,
} from "../src/projects/audit/views/technology-risk-management/domain-management/metric-verification-view";
import {
  buildMetricCandidateQuery,
  buildMetricPageQuery,
  isMetricRevisionConflict,
} from "../src/projects/audit/views/technology-risk-management/domain-management/metric-management-view";

describe("metric verification view", () => {
  it("renders pending independently from lifecycle state", () => {
    expect(metricStatus({ state: "1", verifyStatus: "PENDING" })).toEqual({
      text: "待验证",
      tagType: "warning",
    });
  });

  it("groups affected metrics under active model versions", () => {
    expect(
      buildMetricImpactMessage([
        {
          modelId: "M1",
          modelName: "模型A",
          modelCode: "MODEL_A",
          versionId: "V1",
          versionNo: "1.0",
          versionName: "运行版",
          metricId: "A",
          metricCode: "A",
          metricName: "指标A",
        },
        {
          modelId: "M1",
          modelName: "模型A",
          modelCode: "MODEL_A",
          versionId: "V1",
          versionNo: "1.0",
          versionName: "运行版",
          metricId: "B",
          metricCode: "B",
          metricName: "指标B",
        },
      ]),
    ).toContain("模型A（1.0）：指标A、指标B");
  });

  it("requires an object and a time strategy before the real test", () => {
    expect(canRunMetricDataTest("O1", "")).toBe(false);
    expect(canRunMetricDataTest("", "T1")).toBe(false);
    expect(canRunMetricDataTest("O1", "T1")).toBe(true);
  });

  it("builds separate score and statistic value blocks for one metric", () => {
    expect(
      buildMetricPurposeViews([
        {
          purpose: "SCORE",
          handlerCode: "scoreHandler",
          rawValue: "10",
          success: true,
          valueDescription: "评分来源",
        },
        {
          purpose: "STAT",
          handlerCode: "statHandler",
          rawValue: "12",
          measureType: "NUMBER",
          numericValue: 12,
          success: true,
        },
      ]),
    ).toEqual([
      {
        purpose: "SCORE",
        label: "评分取值",
        handlerCode: "scoreHandler",
        rawValue: "10",
        detail: "评分来源",
        success: true,
        errorMessage: undefined,
      },
      {
        purpose: "STAT",
        label: "统计取值",
        handlerCode: "statHandler",
        rawValue: "12",
        detail: "NUMBER · 数值：12",
        success: true,
        errorMessage: undefined,
      },
    ]);
  });

  it("builds empty result rows for all selected metrics", () => {
    expect(
      buildMetricDataTestRows([
        {
          id: "M1",
          metricCode: "A",
          metricName: "指标A",
          state: "1",
          verifyStatus: "PENDING",
          revision: 1,
        },
        {
          id: "M2",
          metricCode: "B",
          metricName: "指标B",
          state: "1",
          verifyStatus: "NORMAL",
          revision: 2,
        },
      ]),
    ).toEqual([
      {
        metricId: "M1",
        metricCode: "A",
        metricName: "指标A",
        state: "1",
        verifyStatus: "PENDING",
        revision: 1,
        rawValue: undefined,
        success: undefined,
        errorMessage: undefined,
      },
      {
        metricId: "M2",
        metricCode: "B",
        metricName: "指标B",
        state: "1",
        verifyStatus: "NORMAL",
        revision: 2,
        rawValue: undefined,
        success: undefined,
        errorMessage: undefined,
      },
    ]);
  });

  it("merges a partial batch response without changing selected row order", () => {
    const rows = buildMetricDataTestRows([
      {
        id: "M2",
        metricCode: "B",
        metricName: "指标B",
        state: "1",
        verifyStatus: "PENDING",
        revision: 2,
      },
      {
        id: "M1",
        metricCode: "A",
        metricName: "指标A",
        state: "1",
        verifyStatus: "PENDING",
        revision: 1,
      },
    ]);
    expect(
      mergeMetricDataTestResults(rows, [
        {
          metricId: "M1",
          metricCode: "A",
          metricName: "指标A",
          rawValue: "12",
          verifyStatus: "NORMAL",
          revision: 2,
          success: true,
        },
        {
          metricId: "M2",
          metricCode: "B",
          metricName: "指标B",
          verifyStatus: "PENDING",
          revision: 2,
          success: false,
          errorMessage: "未取得真实值",
        },
      ]),
    ).toMatchObject([
      { metricId: "M2", rawValue: undefined, success: false, errorMessage: "未取得真实值" },
      { metricId: "M1", rawValue: "12", success: true, verifyStatus: "NORMAL", revision: 2 },
    ]);
  });

  it("builds backend pagination and independent verification filters", () => {
    expect(
      buildMetricPageQuery({
        domainId: "D1",
        typeIds: ["C1", "C2"],
        keyword: "  指标  ",
        status: "NORMAL",
        pageNum: 2,
        pageSize: 20,
      }),
    ).toEqual({
      domainId: "D1",
      typeIds: ["C1", "C2"],
      keyword: "指标",
      state: "1",
      verifyStatus: "NORMAL",
      pageNum: 2,
      pageSize: 20,
    });
    expect(
      buildMetricPageQuery({
        domainId: "D1",
        status: "OBSOLETE",
        pageNum: 1,
        pageSize: 10,
      }),
    ).toMatchObject({ state: "0", verifyStatus: undefined });
    expect(
      buildMetricPageQuery({
        domainId: "D1",
        usageMask: 2,
        pageNum: 1,
        pageSize: 10,
      }),
    ).toMatchObject({ usageMask: 2 });
  });

  it("recognizes the optimistic-lock conflict returned by the backend", () => {
    expect(
      isMetricRevisionConflict({
        response: { data: { message: "指标已被其他用户修改，请刷新后重试" } },
      }),
    ).toBe(true);
    expect(isMetricRevisionConflict(new Error("指标编码已存在"))).toBe(false);
  });

  it("searches same-domain metric names and codes through a ten-row backend page", () => {
    expect(buildMetricCandidateQuery("D1", "  重要系统  ")).toEqual({
      domainId: "D1",
      keyword: "重要系统",
      state: "1",
      usageMask: 1,
      pageNum: 1,
      pageSize: 10,
    });
  });

  it("configures statistic acquisition by handler or scoring metric reference", () => {
    const editor = readFileSync(resolve(__dirname,
      "../src/projects/audit/views/technology-risk-management/domain-management/components/MetricEditor.vue"),
    "utf8");

    expect(editor).toContain("SCORING_METRIC_REFERENCE");
    expect(editor).toContain("referencedScoringMetricId");
    expect(editor).toContain("自动跟随该评分指标最新的取值处理器和指标代码");
    expect(editor).toContain("<kui-radio-group");
  });
});
