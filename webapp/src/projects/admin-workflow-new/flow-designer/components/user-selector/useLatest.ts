import { uniqBy } from "lodash-es";
import { LATEST_TAB_NAME } from "./const";
export const useLatest = (props) => {
  const STORAGE_KEY = `__${props.storageKey}latest_data_storage_key__`;

  // 最多存储数量
  const MAX_LENGTH = 50;

  function getLatestData() {
    let data;
    try {
      data = JSON.parse(sessionStorage.getItem(STORAGE_KEY)!);
    } catch (e) {
      data = [];
    }
    return data ?? [];
  }

  function setLatestData(data) {
    const oldData = getLatestData();
    const newData = uniqBy([...data, ...oldData], "id").slice(0, MAX_LENGTH);
    let dataStr = "";
    try {
      dataStr = JSON.stringify(newData);
    } catch (e) {
      dataStr = "[]";
    }
    sessionStorage.setItem(STORAGE_KEY, dataStr);
  }

  function updateLatestTabData(tabsData) {
    tabsData[LATEST_TAB_NAME] = {
      data: getLatestData(),
    };
  }

  return {
    getLatestData,
    setLatestData,
    updateLatestTabData,
  };
};
