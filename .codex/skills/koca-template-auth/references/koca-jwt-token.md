---
name: koca-jwt-token
description: KOCA TEMPLATE 项目中 JWT Token 认证的启用和自动处理机制。
---

## 编写指南

KOCA TEMPLATE 框架自带 JWT 认证功能，启用后会自动在请求头中添加 token，并在响应中自动更新 token。

### 1. 启用 JWT 认证

**配置文件路径：** `${workspaceFolder}/config/config.json`

```json
{
  "APP_CONFIG": {
    "APP_SETTINGS": {
      "JWT_TOKEN_ENABLE": true
    }
  }
}
```

### 2. 自动处理机制

启用 `JWT_TOKEN_ENABLE` 后，框架会自动处理 token 的添加和更新：

**请求时自动添加 token：**

```ts
// 请求体转换方法
function requestFormatter(config: AxiosRequestConfig, option: IKocaOptions) {
  const appStore = useAppStoreWithOut();
  
  if (appStore.getAppSettings.JWT_TOKEN_ENABLE) {
    const token = getJWT();
    if (token) {
      const Authorization = "Bearer " + (token || "");
      config.headers["Authorization"] = Authorization;
    }
  } else {
    removeJWT();
    removeSessionStorage("token");
  }
  
  return config;
}
```

**响应时自动更新 token：**

```ts
// 转换结果集的方法
function responseFormatter(response: AxiosResponse, option: IKocaOptions) {
  const appStore = useAppStoreWithOut();
  
  if (appStore.getAppSettings.JWT_TOKEN_ENABLE) {
    const token = response.headers["authorization"];
    if (token) {
      setJWT(token);
      // 兼容 v2
      setSessionStorage("token", token, false);
      setLocalStorage("token", token, false);
    }
  }
  
  return response;
}
```

### 3. JWT 工具函数

框架提供了以下 JWT 相关的工具函数：

```ts
import {
  getJWT,      // 获取 JWT token
  setJWT,      // 设置 JWT token
  removeJWT,   // 移除 JWT token
} from "@szkingdom.koca/template/utils";
```

### 4. 定制化开发

如果需要定制化开发 JWT 处理逻辑，可以通过请求适配器（adaptor）来自定义：

**文件路径：** `${workspaceFolder}/src/settings/request.adaptor.ts`

**在 main.ts 中传入适配器：**

```ts
// main.ts
import { bootstrap } from "@szkingdom.koca/template/index";
import { AppSettings } from "@szkingdom.koca/template/types/config";
import { merge } from "lodash-es";
import adaptor from "/@/settings/request.adaptor.ts";

let settings: AppSettings = {} as AppSettings;

async function start() {
  settings = merge(settings, {
    requestAdaptorOptions: adaptor,
  });
  
  await bootstrap({ messages, app, settings }, async () => {
    // ...
  });
}

start();
```

**自定义 requestFormatter：**

```ts
import { getJWT, setJWT, removeJWT } from "@szkingdom.koca/template/utils";
import { useAppStoreWithOut } from "@szkingdom.koca/template/store";

function requestFormatter(config: AxiosRequestConfig, option: IKocaOptions) {
  const appStore = useAppStoreWithOut();
  
  if (appStore.getAppSettings.JWT_TOKEN_ENABLE) {
    const token = getJWT();
    if (token) {
      // 自定义 token 格式
      config.headers["Authorization"] = `Bearer ${token}`;
    }
  }
  
  return config;
}
```

### 5. 使用场景

- **标准 JWT 认证**：后端使用 JWT token 进行身份验证时，启用 `JWT_TOKEN_ENABLE`
- **Session 认证**：默认使用 session 认证，不需要启用 JWT
- **混合认证**：某些接口使用 JWT，某些使用 session 时，可以通过适配器自定义处理逻辑

### 6. 注意事项

- **启用前提**：启用 JWT 后，后端接口需要在响应头中返回 `authorization` 字段来更新 token
- **Token 存储**：框架会根据 `permissionCacheType` 配置自动选择存储位置（localStorage 或 sessionStorage）
- **兼容性**：框架会自动兼容 v2 版本的 token 存储方式
- **SSO 集成**：使用 SSO 单点登录时，必须先启用 `JWT_TOKEN_ENABLE`
