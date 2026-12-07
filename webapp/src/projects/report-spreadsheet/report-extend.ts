import ApiList from "./views/template-manage/url.config";
import apiList1 from "./views/designer/url.config";
// 拓展跳转数据
export const redirectData = (http, t) => {
  const sheetMapper = (i, type) => ({
    ...i,
    value: `${type}_${i.id}`,
    label: i.sheetName,
    isLeaf: true,
  });

  const subGroupMapper = (i, http, type) => ({
    ...i,
    value: `${type}_${i.id}`,
    isLeaf: false,
    label: i.groupName,
    load: async (node) => {
      const { data } = await http!.post(ApiList.tableList, {
        groupId: i.id,
        pageSize: 1000,
        pageNo: 1,
      });
      return [
        ...node.children.map((i) => subGroupMapper(i, http, type)),
        ...data.map((i) => sheetMapper(i, type)),
      ];
    },
  });
  return [
    {
      label: "电子表格",
      value: "sheet",
      children: [],
      load: async () => {
        const [{ data }, { data: listData }] = await Promise.all([
          http!.get(ApiList.groupTree),
          http!.post(ApiList.tableList, { groupId: -1, pageSize: 1000, pageNo: 1 }),
        ]);
        return [
          ...data.children.map((i) => subGroupMapper(i, http, "sheet")),
          ...listData.map((i) => sheetMapper(i, "sheet")),
        ];
      },
    },
  ];
};

export const redirectStrategy = {
  sheet: (id, type) => `/report-spreadsheet/views/renderer/index?reportId=${id}`,
};

export const redirectParams = {
  sheet: async (id, type, http) => {
    const { data } = await http?.get(apiList1.queryReportMeta, { id });
    if (data) {
      const params = data.custom?.params || [];
      return params;
    }
    return [];
  },
};
