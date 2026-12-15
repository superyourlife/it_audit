import { httpClient } from "@szkingdom.koca/template/utils";
import ApiList from "./url.config";

export interface WarningOverview {
  categoryStatuses?: string[];
  categories: { noticeType: string; noticeTypeName: string; count: number; total: number }[];
  notices: {
    noticeId: string;
    title: string;
    noticeType: string;
    noticeStatus: string;
    deadlineTime: string | null;
    targetOrgCount: number;
    readCount: number;
    feedbackCount: number;
    overdueCount: number;
  }[];
}

export interface AnalyticsValues {
  loginCount: number;
  visitorCount: number;
  averageVisitMinutes: number;
  visitFrequency: number;
}

export interface AnalyticsOverview {
  startDate: string;
  endDate: string;
  generatedAt: string;
  current: AnalyticsValues;
  previous: AnalyticsValues;
  today: AnalyticsValues;
  daily: (AnalyticsValues & { date: string })[];
}

export interface FillOverviewRow {
  noticeId: string;
  title: string;
  startTime: string | null;
  deadlineTime: string | null;
  noticeStatus: string;
}

async function queryOverview<T>(url: string): Promise<T | null> {
  const response = await httpClient.post<T | null>(url, "", {
    headers: { "Content-Type": "application/x-www-form-urlencoded" },
    waiting_tip: 0,
  });
  return response.data ?? null;
}

export const queryWarningOverview = () => queryOverview<WarningOverview>(ApiList.warningOverview);
export const queryAnalyticsOverview = () =>
  queryOverview<AnalyticsOverview>(ApiList.analyticsOverview);
export const queryFillOverview = () => queryOverview<FillOverviewRow[]>(ApiList.fillOverview);

export interface WorkbenchTechnologyAssetSummary {
  orgArchiveCount: number | null;
  criticalOrgCount: number | null;
  /** 信息科技人员总数，单位：人。 */
  itPersonnelCount: number | null;
  /** 年度信息技术投入，单位：万元。 */
  annualItInvestmentAmount: number | null;
  importantSystemCount: number | null;
  dataCenterCount: number | null;
  aiModelCount: number | null;
  appCount: number | null;
}

export interface WorkbenchWarningNoticeTypeSummary {
  noticeType: string;
  noticeTypeName: string;
  noticeCount: number;
}

export interface WorkbenchVulnerabilitySummary {
  /** 已收集漏洞数量。 */
  collectedVulnerabilityCount: number | null;
  /** 涉及厂商数量，按厂商 ID 去重。 */
  involvedVendorCount: number | null;
  /** 涉及产品数量，按产品 ID 去重。 */
  involvedProductCount: number | null;
}

export async function queryTechnologyAssetSummary(): Promise<WorkbenchTechnologyAssetSummary | null> {
  // 空字符串保留表单请求头；Axios 的 XHR 适配器会移除 undefined 请求体的 Content-Type。
  const response = await httpClient.post<WorkbenchTechnologyAssetSummary | null>(
    ApiList.technologyAssetSummary,
    "",
    {
      headers: { "Content-Type": "application/x-www-form-urlencoded" },
      waiting_tip: 0,
    },
  );
  return response.data ?? null;
}

export async function queryWarningNoticeTypeSummary(): Promise<
  WorkbenchWarningNoticeTypeSummary[]
> {
  const response = await httpClient.post<WorkbenchWarningNoticeTypeSummary[]>(
    ApiList.warningNoticeTypeSummary,
    "",
    {
      headers: { "Content-Type": "application/x-www-form-urlencoded" },
      waiting_tip: 0,
    },
  );
  return response.data ?? [];
}

export async function queryVulnerabilitySummary(): Promise<WorkbenchVulnerabilitySummary | null> {
  const response = await httpClient.post<WorkbenchVulnerabilitySummary | null>(
    ApiList.vulnerabilitySummary,
    "",
    {
      headers: { "Content-Type": "application/x-www-form-urlencoded" },
      waiting_tip: 0,
    },
  );
  return response.data ?? null;
}
