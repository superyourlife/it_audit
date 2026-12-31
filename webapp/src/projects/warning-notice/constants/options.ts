export interface Option {
  label: string;
  value: string;
}

export const noticeTypeOptions: Option[] = [
  { label: "日常网络安全风险", value: "NETWORK_RISK" },
  { label: "网络安全应急指挥", value: "NETWORK_EMERGENCY" },
  { label: "威胁情报", value: "THREAT_INTEL" },
  { label: "行业专用软件漏洞", value: "SOFTWARE_VULN" },
  { label: "其他部委通报事项", value: "MINISTRY_NOTICE" },
  { label: "交易运行风险", value: "TRADE_RISK" },
  { label: "APP合规安全", value: "APP_SECURITY" },
  { label: "重保零报告", value: "ZERO_REPORT" },
  { label: "数据质量问题通知", value: "DATA_QUALITY" },
  { label: "其他事项", value: "OTHER" },
];

/** 接收方不单独显示“其他部委通报事项”，并入日常网络安全风险。 */
export const institutionNoticeTypeOptions = noticeTypeOptions.filter(
  (item) => item.value !== "MINISTRY_NOTICE",
);

/** 接收方看到的通报类型。 */
export const receiverNoticeType = (type = "") =>
  type === "MINISTRY_NOTICE" ? "NETWORK_RISK" : type;

/** 预警等级，只有网络安全应急指挥填写。 */
export const levelOptions: Option[] = [
  { label: "蓝色", value: "BLUE" },
  { label: "黄色", value: "YELLOW" },
  { label: "橙色", value: "ORANGE" },
  { label: "红色", value: "RED" },
];

export const noticeStatusOptions: Option[] = [
  { label: "草稿", value: "DRAFT" },
  { label: "待科技司审核", value: "PENDING_AUDIT" },
  { label: "被驳回", value: "AUDIT_REJECTED" },
  { label: "已发布", value: "PUBLISHED" },
  { label: "已完成", value: "COMPLETED" },
  { label: "已归档", value: "ARCHIVED" },
];

/** 机构办理状态，监管端和机构端一致。 */
export const receiptStatusOptions: Option[] = [
  { label: "待处理", value: "PENDING" },
  { label: "已逾期", value: "OVERDUE" },
  { label: "待审核", value: "REVIEW" },
  { label: "被驳回", value: "REJECT" },
  { label: "已完成", value: "DONE" },
  { label: "已归档", value: "ARCHIVED" },
];

export const readStatusOptions: Option[] = [
  { label: "已读", value: "READ" },
  { label: "未读", value: "UNREAD" },
];

export const feedbackRequiredOptions: Option[] = [
  { label: "必须反馈", value: "REQUIRED" },
  { label: "无需反馈", value: "OPTIONAL" },
];

/** 机构反馈记录的机构类型筛选。 */
export const orgCategoryOptions: Option[] = [
  "证监局",
  "会管单位",
  "证券公司",
  "基金公司",
  "期货公司",
].map((value) => ({ label: value, value }));

export const periodUnitOptions: Option[] = [
  { label: "天", value: "DAY" },
  { label: "周", value: "WEEK" },
  { label: "月", value: "MONTH" },
  { label: "年", value: "YEAR" },
];

export const scheduleStatusOptions: Option[] = [
  { label: "运行中", value: "ACTIVE" },
  { label: "已结束", value: "COMPLETED" },
  { label: "已终止", value: "TERMINATED" },
];

export const remindTypeOptions: Option[] = [
  { label: "下发已超过 24 小时，尚未阅读", value: "UNREAD_24H" },
  { label: "距反馈截止不足 24 小时", value: "BEFORE_24H" },
  { label: "距反馈截止不足 1 小时", value: "BEFORE_1H" },
  { label: "下发单位催办", value: "URGE" },
];

const generalConclusions: Option[] = [
  { label: "存在相关风险 - 已完成整改", value: "FIXED" },
  { label: "存在相关风险 - 未完成整改", value: "UNFIXED" },
  { label: "无相关风险", value: "NO_RISK" },
];
const tradeConclusions: Option[] = [
  { label: "情况属实", value: "TRUE" },
  { label: "情况不属实", value: "FALSE" },
];
const zeroReportConclusions: Option[] = [
  { label: "正常，未发生信息安全事件", value: "NORMAL" },
  { label: "异常，有信息安全事件发生", value: "ABNORMAL" },
];

/** 反馈结论字典；“其他事项”只填在线表单，没有反馈结论。 */
export function conclusionOptions(noticeType?: string): Option[] {
  if (noticeType === "OTHER") return [];
  if (noticeType === "TRADE_RISK") return tradeConclusions;
  return noticeType === "ZERO_REPORT" ? zeroReportConclusions : generalConclusions;
}

/** 待处理、已逾期、被驳回的必须反馈通报可以填报，其余只能查看。 */
export const canHandle = (row: { feedbackRequired?: string; feedbackStatus?: string }) =>
  row.feedbackRequired === "REQUIRED" &&
  ["PENDING", "OVERDUE", "REJECT"].includes(row.feedbackStatus || "");

/** 截止时间一栏的文字。 */
export function deadlineText(
  row: { feedbackRequired?: string; longTermFlag?: string; deadlineTime?: string },
  format: (value: any) => string,
) {
  if (row.feedbackRequired === "OPTIONAL") return "无需反馈";
  return row.longTermFlag === "1" ? "长期有效" : format(row.deadlineTime);
}

export function optionLabel(options: Option[], value?: string) {
  return options.find((item) => item.value === value)?.label || value || "-";
}
