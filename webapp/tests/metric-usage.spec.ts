import {
  metricUsageSelections,
  metricUsageText,
  selectionsToMetricUsage,
  supportsMetricUsage,
} from "../src/projects/audit/views/technology-risk-management/domain-management/metric-usage";
import { readFileSync } from "node:fs";
import { resolve } from "node:path";

describe("metric usage", () => {
  it("converts exactly one checked purpose into the persisted usage", () => {
    expect(selectionsToMetricUsage(["SCORE"])).toBe(1);
    expect(selectionsToMetricUsage(["STAT"])).toBe(2);
    expect(selectionsToMetricUsage(["SCORE", "STAT"])).toBeUndefined();
    expect(selectionsToMetricUsage([])).toBeUndefined();
  });

  it("restores one purpose and rejects historical combined usage", () => {
    expect(metricUsageSelections(1)).toEqual(["SCORE"]);
    expect(metricUsageSelections(2)).toEqual(["STAT"]);
    expect(metricUsageSelections(3)).toEqual([]);
    expect(metricUsageText(1)).toBe("参与评分");
    expect(metricUsageText(2)).toBe("参与统计");
    expect(metricUsageText(3)).toBe("用途不合法");
  });

  it("matches only the exact persisted purpose", () => {
    expect(supportsMetricUsage(1, 1)).toBe(true);
    expect(supportsMetricUsage(3, 1)).toBe(false);
    expect(supportsMetricUsage(2, 1)).toBe(false);
    expect(supportsMetricUsage(2, 2)).toBe(true);
    expect(supportsMetricUsage(3, 2)).toBe(false);
    expect(supportsMetricUsage(1, 2)).toBe(false);
  });

  it("configures and submits an independent stat handler only for stat purpose", () => {
    const api = readFileSync(resolve(__dirname,
      "../src/projects/audit/views/technology-risk-management/domain-management/api/metric.ts"), "utf8");
    const editor = readFileSync(resolve(__dirname,
      "../src/projects/audit/views/technology-risk-management/domain-management/components/MetricEditor.vue"), "utf8");

    expect(api).toContain("statHandlerCode?: string");
    expect(api).toContain("queryStatHandlers");
    expect(api).toContain("/queryStatHandlers");
    expect(editor).toContain("form.metricPurpose === 'STAT'");
    expect(editor).toContain("v-model=\"form.statHandlerCode\"");
    expect(editor).toContain("statHandlerCode: isStatPurpose &&");
    expect(editor).not.toContain("metricUsage & 2");
    expect(editor).not.toContain("metricUsage & 1");
    expect(editor).toContain("form.statHandlerCode = \"\"");
    expect(editor).toContain("if (isScorePurpose");
  });

  it("fixes editor purpose to the active tab", () => {
    const panel = readFileSync(resolve(__dirname,
      "../src/projects/audit/views/technology-risk-management/domain-management/components/MetricPurposePanel.vue"), "utf8");
    const editor = readFileSync(resolve(__dirname,
      "../src/projects/audit/views/technology-risk-management/domain-management/components/MetricEditor.vue"), "utf8");
    expect(panel).toContain(':type-usage="metricUsage"');
    expect(panel).toContain(':metric-usage="metricUsage"');
    expect(editor).not.toContain('v-model="form.metricPurpose"');
    expect(editor).toContain("props.metric.metricUsage !== props.metricUsage");
    expect(editor).toContain("metricUsage: props.metricUsage");
  });
});
