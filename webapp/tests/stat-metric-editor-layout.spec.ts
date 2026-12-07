import { readFileSync } from "node:fs";
import { resolve } from "node:path";

const componentSource = readFileSync(
  resolve(
    process.cwd(),
    "src/projects/audit/views/technology-risk-management/model-management/components/StatMetricEditor.vue",
  ),
  "utf8",
);
const modelEditorSource = readFileSync(
  resolve(
    process.cwd(),
    "src/projects/audit/views/technology-risk-management/model-management/components/ModelEditor.vue",
  ),
  "utf8",
);

test("统计指标按评分指标相同的类别层级支持展开和收起", () => {
  expect(componentSource).toContain("group-collapse");
  expect(componentSource).toContain("child-collapse");
  expect(componentSource).toContain("isGroupOpen");
  expect(componentSource).toContain("isChildOpen");
  expect(componentSource).toContain('v-show="isGroupOpen(group.name)"');
  expect(componentSource).toContain('v-show="isChildOpen(group.name, child.name)"');
});

test("评分与统计指标目录都按指标类别树顺序整理", () => {
  expect(modelEditorSource).toContain("sortCatalogByCategory");
  expect(modelEditorSource).toContain("scoreCatalog.value = sortCatalogByCategory");
  expect(modelEditorSource).toContain("statCatalog.value = sortCatalogByCategory");
  expect(modelEditorSource).toContain("flattenMetricTree(buildMetricTree(types, catalog))");
});
