import { ref } from "vue";
import { httpClient } from "@szkingdom.koca/template/utils/http/request";
import { dataSourceConnectionQueryAll } from "/@/projects/admin-datasource/api/api";
import { NodeType } from "../types";
export type INodeData = Record<string, any>;

export function useTreeData() {
  const treeLoading = ref(false);
  const treeData = ref<INodeData[]>([]);
  const rootId = -1;

  const process = (data) => {
    return data.map((item) => {
      return {
        ...item,
        disabled: true,
        nodeType: NodeType.GROUP,
      };
    });
  };

  const getTreeData = async (groupId = rootId) => {
    if (groupId === rootId) {
      treeLoading.value = true;
    }
    const { data } = await httpClient.post(dataSourceConnectionQueryAll, {}).finally(() => {
      treeLoading.value = false;
    });

    treeData.value = process(data);
  };

  onMounted(() => {
    getTreeData();
  });

  return {
    treeData,
    treeLoading,
  };
}
