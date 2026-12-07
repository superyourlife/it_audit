/* eslint-disable */
export const projects_routes = [
  {
    path: "/audit/views/technology-risk-management/key-metric-detail/index",
    component: () => import("/@/projects/audit/views/technology-risk-management/key-metric-detail/index.vue"),
    name: "TechnologyRiskKeyMetricDetail",
  },
  {
    path: "/admin-app-access/views/api/manage/ThirdAppInfoManage",
    component: () =>
      import(/* webpackChunkName: "admin-basic_param" */ "@/projects/admin-basic/index.vue"),
    name: "Dict",
  },
];
