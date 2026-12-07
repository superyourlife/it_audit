/** Preserve valid decimal editing states while limiting persisted precision to eight places. */
export function parseDecimalInput(value: string): string {
  const source = String(value ?? '');
  const sign = source.startsWith('-') ? '-' : '';
  const unsigned = source.replace(/-/g, '').replace(/[^\d.]/g, '');
  const decimalIndex = unsigned.indexOf('.');
  if (decimalIndex < 0) return sign + unsigned;
  const integerPart = unsigned.slice(0, decimalIndex);
  const fractionPart = unsigned.slice(decimalIndex + 1).replace(/\./g, '').slice(0, 8);
  return `${sign}${integerPart}.${fractionPart}`;
}
