---
name: koca-bootstrap
description: KOCA TEMPLATE 项目中 bootstrap 初始化函数的使用方法和参数说明。
---

## 编写指南

`bootstrap` 函数为系统初始化接口函数，用于初始化 KOCA TEMPLATE 框架。通过 `settings` 参数可以修改系统默认配置数据。

### 1. 函数签名

```ts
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

### 2. AppSettings 接口定义

```ts
export interface AppSettings {
  projectSetting?: ProjectConfig; // 系统功能配置
  apiSetting?: FrameUrlList; // 系统内置请求地址配置
  componentSetting?: object; // KOCA UI 组件库默认属性配置
  requestFormatter?: InternalConfig; // 数据类型适配
}
```

### 3. 基本使用方式

文件路径：`src/main.ts`

```ts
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

### 4. 使用 settings 参数自定义配置

**版本 >= 4.3.0：**

`settings` 参数用于修改系统默认配置数据，可以传入以下配置：

- `projectSetting`: 系统功能配置
- `apiSetting`: 系统内置请求地址配置
- `componentSetting`: KOCA UI 组件库默认属性配置
- `requestFormatter`: 数据类型适配

**示例：**

```ts
import { bootstrap } from "@szkingdom.koca/template/index";
import { AppSettings } from "@szkingdom.koca/template/types/config";
import { merge } from "lodash-es";
import customProjectSetting from "/@/settings/projectSetting";
import customApiSetting from "/@/settings/apiSetting";

let settings: AppSettings = {} as AppSettings;

async function start() {
  const app = createApp(App);

  settings = merge(settings, {
    projectSetting: customProjectSetting,
    apiSetting: customApiSetting,
  });

  await bootstrap({ messages, app, settings }, async () => {
    await setupI18n(app, messages, (locale) => {
      app.use(KocaUI, { locale });
    });

    app.mount("#app");
  });
}

start();
```

### 5. 参数说明

- **messages**: 国际化文件，用于配置多语言支持
- **app**: Vue 应用实例
- **menus**: 菜单配置，默认 `undefined`，当使用微前端时，用于子应用菜单函数
- **settings**: 系统配置对象，可以包含 `projectSetting`、`apiSetting`、`componentSetting`、`requestFormatter` 等配置
- **cb**: 回调函数，在框架初始化完成后执行，接收 Vue 实例作为参数

### 6. 使用场景

- **框架初始化**: 在应用启动时初始化 KOCA TEMPLATE 框架
- **自定义配置**: 通过 `settings` 参数自定义系统配置
- **微前端支持**: 通过 `menus` 参数配置子应用菜单
- **国际化配置**: 通过 `messages` 参数配置多语言支持

### 7. 注意事项

- `bootstrap` 函数是异步函数，需要使用 `await` 等待初始化完成
- 版本 >= 4.3.0 时，可以通过 `settings` 参数自定义配置
- 使用 `merge` 函数可以合并配置，只覆盖需要修改的配置项
- 回调函数中可以进行国际化配置、组件库注册等操作
