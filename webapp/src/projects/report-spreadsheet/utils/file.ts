/**
 * 将 base64 字符串转换为 File 对象
 * @param {string} base64 - base64字符串
 * @param {string} filename - 文件名
 * @param {string} [mimeType] - 文件类型，可选参数
 * @returns {File} 返回 File 对象
 */
export function base64ToFile(base64: string, filename: string, mimeType?: string) {
  // 从 base64 中提取文件类型（如果没有指定 mimeType）
  const mime = mimeType || base64.match(/data:([^;]+);/)?.[1] || "application/octet-stream";

  // 移除 base64 字符串中的 header
  const base64Data = base64.replace(/^data:([^;]+);base64,/, "");

  // 将 base64 转换为 Blob
  const byteCharacters = atob(base64Data);
  const byteArrays = [] as any[];

  for (let i = 0; i < byteCharacters.length; i += 512) {
    const slice = byteCharacters.slice(i, i + 512);
    const byteNumbers = new Array(slice.length);

    for (let j = 0; j < slice.length; j++) {
      byteNumbers[j] = slice.charCodeAt(j);
    }

    byteArrays.push(new Uint8Array(byteNumbers));
  }

  // 创建 Blob 对象
  const blob = new Blob(byteArrays, { type: mime });

  // 返回 File 对象
  return new File([blob], filename, { type: mime });
}
