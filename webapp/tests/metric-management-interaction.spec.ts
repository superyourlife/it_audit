import { readFileSync } from "node:fs";
import { resolve } from "node:path";
import {
  buildMetricTypeSortItems,
  canDropMetricTypeAtSameLevel,
} from "../src/projects/audit/views/technology-risk-management/domain-management/metric-management-view";

describe("metric management interaction", () => {
  it("renders independent score and statistics management panels", () => {
    const management = readFileSync(resolve(__dirname,
      "../src/projects/audit/views/technology-risk-management/domain-management/components/MetricManagement.vue"), "utf8");
    const panel = readFileSync(resolve(__dirname,
      "../src/projects/audit/views/technology-risk-management/domain-management/components/MetricPurposePanel.vue"), "utf8");
    expect(management).toContain('label="跑分指标设置"');
    expect(management).toContain('label="统计指标设置"');
    expect(management).toContain(':metric-usage="1"');
    expect(management).toContain(':metric-usage="2"');
    expect(management).not.toContain("指标分类、查询与分页条件联动");
    expect(panel).toContain("typeUsage: props.metricUsage");
    expect(panel).toContain("usageMask: props.metricUsage");
    expect(panel).not.toContain("metricUsageOptions");
  });

  it("places the purpose switch below the page title instead of below the content", () => {
    const management = readFileSync(resolve(__dirname,
      "../src/projects/audit/views/technology-risk-management/domain-management/components/MetricManagement.vue"), "utf8");
    expect(management).toContain('class="header-purpose-tabs"');
    expect(management).toContain('v-show="activePurposeTab === \'score\'"');
    expect(management).toContain('v-show="activePurposeTab === \'stat\'"');
    expect(management).not.toContain("domainName");
    expect(management).not.toContain("queryDomains");
  });

  it("allows metric types to be reordered only among siblings", () => {
    const api = readFileSync(resolve(__dirname,
      "../src/projects/audit/views/technology-risk-management/domain-management/api/metric-type.ts"), "utf8");
    const panel = readFileSync(resolve(__dirname,
      "../src/projects/audit/views/technology-risk-management/domain-management/components/MetricPurposePanel.vue"), "utf8");
    expect(api).toContain("sortMetricTypes");
    expect(api).toContain("/sort");
    expect(panel).toContain("draggable");
    expect(panel).toContain(':allow-drag="allowMetricTypeDrag"');
    expect(panel).toContain(':allow-drop="allowMetricTypeDrop"');
    expect(panel).toContain('@node-drop="handleMetricTypeDrop"');
    expect(panel).toContain('dropType !== "inner"');
  });

  it("rejects cross-level drops and rebuilds continuous sibling sort numbers", () => {
    const first = { id: "T1", parentId: "P1", revision: 2 };
    const second = { id: "T2", parentId: "P1", revision: 3 };
    expect(canDropMetricTypeAtSameLevel(first, second, "before")).toBe(true);
    expect(canDropMetricTypeAtSameLevel(first, { ...second, parentId: "P2" }, "after")).toBe(false);
    expect(canDropMetricTypeAtSameLevel(first, second, "inner")).toBe(false);
    expect(buildMetricTypeSortItems([second, first])).toEqual([
      { id: "T2", revision: 3, sortNo: 1 },
      { id: "T1", revision: 2, sortNo: 2 },
    ]);
  });

  it("shows separate score and statistics counts outside metric management", () => {
    const api = readFileSync(resolve(__dirname,
      "../src/projects/audit/views/technology-risk-management/domain-management/api/index.ts"), "utf8");
    const list = readFileSync(resolve(__dirname,
      "../src/projects/audit/views/technology-risk-management/domain-management/components/DomainList.vue"), "utf8");
    const detail = readFileSync(resolve(__dirname,
      "../src/projects/audit/views/technology-risk-management/domain-management/components/DomainDetail.vue"), "utf8");
    expect(api).toContain("scoreMetricCount?: number");
    expect(api).toContain("statMetricCount?: number");
    expect(list).toContain("domain.scoreMetricCount");
    expect(list).toContain("domain.statMetricCount");
    expect(detail).toContain("domain?.scoreMetricCount");
    expect(detail).toContain("domain?.statMetricCount");
  });

  it("keeps the metric table inside a full-height scroll region", () => {
    const index = readFileSync(resolve(__dirname,
      "../src/projects/audit/views/technology-risk-management/domain-management/index.vue"), "utf8");
    expect(index).toContain("fixed-height");
    const panel = readFileSync(resolve(__dirname,
      "../src/projects/audit/views/technology-risk-management/domain-management/components/MetricPurposePanel.vue"), "utf8");
    expect(panel).toContain('height="100%"');
    expect(panel).toContain("grid-template-rows: minmax(0, 1fr) auto");
  });

  it("loads handler choices when the remote dropdown opens", () => {
    const editor = readFileSync(resolve(__dirname,
      "../src/projects/audit/views/technology-risk-management/domain-management/components/MetricEditor.vue"), "utf8");
    expect(editor).toContain('@visible-change="handleMetricHandlerVisibleChange"');
    expect(editor).toContain("if (visible) await searchMetricHandlers();");
  });

  it("allows formula configuration for statistics metrics", () => {
    const editor = readFileSync(resolve(__dirname,
      "../src/projects/audit/views/technology-risk-management/domain-management/components/MetricEditor.vue"), "utf8");
    expect(editor).toContain('v-else-if="form.sourceType === \'FORMULA\'"');
    expect(editor).toContain('formulaContent: form.sourceType === "FORMULA"');
    expect(editor).toContain('buildMetricCandidateQuery(props.domainId, candidateKeyword.value, props.metricUsage)');
  });
});
