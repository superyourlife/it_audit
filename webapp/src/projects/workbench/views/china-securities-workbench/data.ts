import BigNumber from "bignumber.js";
import type {
  WorkbenchTechnologyAssetSummary,
  WorkbenchVulnerabilitySummary,
} from "../../services/api";

// 尚未接入接口的模块保留设计示例数据；资产概览、通报预警和漏洞库由接口驱动。
interface Statistic {
  label: string;
  value: string;
  unit: string;
}

interface Indicator {
  title: string;
  color: string;
  background: string;
  metrics: Statistic[];
}

export const workbenchLinks = {
  indicators: "/audit/views/technology-risk-management/key-metric-detail/index",
  assets: "/data-fill-management/views/report-result/index",
  notices: "/warning-notice/regulator/List",
  risks: "/audit/views/technology-risk-management/institution-risk/index",
  vulnerabilities: "/software-vulnerability/Library",
};

export const indicators: Indicator[] = [
  {
    title: "安全治理",
    color: "#53bd63",
    background: "#eff8ef",
    metrics: [
      { label: "信息科技人员占比", value: "7", unit: "%" },
      { label: "信息科技投入占比", value: "5", unit: "%" },
      { label: "信息科技外包人员比例", value: "5", unit: "%" },
    ],
  },
  {
    title: "关基安全",
    color: "#ff923f",
    background: "#fff5ed",
    metrics: [
      { label: "关基机构数量", value: "36", unit: "个" },
      { label: "通过关基保护评估", value: "28", unit: "个" },
      { label: "通过密评机构", value: "21", unit: "个" },
    ],
  },
  {
    title: "运行安全",
    color: "#3475ff",
    background: "#edf2ff",
    metrics: [
      { label: "压力测试覆盖率", value: "100", unit: "%" },
      { label: "同城/异地灾备覆盖率", value: "96.8", unit: "%" },
      { label: "自建重要系统比例", value: "58.6", unit: "%" },
    ],
  },
  {
    title: "网络安全",
    color: "#50c5e9",
    background: "#effaff",
    metrics: [
      { label: "年度安全事件数量", value: "10", unit: "个" },
      { label: "三级以上等保系统", value: "412", unit: "个" },
      { label: "攻防演练参与机构", value: "86", unit: "个" },
    ],
  },
  {
    title: "数据安全",
    color: "#ff7c62",
    background: "#fff3f1",
    metrics: [
      { label: "重要及核心数据机构", value: "145", unit: "个" },
      { label: "重要及核心数据总量", value: "18.6", unit: "PB" },
      { label: "个人信息数据总量", value: "9,860", unit: "亿" },
    ],
  },
  {
    title: "人工智能安全",
    color: "#a67be8",
    background: "#f6f1fc",
    metrics: [
      { label: "涉及多AI大模型", value: "130", unit: "个" },
      { label: "已备案AI模型", value: "96", unit: "个" },
      { label: "安全评估覆盖率", value: "78", unit: "%" },
    ],
  },
  {
    title: "供应链安全",
    color: "#20b8c3",
    background: "#edf8fa",
    metrics: [
      { label: "行业重要信息系统开发商数量", value: "2,418", unit: "个" },
      { label: "数据库/中间件国产厂商占比", value: "86", unit: "%" },
      { label: "芯片/服务器/云国产厂商占比", value: "89", unit: "%" },
    ],
  },
];

const assetDefinitions: {
  key: keyof WorkbenchTechnologyAssetSummary;
  label: string;
  unit: string;
  largeUnit?: string;
}[] = [
  { key: "orgArchiveCount", label: "机构档案总数", unit: "家" },
  { key: "criticalOrgCount", label: "关基机构总数", unit: "个" },
  { key: "itPersonnelCount", label: "信息科技人员总数", unit: "人", largeUnit: "万人" },
  { key: "annualItInvestmentAmount", label: "年度信息技术投入", unit: "万元", largeUnit: "亿元" },
  { key: "importantSystemCount", label: "重要信息系统数量", unit: "个" },
  { key: "dataCenterCount", label: "机房数量", unit: "间" },
  { key: "aiModelCount", label: "人工智能模型数量", unit: "个" },
  { key: "appCount", label: "APP数量", unit: "款" },
];

function formatStatisticValue(value: BigNumber, decimalPlaces: number): string {
  return value.decimalPlaces(decimalPlaces, BigNumber.ROUND_HALF_UP).toFormat({
    decimalSeparator: ".",
    groupSeparator: ",",
    groupSize: 3,
  });
}

function formatAssetValue(value: BigNumber): string {
  return formatStatisticValue(value, 2);
}

export function createTechnologyAssetStatistics(
  summary?: Partial<WorkbenchTechnologyAssetSummary> | null,
): Statistic[] {
  return assetDefinitions.map(({ key, label, unit, largeUnit }) => {
    const value = summary?.[key];
    if (typeof value !== "number" || !Number.isFinite(value)) {
      return { label, value: "—", unit };
    }
    const number = new BigNumber(value);
    if (largeUnit && number.gte(10000)) {
      return { label, value: formatAssetValue(number.dividedBy(10000)), unit: largeUnit };
    }
    return { label, value: formatAssetValue(number), unit };
  });
}

export type OverviewPosition = "top" | "left" | "right" | "bottom";

export interface OverviewEntry {
  position: OverviewPosition;
  title: string;
  description: string;
  to: string;
}

export const overviewEntries: OverviewEntry[] = [
  {
    position: "top",
    title: "摸清底数",
    description: "进入数据填报管理",
    to: workbenchLinks.assets,
  },
  {
    position: "left",
    title: "通报整改",
    description: "进入通报预警管理",
    to: workbenchLinks.notices,
  },
  {
    position: "right",
    title: "认清风险",
    description: "进入科技风险管理",
    to: workbenchLinks.risks,
  },
  {
    position: "bottom",
    title: "找出漏洞",
    description: "进入漏洞管理",
    to: workbenchLinks.vulnerabilities,
  },
];

export type MonitoringPeriod = "day" | "week" | "month" | "year";

export const monitoringPeriods: { label: string; value: MonitoringPeriod }[] = [
  { label: "本日", value: "day" },
  { label: "本周", value: "week" },
  { label: "本月", value: "month" },
  { label: "本年", value: "year" },
];

// 原画板只提供本日示例；其他周期使用空态，不复用本日数据冒充统计结果。
export const dailyNetworkStats = {
  attacks: "1,599,632",
  institutions: "19",
  intelligence: [
    { label: "IP情报", value: "1,586" },
    { label: "漏洞情报", value: "624" },
    { label: "钓鱼邮件", value: "258" },
  ],
};

export const tradingIncidents = [
  {
    name: "中信建投",
    level: "danger",
    duration: "00:16:32",
    tags: ["网关闪断", "网关中断", "交易单元委托异常"],
  },
  {
    name: "招商证券",
    level: "warning",
    duration: "00:02:08",
    tags: ["网关闪断", "机构委托异常"],
  },
  {
    name: "国泰海通",
    level: "danger",
    duration: "00:09:28",
    tags: ["网关中断", "交易单元委托异常"],
  },
];

const vulnerabilityDefinitions: {
  key: keyof WorkbenchVulnerabilitySummary;
  label: string;
  unit: string;
}[] = [
  { key: "collectedVulnerabilityCount", label: "收集漏洞", unit: "个" },
  { key: "involvedVendorCount", label: "涉及服务商", unit: "家" },
  { key: "involvedProductCount", label: "涉及产品", unit: "款" },
];

export function createVulnerabilityStatistics(
  summary?: Partial<WorkbenchVulnerabilitySummary> | null,
): Statistic[] {
  return vulnerabilityDefinitions.map(({ key, label, unit }) => {
    const value = summary?.[key];
    return {
      label,
      unit,
      value:
        typeof value === "number" && Number.isFinite(value)
          ? formatStatisticValue(new BigNumber(value), 0)
          : "—",
    };
  });
}
