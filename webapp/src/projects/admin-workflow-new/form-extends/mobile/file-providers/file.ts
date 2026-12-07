/*
 * @Author: luoguo
 * @Date: 2025-06-25 14:51:07
 * @LastEditTime: 2025-06-26 16:39:12
 * @LastEditors: luoguo
 * @Description:
 */
export interface FileChooseResult {
  name: String; // 文件名
  file: any; // 文件数据，根据自己业务赋值
}

export interface FileUploadResult {
  data: String | String[]; // 文件code
}

export default abstract class File {
  /**
   * 选取文件
   * @param accept 可选取的文件类型后缀名，用','分隔，用于确定文件的选择范围
   * @returns 返回的数据结构必须包含name和file字段
   */
  abstract choose(accept: String): Promise<FileChooseResult>;

  /**
   * 上传文件
   * @param url
   * @param params
   * @param extra choose方法返回的数据会传递给此参数
   */
  abstract upload(url: String, params: any, extra?: any): Promise<FileUploadResult>;

  /**
   * 下载文件
   * @param url
   * @param parmas
   * @param httpMethod
   */
  abstract download(url: String, parmas: any, httpMethod: string): Promise<void>;

  /**
   * 批量下载
   * @param url
   * @param parmas
   */
  abstract downloadZip(url: String, parmas: any): Promise<void>;
}
