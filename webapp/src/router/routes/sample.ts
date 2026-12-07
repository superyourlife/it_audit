import { LAYOUT } from "@szkingdom.koca/template/router/constant";
import type { AppRouteModule } from "@szkingdom.koca/template/router/types";

const sample: AppRouteModule[] = [
  {
    path: "/demo",
    name: "Demo",
    component: LAYOUT,
    children: [
      // {
      //   path: "/formgroups",
      //   name: "Formgroups",
      //   component: () => import("/@/projects/demo/views/Formgroups.vue"),
      //   meta: {
      //     title: "表单分组",
      //     menuId: "117",
      //   },
      // },

      {
        path: "/feat",
        name: "Feat",
        children: [
          {
            path: "/feat/icon",
            name: "Icon",
            component: () => import("/@/projects/demo/views/feat/Icon.vue"),
            meta: {
              title: "图标",
              menuId: "131",
            },
          },
          {
            path: "/tracking",
            name: "Tracking",
            component: () => import("/@/projects/demo/views/tracking.vue"),
            meta: {
              title: "埋点上报",
              menuId: "132",
            },
          },

          {
            path: "/fixedheight",
            name: "FixedHeight",
            component: () => import("/@/projects/demo/views/feat/FixedHeight.vue"),
            meta: {
              title: "定高",
              menuId: "133",
            },
          },
          {
            path: "/watermark",
            name: "Watermark",
            component: () => import("/@/projects/demo/views/Watermark.vue"),
            meta: {
              title: "水印",
              menuId: "118",
            },
          },

          {
            path: "/debounce",
            name: "Debounce",
            component: () => import("/@/projects/demo/views/Debounce.vue"),
            meta: {
              title: "防抖节流",
              menuId: "12011",
            },
          },
          {
            path: "/tabscroll",
            name: "TabScroll",
            component: () => import("/@/projects/demo/views/TabScroll.vue"),
            meta: {
              title: "页签内部滚动",
              menuId: "134",
            },
          },
        ],
        meta: {
          title: "功能",
          menuId: "koca-demo-route-1",
        },
      },
      {
        path: "/components",
        name: "Components",
        children: [
          {
            path: "/components/splitpane",
            name: "Splitpane",
            component: () => import("/@/projects/demo/views/components/SplitPane.vue"),
            meta: {
              title: "切割面板",
              menuId: "121",
            },
          },

          {
            path: "/partial-dialog",
            name: "PartialDialog",
            component: () => import("/@/projects/demo/views/PartialDialog.vue"),
            meta: {
              title: "对话框-Dialog",
              menuId: "122",
            },
          },
          {
            path: "/richtext",
            name: "Richtext",
            component: () => import("/@/projects/demo/views/RichtextEditor.vue"),
            meta: {
              title: "编辑器-Richtext",
              menuId: "123",
            },
          },
        ],
        meta: {
          title: "组件",
          menuId: "koca-demo-route-2",
        },
      },
      {
        path: "/page",
        name: "Page",
        children: [
          {
            path: "/commoncrud",
            name: "CommonCurd",
            component: () => import("/@/projects/demo/views/CommonCurd.vue"),
            meta: {
              title: "通用增删改查",
              menuId: "110",
            },
          },
          {
            path: "/treeform",
            name: "TreeForm",
            component: () => import("/@/projects/demo/views/TreeForm.vue"),
            meta: {
              title: "左树右表单",
              menuId: "111",
            },
          },
          {
            path: "/treetable",
            name: "TreeTable",
            component: () => import("/@/projects/demo/views/TreeTable.vue"),
            meta: {
              title: "左树右表格",
              menuId: "112",
            },
          },
          {
            path: "/tabspage",
            name: "TabsPage",
            component: () => import("/@/projects/demo/views/TabsPage.vue"),
            meta: {
              title: "tabs标签展示页",
              menuId: "113",
            },
          },
          {
            path: "/iframe1",
            name: "Iframe",
            meta: {
              frameSrc:
                "http://koca.szkingdom.com:57000/external/workflow/index.html#/workflow/processSolution",
              title: "iframe嵌套示例",
              menuId: "200",
            },
          },
          {
            path: "/stepform",
            name: "StepForm",
            component: () => import("/@/projects/demo/views/StepForm.vue"),
            meta: {
              title: "分步表单",
              menuId: "114",
            },
          },
        ],
        meta: {
          title: "页面模板",
          menuId: "koca-demo-route-3",
        },
      },
      {
        path: "/style",
        name: "style",
        children: [
          {
            path: "/palettes",
            name: "Palettes",
            component: () => import("/@/projects/demo/views/palettes.vue"),
            meta: {
              title: "KOCA Design色板体系",
              menuId: "300",
            },
          },
          {
            path: "/layout/css",
            name: "css",
            component: () => import("/@/projects/demo/views/css.vue"),
            meta: {
              title: "css速成",
              menuId: "210",
            },
          },
          {
            path: "/design",
            name: "design",
            component: () => import("/@/projects/demo/views/design/theme.vue"),
            meta: {
              title: "设计",
              menuId: "115",
            },
          },
        ],
        meta: {
          title: "样式布局",
          menuId: "koca-demo-route-4",
        },
      },
      {
        path: "/layout",
        name: "Layout",
        children: [
          {
            path: "/layout/one",
            fullPath: "/layout/one?pageId=1",
            name: "LayoutOne",
            component: () => import("/@/projects/demo/views/layout/LayoutOne.vue"),
            meta: {
              title: "布局1",
              menuId: "101",
            },
          },
          {
            path: "/layout/two",
            name: "LayoutTwo",
            component: () => import("/@/projects/demo/views/layout/LayoutTwo.vue"),
            meta: {
              title: "布局2",
              menuId: "102",
            },
          },
          {
            path: "/layout/three",
            name: "LayoutThree",
            component: () => import("/@/projects/demo/views/layout/LayoutThree.vue"),
            meta: {
              title: "布局3",
              menuId: "103",
            },
          },
          {
            path: "/layout4",
            name: "Layout4",
            component: () => import("/@/projects/demo/views/layout/Layout4.vue"),
            meta: {
              title: "布局4",
              menuId: "104",
            },
          },
          {
            path: "/layout5",
            name: "Layout5",
            component: () => import("/@/projects/demo/views/layout/Layout5.vue"),
            meta: {
              title: "布局5",
              menuId: "105",
            },
          },
          {
            path: "/layout6",
            name: "Layout6",
            component: () => import("/@/projects/demo/views/layout/Layout6.vue"),
            meta: {
              title: "布局6",
              menuId: "106",
            },
          },
          {
            path: "/layout8",
            name: "Layout8",
            component: () => import("/@/projects/demo/views/layout/Layout8.vue"),
            meta: {
              title: "布局8",
              menuId: "108",
            },
          },
          {
            path: "/layout9",
            name: "Layout9",
            component: () => import("/@/projects/demo/views/layout/Layout9.vue"),
            meta: {
              title: "布局9",
              menuId: "109",
            },
          },
        ],
        meta: {
          title: "页面布局",
          menuId: "koca-demo-route-5",
        },
      },
    ],
    meta: {
      title: "开发模板",
      menuId: "koca-demo-route",
      icon: "kui-icon-tools",
      // hideTab: true,
    },
  },
];

export default sample;
