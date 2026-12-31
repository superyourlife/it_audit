import type { FormRow, NoticeForm } from "./custom-form/types";

/** 下发对象、抄送对象。证监局的编码为 ZJJ_辖区，科技司为 KJS。 */
export interface Org {
  orgCode: string;
  orgName: string;
  orgType?: string;
  csrcRegionName?: string;
}

export interface OrgGroup {
  groupName: string;
  orgs: Org[];
}

/** 当前账号在预警通报里的身份，由后端判断。 */
export interface Profile {
  /** 所属监管单位，机构账号为空。 */
  units?: string[];
  unitName?: string;
  receiverCode?: string;
  contactName?: string;
  contactPhone?: string;
  /** 是否可以撤回、转发、关闭流程、设置定时；互联网为 false。 */
  mainSite?: boolean;
}

export interface Attachment {
  attachmentId?: string;
  fileId: string;
  fileName?: string;
  fileType?: string;
  fileSize?: number;
  fileUrl?: string;
}

export interface ScheduleSetting {
  periodUnit: string;
  periodInterval: number;
  runTime: string;
  startDate: string;
  endDate: string;
}

export interface NoticePayload {
  noticeId?: string;
  title: string;
  noticeType: string;
  urgencyLevel?: string;
  feedbackRequired: string;
  feedbackAuditRequired: string;
  longTermFlag: string;
  deadlineTime?: string;
  techAuditRequired: string;
  remindNodes: string;
  content: string;
  customForm?: NoticeForm;
  targetOrgs: Org[];
  ccOrgs: Org[];
  attachments: Attachment[];
  sourceNoticeId?: string;
  schedule?: ScheduleSetting;
}

export interface FeedbackPayload {
  receiptId: string;
  revision: number;
  disposeConclusion?: string;
  feedbackContent?: string;
  incidentContact?: string;
  incidentTimePlace?: string;
  incidentSummary?: string;
  rows?: FormRow[];
  attachments: Attachment[];
}

export interface Summary {
  totalCount: number;
  unreadCount: number;
  pendingCount: number;
  overdueCount: number;
  rejectCount: number;
  reviewCount: number;
  doneCount: number;
  archivedCount: number;
}

export interface Remind {
  remindId: string;
  noticeId: string;
  receiptId: string;
  noticeNo: string;
  title: string;
  remindType: string;
  deadlineTime?: string;
  createdAt: string;
}
