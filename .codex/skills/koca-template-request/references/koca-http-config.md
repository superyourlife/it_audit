---
name: koca-http-config
description: 配置 KOCA 项目的全局请求行为，包括 API 前缀、全局超时和系统接口地址。
---

## 编写指南

KOCA 项目支持通过配置文件和初始化代码进行全局请求设置。

### 1. 全局配置 (config.json)
位于 `config/config.json`，用于配置基础地址和模块前缀。

```json
{
  "APP_CONFIG": {
    "ENABLE_BASE_URL": true,
    "BASE_URL": "/api/",
    "TIMEOUT": 5000
  },
  "MODULE_API_PREFIX": {
    "AUTH_URL_PREFIX": "auth/",
    "USER_URL_PREFIX": "admin/"
  }
}
```

### 2. 系统接口地址配置 (apiSetting)
如果需要修改系统内置的接口地址（如菜单查询），可以通过 `bootstrap` 传入自定义配置。

**步骤 1: 创建 `apiSetting.ts`**
```ts
import type { FrameUrlList } from "@szkingdom.koca/template/types/config";

export default <FrameUrlList>{
  queryMenu: "custom-menu/query", // 修改默认的菜单查询地址
  queryProfiles: "" // 设为空字符串则不发送该默认配置请求
};
```

**步骤 2: 在 `main.ts` 中引入**
```ts
import { bootstrap } from "@szkingdom.koca/template/index";
import { merge } from "lodash-es";
import customApiSetting from "/@/settings/apiSetting";

async function start() {
  const settings = merge({}, {
    apiSetting: customApiSetting,
  });
  
  await bootstrap({ messages, app, settings }, async () => {
    // 初始化后的回调
  });
}
```

### 3. 配置优先级
单个接口配置 (`options.timeout`) > 后端配置 (`front/profiles`) > 前端全局配置 (`config.json`)。
