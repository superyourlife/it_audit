import { getCurrentInstance } from "vue";
import apiList from "../../../url.config";

export const useBusinessApi = () => {
  const { $http } = getCurrentInstance()?.proxy!;
  const httpClient = $http!;
  async function handleUploadFile(params, url: string) {
    return await httpClient.post(url ? url : apiList.fileUpload, params);
  }

  async function getFileListDetail(params) {
    return await httpClient.post(apiList.getFileDetail, params);
  }

  async function downloadFile(fileCode: string) {
    return await httpClient.get(`${apiList.downloadFile}/${fileCode}`, {}, { downloadFile: true });
  }

  async function getFileData(fileCode: string) {
    return await httpClient.get(
      `${apiList.downloadFile}/${fileCode}`,
      {},
      { config: { responseType: "blob" } },
    );
  }

  interface IUserInfo {
    userName: string; // 用户名
    userNo: string; // 用户工号
    deptCode: string; // 部门代码
  }

  function getCurrentUser(): Promise<{ data: IUserInfo }> {
    return httpClient.get(apiList.getCurrentUser, {});
  }

  interface IDepartmentItem {
    deptCode: string; // 部门code
    deptName: string; // 部门名称
    children?: IDepartmentItem[]; // 子部门
  }

  function getDepartment(): Promise<{ data: IDepartmentItem }> {
    return httpClient.get(apiList.getDepartment, {});
  }

  interface IAreaItem {
    code: string;
    name: string;
  }

  function getArea(code: string): Promise<{ data: IAreaItem[] }> {
    return httpClient.get(apiList.getArea, { code });
  }

  function getStaff(params: any) {
    return httpClient.post(apiList.getEmployee, params);
  }

  function getStaffByName(
    userNoList: string[],
  ): Promise<{ data: { userNo: string; userName: string }[] }> {
    return httpClient.post(apiList.getEmployeeName, { userNoList });
  }

  return {
    handleUploadFile,
    getFileListDetail,
    downloadFile,
    getCurrentUser,
    getDepartment,
    getArea,
    getStaff,
    getStaffByName,
    getFileData,
  };
};
