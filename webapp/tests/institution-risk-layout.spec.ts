/** @jest-environment node */

import { readFileSync } from "node:fs";
import { resolve } from "node:path";

const component = readFileSync(
    resolve(
        process.cwd(),
        "src/projects/audit/views/technology-risk-management/institution-risk/index.vue",
    ),
    "utf8",
);

describe("institution risk page layout", () => {
  test("starts with the filters and table content without duplicate section headings", () => {
    expect(component).not.toContain('class="page-header"');
    expect(component).not.toContain('class="section-title"');
  });

  test("presents metric categories as an accessible dropdown", () => {
    expect(component).toContain('v-model="form.metricCategory"');
    expect(component).toContain('class="metric-category-selector"');
    expect(component).toContain('aria-label="统计大类"');
    expect(component).toContain('placeholder="全部统计大类"');
    expect(component).toContain('label: "全部统计大类", value: ""');
    expect(component).not.toContain("kui-radio-group");
  });

  test("lists one metric per row with result, calculation and compliance columns", () => {
    expect(component).toContain("<th>指标名称</th>");
    expect(component).toContain("<th>指标结果</th>");
    expect(component).toContain("<th>合规取值</th>");
    expect(component).toContain("<caption>{{ group.title }}</caption>");
    expect(component).toContain("<th>计算方式</th>");
    expect(component).toContain("<th>合规要求</th>");
    expect(component).not.toContain("模型评级");
  });

  test("uses an exact institution dropdown instead of a name keyword", () => {
    expect(component).toContain('v-model="form.runObjectId"');
    expect(component).not.toContain("form.institutionName");
  });

  test("keeps only business filters: region, metric category, institution type and institution", () => {
    expect(component).not.toContain("<label>展示模型</label>");
    expect(component).not.toContain("<label>跑分批次</label>");
    const order = ["统计大类", "机构类型", "所属证监局", "机构名称"].map((label) =>
        component.indexOf(`<label>${label}</label>`),
    );
    expect(order.every((index) => index > 0)).toBe(true);
    expect([...order].sort((a, b) => a - b)).toEqual(order);
  });

  test("selects the first model and loads its batches when the page opens", () => {
    expect(component).toContain("form.modelId = modelOptions.value[0]?.id || \"\";");
    expect(component).toContain("if (form.modelId) await handleModelChange();");
  });
});
