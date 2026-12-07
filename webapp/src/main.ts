import App from "@szkingdom.koca/template/App.vue";
import "/@/assets/index.scss";
import { merge } from "lodash-es";
import { bootstrap } from "@szkingdom.koca/template/index";
import { setupI18n } from "@szkingdom.koca/template/locales";
import { LcUI } from "@szkingdom.koca/lowcode-engine/ui";
import KocaUI from "@szkingdom.koca/ui";
import "@szkingdom.koca.assets/ui/theme-chalk/src/index.scss";
import KaceUI from "@szkingdom.koca.assets/ui";
// import customApiSetting from "/@/settings/apiSetting";
// import { merge } from "lodash-es";
import "/@/projects/admin-workflow-new/assets/scss/common.scss";
import "@szkingdom.koca/lowcode-engine/style.css";
import "/@/projects/report-spreadsheet/components/custom-dialog-content/index";
import "./window";
import "@szkingdom.koca.pro/json-editor/dist/es/style.css";
// import { EcoLowCodePlugin } from "@szkingdom.koca/eco-client-sdk/lowcode";
import { KuiJsonEditor } from "@szkingdom.koca.pro/json-editor";
// import { init } from "./lowcode/init";
import { createApp } from "vue";
import messages from "./locale";
import { createFlowStateRouter } from "./router/guards";
import workflowProjectSetting from "./settings/workflowProjectSetting";
import { AppSettings } from "@szkingdom.koca/template/types/config";
import aiProjectConfig from "./settings/aiProjectConfig";
import AiUI from "@szkingdom.koca.pro/ai-ui";
import projectConfig from "./settings/projectConfig";
import "virtual:svg-icons-register";
// settings = merge(settings, { apiSetting: customApiSetting})
import { router } from "@szkingdom.koca/template/router";
import {
  createZzjsHttpSsoRouterGuard,
  getCurrentHashRoute,
  redirectToZzjsHttpCas,
  shouldRedirectToZzjsHttpCas,
} from "/@/projects/sso/zzjsHttpSso";
import { createZzjsWeChatSsoRouterGuard } from "/@/projects/sso/zzjsWeChatSso";

// eslint-disable-next-line prefer-const
let settings: AppSettings = {} as AppSettings;

async function start() {
  const initialRoute = getCurrentHashRoute();
  const initialPath = initialRoute.split(/[?#]/, 1)[0] || "/";
  if (
    shouldRedirectToZzjsHttpCas(initialPath) &&
    redirectToZzjsHttpCas(initialRoute)
  ) {
    return;
  }
  createZzjsHttpSsoRouterGuard(router);
  createZzjsWeChatSsoRouterGuard(router);

  const app = createApp(App);

  /** __KFRAME_INJECT_MODULE_HELPER_START__  IDENTIFIER TAG, FORBIDDEN DELETE */
  // 勿删，模块自定义功能存放位置

  settings = merge(settings, { projectSetting: workflowProjectSetting });
  settings = merge(settings, { projectSetting: projectConfig });
  merge(settings, {
    apiSetting: {
      queryProfiles: "",
    } as any,
    projectSetting: { ...aiProjectConfig },
  });
  /** __KFRAME_INJECT_MODULE_HELPER_END__  IDENTIFIER TAG, FORBIDDEN DELETE */
  await bootstrap({ messages, app, settings }, async () => {
    // Multilingual configuration
    // Asynchronous case: language files may be obtained from the server side
    await setupI18n(app, messages, (locale) => {
      app.use(KocaUI, { locale });

      /** __KFRAME_INJECT_MODULE_HELPER_START__  IDENTIFIER TAG, FORBIDDEN DELETE */

      // 勿删，模块自定义功能存放位置
      createFlowStateRouter(router);
      app.use(LcUI);
      app.component("KuiJsonEditor", KuiJsonEditor);
      app.use(KaceUI, {
        locale,
        prefix: "ui-com",
        componentSetting: {
          UiComMetaForm: {
            selectReadonly: true,
          },
          UiComPage: {
            headerAlign: "center",
          },
        },
      });
      app.use(AiUI);
      /** __KFRAME_INJECT_MODULE_HELPER_END__  IDENTIFIER TAG, FORBIDDEN DELETE */
    });

    /** __KFRAME_INJECT_MODULE_HELPER_START__  IDENTIFIER TAG, FORBIDDEN DELETE */
    // await EcoLowCodePlugin.install(app);
    // 勿删，模块自定义功能存放位置

    window.addEventListener("unhandledrejection", () => {});
    /** __KFRAME_INJECT_MODULE_HELPER_END__  IDENTIFIER TAG, FORBIDDEN DELETE */
    app.mount("#app");
  });

  /** __KFRAME_INJECT_MODULE_HELPER_START__  IDENTIFIER TAG, FORBIDDEN DELETE */

  // 勿删，模块自定义功能存放位置
  /** __KFRAME_INJECT_MODULE_HELPER_END__  IDENTIFIER TAG, FORBIDDEN DELETE */
}

start();
