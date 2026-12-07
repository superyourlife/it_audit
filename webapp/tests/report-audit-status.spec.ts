/** @jest-environment node */

import { reportAuditStatusMeta } from "../src/projects/data-fill-management/views/report-result/reportStatus";

describe("reportAuditStatusMeta", () => {
  test("maps report audit statuses to the shared dictionary labels", () => {
    expect(reportAuditStatusMeta("NON_SUBMITTED").text).toBe("未提交");
    expect(reportAuditStatusMeta("SUBMITTED").text).toBe("已提交");
    expect(reportAuditStatusMeta("SUBMITTED", "report-result").text).toBe("待审核");
    expect(reportAuditStatusMeta("REJECT").text).toBe("已退回");
    expect(reportAuditStatusMeta("PASS").text).toBe("已通过");
    expect(reportAuditStatusMeta("SEALED").text).toBe("已封版");
    expect(reportAuditStatusMeta("OVERDUE").text).toBe("已延期");
  });

  test("normalizes case and whitespace", () => {
    expect(reportAuditStatusMeta(" reject ")).toEqual({ text: "已退回", type: "rejected" });
  });

  test("keeps an unknown non-empty status visible", () => {
    expect(reportAuditStatusMeta("UNKNOWN").text).toBe("UNKNOWN");
    expect(reportAuditStatusMeta("").text).toBe("—");
  });
});
