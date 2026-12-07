export const noticeTypeOptions = [
  { label: "网络安全风险", value: "NETWORK_RISK" },
  { label: "威胁情报", value: "THREAT_INTEL" },
  { label: "行业专用软件漏洞", value: "SOFTWARE_VULN" },
  { label: "其他部委通报事项", value: "MINISTRY_NOTICE" },
  { label: "交易运行风险", value: "TRADE_RISK" },
  { label: "APP合规安全", value: "APP_SECURITY" },
  { label: "重保零报告", value: "ZERO_REPORT" },
  { label: "数据质量问题通知", value: "DATA_QUALITY" },
  { label: "其他事项", value: "OTHER" },
];

export const institutionNoticeTypeOptions = noticeTypeOptions.filter(
  (item) => item.value !== "MINISTRY_NOTICE",
);

export const urgencyOptions = [
  { label: "提示", value: "PROMPT" },
  { label: "一般", value: "NORMAL" },
  { label: "紧急", value: "URGENT" },
  { label: "特急", value: "CRITICAL" },
];

export const noticeStatusOptions = [
  { label: "待科技司审核", value: "PENDING_AUDIT" },
  { label: "被驳回", value: "AUDIT_REJECTED" },
  { label: "已发布", value: "PUBLISHED" },
  { label: "已完成", value: "COMPLETED" },
];

export const feedbackStatusOptions = [
  { label: "待反馈", value: "PENDING" },
  { label: "已逾期", value: "OVERDUE" },
  { label: "已反馈", value: "SUBMITTED" },
  { label: "待监管审核", value: "FORM_REVIEW" },
  { label: "审核通过（在线填报）", value: "FORM_PASS" },
  { label: "驳回待补正", value: "FORM_RETURN" },
  { label: "补正逾期", value: "FORM_LATE" },
  { label: "已转发", value: "FORWARD" },
  { label: "被驳回", value: "REJECT" },
  { label: "审核通过", value: "PASS" },
  { label: "已完成", value: "COMPLETED" },
];

export const readStatusOptions = [
  { label: "已读", value: "READ" },
  { label: "未读", value: "UNREAD" },
];

export const auditStatusOptions = [
  { label: "待提交", value: "NONE" },
  { label: "审核中", value: "AUDITING" },
  { label: "已通过", value: "PASSED" },
  { label: "已驳回", value: "REJECTED" },
];

export const auditResultOptions = [
  { label: "审核通过", value: "PASS" },
  { label: "审核驳回", value: "REJECT" },
];

export const conclusionOptions = [
  { label: "已完成整改", value: "FIXED" },
  { label: "无相关风险", value: "NO_RISK" },
  { label: "持续处理中", value: "PROCESSING" },
];

export function optionLabel(options: Array<{ label: string; value: string }>, value?: string) {
  return options.find((item) => item.value === value)?.label || value || "-";
}
