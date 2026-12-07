import { readFileSync } from "node:fs";
import { resolve } from "node:path";

const componentSource = readFileSync(
  resolve(
    process.cwd(),
    "src/projects/audit/views/technology-risk-management/model-management/components/MetricTreeNode.vue",
  ),
  "utf8",
);

test("allows long metric names and codes to wrap within the tree row", () => {
  expect(componentSource).toContain("grid-template-columns:18px minmax(0,1fr) minmax(0,1fr)");
  expect(componentSource).toContain(
    ".metric-leaf span,.metric-leaf small{min-width:0;overflow-wrap:anywhere}",
  );
  expect(componentSource).toContain(
    ".metric-leaf small{color:#637287;font-size:12px;white-space:normal}",
  );
});
