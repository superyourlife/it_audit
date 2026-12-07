import { ref } from "vue";
import { httpClient } from "@szkingdom.koca/template/utils/http/request";
import { NodeType } from "../types";
import ApiList from "/@/projects/report-subject/service/urls";
export type INodeData = Record<string, any>;

export function useTreeData() {
  const treeLoading = ref(false);
  const treeData = ref<INodeData[]>([]);
  const rootId = -1;

  const process = (data) => {
    const list = [] as any[];

    data.groupList.forEach((group) => {
      list.push({
        ...group,
        nodeType: NodeType.GROUP,
        label: group.groupName,
        uuid: `${group.id}_${NodeType.GROUP}`,
        disabled: true,
      });
    });

    data.subjectList?.forEach((page) => {
      list.push({
        leaf: true,
        ...page,
        nodeType: NodeType.PAGE,
        label: page.subjectName,
        uuid: `${page.id}_${NodeType.PAGE}`,
      });
    });

    return list;
  };

  const getTreeData = async (groupId = rootId) => {
    if (groupId === rootId) {
      treeLoading.value = true;
    }
    const { data } = await httpClient
      .get(ApiList.querySubjectList, { groupId })
      .finally(() => {
        treeLoading.value = false;
      });

    return process(data);
  };

  const loadNode = async (node, resolve) => {
    if (node.level === 0) {
      return resolve(await getTreeData());
    }
    // 初次加载会把根节点和根节点下的
    if (node.data.nodeType === NodeType.GROUP) {
      return resolve(await getTreeData(node.data.id));
    }
  };

  const setTreeData = (data) => {
    treeData.value = data;
  };

  return {
    treeData,
    setTreeData,
    loadNode,
    treeLoading,
  };
}
