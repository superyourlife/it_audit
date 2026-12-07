import { defineStore } from "pinia";
import { store } from "@szkingdom.koca/template/store";
import { httpClient } from "@szkingdom.koca/template/utils/http/request";
import apiList from "/@/projects/admin-workflow-new/url.config";

export const useAppFlowStore = defineStore("app-flow", {
  state: () => ({
    // 缓存数据
    notifyChannelList: [],
    notifyBizTypeList: [],
    notifyNodeBizTypeList: [],
    flowDict: [],
    flowDictInit: false,
    messagedefinitions: [],
    commentList: {
      sysCommentInit: false,
      sysCommentList: [],
      userCommentInit: false,
      userCommentList: [],
    },
  }),
  getters: {
    getNotifyChannelList: (state) => state.notifyChannelList,
    getNotifyBizTypeList: (state) => state.notifyBizTypeList,
  },
  actions: {
    async initNotifyChannelList() {
      const { data } = await httpClient.get(apiList.allNotificationTypes);
      if (data?.length > 0) {
        this.notifyChannelList = data.map((item) => ({
          ...item,
          label: item.name,
          value: item.type,
        }));
      }
    },

    async initNotifyBizTypeList() {
      const { data } = await httpClient.get(apiList.allTemplateCodes);
      if (data?.length > 0) {
        this.notifyBizTypeList = data;
      }
    },

    async initNotifyNodeBizTypeList() {
      const { data } = await httpClient.get(apiList.allNodeCodes);
      if (data?.length > 0) {
        this.notifyNodeBizTypeList = data;
      }
    },

    async initFlowDict() {
      const { data } = await httpClient.get(apiList.getDict);
      this.flowDict = data;
      this.flowDictInit = true;
    },

    async getCommentList(type) {
      if (type === "sys") {
        if (this.commentList.sysCommentInit) return this.commentList.sysCommentList;
        const { data } = await httpClient.post(apiList.getCommentList, { type: "sys" });
        this.commentList = data;
        return data;
      }
      if (this.commentList.userCommentInit) return this.commentList.userCommentList;
      const { data } = await httpClient.post(apiList.getCommentList, { type: "personal" });
      this.commentList = data;
      return data;
    },

    getDictOpts(key) {
      if (!this.flowDictInit) return [];
      const res = this.flowDict.find((item) => item.dictCode === key);
      if (res && res.dictItemList) {
        return res.dictItemList.map((item) => ({
          label: item.dictItemName,
          value: item.dictItem,
        }));
      }
    },
  },
});

export function useAppFlowStoreWithOut() {
  return useAppFlowStore(store);
}

export type FlowStoreType = ReturnType<typeof useAppFlowStore>;
