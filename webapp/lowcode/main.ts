// import App from "@szkingdom.koca/template/App.vue";
import App from "./web-designer";
import { bootstrap } from "@szkingdom.koca/template/index";
import { setupI18n } from "@szkingdom.koca/template/locales";
import KocaUI from "@szkingdom.koca/ui";
import { createApp } from "vue";
const messages = {};
import { AppSettings } from "@szkingdom.koca/template/types/config";
import WujieVue from "wujie-vue3";
import { i18n, LcUI } from "@szkingdom.koca/lowcode-engine";
import { loadComponents } from "./utils/components";
import "@szkingdom.koca/lowcode-engine/style.css";

// import "element-plus/dist/index.css";
// import "@szkingdom.koca/ui/dist/index.css";

// eslint-disable-next-line prefer-const
let settings: AppSettings = {} as AppSettings;

async function start() {
  const app = createApp(App);
  console.log(111111);
  /** __KFRAME_INJECT_MODULE_HELPER_START__  IDENTIFIER TAG, FORBIDDEN DELETE */
  // 勿删，模块自定义功能存放位置

  /** __KFRAME_INJECT_MODULE_HELPER_END__  IDENTIFIER TAG, FORBIDDEN DELETE */
  await bootstrap({ messages, app, settings }, async () => {
    // Multilingual configuration
    // Asynchronous case: language files may be obtained from the server side
    await setupI18n(app, messages, (locale) => {
      app.use(KocaUI, { locale });
      app.use(i18n).use(LcUI);

      /** __KFRAME_INJECT_MODULE_HELPER_START__  IDENTIFIER TAG, FORBIDDEN DELETE */

      /** __KFRAME_INJECT_MODULE_HELPER_END__  IDENTIFIER TAG, FORBIDDEN DELETE */
    });
    app.component("WujieVue", WujieVue);
    /** __KFRAME_INJECT_MODULE_HELPER_START__  IDENTIFIER TAG, FORBIDDEN DELETE */

    /** __KFRAME_INJECT_MODULE_HELPER_END__  IDENTIFIER TAG, FORBIDDEN DELETE */
    // 在挂载完成后再动态加载组件
    loadComponents(app, () => {
      console.log("Components loaded dynamically");
      app.mount("#app");
    });

    // app.mount("#app");
  });

  /** __KFRAME_INJECT_MODULE_HELPER_START__  IDENTIFIER TAG, FORBIDDEN DELETE */

  /** __KFRAME_INJECT_MODULE_HELPER_END__  IDENTIFIER TAG, FORBIDDEN DELETE */
}

start();
