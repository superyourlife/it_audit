/** @jest-environment node */

import { readFileSync } from "node:fs";
import { resolve } from "node:path";

const component = readFileSync(
  resolve(
    process.cwd(),
    "src/projects/audit/views/technology-risk-management/model-management/components/RunBatchDetail.vue",
  ),
  "utf8",
);

describe("RunBatchDetail layout", () => {
  test("keeps the model error summary outside the statistics grid", () => {
    const errorIndex = component.indexOf('class="run-error-summary"');
    const statsStart = component.indexOf('<div class="stats">');
    const statsEnd = component.indexOf(
      '</div>\n    <div class="two-column">',
      statsStart,
    );

    expect(errorIndex).toBeGreaterThanOrEqual(0);
    expect(statsStart).toBeGreaterThanOrEqual(0);
    expect(statsEnd).toBeGreaterThan(statsStart);
    expect(errorIndex).toBeLessThan(statsStart);
  });
});
