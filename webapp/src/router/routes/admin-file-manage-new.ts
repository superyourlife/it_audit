import { LAYOUT } from "@szkingdom.koca/template/router/constant";
import type { AppRouteModule } from "@szkingdom.koca/template/router/types";

const customRoute: AppRouteModule[] = [
  {
    path: "/",
    name: "admin-file-manage-new",
    component: LAYOUT,
    meta: {
      title: "文件服务",
      hideMenu: true,
    },
    children: [
      {
        path:"/admin-file-manage-new/preview",
        name:"preview",
        component: () => import("/@/projects/admin-file-manage-new/views/preview.vue"),
        meta: {
          title:"文件预览",
          hideTab: true,
          ignoreAuth: true,
          layout: "fullcontent",
       },
      }
    ],
  },
];
export default customRoute;
