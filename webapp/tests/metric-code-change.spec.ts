import { getMetricCodeChange } from "../src/projects/audit/views/technology-risk-management/domain-management/metric-code-change";

describe("getMetricCodeChange", () => {
  test("returns the previous and next code when an existing metric code changes", () => {
    expect(getMetricCodeChange("OLD_CODE", " NEW_CODE ")).toEqual({
      previousCode: "OLD_CODE",
      nextCode: "NEW_CODE",
    });
  });

  test("does not request confirmation when trimming leaves the code unchanged", () => {
    expect(getMetricCodeChange("OLD_CODE", " OLD_CODE ")).toBeUndefined();
  });
});
