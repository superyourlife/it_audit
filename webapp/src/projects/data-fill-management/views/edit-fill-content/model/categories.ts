import type { CategoryCode } from "./types";

export interface ReportCategory {
  key: string;
  label: string;
  categoryCode: CategoryCode;
  categoryName: string;
  dataKind: "object" | "list";
  component: "report" | "attachments";
}

export interface NavigationGroup {
  key: string;
  label: string;
  children: ReportCategory[];
}

const category = (
  key: string,
  label: string,
  categoryCode: CategoryCode,
  dataKind: ReportCategory["dataKind"] = "list",
  categoryName = label,
): ReportCategory => ({
  key,
  label,
  categoryCode,
  categoryName,
  dataKind,
  component: key === "other" ? "attachments" : "report",
});

export const reportNavigation: (ReportCategory | NavigationGroup)[] = [
  category("basic", "机构基本信息", "1010000", "object"),
  {
    key: "organization",
    label: "组织和人员",
    children: [
      category("staff", "人员投入", "1020100", "object"),
      category("committee", "信息技术治理委员会或类似机构", "1020200", "object"),
      category("leader", "分管信息技术的公司领导", "1020300", "object"),
      category("department", "信息科技部门信息", "1020400"),
    ],
  },
  category("capital", "资金投入", "1030000", "object"),
  {
    key: "infrastructure",
    label: "网络资源和基础设施信息",
    children: [
      category("machineRoom", "机房", "1120100"),
      category("cloud", "云平台", "1120200"),
      category("internet", "互联网资源信息", "1120300", "object"),
      category("networkDevice", "网络设备", "1120400"),
      category("networkSecurity", "网络安全防护", "1120500", "object"),
    ],
  },
  {
    key: "securityAssessment",
    label: "安全评估与审计",
    children: [
      category("levelProtection", "网络安全等级保护", "2010100", "object"),
      category("crypto", "商用密码应用安全评估", "2010200"),
      category("criticalProtection", "关基保护评估情况", "2010300"),
      category("drill", "攻防演练情况", "2010400", "object", "攻防演习情况"),
      category("riskAudit", "信息技术审计", "2010500"),
    ],
  },
  category("importantSystem", "重要信息系统", "1060000"),
  category("website", "门户网站", "1080000"),
  category("aiModel", "生成式人工智能（大语言模型）", "1090000"),
  category("coreData", "重要及核心数据", "1100000"),
  {
    key: "systemChanges",
    label: "信息系统的重大变更计划、记录",
    children: [
      category("majorChange", "年度重大变更计划", "2020100"),
      category("majorChangeRecord", "重大变更记录", "2020200"),
    ],
  },
  category("other", "其它", "3010000", "list", "其他"),
];

export const reportCategories = reportNavigation.flatMap((node) =>
  "children" in node ? node.children : [node],
);

const legacyCodes: Record<string, CategoryCode> = {
  "1020000": "1020100",
  "1110000": "1020300",
  "1040000": "1120100",
  "1050000": "1120300",
  "2080000": "1120400",
  "2010000": "2010100",
  "2020000": "2010200",
  "2030000": "2010300",
  "2040000": "2010400",
  "2050000": "2010500",
  "2060000": "2020100",
  "2090000": "2020200",
};

export const queryText = (value: unknown): string =>
  String((Array.isArray(value) ? value[0] : value) ?? "").trim();

export function resolveCategory(value: unknown): ReportCategory {
  const input = queryText(value);
  const code = legacyCodes[input] ?? input;
  return (
    reportCategories.find((item) => item.categoryCode === code || item.key === code) ??
    reportCategories[0]
  );
}

export interface FormContext {
  orgCode: string;
  noticeId: string | null;
  version: string;
  categoryCode: CategoryCode;
  reportYear?: string;
  queryType: "save" | "select";
}

export const formContextKey = (context: FormContext): string =>
  JSON.stringify([
    context.orgCode,
    context.noticeId ?? "",
    context.version,
    context.reportYear ?? "",
    context.categoryCode,
    context.queryType,
  ]);
