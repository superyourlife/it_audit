---
name: koca-bootstrap-adaptor
description: KOCA TEMPLATE bootstrap 适配器配置
---

## 适配器配置

通过 bootstrap 函数传入 `requestAdaptorOptions` 可以自定义数据通讯适配器。

### 使用方法

版本 >= 4.7.0 时，适配器修改须通过 `main.ts` 文件的 `bootstrap` 函数传入：

```typescript
// main.ts
import { bootstrap } from "@szkingdom.koca/template/index";
import { AppSettings } from "@szkingdom.koca/template/types/config";
import { merge } from "lodash-es";
import adaptor from "/@/settings/request.adaptor.ts";

let settings: AppSettings = {} as AppSettings;
async function start() {
  const app = createApp(App);

  settings = merge(settings, {
    requestAdaptorOptions: adaptor,
  });
  await bootstrap({ messages, app, settings }, async () => {
    // ...
  });
}

start();
```

### 作用说明

适配器用于自定义数据通讯格式。如果框架默认提供的数据通讯不满足项目需求时，可以通过适配器来自定义。

### 版本说明

- **版本 < 4.7.0**: 修改 `src/settings/request.adaptor.ts` 文件
- **版本 >= 4.7.0**: 需要通过 bootstrap 函数传入 `requestAdaptorOptions`

### 使用场景

- 需要自定义请求和响应的数据格式
- 需要统一处理不同后端系统的通讯协议
- 需要添加自定义的请求/响应拦截逻辑
