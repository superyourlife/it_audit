import { http } from "/@/projects/admin-workflow-new/workflow-base/http";
import { store } from "../index";
import { defineStore } from "pinia";
import { toRaw } from "vue";
import apiList from "/@/projects/admin-workflow-new/url.config";
import ADAPTOR_MAP from "@/projects/workflow-adaptor";
export interface DictRecord {
  sysId?: string | number;
  orgCode: string; // 机构编号
  dictCode: string; // 字典代码: 如：1001
  dictName?: string; // 字典名称: 性别
  dictItem: string; // 字典项: 1
  dictItemName: string; // 字典项值: 男
  remark: string; // 备注
  [key: string]: any;
}

export interface Dict {
  [key: string]: DictRecord[];
}

// 微前端多业务系统，用sysId区分字典
export interface IAppsDict {
  [key: number]: {
    // 系统编号sysId作为key, 0表示所有系统共用
    [key: string]: DictRecord[];
  };
}

export interface DictState {
  // 缓存对象
  dict: Dict;
  appsDict: IAppsDict;
  isMicroApp: boolean;
  loaded: boolean;
  useSysId?: boolean;
}

const dictStoreId = `KOCA_WORKFLOW_DICT`;

async function getDict(params, options) {
  let dictUrl = apiList.dict;
  if (ADAPTOR_MAP.dict) {
    try {
      const res = (await ADAPTOR_MAP.dict()).default;
      dictUrl = res.queryDict || dictUrl;
    } catch (error) {}
  }
  const { data } = await http.post(dictUrl, params, options);
  return data;
}

export const useDictStore = defineStore({
  persist: true,
  id: dictStoreId,
  state: (): DictState => ({
    isMicroApp: false,
    dict: {},
    useSysId: false,
    appsDict: {},
    loaded: false,
  }),
  getters: {
    getOpts() {
      return (
        dictCode: string,
        orgCode = "-1",
        useSysDict = "-1"
      ): DictRecord[] => {
        const dict: Dict = this.dict;

        let opts = toRaw(dict)[dictCode] || [];

        return opts
          ? opts.filter((rec: DictRecord) => rec.orgCode === orgCode)
          : [];
      };
    },
    translate() {
      return (
        dictCode: string,
        dictItem: string,
        orgCode = "-1",
        useSysDict = "-1"
      ) => {
        const dict: Dict = this.dict;

        let opts = toRaw(dict)[dictCode] || [];

        let item = opts.find((rec: DictRecord) => {
          return rec.dictItem === dictItem && rec.orgCode === orgCode;
        });

        item =
          item ||
          opts.find((rec: DictRecord) => {
            return rec.dictItem === dictItem && rec.orgCode === "-1";
          });
        return item ? item.dictItemName : "";
      };
    },
  },
  actions: {
    setUseSysId(useSysId: boolean) {
      this.useSysId = useSysId;
    },
    /**
     * 根据系统过滤字典；因为工作流里目前不会根据系统编号处理字典，所以暂时不用
     * @param sysId 系统编号
     */
    getDictBySysId(sysId) {
      //   const appStore = useAppStore();
      //   const { dict: dictConfig } = appStore.getProjectConfig;
      //   if (dictConfig?.useSysId === false) {
      //     return this.dict;
      //   }
      //   const dict: Dict = this.dict;
      //   let appDict: Dict = {};
      //   Object.keys(dict).forEach((key) => {
      //     const item = dict[key];
      //     let newItem = [] as DictRecord[];
      //     item.map((rec: DictRecord) => {
      //       if (rec.sysId === sysId) {
      //         newItem.push(rec);
      //       }
      //     });
      //     if (newItem.length) {
      //       appDict[key] = newItem;
      //     }
      //   });
      //   return appDict;
    },
    setDict(payload: { dict: Dict; appsDict: IAppsDict }) {
      this.loaded = true;
      this.dict = payload.dict;
      this.appsDict = payload.appsDict;
    },
    clear() {
      this.dict = {};
      this.appsDict = {};
      this.loaded = false;
    },
    async initDict() {
      const data = (await getDict(
        { orgCode: "-1" },
        { waiting_tip: 2 }
      )) as DictRecord[];

      const dict: Dict = {};
      const appsDict: IAppsDict = {};

      let useSysId = false;
      if (data && data.length > 0) {
        if (data[0].sysId) {
          useSysId = true;
          this.setUseSysId(true);
        }

        for (const cur of data) {
          let currentDict = dict;

          if (currentDict[cur.dictCode]) {
            currentDict[cur.dictCode].push(cur);
          } else {
            currentDict[cur.dictCode] = [cur];
          }
        }
        this.setDict({ dict, appsDict });
      }
    },
    resetState(): void {
      this.$reset();
    },
  },
});

export function useDictStoreWithOut() {
  return useDictStore(store);
}

export type DictStoreType = ReturnType<typeof useDictStore>;
