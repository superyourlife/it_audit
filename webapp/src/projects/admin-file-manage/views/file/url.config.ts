import { useRootSetting } from "@szkingdom.koca/template/hooks/setting/useRootSetting";
const { getApiPrefix } = useRootSetting();
const moduleName = getApiPrefix.value.FILE_URL_PREFIX;

const ApiList = {
  queryTree: "file/query-tree",
  query: "file/query/page",
  queryType: "file/type/query",
  fileUpload: "file/upload",
  fileDownload: "file/download",
  fileDelete: "file/delete",
  "chunkUpload": "file/resumeUpload",
  // "chunkUpload": "file/chunkUpload",
  chunkDownload: "file/chunkDownload",
  "uploadProgress": "file/uploadProgress"
};
for (const key in ApiList) {
  ApiList[key] = moduleName + ApiList[key];
}

export default ApiList;
