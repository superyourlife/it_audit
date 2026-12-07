/** @jest-environment node */

import { reportNavigation } from "../src/projects/data-fill-management/views/edit-fill-content/model/categories";

describe("reportNavigation", () => {
  test("places security assessment directly after network infrastructure", () => {
    const keys = reportNavigation.map((node) => node.key);

    expect(keys).toEqual([
      "basic",
      "organization",
      "capital",
      "infrastructure",
      "securityAssessment",
      "importantSystem",
      "website",
      "aiModel",
      "coreData",
      "systemChanges",
      "other",
    ]);
  });
});
