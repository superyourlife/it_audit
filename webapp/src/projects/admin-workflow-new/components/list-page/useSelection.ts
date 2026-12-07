export const useSelection = (props, { emit }) => {
  const data = computed(() => props.data);

  const selectItem = computed(() => props.items.find((item) => item.type === "select"));

  const selectable = computed(() => !!selectItem.value);

  const selectionList = ref([]);

  const isAllSelected = ref(false);

  const isIndeterminate = computed(() => {
    if (isAllChecked.value || data.value.length === 0) return false;
    return data.value.some((item) => item.checked);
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
    data.value.map((item) => (item.checked = flag));
    if (flag) {
      selectionList.value = data.value;
      return;
    }
    selectionList.value = [];
  }

  function clearSelection() {
    if (selectionList.value.length) {
      selectionList.value = [];
      emit("selection-change", selectionList.value);
    }
  }

  function isSelected(item) {
    return selectionList.value.indexOf(item) !== -1;
  }

  function handleRowSelectedChange(row, flag) {
    const index = selectionList.value.indexOf(row);
    if (flag && index === -1) {
      selectionList.value.push(row);
    } else if (!flag && index !== -1) {
      selectionList.value.splice(index, 1);
    }
    updateAllSelected();
    emit("selection-change", selectionList.value);
  }

  function updateAllSelected() {
    if (!data.value || data.value.length === 0) {
      isAllSelected.value = false;
      return;
    }

    if (selectionList.value.length === 0) {
      isAllSelected.value = false;
      return;
    }

    isAllSelected.value = data.value.every((item) => {
      if (!selectionList.value.includes(item) && !isDisabled(item)) {
        isAllSelected.value = false;
        return false;
      }
      return true;
    });
  }

  function isDisabled(data) {
    if (typeof selectItem.value.disabled === "function") {
      return selectItem.value.disabled(data);
    }
    if (typeof selectItem.value.disabled === "boolean") {
      return selectItem.value.disabled;
    }
    return false;
  }

  function toggleAllSelection(flag) {
    isAllSelected.value = flag;
    if (flag) {
      selectionList.value = data.value.filter((item) => !isDisabled(item));
    } else {
      selectionList.value = [];
    }
    emit("selection-change", selectionList.value);
  }

  function getSelection() {
    return selectionList.value;
  }

  return {
    selectable,
    selectionList,
    isAllSelected,
    isIndeterminate,
    selectionChange,
    toggleSelectAll,
    clearSelection,
    isSelected,
    handleRowSelectedChange,
    updateAllSelected,
    toggleAllSelection,
    getSelection,
  };
};
