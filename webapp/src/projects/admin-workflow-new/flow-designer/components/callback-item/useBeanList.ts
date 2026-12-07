import { ref, getCurrentInstance } from "vue";
import apiList from "/@/projects/admin-workflow-new/url.config";
export const useBeanList = (props) => {
  const { $http } = getCurrentInstance()?.proxy!;

  const beanList = ref<any[]>([]);

  async function getBeanList() {
    const { data } = await $http!.get(apiList.beanQuery, props.getBeanListParam);
    beanList.value = data;
  }

  return {
    beanList,
    getBeanList,
  };
};
