export type AppSecurityKind = "news" | "filing" | "certification";
export type DialogMode = "create" | "edit" | "view";
export type QueryParams = Record<string, string | number | boolean | undefined>;

export interface AppSecurityPermissions {
  canWrite: boolean;
  canManageDepartments: boolean;
}

export interface UserDepartment {
  userNo: string;
  userCode?: string;
  userName?: string;
  departmentCode?: string;
  updatedBy?: string;
  updatedAt?: string;
}

export interface Attachment {
  attachmentId?: string;
  fileId: string;
  fileName: string;
  fileType?: string;
  fileSize?: number;
}

export interface SecurityRecord {
  id: string;
  title?: string;
  type?: string;
  date?: string;
  content?: string;
  appName?: string;
  appCode?: string;
  platform?: string;
  other?: string;
  org?: string;
  orgType?: string;
  unifiedSocialCreditCode?: string;
  regProvinceCity?: string;
  regCity?: string;
  bureau?: string;
  certified?: string;
  certNo?: string;
  publicStatus?: string;
  publicDate?: string;
  huaweiMarketDownload?: string;
  ipv6TrafficRatio?: string;
  detectionDate?: string;
  remark?: string;
  version?: string;
  inspector?: string;
  status?: string;
  attachments?: Attachment[];
}

export interface DatasetSummary {
  total: number;
  lastImportAt?: string;
}

export interface ImportResult {
  importedCount: number;
  importedAt: string;
}

export interface Field {
  key: string;
  label: string;
  control?: "input" | "select" | "date" | "textarea" | "number";
  options?: string;
  width?: number;
  required?: boolean;
}

export interface PageConfig {
  title: string;
  filters: Field[];
  fields: Field[];
  columns: Field[];
}
