import { PermissionModeEnum } from "@szkingdom.koca/template/enums";

export default {
  fullContent: true,
  pagePath: {
    BASE_HOME: "/app/recent",
  },
  layoutSlots: {
    routerLayout: () => import("/@/projects/admin-file-manage-new/layouts/index.vue"),
  },
  permissionMode: PermissionModeEnum.FRONT,
};
