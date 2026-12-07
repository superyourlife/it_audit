/** @jest-environment node */

import { formatScore } from "../src/projects/audit/views/technology-risk-management/model-management/score-format";

describe("formatScore", () => {
  test("rounds scores to two decimal places", () => {
    expect(formatScore(0.173389950403)).toBe("0.17");
    expect(formatScore(81.66666664)).toBe("81.67");
  });

  test("keeps placeholders for missing scores", () => {
    expect(formatScore()).toBe("—");
    expect(formatScore(null)).toBe("—");
  });

  test("does not pad whole numbers while limiting decimals to two", () => {
    expect(formatScore(5)).toBe("5");
    expect(formatScore("71.66666665")).toBe("71.67");
  });
});
