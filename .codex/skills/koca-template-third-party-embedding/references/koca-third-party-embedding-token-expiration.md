---
name: koca-third-party-embedding-token-expiration
description: KOCA TEMPLATE 项目在嵌入第三方平台时，处理 token 过期并通知父窗口重新登录的方法。
---

## 编写指南

当 KOCA TEMPLATE 开发的页面被嵌入到第三方平台时，如果 token 过期，需要通知壳子平台（父窗口）重新登录。可以通过请求适配器拦截响应，检测 token 过期状态，并使用 BroadcastChannel 通知父窗口。

### 1. 在请求适配器中处理 Token 过期

**文件路径：** `${workspaceFolder}/src/settings/request.adaptor.ts`

**在响应拦截器中检测 token 过期：**

```ts
// src/settings/request.adaptor.ts
import { AxiosResponse } from 'axios';

async interceptorsResponse(response: AxiosResponse) {
  // ... 其他处理逻辑
  
  const status = response.data?.code;
  const VALIDATE_STATUS = [401, 403]; // 根据实际业务定义的状态码
  const STATUS_ALIAS = {
    SESSION_EXPIRATION: 401 // token 过期状态码
  };
  
  if (VALIDATE_STATUS.indexOf(status) !== -1) {
    if (status === STATUS_ALIAS.SESSION_EXPIRATION) {
      // 通道名可自定义，与壳子工程协商一致
      const CL = new BroadcastChannel("KFRAME_BROADCAST_CHANNEL");
      CL.postMessage({ eventCode: 'expiration' });
      
      // 其他处理逻辑，如跳转登录页、清除本地数据等
      // ...
    }
  }
  
  return response;
}
```

### 2. 通知父窗口 Token 过期

**使用 BroadcastChannel 发送过期事件：**

```ts
// 创建 BroadcastChannel，通道名与壳子工程协商一致
const CL = new BroadcastChannel("KFRAME_BROADCAST_CHANNEL");

// 发送 token 过期事件
CL.postMessage({ 
  eventCode: 'expiration' 
});
```

### 3. 完整示例

**请求适配器完整实现：**

```ts
// src/settings/request.adaptor.ts
import { AxiosResponse, AxiosRequestConfig } from 'axios';
import { IKocaOptions } from '@szkingdom.koca/template/types/config';

export default {
  /**
   * 请求拦截器
   */
  requestFormatter(config: AxiosRequestConfig, option: IKocaOptions) {
    // ... 请求处理逻辑
    return config;
  },
  
  /**
   * 响应拦截器
   */
  async interceptorsResponse(response: AxiosResponse, option: IKocaOptions) {
    const status = response.data?.code;
    
    // 定义需要验证的状态码
    const VALIDATE_STATUS = [401, 403];
    const STATUS_ALIAS = {
      SESSION_EXPIRATION: 401
    };
    
    // 检测 token 过期
    if (VALIDATE_STATUS.indexOf(status) !== -1) {
      if (status === STATUS_ALIAS.SESSION_EXPIRATION) {
        // 通知父窗口 token 过期
        const CL = new BroadcastChannel("KFRAME_BROADCAST_CHANNEL");
        CL.postMessage({ eventCode: 'expiration' });
        
        // 可选：清除本地 token
        // import { removeJWT } from "@szkingdom.koca/template/utils";
        // removeJWT();
      }
    }
    
    return response;
  }
};
```

### 4. 在 main.ts 中传入适配器

**文件路径：** `${workspaceFolder}/src/main.ts`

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
    // ... 其他初始化逻辑
  });
}

start();
```

### 5. 父窗口监听过期事件

**在第三方平台（壳子工程）中监听过期事件：**

```ts
// 第三方平台的代码示例
const CL = new BroadcastChannel("KFRAME_BROADCAST_CHANNEL");

CL.onmessage = e => {
  if (e.data.eventCode === 'expiration') {
    // token 过期，跳转到登录页或重新获取 token
    // 例如：跳转到登录页
    window.location.href = '/login';
    
    // 或者重新获取 token
    // refreshToken();
  }
};
```

### 6. 使用场景

- **Token 过期处理**：当 token 过期时，通知父窗口重新登录
- **统一认证管理**：多个嵌入页面共享同一个认证状态
- **自动刷新 Token**：通知父窗口刷新 token 后重新发送

### 7. 注意事项

- **状态码定义**：`SESSION_EXPIRATION` 的状态码需要根据实际业务定义（通常是 401）
- **通道名协商**：BroadcastChannel 的通道名必须与第三方平台协商一致
- **事件格式**：事件格式需要与第三方平台约定好，确保数据结构一致
- **错误处理**：应该添加错误处理逻辑，处理通知失败的情况
- **多次通知**：避免在短时间内多次发送过期通知，可以添加防抖逻辑

### 8. 扩展：携带更多信息

**可以在过期事件中携带更多信息：**

```ts
CL.postMessage({ 
  eventCode: 'expiration',
  data: {
    message: 'Token 已过期，请重新登录',
    timestamp: Date.now()
  }
});
```
