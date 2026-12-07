/** @jest-environment node */

import { readFileSync } from "node:fs";
import { resolve } from "node:path";

const component = readFileSync(
    resolve(
        process.cwd(),
        "src/projects/audit/views/technology-risk-management/key-metric-detail/index.vue",
    ),
    "utf8",
);

describe("key metric detail (overall risk) page layout", () => {
  test("hides domain, model, batch, strategy and group selectors", () => {
    for (const label of ["所属领域", "展示模型", "跑分批次", "汇总策略", "汇总分组"]) {
      expect(component).not.toContain(`<label>${label}</label>`);
      expect(component).not.toContain(`<span>${label}</span`);
    }
  });

  test("offers region, metric category, institution type and institution in that order", () => {
    const order = ["所属证监局", "统计大类", "机构类型", "机构"].map((label) =>
        component.indexOf(`<label>${label}</label>`),
    );
    expect(order.every((index) => index > 0)).toBe(true);
    expect([...order].sort((a, b) => a - b)).toEqual(order);
    expect(component).toContain('v-model="form.regionCode"');
    expect(component).toContain('v-model="form.institutionTypeId"');
    expect(component).toContain('v-model="form.metricCategory"');
    expect(component).toContain('v-model="form.runObjectId"');
  });

  test("recalculates any region × type combination on the server instead of pre-aggregated groups", () => {
    expect(component).toContain("queryOverallRisk(");
    expect(component).not.toContain("queryRunStatisticsGroups");
    expect(component).not.toContain("form.typeGroupId");
    expect(component).not.toContain("form.regionGroupId");
  });

  test("lists one metric per row with category, item with its description and result", () => {
    expect(component).toContain('<th scope="col">统计大类</th>');
    expect(component).toContain('<th scope="col">统计项</th>');
    expect(component).toContain('<th scope="col">统计结果</th>');
    expect(component).toContain('class="indicator-desc"');
    expect(component).toContain("<span>计算方式</span>");
    expect(component).toContain("<span>合规要求</span>");
  });

  test("still picks the first model and its latest successful batch automatically", () => {
    expect(component).toContain('form.modelId = modelOptions.value[0]?.id || "";');
    expect(component).toContain("form.batchId = selectFirstSuccessfulBatch(loadedBatches);");
  });
});
