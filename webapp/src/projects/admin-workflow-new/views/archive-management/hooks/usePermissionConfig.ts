import { ref, reactive, getCurrentInstance } from "vue";

export function usePermissionConfig() {
  const { $http, $message, $confirm } = getCurrentInstance()?.proxy!;

  const listPageRef = ref<any>(null);

  const searchForm = reactive({
    solutionKey: "",
    permName: "",
    enabled: "",
  });

  const processList = ref<any[]>([]);

  async function loadProcessList() {
    try {
      const res = await $http.post("/workflow/processDef/proSolutionPage", {
        pageNum: 1,
        pageSize: 100,
      });
      processList.value = Array.isArray(res.data) ? res.data : [];
      return processList.value;
    } catch (error) {
      console.error("加载流程列表失败", error);
      processList.value = [];
      return [];
    }
  }

  function beforeQuery(params: any) {
    if (searchForm.solutionKey) params.solutionKey = searchForm.solutionKey;
    if (searchForm.permName) params.permName = searchForm.permName;
    if (searchForm.enabled) params.enabled = searchForm.enabled;
  }

  async function handleDelete(row: any) {
    try {
      await $confirm(`确认删除"${row.permName}"吗？`, "提示", {
        type: "warning",
        confirmButtonText: "确认",
        cancelButtonText: "取消",
      });
      await $http.post("/workflow/archive/config/perm/delete", { id: row.id });
      $message.success("删除成功");
    } catch (error) {
      if (error !== "cancel") {
        console.error("删除失败", error);
      }
    }
  }

  async function handleToggle(row: any, newStatus?: string) {
    try {
      const targetStatus = newStatus || (row.enabled === "ENABLE" ? "DISABLE" : "ENABLE");
      await $http.post("/workflow/archive/config/perm/toggle", {
        id: row.id,
        state: targetStatus,
      });
      $message.success(targetStatus === "ENABLE" ? "启用成功" : "禁用成功");
      listPageRef.value?.queryPage();
    } catch (error) {
      console.error("操作失败", error);
    }
  }

  function refreshList() {
    listPageRef.value?.queryPage();
  }

  return {
    listPageRef,
    searchForm,
    processList,
    loadProcessList,
    beforeQuery,
    handleDelete,
    handleToggle,
    refreshList,
  };
}
