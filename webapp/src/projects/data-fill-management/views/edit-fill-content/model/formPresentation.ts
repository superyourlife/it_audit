import type { FieldDefinition } from "./fields";
import { formatHelp } from "./formData";
import { fillInstructions } from "./fillInstructions";
import type { CategoryCode } from "./types";

export type FormViewMode = "edit" | "detail";

export interface FormSection {
  key: string;
  title: string;
  fields: FieldDefinition[];
}

interface SectionStart {
  field: string;
  title: string;
}

// 只在原字段顺序中插入分组标题，不改变字段定义、数据结构或校验路径。
const sectionStarts: Partial<Record<CategoryCode, readonly SectionStart[]>> = {
  "1060000": [
    { field: "name", title: "重要信息系统基本情况" },
    { field: "majorChangeCount", title: "重要信息系统变更情况" },
    { field: "mainRoom", title: "重要信息系统的灾备建设" },
    { field: "os", title: "重要信息系统基础软硬件供应链" },
    { field: "businessLogRetention", title: "重要信息系统日志管理" },
    { field: "tradingSettlement", title: "重要信息系统压力测试情况" },
    { field: "vulnScanFrequency", title: "重要信息系统安全检查情况" },
    { field: "emergencyDrill", title: "重要信息系统应急演练" },
  ],
  "1090000": [
    { field: "appName", title: "基本信息" },
    { field: "securityAssessmentDone", title: "安全评估" },
    { field: "filed", title: "备案情况" },
  ],
  "1100000": [
    { field: "name", title: "基本信息" },
    { field: "storageSystems", title: "存储情况" },
    { field: "exportSecurityAssessmentFiled", title: "数据出境安全评估情况" },
    { field: "riskAssessmentDone", title: "数据安全风险评估情况" },
  ],
};

/** 字段表是模块内静态数组，同一分类只需切分一次。 */
const sectionCache = new Map<
  CategoryCode,
  { fields: FieldDefinition[]; sections: FormSection[] }
>();

export function getFormSections(
  categoryCode: CategoryCode,
  fields: FieldDefinition[],
): FormSection[] {
  const cached = sectionCache.get(categoryCode);
  if (cached?.fields === fields) return cached.sections;
  const starts = sectionStarts[categoryCode] ?? [];
  const sections: FormSection[] = [];
  for (const field of fields) {
    const start = starts.find((item) => item.field === field.name);
    if (start || !sections.length) {
      sections.push({ key: start?.field ?? "default", title: start?.title ?? "", fields: [] });
    }
    sections[sections.length - 1].fields.push(field);
  }
  sectionCache.set(categoryCode, { fields, sections });
  return sections;
}

/** 展示路径不含记录索引；校验及保存仍使用原来的 data[0].xxx[0] 路径。 */
export const instructionPath = (parent: string, name: string): string =>
  parent ? `${parent}.${name}` : name;

/** 提示文案只依赖静态字段定义，按分类 + 展示路径 + 字段级的格式开关缓存。 */
const instructionCache = new Map<string, string>();

export function getFillInstruction(
  categoryCode: CategoryCode,
  path: string,
  field: FieldDefinition,
): string {
  const key = [
    categoryCode,
    path,
    field.name,
    field.format ?? "",
    field.readonly ? "1" : "0",
    field.allowNone ? "1" : "0",
  ].join("|");
  const cached = instructionCache.get(key);
  if (cached !== undefined) return cached;
  const instruction = fillInstructions[categoryCode]?.[path] ?? "";
  let format = field.readonly
    ? ""
    : formatHelp(field).replace(/^；/, "").replace("保存格式如", "例如");
  if (field.format === "USCC" && instruction.includes("18位")) format = "";
  const normalized = (value: string) => value.replace(/[\s。，；：:;,.（）()]/g, "");
  if (format && normalized(instruction).includes(normalized(format))) format = "";
  const text = [instruction, format].filter(Boolean).join("\n");
  instructionCache.set(key, text);
  return text;
}
