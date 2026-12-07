import { createApp } from "vue";
import KocaUI from "@szkingdom.koca/ui";
import { LcUI } from "@szkingdom.koca/lowcode-engine/ui";
import { http } from "/@/projects/report-base/http";
import App from "./app";
import i18n from "./locale";
import "@szkingdom.koca/ui/dist/index.css";
import "@szkingdom.koca/icons-vue/dist/font.css";
import "@yzfe/svgicon/lib/svgicon.css";
import "@szkingdom.koca/lowcode-engine/style.css";

const app = createApp(App);

// 添加事件监听器，接收并应用CSS变量
window.addEventListener("message", (event) => {
  if (event.data && event.data.type === "css-variables") {
    const cssVars = event.data.data;
    // 将CSS变量应用到当前文档的根元素
    Object.entries(cssVars).forEach(([prop, value]) => {
      document.documentElement.style.setProperty(prop, value as any);
    });
  }
});

app.use(KocaUI);
app.use(LcUI);
app.use(i18n);
app.config.globalProperties.$http = http as any;

app.mount("#app");
