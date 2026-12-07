import { getTables } from "../apis";

/**
 * 通过 URL 获取 PDF 文件的二进制流
 */
export async function fetchPDFBuffer(list): Promise<ArrayBuffer> {
  // const response = await fetch(url);
  const res = await getTables({
    // idList: list,
    id: list,
    exportType: "PDF",
    param: {},
  });
  console.log("xxxxxxxxx-content", res);
  // if (!response.ok) throw new Error(`PDF 请求失败: ${url}`);
  // return await response.arrayBuffer();
}

// /**
//  * 通过 URL 获取 Excel 文件的二进制流
//  */
// export async function fetchExcelBuffer(url: string): Promise<ArrayBuffer> {
//   const response = await fetch(url);
//   if (!response.ok) throw new Error(`Excel 请求失败: ${url}`);
//   return await response.arrayBuffer();
// }
