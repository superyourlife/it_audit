export interface MetricCodeChange {
  previousCode: string;
  nextCode: string;
}

export function getMetricCodeChange(
  previousCode: string,
  nextCode: string,
): MetricCodeChange | undefined {
  const normalizedNextCode = nextCode.trim();
  if (previousCode === normalizedNextCode) return undefined;
  return { previousCode, nextCode: normalizedNextCode };
}
