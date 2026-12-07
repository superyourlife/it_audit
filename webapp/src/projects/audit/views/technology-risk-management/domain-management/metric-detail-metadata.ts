/**
 * 评分页签指标的机构风险详情页元数据：计算方式、合规要求、合规取值、展示单位、结果类型、枚举字典、是否展示。
 * 后端约定：修改时字段传 null/undefined 表示保持原值，传空字符串表示清空。
 */

export type TechRiskMetricResultType = "NUMBER" | "BOOLEAN" | "ENUM" | "NUMBER_BINNED";

export interface MetricDetailMetadata {
  calcDesc?: string;
  complianceRequirement?: string;
  complianceValue?: string;
  displayUnit?: string;
  resultType?: TechRiskMetricResultType | "";
  enumOptions?: string;
  detailVisible?: "0" | "1";
}

/** 编辑态：枚举字典按“每行一项”编辑。 */
export interface MetricDetailMetadataForm {
  calcDesc: string;
  complianceRequirement: string;
  complianceValue: string;
  displayUnit: string;
  resultType: TechRiskMetricResultType | "";
  enumOptionsText: string;
  detailVisible: "0" | "1";
}

export const resultTypeOptions: Array<{ value: TechRiskMetricResultType | ""; label: string }> = [
  { value: "", label: "按数据类型推断" },
  { value: "NUMBER", label: "数值（百分位 / 五数分布）" },
  { value: "BOOLEAN", label: "是否（是否占比）" },
  { value: "ENUM", label: "枚举（字典计数）" },
  { value: "NUMBER_BINNED", label: "数值分档（百分位 / 四分位分档）" },
];

/** 解析后端的 JSON 数组；格式不对时按逗号拆分兜底，保证历史数据也能编辑。 */
export function parseEnumOptions(value: string | undefined | null): string[] {
  const text = (value || "").trim();
  if (!text) return [];
  try {
    const parsed: unknown = JSON.parse(text);
    if (Array.isArray(parsed)) return parsed.map((item) => String(item).trim()).filter(Boolean);
  } catch {
    // 非 JSON 时按分隔符拆分。
  }
  return text.split(/[,，\n]/).map((item) => item.trim()).filter(Boolean);
}

/** 每行一项、去重、保持顺序，序列化为 JSON 数组。 */
export function serializeEnumOptions(text: string): string {
  const items = text.split(/[\n,，]/).map((item) => item.trim()).filter(Boolean);
  const unique = [...new Set(items)];
  return unique.length ? JSON.stringify(unique) : "";
}

export function toMetadataForm(metric?: MetricDetailMetadata): MetricDetailMetadataForm {
  return {
    calcDesc: metric?.calcDesc || "",
    complianceRequirement: metric?.complianceRequirement || "",
    complianceValue: metric?.complianceValue || "",
    displayUnit: metric?.displayUnit || "",
    resultType: metric?.resultType || "",
    enumOptionsText: parseEnumOptions(metric?.enumOptions).join("\n"),
    detailVisible: metric?.detailVisible === "0" ? "0" : "1",
  };
}

/** 提交体：评分页签全部带上（空串表示清空）；结果类型不是枚举时清空字典。 */
export function toMetadataPayload(form: MetricDetailMetadataForm): Required<MetricDetailMetadata> {
  return {
    calcDesc: form.calcDesc.trim(),
    complianceRequirement: form.complianceRequirement.trim(),
    complianceValue: form.complianceValue.trim(),
    displayUnit: form.displayUnit.trim(),
    resultType: form.resultType,
    enumOptions: form.resultType === "ENUM" ? serializeEnumOptions(form.enumOptionsText) : "",
    detailVisible: form.detailVisible,
  };
}

/** 枚举型必须至少配置一个字典项，否则详情页无法按顺序展示计数。 */
export function validateMetadataForm(form: MetricDetailMetadataForm): string | undefined {
  if (form.resultType === "ENUM" && !serializeEnumOptions(form.enumOptionsText))
    return "结果类型为枚举时，请至少填写一个字典项";
  if (form.resultType === "ENUM" && serializeEnumOptions(form.enumOptionsText).length > 1000)
    return "枚举字典项过多，序列化后不能超过1000个字符";
  return undefined;
}
