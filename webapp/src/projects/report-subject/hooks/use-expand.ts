import { ref, nextTick, computed, watch, Ref } from "vue";
import { traverse } from "../utils";

// 维护一棵树的expand状态，实现全量更新TreeData，expand能够状态保持不变
export function useExpand(
  treeRef,
  defaultExpandKeys: any = [],
  key = "id",
  treeData?: Ref<any[]>
) {
  const activeExpandKeySet = ref(new Set<string>(defaultExpandKeys));
  const expandedKeys = computed(() => [...activeExpandKeySet.value]);

  const onNodeExpand = (nodeData) => {
    activeExpandKeySet.value.add(nodeData[key]);
  };

  // 折叠节点时，清理子节点的展开状态
  const onNodeCollapse = (nodeData) => {
    traverse(nodeData, (curNode) => {
      activeExpandKeySet.value.delete(curNode[key]);
      toggleViewExpand(curNode[key], false);
    });
  };

  const toggleViewExpand = async (key, expand = true) => {
    await nextTick();
    const node = treeRef.value?.getNode(key);
    expand ? node?.expand() : node?.collapse();
  };

  const setExpandedKeys = async (key: string, isExpand = true, nodeData) => {
    if (!isExpand) {
      clearKeys(nodeData?.children);
      return;
    }
    activeExpandKeySet.value.add(key);
    await toggleViewExpand(key);
  };

  const resetKeys = () => {
    const newSet = new Set<string>();
    const __resetKey = (nodeData) => {
      if (activeExpandKeySet.value.has(nodeData[key])) {
        newSet.add(nodeData[key]);
      }
    };

    (treeData?.value || []).forEach((nodeData) =>
      traverse(nodeData, __resetKey)
    );
    activeExpandKeySet.value = newSet;
  };

  const clearKeys = (nodeDataList) => {
    const __clearKey = (nodeData) => {
      if (activeExpandKeySet.value.has(nodeData[key])) {
        activeExpandKeySet.value.delete(nodeData[key]);
      }
    };

    (nodeDataList || []).forEach((nodeData) => traverse(nodeData, __clearKey));
  };

  watch(() => treeData?.value, resetKeys);

  return {
    expandedKeys,
    setExpandedKeys,
    onNodeExpand,
    onNodeCollapse,
    clearKeys,
  };
}
