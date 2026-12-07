export type ReportStatusType =
  | "pending"
  | "submitted"
  | "passed"
  | "rejected"
  | "overdue"
  | "sealed";

export type ReportAuditStatus =
  | "NON_SUBMITTED"
  | "SUBMITTED"
  | "REJECT"
  | "PASS"
  | "SEALED"
  | "OVERDUE";

export interface ReportAuditStatusMeta {
  text: string;
  type: ReportStatusType;
}

export type ReportAuditStatusContext = "history" | "report-result";

export const REPORT_AUDIT_STATUS_MAP: Record<ReportAuditStatus, ReportAuditStatusMeta> = {
  NON_SUBMITTED: { text: "未提交", type: "pending" },
  SUBMITTED: { text: "已提交", type: "submitted" },
  REJECT: { text: "已退回", type: "rejected" },
  PASS: { text: "已通过", type: "passed" },
  SEALED: { text: "已封版", type: "sealed" },
  OVERDUE: { text: "已延期", type: "overdue" },
};

const createAuditStatusOptions = (submittedText: string) =>
  [
    { label: "未提交", value: "NON_SUBMITTED" },
    { label: submittedText, value: "SUBMITTED" },
    { label: "已退回", value: "REJECT" },
    { label: "已通过", value: "PASS" },
    { label: "已封版", value: "SEALED" },
    { label: "已延期", value: "OVERDUE" },
  ] as Array<{ label: string; value: ReportAuditStatus }>;

export const REPORT_AUDIT_STATUS_OPTIONS = createAuditStatusOptions("已提交");
export const REPORT_RESULT_AUDIT_STATUS_OPTIONS = createAuditStatusOptions("待审核");

export function reportAuditStatusMeta(
  value: unknown,
  context: ReportAuditStatusContext = "history",
): ReportAuditStatusMeta {
  const key = String(value ?? "")
    .trim()
    .toUpperCase() as ReportAuditStatus;
  const meta = REPORT_AUDIT_STATUS_MAP[key] ?? { text: key || "—", type: "pending" };
  if (key === "SUBMITTED" && context === "report-result") {
    return { ...meta, text: "待审核" };
  }
  return meta;
}
