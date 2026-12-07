/**
 * 解析宽度值，支持像素和百分比
 * @param {string} value - 宽度值，可以是像素数值或百分比
 * @returns {number} 计算后的像素值
 */
export function parseWidthValue(value: string): number {
  if (value.endsWith("%")) {
    const percentage = parseFloat(value) / 100;
    return Math.floor(window.innerWidth * percentage);
  }
  return parseInt(value, 10);
}
