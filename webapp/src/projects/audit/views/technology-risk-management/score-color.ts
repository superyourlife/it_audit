/** Common score colors shown by both rating and metric-rule editors. */
export const DEFAULT_SCORE_COLORS = [
  "#ffeceb",
  "#F29900",
  "#F9AB00",
  "#1E8E3E",
  "#1967D2",
  "#FFECEB",
  "#FFFAE0",
  "#F3FFE6",
];

/** Normalize a persisted opaque hexadecimal color. */
export function normalizeScoreColor(value?: string): string | undefined {
  if (!value) return undefined;
  const color = value.trim().toUpperCase();
  if (/^#[0-9A-F]{6}$/.test(color)) return color;
  const short = /^#([0-9A-F])([0-9A-F])([0-9A-F])$/.exec(color);
  return short
    ? `#${short[1]}${short[1]}${short[2]}${short[2]}${short[3]}${short[3]}`
    : undefined;
}

/** Keep reusable score colors normalized, unique, and ordered by latest use. */
export function rememberScoreColor(
  recentColors: string[],
  value?: string,
  limit = 8,
): string[] {
  const color = normalizeScoreColor(value);
  if (!color) return [...recentColors];
  return [color, ...recentColors.filter((item) => normalizeScoreColor(item) !== color)].slice(
    0,
    limit,
  );
}

interface PickerColorContext {
  color?: { hex?: string };
}

/** Resolve KOCA picker output through its color context because this version emits RGB for HEX mode. */
export function resolvePickerHexColor(
  value?: string,
  context?: PickerColorContext,
): string | undefined {
  return normalizeScoreColor(context?.color?.hex) || normalizeScoreColor(value);
}

/** Build a safe score badge style and select readable text for the configured color. */
export function scoreBackgroundStyle(value?: string): Record<string, string> {
  const color = normalizeScoreColor(value);
  if (!color) return {};
  const red = Number.parseInt(color.slice(1, 3), 16);
  const green = Number.parseInt(color.slice(3, 5), 16);
  const blue = Number.parseInt(color.slice(5, 7), 16);
  const brightness = (red * 299 + green * 587 + blue * 114) / 1000;
  return {
    backgroundColor: color,
    color: brightness > 155 ? "#1F2937" : "#FFFFFF",
  };
}
