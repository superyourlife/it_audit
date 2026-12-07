import { getCurrentInstance } from "vue";

import { collectFormItems, collectPermissionTree } from "../utils";

import apiList from "../../../url.config";

export const usePageApi = () => {
  const { $http } = getCurrentInstance()?.proxy!;

  const httpClient = $http;

  /**
   * 查询页面实例信息
   */
  async function queryPageInstanceMeta(code, version) {
    try {
      const { data } = await httpClient.get(apiList.getWorkflowPageInstance, {
        code,
        version,
      });
      return {
        data: {
          pageMeta: JSON.parse(data.workflowPageMeta),
          globalVarList: data.globalVarList.map((i) => ({
            type: i.varType,
            name: i.varName,
            content: i.varContent,
          })),
        },
      };
    } catch (e) {
      return {
        data: {
          pageMeta: {},
          globalVarList: [],
        },
      };
    }
  }

  /**
   * 查询页面元数据
   * @param id 页面id
   * @returns
   */
  async function queryPageMeta(id: number): Promise<{ data: any }> {
    const { data } = await httpClient.get(apiList.metaInfo, { id });
    try {
      return {
        data: {
          pageMeta: JSON.parse(data.workflowPageMeta),
        },
      };
    } catch (e) {
      return {
        data: {
          pageMeta: "",
        },
      };
    }
  }

  /**
   * 保存页面元数据
   * @param id
   * @param meta
   * @returns
   */
  async function savePageMeta(id: number, meta: any, globalVarList?: string[]) {
    const compJson = collectPermissionTree(meta);
    const itemJson = await collectFormItems(meta);
    return httpClient.post(apiList.savePageMeta, {
      id,
      workflowPageMeta: JSON.stringify(meta),
      metaCompJson: JSON.stringify(compJson),
      metaItemJson: JSON.stringify(itemJson),
      globalVarList,
    });
  }

  /**
   * 保存页面模版
   * @param tmplName 模版名称
   * @param meta 模版元数据
   * @param globalVarList 使用全局变量信息
   */
  async function savePageTemplate(tmplName: string, meta: any, globalVarList?: string[]) {
    const compJson = collectPermissionTree(meta);
    const itemJson = await collectFormItems(meta);
    return httpClient.post(apiList.saveWorkflowPageTmpl, {
      tmplName,
      workflowPageMeta: JSON.stringify(meta),
      metaCompJson: JSON.stringify(compJson),
      metaItemJson: JSON.stringify(itemJson),
      globalVarList,
    });
  }

  /**
   * 获取模版列表
   * @param pageSize
   * @param pageNum
   */
  function getWorkflowPageTmplList(pageSize, pageNum) {
    return httpClient.post(apiList.getWorkflowPageTmplList, { pageSize, pageNum });
  }

  /**
   * 删除模版
   * @param tmplId - 模版ID
   */
  function deleteWorkflowPageTmpl(tmplId) {
    return httpClient.post(apiList.deleteWorkflowPageTmpl, { id: tmplId });
  }

  return {
    queryPageInstanceMeta,
    queryPageMeta,
    savePageMeta,
    savePageTemplate,
    getWorkflowPageTmplList,
    deleteWorkflowPageTmpl,
  };
};
