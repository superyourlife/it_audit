const urlPrefix = window?.__PRODUCTION__KOCA__CONF__?.MODULE_API_PREFIX?.FILE_URL_PREFIX || "";
const ApiList = {
  getAllSpace: "space/listAllSpaceInfo", // 获取所有空间信息
  getSpaceItem: "space/getSpaceInfoSub", // 获取空间下 项目/文件夹列表
  createSpace: "space/createSpace", // 创建空间
  createItem: "project/create", // 创建项目
  listAllFilesByProject:"project/listAllFilesByProject",//获取项目预览文件列表
  // 最近使用
  getRecentlyFiles: "recent/getRecentlyFiles",
  removeAllRecord: "recent/removeAllRecord",
  removeRecentlyFile: "recent/removeRecentlyFile",
  updateFileName:"file/updateFileName",
  // 回收站
  deleteRecycle: "bin/deleteItem",
  emptyRecycle: "bin/emptyBin",
  getRecycleList: "bin/getSpaceBin",
  resumeRecycle: "bin/resumeItem",
  // 上传
  fileDelete: "file/delete",
  chunkUpload: "file/resumeUpload",
  chunkDownload: "file/chunkDownload",
  uploadProgress: "file/uploadProgress",
  preview:"file/preview",
  editFile:"file/edit",
  // 文件夹
  createFolder:"folder/createFolder",
  copyFolder:"folder/copyFolder", // 复制文件夹
  moveFolder:"folder/moveFolder",// 移动文件夹
  recyclerFolder:"folder/recyclerFolder",//删除文件夹
  renameFolder:"folder/renameFolder",//   重命名文件夹
  // 文件
  copyFile:"file/copyFile", // 复制文件
  moveFile:"file/moveFile", //移动文件
  getAllFileTypes:"file/getAllFileTypes",//返回所有的文件类型
  search:"file/search",// 文件搜索
  recycleFile:"file/recycle",// 删除文件
  getFolderItemInfo:"folder/getFolderItemInfo",// 获取文件下的文件
  // 项目
  recycleProject:"project/recycle",// 回收项目
  updateProject:"project/update", // 更新项目
  createProject:"project/create",//创建项目
};

for (const key in ApiList) {
  ApiList[key] = urlPrefix + ApiList[key];
}

export default ApiList;
