// 机构端展示合并状态，审核和填报仍使用原始回执状态。
const groups = [
  { label: "待反馈", value: "PENDING", aliases: [] },
  { label: "已反馈", value: "SUBMITTED", aliases: ["FORM_REVIEW", "COMPLETED"] },
  { label: "审核通过", value: "PASS", aliases: ["FORM_PASS"] },
  // 补正逾期发生在首次反馈之后，机构仍需按驳回意见补正。
  { label: "被驳回", value: "REJECT", aliases: ["FORM_RETURN", "FORM_LATE"] },
  { label: "已逾期", value: "OVERDUE", aliases: [] },
  { label: "已转发", value: "FORWARD", aliases: [] },
];

export const institutionFeedbackOptions = groups.map(({ label, value }) => ({ label, value }));

export function institutionFeedbackStatus(code = "") {
  return groups.find(({ value, aliases }) => value === code || aliases.includes(code))
    ?? { label: "-", value: "" };
}

export function expandFeedbackStatuses(selected: string[] = []) {
  return groups.filter(({ value }) => selected.includes(value))
    .flatMap(({ value, aliases }) => [value, ...aliases]);
}

export function canHandleReceipt(row: { customTask?: boolean; feedbackStatus: string }) {
  return row.customTask
    ? ["PENDING", "OVERDUE", "FORM_RETURN", "FORM_LATE"].includes(row.feedbackStatus)
    : ["PENDING", "REJECT"].includes(row.feedbackStatus);
}
