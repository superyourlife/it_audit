export const fieldTypes = {
  text: "文本",
  textarea: "多行文本",
  integer: "整数",
  decimal: "小数",
  percent: "百分比",
  date: "日期",
  month: "月份",
  email: "邮箱",
  single: "字典单选",
  multi: "字典多选",
};
export interface FormField {
  id: string;
  label: string;
  instruction: string;
  type: keyof typeof fieldTypes;
  required: boolean;
  dict: string[];
  min?: string;
  max?: string;
}
export interface NoticeForm {
  filename: string;
  multiple: boolean;
  fields: FormField[];
}
export type FormRow = Record<string, string | string[]>;
export function emptyNoticeForm(): NoticeForm {
  return { filename: "", multiple: false, fields: [] };
}
export function newField(): FormField {
  return {
    id: "f" + Date.now().toString(36) + Math.random().toString(36).slice(2, 9),
    label: "",
    instruction: "",
    type: "text",
    required: false,
    dict: [],
  };
}
export const valueText = (v: FormRow[string] | undefined) =>
  Array.isArray(v) ? v.join("、") : (v ?? "");
export function rowProblem(form: NoticeForm, rows: FormRow[]): string {
  for (const [index, row] of rows.entries()) {
    for (const f of form.fields) {
      const v = row[f.id],
        s = valueText(v).trim(),
        prefix = "第 " + (index + 1) + " 条 · " + f.label + "：";
      if (!s) {
        if (f.required) return prefix + "必填";
        continue;
      }
      if (f.type === "single" || f.type === "multi") {
        if (!(Array.isArray(v) ? v : [v]).every((x) => f.dict.includes(x)))
          return prefix + "选项无效";
        continue;
      }
      const numeric = ["integer", "decimal", "percent"].includes(f.type),
        temporal = ["date", "month"].includes(f.type);
      if (
        (f.type === "integer" && !/^[+-]?\d+$/.test(s)) ||
        (numeric && !Number.isFinite(Number(s)))
      )
        return prefix + "数字格式不正确";
      if (f.type === "email" && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(s))
        return prefix + "邮箱格式不正确";
      const lengthOrNumber = numeric ? Number(s) : s.length;
      if (
        (f.min != null &&
          f.min !== "" &&
          (temporal ? s < f.min : lengthOrNumber < Number(f.min))) ||
        (f.max != null && f.max !== "" && (temporal ? s > f.max : lengthOrNumber > Number(f.max)))
      )
        return prefix + "超出配置范围";
    }
  }
  return "";
}
