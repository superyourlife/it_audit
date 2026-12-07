import { ref } from "vue";
export const useExpand = (props, { emit }) => {
  const expandedRows = ref(new Map());

  function handleExpand(rowKey, row) {
    const expanded = !expandedRows.value.has(rowKey);
    expanded ? expandedRows.value.set(rowKey, true) : expandedRows.value.delete(rowKey);
    emit("expand", row, expanded);
  }

  function clearExpand() {
    expandedRows.value.clear();
  }

  return {
    handleExpand,
    clearExpand,
    expandedRows,
  };
};
