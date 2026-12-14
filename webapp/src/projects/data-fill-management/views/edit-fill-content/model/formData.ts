import BigNumber from "bignumber.js";
import { resolveCategory, formContextKey, type FormContext } from "./categories";
import { formFields, type FieldDefinition, type FieldFormat } from "./fields";
import type { CategoryCode, CategoryDataMap, WarnNoticeAttachmentDto } from "./types";

export type FormValue = string | number | string[] | FormRecord[] | WarnNoticeAttachmentDto | null;
export interface FormRecord {
  [name: string]: FormValue;
}
export interface OrganizationContext {
  orgType?: string;
  orgTypeParent?: string;
  isCiUnit?: string;
}
export interface ValidationIssue {
  path: string;
  message: string;
}
export interface DictionaryItem {
  itemName: string;
  dictCode?: string;
  parentItemName?: string;
  itemCode?: string;
  parentItemCode?: string;
}
export type FormDictionaries = Record<string, DictionaryItem[]>;

/** 字段值变更事件载荷，供容器按行做联动处理，展示组件不感知业务。 */
export interface FieldChangePayload {
  field: FieldDefinition;
  record: FormRecord;
  value: FormValue;
}

export const isRecord = (value: unknown): value is Record<string, unknown> =>
  value !== null && typeof value === "object" && !Array.isArray(value);

export function normalizeRectificationAttachment(value: unknown): WarnNoticeAttachmentDto | null {
  if (!isRecord(value)) return null;
  const fileId = String(value.fileId ?? "").trim();
  if (!fileId) return null;
  const attachmentId = String(value.attachmentId ?? "").trim();
  const fileSize = Number(value.fileSize ?? 0);
  return {
    ...(attachmentId ? { attachmentId } : {}),
    fileId,
    fileName: String(value.fileName ?? "").trim() || "附件",
    fileType: String(value.fileType ?? "").trim(),
    fileSize: Number.isFinite(fileSize) && fileSize >= 0 ? fileSize : 0,
    fileUrl: String(value.fileUrl ?? "").trim(),
  };
}

/** 统一协议也可能由 httpClient 包在 data 中；每一层都检查业务失败。 */
export function responseBody(response: unknown): unknown {
  let value = response;
  for (let depth = 0; depth < 5 && isRecord(value); depth++) {
    if (value.code !== undefined && String(value.code) !== "0") {
      throw new Error(String(value.msg ?? value.message ?? "请求失败"));
    }
    if (Object.prototype.hasOwnProperty.call(value, "body")) value = value.body;
    else if (Object.prototype.hasOwnProperty.call(value, "data")) value = value.data;
    else break;
  }
  return value;
}

function parseData(data: unknown): unknown {
  if (typeof data !== "string" || !data.trim()) return data;
  try {
    return JSON.parse(data);
  } catch {
    throw new Error("返回的表单数据不是有效的 JSON，请重新加载");
  }
}

export const fieldsFor = (code: CategoryCode): FieldDefinition[] =>
  code === "3010000" ? [] : formFields[code];

export function emptyRecord(fields: FieldDefinition[]): FormRecord {
  return Object.fromEntries(
    fields.map((field) => [
      field.name,
      field.valueType === "records" || field.valueType === "strings"
        ? []
        : field.valueType === "number"
          ? 0
          : "",
    ]),
  );
}

/** 历史 AI 应用模式曾以自由文本保存，回显时兼容常见分隔符。 */
const splitLegacyMultiValue = (value: string): string[] =>
  value
    .split(/[,，、]/)
    .map((item) => item.trim())
    .filter(Boolean);

const LEVEL_PROTECTION_FILING_FIELDS = [
  "filingCertificateNo",
  "classificationDate",
  "assessmentReportDate",
] as const;

const levelProtectionFieldVisible = (name: string, record: Record<string, unknown>): boolean => {
  if (name === "systemNameLv0") return record.coversAllInformationSystems === "否";
  if (LEVEL_PROTECTION_FILING_FIELDS.some((field) => field === name)) {
    const level = textValue(record.classificationLevel).trim();
    return Boolean(level) && level !== "未定级";
  }
  return true;
};

function normalizeRecord(
  code: CategoryCode,
  fields: FieldDefinition[],
  input: unknown,
  path: string,
): FormRecord {
  if (!isRecord(input)) throw new Error(`${path}应为对象，无法安全回显`);
  const record = emptyRecord(fields);
  for (const field of fields) {
    if (code === "2010400" && field.name === "drillDetails" && input.participated !== "是") continue;
    if (code === "2010100" && !levelProtectionFieldVisible(field.name, input)) continue;
    const value = input[field.name];
    if (field.control === "rectification") {
      const mode = input.rectificationType ?? "";
      if (mode !== "" && mode !== "txt" && mode !== "file") {
        throw new Error("整改情况填写方式只能选择文本或附件");
      }
      record.rectificationType = mode || "txt";
      record.rectificationAttachment =
        mode === "file" ? normalizeRectificationAttachment(input.rectificationAttachment) : null;
      if (mode === "file") continue;
    }
    if (value === undefined || value === null || value === "") continue;
    const fieldPath = `${path}.${field.name}`;
    if (field.valueType === "records") {
      if (!Array.isArray(value)) throw new Error(`${field.label}应为明细列表`);
      record[field.name] = value.map((item, index) =>
        normalizeRecord(code, field.children ?? [], item, `${fieldPath}[${index}]`),
      );
    } else if (field.valueType === "strings") {
      if (code === "1090000" && field.name === "appMode" && typeof value === "string") {
        record[field.name] = splitLegacyMultiValue(value);
      } else {
        if (!Array.isArray(value) || value.some((item) => typeof item === "object")) {
          throw new Error(`${field.label}应为字符串列表`);
        }
        record[field.name] = value.map(String);
      }
    } else {
      if (typeof value === "object") throw new Error(`${field.label}应为单个值`);
      record[field.name] = field.valueType === "number" ? Number(value) : String(value);
    }
  }
  // 旧版多选不能拼成一个系统名称，防止保存时静默丢失记录。
  if (Array.isArray(input.filedSystemNames) && input.filedSystemNames.length) {
    throw new Error("历史等保备案名称为多选，请按每个系统独立填写后保存");
  }
  clearOptionalDomesticField(code, record);
  return record;
}

/** 不把列表压成首条，不从旧成功率推算成功次数，也不猜测嵌套数组的位置。 */
export function normalizeCategoryData<C extends CategoryCode>(
  code: C,
  data: unknown,
): CategoryDataMap[C] {
  const input = parseData(data);
  const fields = fieldsFor(code);
  if (code === "3010000") {
    if (input == null || input === "") return [] as unknown as CategoryDataMap[C];
    if (!Array.isArray(input)) throw new Error("附件数据应为列表");
    return input as CategoryDataMap[C];
  }
  if (resolveCategory(code).dataKind === "object") {
    const object = Array.isArray(input) && input.length === 1 ? input[0] : input;
    if (Array.isArray(object)) {
      if (!object.length) return emptyRecord(fields) as unknown as CategoryDataMap[C];
      throw new Error("对象表单返回了多条记录，无法安全回显");
    }
    return normalizeRecord(
      code,
      fields,
      object == null || object === "" ? {} : object,
      "data",
    ) as unknown as CategoryDataMap[C];
  }
  const rows =
    input == null || input === "" || (isRecord(input) && !Object.keys(input).length)
      ? []
      : Array.isArray(input)
        ? input
        : isRecord(input)
          ? [input]
          : null;
  if (!rows) throw new Error("列表表单返回的数据结构不正确");
  return rows.map((row, index) =>
    normalizeRecord(code, fields, row, `data[${index}]`),
  ) as unknown as CategoryDataMap[C];
}

/** 日志永久留存填 -1，非负月数保存时统一补足两位小数。 */
const LOG_RETENTION_FIELDS = ["businessLogRetention", "systemLogRetention"] as const;
const CRYPTO_ASSESSMENT_DETAIL_FIELDS = [
  "assessmentOrg",
  "assessmentResult",
  "assessmentDate",
] as const;

const isCryptoAssessmentDetail = (name: string) =>
  CRYPTO_ASSESSMENT_DETAIL_FIELDS.some((field) => field === name);
const requiresCryptoAssessmentDetails = (status: FormValue) =>
  status === "完成系统商用密码评估，测评机构出具针对系统的商用密码应用安全性评估报告" ||
  status === "将评估报告报密码局备案";

/** 保存时清理不适用的明细，并统一灾备时长和日志留存时间的格式。 */
export function prepareCategorySaveData<C extends CategoryCode>(
  code: C,
  data: unknown,
): CategoryDataMap[C] {
  const normalized = normalizeCategoryData(code, data);
  if (code === "2010200") {
    for (const record of normalized as CategoryDataMap["2010200"]) {
      if (!requiresCryptoAssessmentDetails(record.assessmentDone)) {
        for (const field of CRYPTO_ASSESSMENT_DETAIL_FIELDS) record[field] = "";
      }
    }
  }
  if (code === "2010500") {
    for (const record of normalized as CategoryDataMap["2010500"]) {
      if (record.type === "未开展") {
        record.scope = "";
        record.scopeValue = "";
        record.period = "";
      }
    }
  }
  if (code === "1060000") {
    const durationFields = fieldsFor(code).filter((field) => field.format === "DURATION");
    for (const record of normalized as CategoryDataMap["1060000"]) {
      if (importantSystemCertificateReadOnly(record.protectionLevel)) record.certificateNo = "无";
      const row = record as unknown as FormRecord;
      for (const { name } of durationFields) {
        row[name] = durationSecondsText(textValue(row[name]));
      }
      for (const name of LOG_RETENTION_FIELDS) {
        if (validFormat(record[name], "NON_NEGATIVE_NUMBER_TWO_DECIMAL_PLACES"))
          record[name] = formatMoney(record[name]);
      }
    }
  }
  if (vendorModeFields[code] && Array.isArray(normalized)) {
    for (const record of normalized as unknown as FormRecord[]) {
      if (vendorModeRule(code, record) === "none") fillNoVendor(record);
    }
  }
  return normalized;
}

export const textValue = (value: unknown): string => (value == null ? "" : String(value));
export const importantSystemCertificateReadOnly = (level: unknown): boolean =>
  ["一级", "未定级"].includes(textValue(level).trim());
const NO_DATA_INTERACTION = "无交互";

export function dataInteractionError(
  interaction: string,
  otherInteractions: readonly string[],
): string {
  if (!interaction) return "";
  if (otherInteractions.includes(interaction)) return "每种交互情况只能填写一次";
  if (
    interaction === NO_DATA_INTERACTION
      ? otherInteractions.some(Boolean)
      : otherInteractions.includes(NO_DATA_INTERACTION)
  ) {
    return "「无交互」不能与其他交互情况同时选择";
  }
  return "";
}

const isZeroMoney = (value: unknown): boolean => /^0(?:\.0{0,2})?$/.test(textValue(value));
export const selectedValues = (value: unknown): string[] =>
  Array.isArray(value)
    ? value.map(String)
    : textValue(value)
        .split(/[,，]/)
        .map((item) => item.trim())
        .filter(Boolean);
export const hasOther = (value: unknown): boolean =>
  selectedValues(value).some((item) => item === "其他" || item === "其它");
export const isCiOrganization = (org: OrganizationContext): boolean | undefined =>
  ["Y", "是"].includes(org.isCiUnit ?? "")
    ? true
    : ["N", "否"].includes(org.isCiUnit ?? "")
      ? false
      : undefined;

export function categoryApplicable(code: CategoryCode, org: OrganizationContext): boolean {
  if (code === "2010300") return isCiOrganization(org) !== false;
  if (["2020100", "2020200"].includes(code)) {
    return !["证券公司", "期货公司", "基金公司"].includes(org.orgType ?? "");
  }
  return true;
}

const stressFields: Record<string, [string[], string?]> = {
  peakOrderRateMax: [["证券交易所"], "交易系统"],
  totalOrderMax: [["证券交易所"], "交易系统"],
  totalTradeMax: [["证券交易所"], "交易系统"],
  dailySettlementMax: [["中国结算", "中国结算分公司"], "结算系统"],
  dailyAccountOpenMax: [["中国结算", "中国结算分公司"], "开户系统"],
  peakOrderRateMax2: [["期货交易所"], "交易系统"],
  totalOrderMax2: [["期货交易所"], "交易系统"],
  totalTradeMax2: [["期货交易所"], "交易系统"],
  totalTradeMax3: [["期货交易所"], "结算系统"],
  totalPositionMax: [["期货交易所"]],
  dailySettlementCapacity: [["期货交易所"]],
  dailyAccountOpenMax2: [["期货市场监控中心"], "开户系统"],
};

/** “其他”类自定义值字段与其来源字段的配对：actualValue ↔ dictValue，其余 xxxValue ↔ xxx。 */
const otherSourceOf = (name: string): string =>
  name === "actualValue" ? "dictValue" : name.endsWith("Value") ? name.slice(0, -5) : "";

const networkSecurityCreditCodeSources = {
  networkSecurityCreditCode: "networkSecurityVendor",
  endpointSecurityCreditCode: "endpointSecurityVendor",
  dataSecurityCreditCode: "dataSecurityVendor",
  developmentSecurityCreditCode: "developmentSecurityVendor",
  cloudSecurityCreditCode: "cloudSecurityVendor",
  applicationSecurityCreditCode: "applicationSecurityVendor",
  securityManagementOperationCreditCode: "securityManagementOperationVendor",
  securityServiceCreditCode: "securityServiceVendor",
};

const vendorCreditCodeSources: Partial<Record<CategoryCode, Record<string, string>>> = {
  "1120200": { creditCode: "brand" },
  "1120400": { creditCode: "vendor" },
  "1120500": networkSecurityCreditCodeSources,
};

const vendorModeFields: Partial<Record<CategoryCode, "devMode" | "buildMode">> = {
  "1060000": "devMode",
  "1080000": "devMode",
  "1090000": "buildMode",
};
const vendorFields = ["vendorName", "vendorCode"] as const;
const aiVendorModes = ["合作开发", "外购"];
const isVendorField = (name: string) => vendorFields.some((field) => field === name);

function vendorModeRule(code: CategoryCode, record: FormRecord): "required" | "none" | undefined {
  const modeField = vendorModeFields[code];
  if (!modeField) return undefined;
  const mode = textValue(record[modeField]).trim();
  if (!mode) return undefined;
  if (modeField === "buildMode") {
    if (mode === "自研") return "none";
    return aiVendorModes.includes(mode) ? "required" : undefined;
  }
  // 已保存的门户网站记录可能仍使用旧外包值，继续校验已有服务商信息。
  const legacyWebsiteOutsourcing = code === "1080000" && ["整体外包", "部分外包"].includes(mode);
  return legacyWebsiteOutsourcing || ["联合开发", "外包开发", "外购"].includes(mode)
    ? "required"
    : "none";
}

export const vendorFieldReadOnly = (code: CategoryCode, name: string, record: FormRecord): boolean =>
  isVendorField(name) && vendorModeRule(code, record) === "none";

function fillNoVendor(record: FormRecord): void {
  for (const field of vendorFields) record[field] = "无";
}

/** 国产属性的显示、必填与清理共用业务条件，与页面是否只读无关。 */
function domesticFieldRequired(
  code: CategoryCode,
  name: string,
  record: FormRecord,
): boolean | undefined {
  if (name !== "isDomestic") return undefined;
  if (code === "1060000") return hasOther(record.dictValue);
  if (code === "1120200") return record.brand === "其他";
  if (code === "1120400") return record.vendor === "其他";
  if (code === "1120500")
    return Object.values(networkSecurityCreditCodeSources).some((name) => hasOther(record[name]));
  if (code === "1090000") return aiVendorModes.includes(textValue(record.buildMode));
  return undefined;
}

function clearOptionalDomesticField(code: CategoryCode, record: FormRecord): void {
  if ("isDomestic" in record && domesticFieldRequired(code, "isDomestic", record) === false) {
    record.isDomestic = "";
  }
}

/** 压力测试结果字段与其指标字段共用一条可见/必填规则。 */
const stressFieldOf = (name: string) => stressFields[name.replace(/StressTestResult$/, "")];

export function fieldVisible(
  code: CategoryCode,
  field: FieldDefinition,
  record: FormRecord,
  org: OrganizationContext,
): boolean {
  const name = field.name;
  const creditCodeVendor = vendorCreditCodeSources[code]?.[name];
  if (creditCodeVendor) return record[creditCodeVendor] === "其他";
  const domesticRequired = domesticFieldRequired(code, name, record);
  if (domesticRequired !== undefined) return domesticRequired;
  if (code === "1010000" && name === "companyName") return record.haveSub === "是";
  if (code === "1020100" && name.endsWith("Remark")) {
    return record[name.slice(0, -6)] === "0" || Boolean(record[name]);
  }
  if (code === "1030000" && name.endsWith("Remark")) return isZeroMoney(record[name.slice(0, -6)]);
  if (code === "1060000") {
    if (name === "systemCategories") return record.tradingSettlement === "是";
    const stress = stressFieldOf(name);
    if (stress)
      return (
        stress[0].includes(org.orgType ?? "") &&
        (!stress[1] || selectedValues(record.systemCategories).includes(stress[1]))
      );
    if (name === "drillScope") return record.drillDate !== "无";
  }
  if (code === "1090000") {
    if (name === "customerCount") return record.tradingExecution === "是";
    if (["filingNo", "filingDate"].includes(name)) return record.filed === "是";
    if (name.startsWith("evaluation")) {
      return (
        record.securityAssessmentDone === "是" ||
        (!textValue(record.securityAssessmentDone).trim() && Boolean(record[name]))
      );
    }
  }
  if (code === "1100000") {
    if (name === "otherDataProcessor") {
      const interaction = textValue(record.interaction).trim();
      return Boolean(interaction) && interaction !== NO_DATA_INTERACTION;
    }
    if (name === "exportSecurityAssessmentDate")
      return record.exportSecurityAssessmentFiled === "是";
    if (name.startsWith("riskAssessment") && name !== "riskAssessmentDone")
      return record.riskAssessmentDone === "是";
  }
  if (code === "2010100" && !levelProtectionFieldVisible(name, record)) return false;
  if (code === "2010200" && isCryptoAssessmentDetail(name))
    return requiresCryptoAssessmentDetails(record.assessmentDone);
  if (code === "2010400" && name === "drillDetails") return record.participated === "是";
  if (
    code === "2010500" &&
    record.type === "未开展" &&
    ["scope", "scopeValue", "period"].includes(name)
  )
    return false;
  const otherSource = otherSourceOf(name);
  if (otherSource && Object.prototype.hasOwnProperty.call(record, otherSource))
    return hasOther(record[otherSource]);
  return true;
}

/** 标签标识和提交完整性校验共用此规则；可选列表仅在已有明细内检查必填字段。 */
export function fieldRequired(
  code: CategoryCode,
  field: FieldDefinition,
  record: FormRecord,
  org: OrganizationContext,
): boolean {
  if (!categoryApplicable(code, org) || !fieldVisible(code, field, record, org)) return false;
  const name = field.name;
  const domesticRequired = domesticFieldRequired(code, name, record);
  if (domesticRequired !== undefined) return domesticRequired;
  if (vendorModeFields[code] && isVendorField(name))
    return vendorModeRule(code, record) === "required";
  if (field.required || vendorCreditCodeSources[code]?.[name]) return true;
  const otherSource = otherSourceOf(name);
  if (otherSource in record && hasOther(record[otherSource])) return true;
  if (code === "1010000" && name === "companyName") return record.haveSub === "是";
  if (code === "1020100" && name.endsWith("Remark")) return record[name.slice(0, -6)] === "0";
  if (code === "1030000" && name.endsWith("Remark")) return isZeroMoney(record[name.slice(0, -6)]);
  if (code === "1060000") {
    if (name === "certificateNo")
      return (
        Boolean(textValue(record.protectionLevel).trim()) &&
        !importantSystemCertificateReadOnly(record.protectionLevel)
      );
    if (name === "localDrCapacity") return Boolean(textValue(record.localDrRoom).trim());
    if (name === "remoteDrCapacity") return Boolean(textValue(record.remoteDrRoom).trim());
    if (name === "drillScope") return record.drillDate !== "无";
    if (stressFieldOf(name)) return true;
  }
  if (code === "1090000") {
    if (name === "customerCount") return record.tradingExecution === "是";
    if (["filingNo", "filingDate"].includes(name)) return record.filed === "是";
    if (["evaluationOrg", "evaluationDate", "evaluationResult"].includes(name))
      return record.securityAssessmentDone === "是";
  }
  if (code === "1100000") {
    if (name === "exportSecurityAssessmentDate")
      return record.exportSecurityAssessmentFiled === "是";
    if (["riskAssessmentDate", "riskAssessmentOrg", "riskAssessmentResult"].includes(name))
      return record.riskAssessmentDone === "是";
  }
  return false;
}

/** 根据用户修改后的控制字段清理不再适用的联动值。 */
export function changeField(
  code: CategoryCode,
  record: FormRecord,
  name: string,
  value: FormValue,
): void {
  const previousValue = record[name];
  record[name] = value;
  const creditCodeSources = vendorCreditCodeSources[code];
  if (creditCodeSources && value !== previousValue) {
    for (const [creditCode, vendor] of Object.entries(creditCodeSources)) {
      if (name === vendor) record[creditCode] = "";
    }
  }
  if (code === "1100000" && name === "interaction" && value !== previousValue) {
    record.otherDataProcessor = "";
  }
  if (
    value !== previousValue &&
    ((code === "1120200" && name === "brand") || (code === "1120400" && name === "vendor"))
  ) {
    record.isDomestic = "";
  }
  if (code === "2010100") {
    if (name === "coversAllInformationSystems" && value !== "否") record.systemNameLv0 = "";
    if (name === "classificationLevel" && value !== previousValue) {
      for (const field of LEVEL_PROTECTION_FILING_FIELDS) record[field] = "";
    }
  }
  if (code === "2010200" && name === "assessmentDone" && value !== previousValue) {
    for (const field of CRYPTO_ASSESSMENT_DETAIL_FIELDS) record[field] = "";
  }
  if (code === "2010400" && name === "participated" && value !== "是") {
    record.drillDetails = [];
  }
  if (
    code === "2010400" &&
    name === "rectificationType" &&
    value !== (previousValue || "txt")
  ) {
    record.rectification = "";
    record.rectificationAttachment = null;
  }
  if (code === "1060000" && name === "tradingSettlement" && value !== "是") {
    record.systemCategories = [];
    for (const field of fieldsFor(code)) {
      if (stressFieldOf(field.name)?.[1]) record[field.name] = "";
    }
  }
  if (code === "2010500" && name === "type" && value === "未开展") {
    record.scope = "";
    record.scopeValue = "";
    record.period = "";
  }
  if (name === "haveSub" && value !== "是") record.companyName = [];
  if (
    code === "1030000" &&
    !name.endsWith("Remark") &&
    `${name}Remark` in record &&
    !isZeroMoney(value)
  )
    record[`${name}Remark`] = "";
  if (code === "1060000" && name === "protectionLevel") {
    if (importantSystemCertificateReadOnly(value)) record.certificateNo = "无";
    else if (importantSystemCertificateReadOnly(previousValue) || record.certificateNo === "无")
      record.certificateNo = "";
  }
  if (name === vendorModeFields[code]) {
    if (vendorModeRule(code, record) === "none") {
      fillNoVendor(record);
    } else {
      for (const field of vendorFields) {
        if (record[field] === "无") record[field] = "";
      }
    }
  }
  const reset: Record<string, string[]> = {
    tradingExecution: ["customerCount"],
    filed: ["filingNo", "filingDate"],
    exportSecurityAssessmentFiled: ["exportSecurityAssessmentDate"],
    riskAssessmentDone: [
      "riskAssessmentDate",
      "riskAssessmentOrg",
      "riskAssessmentOrgCode",
      "riskAssessmentResult",
    ],
    securityAssessmentDone: [
      "evaluationOrg",
      "evaluationOrgCode",
      "evaluationDate",
      "evaluationResult",
    ],
  };
  if (value !== "是") for (const target of reset[name] ?? []) record[target] = "";
  if (name === "drillDate" && value === "无") {
    record.drillScope = "";
    record.drillScopeValue = "";
  }
  const otherName = name === "dictValue" ? "actualValue" : `${name}Value`;
  if (otherName in record && !hasOther(value)) record[otherName] = "";
  if (code === "1060000" && name === "systemCategories") {
    for (const field of fieldsFor(code)) {
      const expected = stressFieldOf(field.name)?.[1];
      if (expected && !selectedValues(value).includes(expected)) record[field.name] = "";
    }
  }
  clearOptionalDomesticField(code, record);
}

export function formatMoney(value: string): string {
  if (!/^-?(0|[1-9]\d*)(\.\d{0,2})?$/.test(value)) return value;
  const [whole, decimals = ""] = value.split(".");
  return `${whole}.${decimals.padEnd(2, "0")}`;
}

const secondsUnit = { label: "秒", seconds: 1 };
const durationUnits = [
  { label: "天", seconds: 86400 },
  { label: "小时", seconds: 3600 },
  { label: "分钟", seconds: 60 },
];
const DurationNumber = BigNumber.clone({
  DECIMAL_PLACES: 2,
  ROUNDING_MODE: BigNumber.ROUND_HALF_UP,
});

/** 兼容带单位的历史值，编辑和重新保存时换算成秒数。 */
export function durationSecondsText(value: string): string {
  const unit = [...durationUnits, secondsUnit].find(({ label }) => value.endsWith(label));
  if (!unit) return value;
  const amount = value.slice(0, -unit.label.length);
  if (!validFormat(amount, "NUMBER_GT_ZERO")) return value;
  return unit === secondsUnit ? amount : new DurationNumber(amount).times(unit.seconds).toFixed();
}

export function formatDurationPreview(value: string): string {
  if (!validFormat(value, "DURATION")) return "";
  const seconds = new DurationNumber(value);
  const unit = durationUnits.find((entry) => seconds.gt(entry.seconds)) ?? secondsUnit;
  return `${seconds.dividedBy(unit.seconds).toFixed(2)} ${unit.label}`;
}

function validDate(value: string, monthOnly = false): boolean {
  if (
    !new RegExp(
      monthOnly ? "^\\d{4}-(0[1-9]|1[0-2])$" : "^\\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[12]\\d|3[01])$",
    ).test(value)
  )
    return false;
  if (monthOnly) return true;
  const [year, month, day] = value.split("-").map(Number);
  const date = new Date(0);
  date.setUTCFullYear(year, month - 1, day);
  return (
    date.getUTCFullYear() === year && date.getUTCMonth() === month - 1 && date.getUTCDate() === day
  );
}

export function validFormat(value: string, format: FieldFormat): boolean {
  if (format === "LOG_RETENTION") {
    return value === "-1" || validFormat(value, "NON_NEGATIVE_NUMBER_TWO_DECIMAL_PLACES");
  }
  const positiveNumber = /^(?!0+(\.0+)?$)(0|[1-9]\d*)(\.\d+)?$/;
  const patterns: Partial<Record<FieldFormat, RegExp>> = {
    POSITIVE_INTEGER: /^[1-9]\d*$/,
    NON_NEGATIVE_INTEGER: /^(0|[1-9]\d*)$/,
    NUMBER_GT_ZERO: positiveNumber,
    NON_NEGATIVE_NUMBER_TWO_DECIMAL_PLACES: /^(0|[1-9]\d*)(\.\d{1,2})?$/,
    NON_NEGATIVE_NUMBER_EXACT_TWO_DECIMAL_PLACES: /^(0|[1-9]\d*)\.\d{2}$/,
    NUMBER_EXACT_TWO_DECIMAL_PLACES: /^-?(0|[1-9]\d*)\.\d{2}$/,
    PHONE: /^(1[3-9]\d{9}|0\d{2,3}-?\d{7,8}(-\d{1,6})?)$/,
    MOBILE_CN: /^1[3-9]\d{9}$/,
    EMAIL: /^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$/,
    USCC: /^[0-9A-HJ-NPQRTUWXY]{18}$/,
    DURATION: positiveNumber,
    PERCENT: /^(100\.00|(0|[1-9]\d?)\.\d{2})%$/,
  };
  if (format === "DATE_YYYY_MM") return validDate(value, true);
  if (format === "DATE_YYYY_MM_DD") return validDate(value);
  if (format === "DATE_RANGE_YYYY_MM") {
    const parts = value.split("—");
    const [start, end] = parts;
    return (
      parts.length === 2 &&
      validDate(start ?? "", true) &&
      validDate(end ?? "", true) &&
      start <= end
    );
  }
  if (format === "DATE_RANGE_YYYY_MM_DD") {
    return (
      value.length === 21 &&
      value[10] === "-" &&
      validDate(value.slice(0, 10)) &&
      validDate(value.slice(11)) &&
      value.slice(0, 10) <= value.slice(11)
    );
  }
  return Boolean(patterns[format]?.test(value));
}

const formatHints: Partial<Record<FieldFormat, string>> = {
  POSITIVE_INTEGER: "填写正整数",
  NON_NEGATIVE_INTEGER: "填写非负整数，允许 0",
  NUMBER_GT_ZERO: "填写大于 0 的数字",
  NON_NEGATIVE_NUMBER_TWO_DECIMAL_PLACES: "填写非负数，最多两位小数",
  NON_NEGATIVE_NUMBER_EXACT_TWO_DECIMAL_PLACES: "填写非负数，保留两位小数",
  NUMBER_EXACT_TWO_DECIMAL_PLACES: "保留两位小数，允许负数",
  DATE_YYYY_MM: "格式：YYYY-MM",
  DATE_YYYY_MM_DD: "格式：YYYY-MM-DD",
  DATE_RANGE_YYYY_MM: "起止年月，保存格式如 2026-01—2026-09",
  DATE_RANGE_YYYY_MM_DD: "起止日期，保存格式如 2026-09-07-2026-09-11",
  DURATION: "填写大于 0 的秒数，例如 90",
  LOG_RETENTION: "填写 -1 或最多两位小数的非负数",
  PERCENT: "填写 0.00% 至 100.00%，或“无”",
  USCC: "填写 18 位统一社会信用代码",
};

/** 字段定义是模块内静态对象，提示只依赖 format/allowNone，按字段缓存一次。 */
const formatHelpCache = new WeakMap<FieldDefinition, string>();

export const formatHelp = (field: FieldDefinition): string => {
  const cached = formatHelpCache.get(field);
  if (cached !== undefined) return cached;
  const help =
    (field.format ? (formatHints[field.format] ?? "") : "") +
    (field.allowNone ? "；允许填写“无”" : "");
  formatHelpCache.set(field, help);
  return help;
};

export function validateCategory(
  code: CategoryCode,
  data: unknown,
  org: OrganizationContext = {},
  phase: "save" | "submit" = "save",
): ValidationIssue[] {
  if (!categoryApplicable(code, org)) return [];
  const issues: ValidationIssue[] = [];
  const add = (path: string, message: string) => {
    if (!issues.some((issue) => issue.path === path)) issues.push({ path, message });
  };
  const validateRecord = (fields: FieldDefinition[], row: FormRecord, prefix: string) => {
    const vendorRule = vendorModeRule(code, row);
    for (const field of fields) {
      const path = `${prefix}.${field.name}`;
      if (vendorCreditCodeSources[code]?.[field.name] && !fieldVisible(code, field, row, org))
        continue;
      if (
        code === "1020200" &&
        field.name === "committeeMeetingCount" &&
        !(row.committeeMeetings as FormRecord[]).length
      ) {
        add(path, "请至少新增一条委员会会议记录");
        continue;
      }
      // 后端机构类型校验读取机构上下文，不把历史 JSON 的同名字段作为校验依据。
      const value = code === "1010000" && field.name === "orgType" ? org.orgType : row[field.name];
      if (field.control === "rectification" && row.rectificationType === "file") {
        if (phase === "submit" && !row.rectificationAttachment) add(path, "请上传整改情况附件");
        continue;
      }
      const vendorRequired = vendorRule === "required" && isVendorField(field.name);
      const requiredDuringSave =
        vendorRequired ||
        code === "1020200" ||
        (code === "1030000" && field.name.endsWith("Remark")) ||
        (code === "1020100" &&
          ["itEmployeesRemark", "securityEmployeesRemark"].includes(field.name)) ||
        (code === "1100000" &&
          ["riskAssessmentDate", "riskAssessmentOrg", "riskAssessmentResult"].includes(field.name));
      if (
        phase === "submit" &&
        code === "1060000" &&
        field.name === "certificateNo" &&
        fieldRequired(code, field, row, org) &&
        textValue(value).trim() === "无"
      ) {
        add(path, "请补齐等级保护备案证书编号");
      }
      if (
        (phase === "submit" || requiredDuringSave) &&
        fieldRequired(code, field, row, org) &&
        (Array.isArray(value)
          ? !value.length ||
            (field.valueType === "strings" && value.some((item) => !textValue(item).trim()))
          : !textValue(value).trim() ||
            (vendorRequired && code !== "1090000" && textValue(value).trim() === "无"))
      ) {
        add(
          path,
          field.readonly ? `${field.label}缺失，请先维护机构基本信息` : `${field.label}不能为空`,
        );
        if (vendorRequired) continue;
      }
      if (
        code === "1100000" &&
        field.name.startsWith("riskAssessment") &&
        field.name !== "riskAssessmentDone" &&
        row.riskAssessmentDone !== "是"
      )
        continue;
      if (field.valueType === "records") {
        if (code === "1120100" && field.name === "roomLevels") {
          const standards = new Set<string>();
          for (const level of value as FormRecord[]) {
            const standard = textValue(level.parentItemName).trim();
            if (!standard || !textValue(level.itemName).trim())
              add(path, "请选择具体机房等级及其所属标准");
            else if (standards.has(standard))
              add(path, `同一等级标准只能选择一个等级：${standard}`);
            standards.add(standard);
          }
        }
        const details = value as FormRecord[];
        const interactionValues =
          code === "1100000" && field.name === "interactionDetails"
            ? details.map((item) => textValue(item.interaction).trim())
            : null;
        details.forEach((item, index) => {
          const detailPath = `${path}[${index}]`;
          if (interactionValues) {
            const message = dataInteractionError(
              interactionValues[index],
              interactionValues.filter((_, otherIndex) => otherIndex !== index),
            );
            if (message) add(`${detailPath}.interaction`, message);
          }
          validateRecord(field.children ?? [], item, detailPath);
        });
        continue;
      }
      const texts = Array.isArray(value) ? value.map(String) : [textValue(value)];
      for (const text of texts) {
        if (field.maxLength && text.length > field.maxLength)
          add(path, `${field.label}不能超过${field.maxLength}字`);
        if (!text.trim() || !field.format || (field.allowNone && text === "无")) continue;
        const exempt =
          field.format === "USCC" &&
          ((field.name === "vendorCode" && vendorRule === "none" && text === "无") ||
            (field.name === "tamperProofVendorCode" && ["自建", "无"].includes(text)));
        if (!exempt && !validFormat(text, field.format))
          add(path, `${field.label}格式不正确。${formatHelp(field)}`);
      }
    }
    if (code === "1030000") {
      for (const key of ["lastYearItInvestmentAmount", "lastYearNetworkSecurityInvestment"]) {
        if (row[`${key}Remark`] && !isZeroMoney(row[key]))
          add(`${prefix}.${key}Remark`, "仅金额为 0.00 时可以填写备注");
      }
    }
  };
  try {
    const normalized = prepareCategorySaveData(code, data);
    if (code === "3010000") {
      if (!(normalized as unknown[]).length) add("data", "请上传回传文件后再保存");
      return issues;
    }
    const rows = Array.isArray(normalized) ? normalized : [normalized];
    // 商用密码评估由关联名单生成记录，名单为空时允许保存空数组。
    if (!rows.length && code !== "2010200")
      add("data", `请至少新增一条${resolveCategory(code).label}记录后再保存`);
    rows.forEach((row, index) =>
      validateRecord(
        fieldsFor(code),
        row as unknown as FormRecord,
        Array.isArray(normalized) ? `data[${index}]` : "data",
      ),
    );
    if (code === "1060000") {
      const names = rows
        .map((row) => textValue((row as unknown as FormRecord).name).trim())
        .filter(Boolean);
      if (new Set(names).size !== names.length) add("data", "重要信息系统名称不能重复");
    }
  } catch (error) {
    add("data", error instanceof Error ? error.message : "表单数据结构不正确");
  }
  return issues;
}

/** 缓存仅保存已成功读取的数据，失败时不将缓存当成可保存的新版本。 */
export function cacheCategoryData(context: FormContext, data: unknown): void {
  try {
    sessionStorage.setItem(`report-form:v2:${formContextKey(context)}`, JSON.stringify(data));
  } catch {
    // 浏览器禁用存储或空间不足不影响实时查询、保存。
  }
}

export function normalizeDictionaries(data: unknown): FormDictionaries {
  if (!isRecord(data)) return {};
  const result: FormDictionaries = {};
  for (const [key, items] of Object.entries(data)) {
    const normalized = Array.isArray(items)
      ? items
          .filter(isRecord)
          .map((item) => ({
            itemName: textValue(item.itemName),
            dictCode: textValue(item.dictCode),
            parentItemName: textValue(item.parentItemName),
            itemCode: textValue(item.itemCode),
            parentItemCode: textValue(item.parentItemCode),
          }))
          .filter((item) => item.itemName)
      : [];
    result[key] = normalized;
    for (const item of normalized) {
      if (item.dictCode && item.dictCode !== key) (result[item.dictCode] ??= []).push(item);
    }
  }
  return result;
}
