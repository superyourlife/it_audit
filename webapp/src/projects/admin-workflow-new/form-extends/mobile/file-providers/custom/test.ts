/*
 * @Author: luoguo
 * @Date: 2025-06-25 14:43:36
 * @LastEditTime: 2025-06-26 17:52:41
 * @LastEditors: luoguo
 * @Description:
 */
import File, { FileChooseResult, FileUploadResult } from "../file";

export default class Test extends File {
  async choose(accept: String): Promise<FileChooseResult> {
    console.log("##___ 正在选择文件！！");
    return Promise.resolve({
      file: "业务决定这里的内容，会直接传递给upload方法中的file变量",
      name: "文件名.png",
      otherInfo: "可以携带额外信息，会传递给upload方法中的extra变量",
    });
  }

  async upload(url: String, params: any, extra?: any): Promise<FileUploadResult> {
    console.log("##___ 文件上传地址: ", url);
    console.log("##___ 文件参数: ", params);
    return Promise.resolve({
      data: "117990f03e8840de9acd3583895bb77e",
    });
  }

  async download(url: String, params: any, httpMethod: string = "POST") {
    console.log("##___ 文件下载地址: ", url);
    console.log("##___ 文件参数: ", params);
  }

  async downloadZip(url: String, parmas: any) {
    console.log("##___ 文件下载地址: ", url);
    console.log("##___ 文件参数: ", parmas);
  }
}
