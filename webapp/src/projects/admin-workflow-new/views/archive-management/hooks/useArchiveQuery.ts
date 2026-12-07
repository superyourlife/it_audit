import { ref, getCurrentInstance } from "vue";
import ApiList from "/@/projects/admin-workflow-new/url.config";

export function useArchiveQuery() {
  const { $http } = getCurrentInstance()?.proxy!;
  const apiList = ApiList;

  // 流程列表
  const processList = ref<any[]>([]);
  // 权限规则列表
  const permissionRules = ref<any[]>([]);
  // 表单字段列表
  const formFields = ref<any[]>([]);

  // 加载流程列表
  async function loadProcessList() {
    try {
      const res = await $http.post(apiList.proSolutionPage, {
        pageNum: 1,
        pageSize: 100,
      });
      processList.value = res.data || [];
      return processList.value;
    } catch (error) {
      console.error("加载流程列表失败", error);
      return [];
    }
  }

  // 加载权限规则列表
  async function loadPermissionRules(solutionKey: string) {
    try {
      const res = await $http.post(apiList.archivePermRules, {
        solutionKey,
      });
      permissionRules.value = res.data || [];
    } catch (error) {
      console.error("加载权限规则失败", error);
      permissionRules.value = [];
    }
  }

  // 加载表单字段
  async function loadFormFields(solutionKey: string) {
    try {
      const res = await $http.post(apiList.archiveConfigFields, {
        solutionKey,
      });
      formFields.value = res.data || [];
    } catch (error) {
      console.error("加载表单字段失败", error);
      formFields.value = [];
    }
  }

  // 流程选择变化
  async function onProcessChange(solutionKey: string) {
    permissionRules.value = [];
    formFields.value = [];

    if (solutionKey) {
      await Promise.all([
        loadPermissionRules(solutionKey),
        loadFormFields(solutionKey),
      ]);
    }
  }

  return {
    processList,
    permissionRules,
    formFields,
    loadProcessList,
    onProcessChange,
  };
}
