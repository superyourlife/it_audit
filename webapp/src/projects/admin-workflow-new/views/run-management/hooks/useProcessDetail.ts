/*
 * @Author: penghq <penghq@szkingdom.com>
 * @Date: 2024-07-04 15:24:10
 * @LastEditors: penghq <penghq@szkingdom.com>
 * @LastEditTime: 2024-07-30 16:53:20
 * @Description:
 * @FilePath: /web/src/projects/admin-workflow-new/views/run-management/hooks/useProcessDetail.ts
 */
import { PROCESS_CARD_LIST } from "../const";
import { processSubmitCb } from "/@/projects/workflow-card/initHelper";

export const refreshPageFuncInit = (page: PROCESS_CARD_LIST, refreshPage: any) => {
  window[`__refreshPageList_${page}`] = refreshPage;
};

export const refreshListPage = (page: PROCESS_CARD_LIST, close = true) => {
  if (window.opener && window.opener[`__refreshPageList_${page}`]) {
    window.opener[`__refreshPageList_${page}`]();
  } else {
    processSubmitCb(page);
  }
  if (window.opener && close) {
    setTimeout(() => {
      window.close();
    }, 1000);
  }
};

export const useProcessDetail = () => {
  const gotoProcessDetail = (query: any, type: string) => {
    const queryArr = Object.keys(query).map((key) => {
      return `${key}=${query[key]}`;
    });
    const { origin, pathname } = location;
    // const PATH = "#/admin-workflow-new/views/run-management/process-detail/index";
    const PATH = pathname.endsWith("card.html") ? "" : "card.html";
    window.open(
      origin + pathname + PATH + "?page=" + type + "&" + queryArr.join("&"),
      "_blank",
      "",
    );
  };

  // 老版流程图兼容
  const gotoProcessDetailOld = (query: any) => {
    const { origin, pathname } = location;
    const PATH = "#/admin-workflow-new/views/run-management/ProcessCompaOld";
    const queryArr = Object.keys(query).map((key) => {
      return `${key}=${query[key]}`;
    });
    window.open(
      origin + pathname + PATH + "?" + queryArr.join("&"),
      "_blank",
      "scrollbars=no,resizable=1,modal=false,alwaysRaised=yes",
    );
  };

  const gotoCardPage = (query, type) => {
    const queryArr = Object.keys(query).map((key) => {
      if (typeof query[key] === "object" && query[key] !== null) {
        return `${key}=${JSON.stringify(query[key])}`;
      }
      return `${key}=${query[key]}`;
    });
    const PATH = "/card.html";
    const url = location.origin + PATH + "?page=" + type + "&" + queryArr.join("&");
    window.open(encodeURI(url), "_blank", "");
  };

  return {
    gotoProcessDetail,
    gotoProcessDetailOld,
    gotoCardPage,
  };
};
