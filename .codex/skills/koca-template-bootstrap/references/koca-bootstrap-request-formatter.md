---
name: koca-bootstrap-request-formatter
description: KOCA TEMPLATE bootstrap 数据类型适配配置
---

## 数据类型适配

通过 bootstrap 函数传入 `requestFormatter` 可以自定义数据类型适配配置。

### 使用方法

```typescript
// main.ts
import { bootstrap } from "@szkingdom.koca/template/index";
import { AppSettings } from "@szkingdom.koca/template/types/config";
import { merge } from "lodash-es";
import customInternalConfig from "/@/settings/internalConfig";

let settings: AppSettings = {} as AppSettings;
async function start() {
  const app = createApp(App);

  settings = merge(settings, {
    requestFormatter: customInternalConfig,
  });
  await bootstrap({ messages, app, settings }, async () => {
    // ...
  });
}

start();
```

### 作用说明

`requestFormatter` 用于数据类型适配，当后端系统的数据格式与框架默认格式不一致时，可以通过此配置进行适配。

### 使用场景

- 后端返回的数据结构与框架期望的结构不同
- 需要统一处理不同后端系统的数据格式
- 需要转换数据类型或字段名称

### 版本说明

从 V4.3.0 版本开始，需要通过 bootstrap 函数传入 `requestFormatter` 配置。
