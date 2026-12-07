import {
  createScoreMetric,
  createStatMetric,
  mergePurposeMetrics,
  nextStatSortNo,
  splitMetricsByPurpose,
} from "../src/projects/audit/views/technology-risk-management/model-management/model-purpose-tabs";
import { readFileSync } from "node:fs";
import { resolve } from "node:path";

const master = {
  metricId: "M1",
  metricCode: "A",
  metricName: "指标A",
  dataType: "NUMBER",
  categoryName: "综合能力/综合指标",
  metricUsage: 1 as const,
  rules: [],
};

describe("model purpose tabs", () => {
  it("keeps score and statistics records independent", () => {
    const score = createScoreMetric(master);
    const stat = createStatMetric(master, 1);

    expect(mergePurposeMetrics([score], [stat])).toEqual([score, stat]);
    expect(splitMetricsByPurpose([score, stat])).toEqual({
      scoreMetrics: [score],
      statMetrics: [stat],
    });
    expect(mergePurposeMetrics([], [stat])).toEqual([stat]);
  });

  it("creates the default statistics configuration", () => {
    const stat = createStatMetric(master, 2);

    expect(stat).toMatchObject({
      metricUsage: 2,
      statAggType: "SUM",
      displayUnit: "",
      decimalScale: 2,
      statSortNo: 2,
      rules: [],
    });
    expect(nextStatSortNo([stat])).toBe(3);
  });

  it("loads a separate classification tree for each model purpose", () => {
    const api = readFileSync(
      resolve(
        __dirname,
        "../src/projects/audit/views/technology-risk-management/model-management/api/index.ts",
      ),
      "utf8",
    );
    const editor = readFileSync(
      resolve(
        __dirname,
        "../src/projects/audit/views/technology-risk-management/model-management/components/ModelEditor.vue",
      ),
      "utf8",
    );
    expect(api).toContain("queryModelMetricTypes = (domainId: string, typeUsage:");
    expect(api).toContain('{ domainId, state: "1", typeUsage }');
    expect(editor).toContain("scoreMetricTypes");
    expect(editor).toContain("statMetricTypes");
    expect(editor).toContain("queryModelMetricTypes(domainId, 1)");
    expect(editor).toContain("queryModelMetricTypes(domainId, 2)");
    expect(editor).toContain(':metric-types="scoreMetricTypes"');
    expect(editor).toContain(':metric-types="statMetricTypes"');
  });

  it("exposes ordered summary strategy configuration in the model editor", () => {
    const api = readFileSync(
      resolve(
        __dirname,
        "../src/projects/audit/views/technology-risk-management/model-management/api/index.ts",
      ),
      "utf8",
    );
    const editor = readFileSync(
      resolve(
        __dirname,
        "../src/projects/audit/views/technology-risk-management/model-management/components/ModelEditor.vue",
      ),
      "utf8",
    );
    const strategyEditor = readFileSync(
      resolve(
        __dirname,
        "../src/projects/audit/views/technology-risk-management/model-management/components/SummaryStrategyEditor.vue",
      ),
      "utf8",
    );
    const types = readFileSync(
      resolve(
        __dirname,
        "../src/projects/audit/views/technology-risk-management/model-management/types.ts",
      ),
      "utf8",
    );

    expect(api).toContain("querySummaryStrategies");
    expect(editor).toContain("summaryStrategyIds");
    expect(editor).toContain("summary-strategy-editor");
    expect(strategyEditor).toContain("kui-draggable");
    expect(types).toContain("summaryStrategyIds: string[]");
  });
});
