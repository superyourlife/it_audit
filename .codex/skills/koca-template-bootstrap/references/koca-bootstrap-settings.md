---
name: koca-bootstrap-settings
description: KOCA TEMPLATE bootstrap AppSettings 配置说明
---

## AppSettings 配置

AppSettings 接口定义了通过 bootstrap 函数传入的系统配置项。

### 接口定义

```typescript
export interface AppSettings {
  projectSetting?: ProjectConfig; // 系统功能配置
  apiSetting?: FrameUrlList; // 系统内置请求地址配置
  componentSetting?: object; // KOCA UI 组件库默认属性配置
  requestFormatter?: InternalConfig; // 数据类型适配
}
```

### 配置项说明

- **projectSetting**: 系统功能配置，包括菜单、顶栏、多页签、主题等配置
- **apiSetting**: 系统内置请求地址配置，用于自定义 API 接口路径
- **componentSetting**: KOCA UI 组件库默认属性配置，用于设置组件默认值
- **requestFormatter**: 数据类型适配配置，用于适配不同后端系统的数据格式

### 使用方式

通过 bootstrap 函数的 `settings` 参数传入配置：

```typescript
import { bootstrap } from "@szkingdom.koca/template/index";
import { AppSettings } from "@szkingdom.koca/template/types/config";
import { merge } from "lodash-es";

let settings: AppSettings = {} as AppSettings;

async function start() {
  const app = createApp(App);

  settings = merge(settings, {
    projectSetting: customProjectSetting,
    apiSetting: customApiSetting,
    requestFormatter: customInternalConfig,
  });

  await bootstrap({ messages, app, settings }, async () => {
    // ...
  });
}
```

### 版本说明

`settings` 参数从 V4.3.0 版本开始支持。在版本 >= 4.3.0 时，推荐使用 bootstrap 函数传入配置，而不是直接修改配置文件。

### 合并配置

使用 `lodash-es` 的 `merge` 函数可以合并多个配置项，这样可以只覆盖需要修改的部分，保留其他默认配置。
