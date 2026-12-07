---
name: koca-http-adaptor
description: 通过适配器自定义 KOCA 的数据通讯行为，以满足非标准协议或特殊业务需求。
---

## 编写指南

当框架默认的请求/响应处理逻辑不满足需求时，可以使用请求适配器进行深度自定义。

### 1. 适配器定义
适配器通常定义在 `src/settings/request.adaptor.ts` 中。

### 2. 在 main.ts 中注册
通过 `bootstrap` 函数的 `settings.requestAdaptorOptions` 属性传入适配器。

```ts
// main.ts
import { bootstrap } from "@szkingdom.koca/template/index";
import { merge } from "lodash-es";
import adaptor from "/@/settings/request.adaptor.ts";

async function start() {
  const settings = merge({}, {
    requestAdaptorOptions: adaptor,
  });

  await bootstrap({ messages, app, settings }, async () => {
    // 启动逻辑
  });
}

start();
```

### 3. 适用场景
- 处理非标准格式的后端响应。
- 在请求发送前添加复杂的自定义签名或加密。
- 自定义错误处理逻辑，超越默认的消息提示。
- 适配第三方系统的 API 规范。
