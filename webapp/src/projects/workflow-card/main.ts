/*
 * @Author: penghq <penghq@szkingdom.com>
 * @Date: 2024-07-26 18:31:50
 * @LastEditors: penghq <penghq@szkingdom.com>
 * @LastEditTime: 2024-07-31 17:32:19
 * @Description:
 * @FilePath: /web/src/projects/workflow-card/main.ts
 */
import { createApp } from "vue";
import App from "./App.vue";
import KocaUI from "@szkingdom.koca/ui";
import { LcUI } from "@szkingdom.koca/lowcode-engine/ui";
import "@szkingdom.koca/ui/dist/index.css";
import "@szkingdom.koca/icons-vue/dist/font.css";
import { VueSvgIconPlugin } from "@yzfe/vue-svgicon";
// 引入 css 样式
import "@yzfe/svgicon/lib/svgicon.css";
// 注册全局组件
import { http } from "/@/projects/admin-workflow-new/workflow-base/http";
import { useDictStoreWithOut } from "./store/modules";

import "@szkingdom.koca/lowcode-engine/style.css";
import "/@/projects/admin-workflow-new/assets/scss/common.scss";

import { getWorkflowCardAuthorization } from "./initHelper";

const app = createApp(App);

app.use(KocaUI);
app.use(LcUI);
app.use(VueSvgIconPlugin, { tagName: "kui-svg-icon" });
const dictStore = useDictStoreWithOut();
app.config.globalProperties.$http = http;
app.config.globalProperties.$dict = dictStore;

getWorkflowCardAuthorization().then(() => {
  app.mount("#app");
  // 1. 在权限处理完成后再才能获取到字典数据；2. app 挂载后再获取字典数据，有利于页面渲染
  dictStore.initDict();
});
