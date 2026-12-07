import { LAYOUT } from "@szkingdom.koca/template/router/constant";
import type { AppRouteModule } from "@szkingdom.koca/template/router/types";

const workbench: AppRouteModule[] = [
  {
    path: "/workbench",
    name: "Workbench",
    component: LAYOUT,
    meta: { title: "工作台", hideMenu: true },
    children: [
      {
        path: "/workbench/regulator/index",
        name: "RegulatorWorkbench",
        component: () => import("/@/projects/workbench/views/regulator-workbench/index.vue"),
        meta: { title: "中证工作台" },
      },
    ],
  },
];

export default workbench;
