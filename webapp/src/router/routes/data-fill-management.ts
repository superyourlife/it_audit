import { LAYOUT } from "@szkingdom.koca/template/router/constant";
import type { AppRouteModule } from "@szkingdom.koca/template/router/types";

const dataFillManagement: AppRouteModule[] = [
  {
    path: "/data-fill-management",
    name: "DataFillManagementHiddenRoutes",
    component: LAYOUT,
    children: [
      {
        path: "/data-fill-management/views/edit-fill-content/index",
        name: "HistoryUpdateEditFillContent",
        component: () =>
          import("/@/projects/data-fill-management/views/edit-fill-content/index.vue"),
        meta: { title: "机构填报信息", hideMenu: true },
      },
      {
        path: "/data-fill-management/views/report-result/component/detail",
        name: "DataFillReportDetail",
        component: () =>
          import("/@/projects/data-fill-management/views/report-result/component/detail.vue"),
        meta: { title: "填报详情", hideMenu: true },
      },
    ],
    meta: {
      title: "数据填报管理",
      hideMenu: true,
    },
  },
];

export default dataFillManagement;
