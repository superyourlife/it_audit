import { PDFDocument } from "pdf-lib";
import { exportTables, printTables } from "../apis";
export * from "./print.ts";

/**
 * 根据文件名或扩展名获取 MIME 类型
 */
export function getMimeType(fileNameOrExt: string): string {
  const ext = fileNameOrExt.trim().toLowerCase().replace(/^\./, "").split(".").pop();
  switch (ext) {
    case "pdf":
      return "application/pdf";
    case "xlsx":
      return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    case "xls":
      return "application/vnd.ms-excel";
    case "docx":
      return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
    case "doc":
      return "application/msword";
    case "txt":
      return "text/plain";
    case "csv":
      return "text/csv";
    case "zip":
      return "application/zip";
    case "json":
      return "application/json";
    default:
      return "application/octet-stream"; // 通用二进制流
  }
}

export async function mergePdf(pdfBuffers) {
  const mergedPdf = await PDFDocument.create();

  // 判断是否有头 是一个合理的PDF
  const validBuffers = pdfBuffers.filter((buf) => {
    const head = new TextDecoder().decode(buf.slice(0, 5));
    return head.startsWith("%PDF");
  });

  for (const buffer of validBuffers) {
    const pdf = await PDFDocument.load(buffer);
    const copiedPages = await mergedPdf.copyPages(pdf, pdf.getPageIndices());
    for (const page of copiedPages) {
      mergedPdf.addPage(page);
    }
  }

  const mergedPdfBytes = await mergedPdf.save();
  return mergedPdfBytes;
}

/**
 * 通过 URL 获取 PDF 文件的二进制流
 */
export async function download(idList, type) {
  await exportTables({
    idList,
    exportType: type,
    param: {},
  });
}

export async function print(idList) {
  const { response } = (await printTables({
    idList,
    exportType: "pdf",
    param: {},
    preview: true,
  })) as any;
  return response.data;
}
