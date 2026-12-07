---
name: micro-frontend-sub-app-integration
description: KOCA TEMPLATE 子应用接入方法，包括版本检查、运行地址配置和代码改造
---

## 子应用接入步骤

### 1. 检查依赖版本

确保 `@szkingdom.koca/template` 版本不低于 6.0.0（低于此版本需升级）

### 2. 调整子应用运行地址

保证子应用的启动 ip 和端口与主应用中关于子应用配置信息的文件保持一致。

**示例**：子应用 `admin-jobschedule` 在主应用的 `micro.wujie.json` 配置：

```javascript
{
  "name": "admin-jobschedule",
  "entries": {
    "dev": "//localhost:7009/",
    "prod": "http://10.233.34.5:8001/admin-jobschedule/"
  },
  "prefixPath": "#/admin-jobschedule",
  "alive": true
}
```

**开发调试时**，在子应用 `.env` 文件同步端口：

```javascript
VITE_PORT = 7009;
```

**生产部署时**，在 nginx 配置中子应用部署端口和路径也应和主应用中关于子应用信息配置保持一致。

### 3. 相关代码改造

#### 是否微前端子系统标识

```javascript
if (window.__POWERED_BY_KOCA_MICRO__) {
  // 子应用逻辑
}
```

#### 会话过期发送消息

在请求适配器中添加会话过期发送消息：

```javascript
/**
 * 会话过期发送消息
 */
export const sessionExpiration = (data) => {
  const msg = {
    topic: "sessionExpiration",
    uid: "",
    from: "koca",
    body: data,
  };
  window.parent.postMessage(msg, "*");
};

// 在请求拦截器中使用
if (status === STATUS_ALIAS.SESSION_EXPIRATION) {
  sessionExpiration(data);
}
```

#### 路由跳转阻止，发送路由跳转消息

```javascript
import { router } from "@szkingdom.koca/template/router";

/**
 * 路由跳转消息发送
 */
const routerPush = (data) => {
  const msg = {
    topic: "routerPush",
    uid: "",
    from: "koca",
    body: data,
  };
  window.parent.postMessage(msg, "*");
};

// iframe模式下
if (window?.__POWERED_BY_KOCA_MICRO__) {
  routerPush({
    path,
    query,
  });
} else {
  router.push({
    path,
    query,
  });
}
```

### 4. 启动子应用

```bash
// 开发调试
pnpm serve

// 编译部署
pnpm build
```
