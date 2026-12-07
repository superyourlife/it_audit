/*
 * @Author: luoguo
 * @Date: 2025-06-16 16:50:58
 * @LastEditTime: 2025-07-08 14:30:58
 * @LastEditors: luoguo
 * @Description:
 */
import { createApp } from "vue";
import App from "./App.vue";
import { LcUI } from "@szkingdom.koca/lowcode-engine/ui";
import "@szkingdom.koca/lowcode-engine/style.css";
import KocaUI from "@szkingdom.koca/ui";
import "@szkingdom.koca/ui/dist/index.css";
import "@szkingdom.koca/icons-vue/dist/font.css";
import { getWorkflowCardAuthorization } from "../workflow-card/initHelper";
import { http } from "../admin-workflow-new/workflow-base/http";
import { VueSvgIconPlugin } from "@yzfe/vue-svgicon";
import { useDictStoreWithOut } from "./store/modules";
import VConsole from "vconsole";

import "virtual:uno.css";

const app = createApp(App);

if (process.env.NODE_ENV === "development") {
  new VConsole();
}

const dictStore = useDictStoreWithOut();
dictStore.initDict();
app.config.globalProperties.$dict = dictStore;
app.config.globalProperties.$http = http;

app.use(KocaUI);
app.use(LcUI);
app.use(VueSvgIconPlugin, { tagName: "kui-svg-icon" });

getWorkflowCardAuthorization().then(() => {
  app.mount("#app");
});
