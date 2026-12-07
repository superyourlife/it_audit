import { cloneDeep } from "lodash-es";
export const useSelection = (data) => {
  const selectionList = ref([]);

  const allChecked = computed(() => {
    if (data.value.length === 0) return false;
    return data.value.every((task) => task.checked);
  });

  const isIndeterminate = computed(() => {
    if (allChecked.value || data.value.length === 0) return false;
    return data.value.some((task) => task.checked);
  });

  function selectionChange(item, flag) {
    if (!flag) {
      const ind = selectionList.value.findIndex((selection) => selection.id === item.id);
      selectionList.value.splice(ind, 1);
      return;
    }
    selectionList.value.push(item);
  }

  function toggleSelectAll(flag) {
    data.value.map((task) => (task.checked = flag));
    if (flag) {
      selectionList.value = cloneDeep(data.value);
      return;
    }
    selectionList.value = [];
  }

  function clearSelection() {
    selectionList.value = [];
  }

  return {
    selectionList,
    allChecked,
    isIndeterminate,
    selectionChange,
    toggleSelectAll,
    clearSelection,
  };
};
