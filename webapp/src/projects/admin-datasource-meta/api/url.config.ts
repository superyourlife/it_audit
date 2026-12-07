/*
 * @Author: 段海兵
 * @Date: 2022-12-28 18:41:24
 * @LastEditors: 段海兵
 * @Description: filecontent
 * @email: duanhb@bayconnect.com.cn
 */
import { useAppStoreWithOut } from "@szkingdom.koca/template/store/modules";

const ApiList = {
  /*文件夹查询*/
  tmpTaskFolderQueryAll: "tmpTaskFolderQueryAll", //查询所有任务文件夹
  metadataDictList: "metadataDictList",
  // metadataDictList: 'metadataDictList',
  metadataDictSave: "metadataDictSave",
  metadataDictDeleteById: "metadataDictDeleteById",
  metadataDictImportDicts: "metadataDictImportDicts",
  metadataDictExportDicts: "metadataDictExportDicts",
  metadataDictItemPageList: "metadataDictItemPageList",
  metadataDictItemSave: "metadataDictItemSave",
  metadataDictItemDeleteById: "metadataDictItemDeleteById",
  metadataDictItemDeleteBatch: "metadataDictItemDeleteBatch",
};
export function getApiList() {
  const appStore = useAppStoreWithOut();
  const apiList = {};
  const moduleName = appStore.apiPrefix.METADATA_URL_PREFIX;
  // console.log(moduleName);
  for (const key in ApiList) {
    apiList[key] = moduleName + "api/" + ApiList[key];
  }

  return apiList;
}
