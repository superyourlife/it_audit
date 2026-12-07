import { createApp } from "vue";
import App from "./App.vue";
import KocaUI from "@szkingdom.koca/ui";
import { setupStore, useDictStoreWithOut } from "./store";
import { LcUI } from "@szkingdom.koca/lowcode-engine/ui";
import "virtual:svg-icons-register";
import "@szkingdom.koca/ui/dist/index.css";
import "@szkingdom.koca/icons-vue/dist/font.css";
// 引入 css 样式
import "@yzfe/svgicon/lib/svgicon.css";
// 注册全局组件
import { http } from "/@/projects/report-base/http";

import "@szkingdom.koca/lowcode-engine/style.css";
import i18n from "./locale";
import "/@/projects/report-spreadsheet/components/custom-dialog-content/index";
const app = createApp(App);
const dictStore = useDictStoreWithOut();
app.config.globalProperties.$dict = dictStore;
app.use(KocaUI);
app.use(LcUI);
app.config.globalProperties.$http = http;
app.use(i18n);
setupStore(app);

app.mount("#app");
dictStore.initDict();
