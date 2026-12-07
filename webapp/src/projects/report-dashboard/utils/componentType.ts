export const COMPONENT_TYPE_PRESET_SEPARATOR = "|";
export const MATERIAL_KEY_PRESET_SEPARATOR = "_";

export function normalizeComponentType(value: unknown): string {
  if (typeof value !== "string") return "";
  return value.trim();
}

export function parseComponentType(value: unknown): { base: string; preset: string } {
  const type = normalizeComponentType(value);
  if (!type) return { base: "", preset: "" };
  const [base, preset = ""] = type.split(COMPONENT_TYPE_PRESET_SEPARATOR);
  return { base, preset };
}

export function materialKeyOf(value: unknown): string {
  const type = normalizeComponentType(value);
  if (!type) return "";
  return type.includes(COMPONENT_TYPE_PRESET_SEPARATOR)
    ? type.replaceAll(COMPONENT_TYPE_PRESET_SEPARATOR, MATERIAL_KEY_PRESET_SEPARATOR)
    : type;
}

