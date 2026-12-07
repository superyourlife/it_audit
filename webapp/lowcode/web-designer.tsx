/**
 * @ Author: Jing Xu
 * @ Create Time: 2023-03-02 10:30:26
 * @ Description:
 */
import { defineComponent, h, reactive, onMounted, ref, computed, unref, watch, provide } from "vue";
import { AppProvider } from "@szkingdom.koca/template/components/Application";
import { useMultipleTabSetting, useRootSetting, useTitle } from "@szkingdom.koca/template/hooks";
import { useContentViewHeight } from "@szkingdom.koca/template/layouts/default/content/useContentViewHeight";
import { useLocale } from "@szkingdom.koca/template/locales";
import { useTabCache } from "@szkingdom.koca/template/micro/sub/useTabCache";
import {
  useMultipleTabStore,
  useUserStore,
  useAppStore,
} from "@szkingdom.koca/template/store/modules";
import { useRouter } from "vue-router";
import { KuiButton } from "@szkingdom.koca/ui";
import { ElConfigProvider, ElNotification } from "element-plus";
import Redirect from "./views/sys/redirect/index.vue";
import { isRem } from "@szkingdom.koca/template/utils";
import { useWindowSizeFn } from "@szkingdom.koca/template/hooks";
import { isInIframe, sysRootFontSize } from "@szkingdom.koca/template/utils/IframeMode";
import {
  changeTheme,
  updateColorWeak,
  updateGrayMode,
  updateDarkTheme,
} from "@szkingdom.koca/template/logics/theme";

import { Workbench, init, Utils, importSchema } from "@szkingdom.koca/lowcode-engine";
import { $http, api, $hooks } from "./utils";
// import jsonExport from "./components/json-export";
// import JsonImport from "./components/json-import";
// import RemoteComponentManager from "./components/remote-component-manager";
// import TemplateImport from "./components/template-import";
import kocaPackage from "../koca-package.json";
import { getComponents } from "./utils/components";
import { getCurrentContent } from "./bridge";
import { useVsCode } from "@szkingdom.koca/eco-client-sdk";
import templateImport from "./components/template-import";
import schemaExport from "./components/schema-export";
import tableFormMapping from "./components/model-mapping/table-form-mapping";
import { useComponentTreeStore } from "./store";
import { uniqBy } from "lodash";

const ECO_HOST = "http://eco.szkingdom.com:18888"

const cards = (
  await Promise.all(
    (kocaPackage.cards || []).map(async (item) => {
      try {
        const eco = await import(`../src/cards/${item.name}/eco.json`);
        const lowcode = await import(`../src/cards/${item.name}/lowcode`);
        return {
          ...lowcode?.default,
          groupCode: eco.bizCateInfo ? "card_group_" + eco.bizCateInfo.value : "other_cards",
          groupName: eco.bizCateInfo?.label || "其他卡片",
          tagInfo: eco.tagInfo || [],
          icon: eco.coverImgs.length > 0 ? eco.coverImgs[0] : lowcode.icon,
        };
      } catch (error) {
        console.error(`Failed to import module: ${item.name}`, error);
        return null; // 处理失败情况
      }
    }),
  )
)?.filter((item) => !!item);

export default defineComponent({
  components: {},
  setup(props) {
    const appStore = useAppStore();
    const userStore = useUserStore();
    const tabStore = useMultipleTabStore();
    const componentTreeStore = useComponentTreeStore();
    const { getOpenKeepAlive, getComponentSize, getSkin, getThemeColor } = useRootSetting();

    const {
      getShowMultipleTab,
      getExcessiveTipEnabled,
      getExcessiveThreshold,
      getDeletePreviousNum,
    } = useMultipleTabSetting();
    const { getElLocale } = useLocale();
    useContentViewHeight();
    useTabCache();
    useTitle();
    const router = useRouter();

    const openCache = computed(() => unref(getOpenKeepAlive) && unref(getShowMultipleTab));

    const getCaches = computed((): string[] => {
      if (!unref(openCache)) {
        return [];
      }
      return tabStore.getCachedTabList;
    });

    watch(
      () => tabStore.getTabListWithSource.length,
      (val) => {
        if (!unref(getExcessiveTipEnabled) || !unref(openCache)) {
          return;
        }
        if (!userStore.getToken) {
          ElNotification.closeAll();
          return;
        }
        if (val > getExcessiveThreshold.value) {
          ElNotification.closeAll();
          ElNotification.info({
            title: "打开页签数量过多",
            message: h("div", {}, [
              h("span", `已打开页签${val}项，数量过多会影响访问性能，建议删除部分过早使用的页签`),
              h("div", { style: { textAlign: "right", margin: "16px -30px 0 0" } }, [
                h(
                  KuiButton,
                  {
                    type: "default",
                    onClick: () => {
                      ElNotification.closeAll();
                    },
                  },
                  "忽略",
                ),
                h(
                  KuiButton,
                  {
                    type: "outline",
                    onClick: () => {
                      const previousTabs = tabStore.getTabListWithSource.slice(
                        0,
                        getDeletePreviousNum.value,
                      );
                      previousTabs.forEach((tab) => {
                        tabStore.closeTab(tab, router);
                      });
                      ElNotification.closeAll();
                    },
                  },
                  `删除最早${getDeletePreviousNum.value}项`,
                ),
              ]),
            ]),
            customClass: "excessive-tab-tip",
            offset: 60,
            duration: 6000,
            showClose: true,
          });
        }
      },
    );

    const apis = { ...api };
    const { sendToVsCode } = useVsCode();

    const { skeleton, editor, EditorKey } = init(
      {
        business: {
          components: getComponents(),
          api: {
            ...apis,
          },
          globalContent: {
            router(v) {
              console.log("-- design:trigger router--", v);
            },
            $http,
          },
        },
      },
      {
        leftArea: {
          bizCompPane: false,
          fieldCompPane: false,
        },
        topArea: {
          history: false,
          templateMarket: false,
          page: {
            // showOnly: true,
            // pageName: pageInfo.pageName as string,
          },
        },
        customRenderer: {
          bottomArea: {
            env: "pcCard",
          },
        },
      },
    );

    editor.set("withHighCode", {
      label: "卡片",
      enable: true,
    });
    const components = cards.reduce((pre, cur) => {
      if (cur.icon.indexOf("http") == -1 && cur.icon.indexOf("/") != -1) {
        cur.icon = `${ECO_HOST}${cur.icon}`;
      }
      pre[cur.componentName] = cur;
      return pre;
    }, {});
    editor.set(
      "assets",
      {
        components: { ...components },
        groups: {
          biz: uniqBy(cards, "groupCode").map((card) => {
            return {
              groupName: card.groupName,
              groupCode: card.groupCode,
              groupIcon: "lc-icon-account-number",
              groupDescribe: card.groupName,
              groupList: [],
            };
          }),
        },
      },
      true,
    );

    skeleton.add("FncBtns", [schemaExport, templateImport, tableFormMapping]);

    console.log(111, editor);

    provide(EditorKey, editor);
    onMounted(async () => {
      const res = await getCurrentContent(sendToVsCode);
      console.log(8888888, res, editor, editor.project);

      editor.get("designer")?.project.setSchema(JSON.parse(res.data));
      const schema = JSON.parse(res.data);
      const componenTree = $hooks.findAllMatchingComponents(schema);
      const { project } = editor.get("designer");
      project?.load(schema);
      if (componenTree) {
        componentTreeStore.setComponentTree(componenTree);
      }
    });

    return () => {
      return (
        <AppProvider>
          <div class="designer-app" style={{ height: "100%" }}>
            <Workbench skeleton={skeleton} editor={editor} />
          </div>
        </AppProvider>
      );
    };
  },
});
