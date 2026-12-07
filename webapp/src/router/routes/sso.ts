import type { AppRouteModule } from "@szkingdom.koca/template/router/types";

const sso: AppRouteModule[] = [
  {
    path: "/sso-login",
    name: "SSO",
    component: () => import("/@/projects/sso/SsoLogin.vue"),
    children: [],
    meta: {
      hideMenu: true,
      ignoreAuth: true,
      ignoreKeepAlive: true,
    },
  },
  {
    path: "/sso-logout",
    name: "SSOLogout",
    component: () => import("/@/projects/sso/SsoLogout.vue"),
    children: [],
    meta: {
      hideMenu: true,
    },
  },
];

export default sso;
