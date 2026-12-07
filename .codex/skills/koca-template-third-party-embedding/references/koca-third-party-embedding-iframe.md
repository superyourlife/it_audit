---
name: koca-third-party-embedding-iframe
description: KOCA TEMPLATE 项目通过 iframe 形式嵌入到第三方平台的实现方式。
---

## 编写指南

将基于 KOCA TEMPLATE 开发的页面嵌入到第三方平台，主要通过 iframe 形式嵌套。需要配置 JWT token 认证、使用 BroadcastChannel 进行通信，并配置全屏显示。

### 1. 启用 JWT Token 认证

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

启用 `JWT_TOKEN_ENABLE` 后，框架会自动在请求头中添加 token，并在响应中自动更新 token。

### 2. 使用 BroadcastChannel 获取 Token

当页面被嵌入第三方平台时，token 数据需要通过特定的接口获取或通过 BroadcastChannel 从父窗口获取。

**在 main.ts 中设置 BroadcastChannel 监听：**

```ts
// main.ts
// 通道名可自定义，与壳子工程协商一致
const CL = new BroadcastChannel("KFRAME_BROADCAST_CHANNEL");
let token = "";

CL.onmessage = e => {
  if (e.data.eventCode === 'userinfo') {
    token = e.data.data.token;
    // 获取到 token 后设置
    setToken(token);
  }
};
```

**注意事项：**
- 通道名需要与第三方平台（壳子工程）协商一致
- token 数据默认应从登录后的接口获取，当被嵌入第三方平台时，根据实际情况而定

### 3. 设置 Token

**导入工具函数：**

```ts
// main.ts
import { setToken } from "@szkingdom.koca/template/utils";

const token = 'xxxx';
setToken(token);
```

### 4. Token 过期处理

当 token 过期后，需要通知壳子平台重新登录。

**在请求适配器中处理 token 过期：**

```ts
// src/settings/request.adaptor.ts
async interceptorsResponse(response: AxiosResponse) {
  // ... 其他处理逻辑
  
  const status = response.data?.code;
  const VALIDATE_STATUS = [401, 403]; // 根据实际业务定义
  const STATUS_ALIAS = {
    SESSION_EXPIRATION: 401
  };
  
  if (VALIDATE_STATUS.indexOf(status) !== -1) {
    if (status === STATUS_ALIAS.SESSION_EXPIRATION) {
      // 通道名可自定义，与壳子工程协商一致
      const CL = new BroadcastChannel("KFRAME_BROADCAST_CHANNEL");
      CL.postMessage({ eventCode: 'expiration' });
      
      // 其他处理逻辑...
    }
  }
  
  return response;
}
```

### 5. 配置全屏显示

开启内容全屏功能后，打包后的页面将不包含顶栏、菜单、多页签。

**在 projectSetting 中配置：**

```ts
// src/settings/projectSetting.ts
export default {
  // 是否隐藏菜单，顶栏，多页签，常用作嵌入到第三方系统
  fullContent: false,
  
  // 或者配置顶栏不显示
  headerSetting: {
    show: false
  }
};
```

**通过路由 meta 配置单个页面全屏：**

```ts
{
  path: '/admin-basic/views/user/UserInfoManager/PwdReset',
  meta: {
    layout: 'fullcontent'
  }
}
```

菜单链接中也可以配置 `metalayout=fullcontent` 来设置页面全屏。

### 6. 使用场景

- **第三方平台嵌入**：将 KOCA TEMPLATE 开发的页面嵌入到其他系统中
- **统一门户集成**：将多个模块嵌入到统一登记平台等门户系统
- **跨系统集成**：需要与第三方系统进行 token 通信的场景

### 7. 注意事项

- **通道名协商**：BroadcastChannel 的通道名必须与第三方平台协商一致
- **Token 来源**：token 的获取方式需要根据实际业务场景确定
- **全屏配置**：`fullContent` 为 `true` 时会隐藏所有系统框架元素，适合完全嵌入的场景
- **顶栏配置**：如果只需要隐藏顶栏，可以使用 `headerSetting.show: false`
- **路由全屏**：单个页面可以通过 `meta.layout: 'fullcontent'` 配置全屏显示
