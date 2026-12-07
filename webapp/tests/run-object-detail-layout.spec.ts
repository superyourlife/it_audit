/** @jest-environment node */

import { readFileSync } from "node:fs";
import { resolve } from "node:path";

const component = readFileSync(
  resolve(process.cwd(), "src/projects/audit/views/technology-risk-management/model-management/components/RunObjectDetail.vue"),
  "utf8",
);

describe("RunObjectDetail layout", () => {
  test("uses object wording and shared score formatting", () => {
    expect(component).toContain("对象得分明细");
    expect(component).toContain('import { formatScore } from "../score-format"');
  });
});
