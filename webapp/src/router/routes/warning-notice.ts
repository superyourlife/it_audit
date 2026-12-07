import { LAYOUT } from "@szkingdom.koca/template/router/constant";
import type { AppRouteModule } from "@szkingdom.koca/template/router/types";

const warningNotice: AppRouteModule[] = [
  {
    path: "/warning-notice",
    name: "WarningNotice",
    component: LAYOUT,
    children: [
      {
        path: "/warning-notice/regulator/List",
        name: "WarningNoticeRegulatorList",
        component: () => import("/@/projects/warning-notice/regulator/List.vue"),
        meta: { title: "通报列表管理" },
      },
      {
        path: "/warning-notice/regulator/Form",
        name: "WarningNoticeRegulatorForm",
        component: () => import("/@/projects/warning-notice/regulator/Form.vue"),
        meta: { title: "新建通报", hideMenu: true },
      },
      {
        path: "/warning-notice/regulator/Detail",
        name: "WarningNoticeRegulatorDetail",
        component: () => import("/@/projects/warning-notice/regulator/Detail.vue"),
        meta: { title: "通报详情", hideMenu: true },
      },
      {
        path: "/warning-notice/regulator/Group",
        name: "WarningNoticeRegulatorGroup",
        component: () => import("/@/projects/warning-notice/regulator/Group.vue"),
        meta: { title: "机构分组管理" },
      },
      {
        path: "/warning-notice/regulator/CarbonCopy",
        name: "WarningNoticeRegulatorCarbonCopy",
        component: () => import("/@/projects/warning-notice/regulator/CarbonCopy.vue"),
        meta: { title: "抄送通报" },
      },
      {
        path: "/warning-notice/workflow/Form",
        name: "WarningNoticeWorkflowForm",
        component: () => import("/@/projects/warning-notice/workflow/Form.vue"),
        meta: {
          title: "预警通报流程表单",
          hideMenu: true,
          hideTab: true,
          ignoreAuth: true,
          layout: "fullcontent",
        },
      },
      {
        path: "/warning-notice/institution/NoticeList",
        name: "WarningNoticeInstitutionList",
        component: () => import("/@/projects/warning-notice/institution/NoticeList.vue"),
        meta: { title: "我的通报" },
      },
      {
        path: "/warning-notice/institution/Detail",
        name: "WarningNoticeInstitutionDetail",
        component: () => import("/@/projects/warning-notice/institution/Detail.vue"),
        meta: { title: "通报详情" },
      },
      {
        path: "/warning-notice/institution/History",
        name: "WarningNoticeInstitutionHistory",
        component: () => import("/@/projects/warning-notice/institution/History.vue"),
        meta: { title: "反馈记录" },
      },
    ],
    meta: {
      title: "预警通报管理",
      hideMenu: true,
    },
  },
];

export default warningNotice;
