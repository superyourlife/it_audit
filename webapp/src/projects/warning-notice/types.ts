export interface PageResponse<T> {
  data?: T[];
  total?: number;
}

export interface NoticeRow {
  noticeId: string;
  noticeNo: string;
  title: string;
  noticeType: string;
  urgencyLevel: string;
  noticeStatus: string;
  targetOrgCount: number;
  feedbackCount: number;
  overdueCount: number;
  publishTime: string;
  deadlineTime: string;
}
