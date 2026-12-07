import { LAYOUT } from "@szkingdom.koca/template/router/constant";
import type { AppRouteModule } from "@szkingdom.koca/template/router/types";

const adminBasic: AppRouteModule[] = [
  {
    path: "/",
    name: "ADMIN-BASIC",
    component: LAYOUT,
    children: [
      {
        path: "/admin-basic/views/user/OwnInfo",
        name: "UserInfo",
        component: () => import("/@/projects/admin-basic/views/user/OwnInfo.vue"),
        meta: {
          title: "个人信息",
        },
      },
      {
        path: "/admin-basic/views/user/OwnPwdChange",
        name: "OwnPwdChangePage",
        component: () => import("/@/projects/admin-basic/views/user/OwnPwdChange.vue"),
        meta: {
          title: "修改密码",
        },
      },
      {
        path: "/admin-basic/views/user/MessageManager",
        name: "MessageManager",
        component: () => import("/@/projects/admin-basic/views/user/MessageManager.vue"),
        meta: {
          title: "消息通知",
        },
      },
    ],
    meta: {
      title: "基础管理",
      hideMenu: true,
    },
  },
];
export default adminBasic;
