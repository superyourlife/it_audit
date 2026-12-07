import type { Field, PageConfig, AppSecurityKind } from "./types";

export const defaultDict: Record<string, string[]> = {
  newsTypes: ["漏洞", "资讯", "风险"],
  platforms: ["Android", "iOS", "鸿蒙", "小程序", "其它"],
  certified: ["是", "否"],
  yesNo: ["是", "否"],
  publicStatuses: ["已公示", "未公示"],
  certStatuses: ["有效", "暂停", "注销", "撤销", "失效"],
  orgTypes: ["证券", "基金", "期货", "会管单位"],
  bureaus: [],
};

const platform: Field = {
  key: "platform",
  label: "适用移动平台类型",
  control: "select",
  options: "platforms",
  width: 170,
};
const org: Field = { key: "org", label: "机构名称", width: 230 };
const appCode: Field = { key: "appCode", label: "APP编码", width: 200 };
const unifiedSocialCreditCode: Field = {
  key: "unifiedSocialCreditCode",
  label: "统一社会信用代码",
  width: 220,
};
const certified: Field = {
  key: "certified",
  label: "是否通过证券期货业 App 安全认证",
  control: "select",
  options: "certified",
  width: 230,
};
const bureau: Field = { key: "bureau", label: "所属证监局", width: 150 };
const bureauFilter: Field = { ...bureau, control: "select", options: "bureaus" };
const orgType: Field = {
  key: "orgType",
  label: "机构类型",
  control: "select",
  options: "orgTypes",
  width: 140,
};
const newsFields: Field[] = [
  { key: "title", label: "标题", required: true, width: 380 },
  { key: "type", label: "类型", control: "select", options: "newsTypes", width: 110 },
  { key: "date", label: "发布日期", control: "date", width: 150 },
];
const filingFields: Field[] = [
  { key: "appName", label: "App 名称", required: true, width: 200 },
  appCode,
  { ...org, required: true },
  { ...unifiedSocialCreditCode, required: true },
  orgType,
  { key: "regProvinceCity", label: "机构注册地（省/市）", width: 180 },
  { key: "regCity", label: "机构注册地（市）", width: 160 },
  bureau,
  platform,
  { key: "other", label: "其它平台具体内容" },
  certified,
  { key: "certNo", label: "认证证书编号", width: 220 },
  {
    key: "publicStatus",
    label: "公示状态",
    control: "select",
    options: "publicStatuses",
    width: 120,
  },
  { key: "publicDate", label: "公示时间", control: "date", width: 150 },
  {
    key: "huaweiMarketDownload",
    label: "支持华为手机应用市场下载",
    control: "select",
    options: "yesNo",
    width: 240,
  },
  {
    key: "ipv6TrafficRatio",
    label: "检测支持IPV6访问的应用流量占比",
    control: "number",
    width: 280,
  },
  { key: "detectionDate", label: "检测时间", control: "date", width: 170 },
  { key: "remark", label: "备注", control: "textarea", width: 220 },
];
const certificationFields: Field[] = [
  { key: "appName", label: "App 产品名称", required: true, width: 220 },
  appCode,
  platform,
  { key: "other", label: "其它平台具体内容" },
  { key: "version", label: "App 版本号", width: 150 },
  { key: "certNo", label: "证书编号", width: 220 },
  { key: "org", label: "单位名称", width: 240 },
  orgType,
  bureau,
  { key: "inspector", label: "检测机构", width: 240 },
  { key: "status", label: "证书状态", control: "select", options: "certStatuses", width: 120 },
];

export const pageConfig: Record<AppSecurityKind, PageConfig> = {
  news: {
    title: "信息资讯",
    filters: [newsFields[0], newsFields[1]],
    fields: newsFields,
    columns: newsFields,
  },
  filing: {
    title: "证券期货业移动应用软件备案名单",
    filters: [
      filingFields[0],
      org,
      unifiedSocialCreditCode,
      orgType,
      bureauFilter,
      platform,
      { ...certified, label: "是否通过认证" },
    ],
    fields: filingFields,
    columns: filingFields.filter((field) => field.key !== "other" && field.key !== "appCode"),
  },
  certification: {
    title: "证券期货业 App 安全认证获证产品目录",
    filters: [
      certificationFields[0],
      platform,
      certificationFields[6],
      orgType,
      bureauFilter,
      certificationFields[9],
      certificationFields[5],
      certificationFields[10],
    ],
    fields: certificationFields,
    columns: certificationFields.filter(
      (field) => field.key !== "other" && field.key !== "appCode",
    ),
  },
};

export function buildQuery(
  filters: Record<string, string>,
  dates: string[] | null = [],
): Record<string, string> {
  const query = Object.fromEntries(Object.entries(filters).filter(([, value]) => value !== ""));
  if (dates?.[0]) query.dateFrom = dates[0];
  if (dates?.[1]) query.dateTo = dates[1];
  return query;
}

export function displayValue(row: Record<string, unknown>, key: string): string {
  if (key === "detectionDate" && row[key]) {
    const date = String(row[key]).match(/^(\d{4})-(\d{2})-(\d{2})$/);
    if (date) return `${date[1]}年${date[2]}月${date[3]}日`;
  }
  if (key === "platform" && row.platform) {
    return (
      platformValues(String(row.platform))
        .map((platform) => (platform === "其它" ? String(row.other || "其它") : platform))
        .join("/") || "-"
    );
  }
  return String(row[key] ?? "") || "-";
}

export function platformValues(platform: string | undefined): string[] {
  return [
    ...new Set(
      (platform || "")
        .split("/")
        .map((value) => value.trim())
        .filter(Boolean),
    ),
  ];
}
