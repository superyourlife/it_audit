import { IRedirectStrategy } from "/@/projects/report-base/redirect";
import ApiList from "/@/projects/report-dashboard/api";

// 拓展跳转数据
export const redirectData = (http, t) => {
  const sheetMapper = (i, type) => ({
    ...i,
    value: `${type}_${i.id}`,
    label: i.name,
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
      });
      return [
        ...node.children.map((i) => subGroupMapper(i, http, type)),
        ...data.map((i) => sheetMapper(i, type)),
      ];
    },
  });
  return [
    {
      label: t("reportDashboard.reportExtend.dashboard"),
      value: "dashboard",
      children: [],
      load: async () => {
        const [{ data }, { data: listData }] = await Promise.all([
          http!.get(ApiList.groupTree),
          http!.post(ApiList.tableList, { groupId: -1, pageSize: 1000 }),
        ]);
        return [
          ...data.children.map((i) => subGroupMapper(i, http, "dashboard")),
          ...listData.map((i) => sheetMapper(i, "dashboard")),
        ];
      },
    },
  ];
};

// 拓展跳转策略
export const redirectStrategy: IRedirectStrategy = {
  dashboard: (id, type) => {
    return `/report-dashboard/views/renderer/index?pageId=${id}`;
  },
};

// 拓展跳转参数
export const redirectParams = {
  dashboard: async (id, type, http) => {
    const { data } = await http?.get(ApiList.getPageMeta, { id });
    try {
      return JSON.parse(data)
        .layout.find((i) => i.config.componentType === "BiForm")
        .config.items.map((i) => ({ name: i.label, code: i.prop }));
    } catch (e) {
      return [];
    }
  },
};
