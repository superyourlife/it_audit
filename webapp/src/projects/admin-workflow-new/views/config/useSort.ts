export const useSort = (pageRef?, cb?) => {
  const sortCondition = reactive({
    order: "",
    sortField: "",
  });

  function sortChange({ column, prop, order }) {
    if (!order) {
      sortCondition.order = "";
      sortCondition.sortField = "";
    } else {
      sortCondition.order = order;
      sortCondition.sortField = prop;
    }
    if (cb && typeof cb === "function") {
      cb();
    } else if (pageRef?.value) {
      pageRef.value.queryPage();
    }
  }

  function addSortCondition(params) {
    if (sortCondition.sortField) {
      params.asc = sortCondition.order === "ascending";
      params.sortField = sortCondition.sortField;
    }
  }

  return {
    sortChange,
    addSortCondition,
  };
};
