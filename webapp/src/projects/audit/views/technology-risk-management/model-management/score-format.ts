export function formatScore(value?: number | string | null): string {
  if (value === undefined || value === null || value === "") {
    return "—";
  }

  const number = Number(value);
  return Number.isNaN(number)
    ? String(value)
    : number.toLocaleString("zh-CN", { maximumFractionDigits: 2 });
}
