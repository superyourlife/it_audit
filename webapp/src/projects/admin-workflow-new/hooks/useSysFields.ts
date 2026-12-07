import { ref, onMounted, getCurrentInstance } from "vue";
import apiList from "../url.config";

export function useSysOptions() {
  const { $http } = getCurrentInstance()?.proxy!;
  const sysOptions = ref<any[]>([]);

  const querySysOptions = async () => {
    try {
      const { data } = await $http.post(apiList.archiveSysFields, {});
      sysOptions.value = data || [];
    } catch (error) {
      console.error("获取系统字段失败:", error);
      sysOptions.value = [];
    }
  };

  onMounted(() => {
    querySysOptions();
  });

  return {
    sysOptions,
  };
}
