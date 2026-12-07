const commonMIME = {
  pdf: "application/pdf",
  doc: "application/msword",
  docx: "application/msword",
  xls: "application/vnd.ms-excel",
  xlsx: "application/vnd.ms-excel",
  png: "image/png",
  jpg: "image/jpeg",
  jpeg: "image/jpeg",
  txt: "text/plain",
};

const browerSupportMIME = ["application/pdf", "image/jpeg", "image/png"];

/**
 * 根据文件后缀获取 MIME 类型
 * @param type 文件后缀（类型）
 * @returns
 */
export function getMIME(type: string): string {
  return commonMIME[type] || "application/text/plain";
}

/**
 * 在浏览器中预览文件（仅支持浏览器可预览的文件类型，pdf，jpeg，png等，如果不支持预览将会下载文件）
 * @param param
 * @param param.blob 文件的二进制流
 * @param param.mime 文件的 MIME 类型
 * @param param.name 文件名
 */
export function previewFile({
  blob,
  mime,
  name,
}: {
  blob: Blob;
  mime: string;
  name: string;
}): void {
  const aLink = document.createElement("a");
  if (!browerSupportMIME.includes(mime)) {
    aLink.download = name;
  }
  aLink.href = window.URL.createObjectURL(blob);
  aLink.target = "_blank";
  aLink.click();
}
