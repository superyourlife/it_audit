/** @jest-environment node */

import {
  selectFirstSuccessfulBatch,
  selectLatestSuccessfulBatch,
} from "../src/projects/audit/views/technology-risk-management/model-management/institution-risk-matrix";

describe("institution risk default selection", () => {
  test("uses the first successful batch in API order", () => {
    expect(
      selectFirstSuccessfulBatch([
        { id: "first", status: "SUCCESS", gmtCreated: "2026-08-01" },
        { id: "newer", status: "SUCCESS", gmtCreated: "2026-09-01" },
      ]),
    ).toBe("first");
  });

  test("skips unsuccessful batches before selecting the first available result", () => {
    expect(
      selectFirstSuccessfulBatch([
        { id: "failed", status: "FAILED" },
        { id: "successful", status: "SUCCESS" },
      ]),
    ).toBe("successful");
  });

  test("keeps the previous export available during Vite hot updates", () => {
    expect(
      selectLatestSuccessfulBatch([
        { id: "first", status: "SUCCESS" },
        { id: "second", status: "SUCCESS" },
      ]),
    ).toBe("first");
  });
});
