---
name: koca-bootstrap-basic
description: KOCA TEMPLATE bootstrap 函数基础使用方法
---

## Bootstrap 函数基础

bootstrap 函数是 KOCA TEMPLATE 框架的系统初始化接口函数，用于初始化框架并配置应用。

### 函数签名

```typescript
async function bootstrap(
  options: {
    messages: LocaleMessages;  // 国际化文件
    app: any; // vue 实例
    menus: [] | undefined; // 菜单，默认undefined, 当使用微前端时，子应用菜单函数
    settings: {} | AppSettings; // 配置
  },
  cb: (vue: Vue) => undefined,
)
```

### 基本使用

在 `src/main.ts` 文件中使用 bootstrap 函数：

```typescript
import App from "@szkingdom.koca/template/App.vue";
import { bootstrap } from "@szkingdom.koca/template/index";
import { setupI18n } from "@szkingdom.koca/template/locales";
import KocaUI from "@szkingdom.koca/ui";
import { createApp } from "vue";

import messages from "./locale";

async function start() {
  const app = createApp(App);

  await bootstrap({ messages, app }, async () => {
    // Multilingual configuration
    // Asynchronous case: language files may be obtained from the server side
    await setupI18n(app, messages, (locale) => {
      app.use(KocaUI, { locale });
    });

    app.mount("#app");
  });
}

start();
```

### 参数说明

- **messages**: 国际化文件，包含所有语言包
- **app**: Vue 应用实例，通过 `createApp(App)` 创建
- **menus**: 菜单数据，默认为 `undefined`。当使用微前端时，可作为子应用菜单函数
- **settings**: 系统配置对象，类型为 `AppSettings`，用于自定义系统配置

### 回调函数

bootstrap 的回调函数在框架初始化完成后执行，通常用于：
- 配置国际化（setupI18n）
- 注册组件库（KocaUI）
- 挂载应用（app.mount）

回调函数是异步的，可以等待异步操作完成后再挂载应用。
