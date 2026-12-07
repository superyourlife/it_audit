---
name: koca-internal-config-update
description: KOCA TEMPLATE 项目中如何通过 bootstrap 函数修改数据类型适配（requestFormatter）的方法。
---

## 编写指南

在 KOCA TEMPLATE 版本 >= 4.3.0 时，可以通过 `bootstrap` 函数传入参数自定义修改 `requestFormatter`（数据类型适配）。

### 1. 修改方法

初始化函数 `bootstrap` 传入参数自定义修改 `requestFormatter`：

```ts
// main.ts
import { bootstrap } from "@szkingdom.koca/template/index";
import { AppSettings } from "@szkingdom.koca/template/types/config";
import { merge } from "lodash-es";
import customInternalConfig from "/@/settings/internalConfig";

let settings: AppSettings = {} as AppSettings;
async function start() {
  // ...

  settings = merge(settings, {
    requestFormatter: customInternalConfig,
  });
  await bootstrap({ messages, app, settings }, async () => {
    // ...
  });
  // ...
}

start();
```

### 2. 作用说明

`requestFormatter` 用于数据类型适配，可以自定义请求和响应的数据格式化逻辑。当后端返回的数据格式与框架期望的格式不一致时，可以通过 `requestFormatter` 进行适配。

### 3. 使用场景

- **数据格式适配**: 当后端返回的数据格式与框架期望的格式不一致时
- **请求参数格式化**: 自定义请求参数的格式化逻辑
- **响应数据格式化**: 自定义响应数据的格式化逻辑
- **多后端系统支持**: 适配不同后端系统的数据格式

### 4. 注意事项

- 版本 >= 4.3.0 时，需要通过 `bootstrap` 函数传入自定义配置
- 使用 `merge` 函数可以合并配置，只覆盖需要修改的配置项
- `requestFormatter` 的类型为 `InternalConfig`，需要按照框架的类型定义进行配置
