import { LAYOUT } from "@szkingdom.koca/template/router/constant";
import type { AppRouteModule } from "@szkingdom.koca/template/router/types";

const adminWorkflow: AppRouteModule[] = [
  {
    path: "/",
    name: "ADMIN-WORKFLOW-NEW",
    component: LAYOUT,
    children: [
      {
        path: "/admin-workflow-new/views/run-management/ProcessCompaOld",
        name: "ProcessCompaOld",
        component: () =>
          import(
            "/@/projects/admin-workflow-new/views/run-management/ProcessCompaOld.vue"
          ),
        meta: {
          title: "设计图",
          hideTab: true,
          ignoreAuth: true,
          layout: "fullcontent",
        },
      },
      {
        path: "/admin-workflow-new/views/config/ProcessPanel",
        name: "ProcessPanel",
        component: () =>
          import(
            "/@/projects/admin-workflow-new/views/config/ProcessPanel.vue"
          ),
        meta: {
          title: "设计图",
          hideTab: true,
          ignoreAuth: true,
          layout: "fullcontent",
        },
      },
      {
        path: "/admin-workflow-new/views/workflow-form/designer/index",
        name: "FormDesigner",
        component: () =>
          import(
            "/@/projects/admin-workflow-new/views/workflow-form/designer/index"
          ),
        meta: {
          title: "表单设计器",
          hideTab: true,
          ignoreAuth: true,
          layout: "fullcontent",
        },
      },
      {
        path: "/admin-workflow-new/views/workflow-form/renderer/index",
        name: "DynamicRenderer",
        component: () =>
          import(
            "/@/projects/admin-workflow-new/views/workflow-form/renderer/index"
          ),
        meta: {
          title: "动态页面",
          hideTab: true,
          ignoreAuth: true,
          layout: "fullcontent",
        },
      },
      {
        path: "/admin-workflow-new/views/run-management/process-detail/index",
        name: "ProcessDetail",
        component: () =>
          import(
            "../../projects/admin-workflow-new/views/run-management/process-detail/index"
          ),
        meta: {
          title: "流程详情",
          hideTab: true,
          ignoreAuth: true,
          layout: "fullcontent",
        },
      },
      {
        path: "/admin-workflow-new/views/run-management/FlowChart",
        name: "FlowChart",
        component: () =>
          import(
            "../../projects/admin-workflow-new/workflow-base/components/FlowChart"
          ),
        meta: {
          title: "流程图",
          hideTab: true,
          ignoreAuth: true,
          layout: "fullcontent",
        },
      },
      {
        path: "/admin-workflow-new/views/workflow-form/url-form-demo/DemoForm",
        name: "UrlDemoForm",
        component: () =>
          import(
            "/@/projects/admin-workflow-new/views/workflow-form/url-form-demo/DemoForm.vue"
          ),
        meta: {
          title: "url表单示例",
          hideTab: true,
          ignoreAuth: true,
          layout: "fullcontent",
        },
      },
      {
        path: "/admin-workflow-new/views/archive-management/PermissionConfig",
        name: "ArchivePermissionConfig",
        component: () =>
          import(
            "/@/projects/admin-workflow-new/views/archive-management/PermissionConfig.vue"
          ),
        meta: {
          title: "流程权限配置",
          ignoreAuth: true,
        },
      },
      {
        path: "/admin-workflow-new/views/archive-management/ArchiveQuery",
        name: "ArchiveQuery",
        component: () =>
          import(
            "/@/projects/admin-workflow-new/views/archive-management/ArchiveQuery.vue"
          ),
        meta: {
          title: "归档流程查询",
          ignoreAuth: true,
        },
      },
    ],
    meta: {
      title: "流程管理",
      hideMenu: true,
    },
  },
  // {
  //   path: "/admin-workflow-new/views/run-management/process-detail/index",
  //   name: "ProcessDetail",
  //   component: () =>
  //     import("/@/projects/admin-workflow-new/views/run-management/process-detail/index"),
  //   meta: {
  //     title: "流程详情",
  //     hideTab: true,
  //     ignoreAuth: true,
  //   },
  // }
];
export default adminWorkflow;
