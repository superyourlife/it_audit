import { LAYOUT } from "@szkingdom.koca/template/router/constant";
import type { AppRouteModule } from "@szkingdom.koca/template/router/types";

const appSecurity: AppRouteModule[] = [
  {
    path: "/app-security",
    name: "AppSecurity",
    component: LAYOUT,
    redirect: "/app-security/views/news/index",
    meta: { title: "APP安全", hideMenu: true },
    children: [
      {
        path: "/app-security/views/departments/index",
        name: "AppSecurityDepartments",
        component: () => import("/@/projects/app-security/views/departments/index.vue"),
        meta: { title: "用户部门关联" },
      },
      {
        path: "/app-security/views/news/index",
        name: "AppSecurityNews",
        component: () => import("/@/projects/app-security/views/news/index.vue"),
        meta: { title: "信息资讯" },
      },
      {
        path: "/app-security/views/filing/index",
        name: "AppSecurityFiling",
        component: () => import("/@/projects/app-security/views/filing/index.vue"),
        meta: { title: "备案数据" },
      },
      {
        path: "/app-security/views/certification/index",
        name: "AppSecurityCertification",
        component: () => import("/@/projects/app-security/views/certification/index.vue"),
        meta: { title: "认证数据" },
      },
    ],
  },
];

export default appSecurity;
