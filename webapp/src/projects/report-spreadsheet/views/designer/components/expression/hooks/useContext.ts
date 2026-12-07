export function useContextParam(arg?) {
  const contextParam = ref<any>([]);
  const context = [
    {
      code: "#pageNum",
      name: "当前页",
      leaf: true,
      scope: 2,
    },
    {
      code: "#totalPage",
      name: "总页数",
      leaf: true,
      scope: 2,
    },
    {
      code: "#reportName",
      name: "报表名称",
      leaf: true,
      scope: 1,
    },
    {
      code: "#sheetName",
      name: "工作页名称",
      leaf: true,
      scope: 1,
    },
    {
      code: "#currentCell",
      name: "当前单元格",
      leaf: true,
      scope: 3,
    },
  ];

  watch(
    () => arg?.scope,
    (scope) => {
      if (scope) {
        contextParam.value = context.filter((item) => item.scope <= scope);
      } else {
        contextParam.value = context;
      }
    },
    {
      immediate: true,
    },
  );

  return { contextParam };
}
