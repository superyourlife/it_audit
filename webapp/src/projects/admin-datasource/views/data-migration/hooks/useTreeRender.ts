import { ref } from "vue";
import { NodeType } from "../types";

export function useTreeRender() {
  const treeRef = ref();
  const indent = ref(16);
  const treeProps = {
    label: "name",
    children: "dataSourceConnectionVos",
    disabled: "disabled",
  };

  const isGroup = (data) => {
    return data?.nodeType === NodeType.GROUP;
  };

  const getCheckedNodes = () => {
    return treeRef.value.getCheckedNodes();
  };

  return {
    treeProps,
    treeRef,
    indent,
    isGroup,
    getCheckedNodes,
  };
}

export type ITreeRender = ReturnType<typeof useTreeRender>;
