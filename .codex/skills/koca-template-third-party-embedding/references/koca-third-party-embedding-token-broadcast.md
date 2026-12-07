---
name: koca-third-party-embedding-token-broadcast
description: KOCA TEMPLATE 项目在嵌入第三方平台时，使用 BroadcastChannel API 从父窗口获取 token 的方法。
---

## 编写指南

当 KOCA TEMPLATE 开发的页面被嵌入到第三方平台时，token 数据需要通过特定的方式获取。推荐使用 BroadcastChannel API 从父窗口（壳子工程）获取 token。

### 1. BroadcastChannel 简介

BroadcastChannel API 允许同源的不同窗口、标签页、iframe 或 Web Worker 之间进行通信。在嵌入场景中，可以使用它实现父窗口和嵌入页面之间的 token 传递。

### 2. 设置 BroadcastChannel 监听

**在 main.ts 中创建 BroadcastChannel 并监听消息：**

```ts
// main.ts
// 通道名可自定义，与壳子工程协商一致
const CL = new BroadcastChannel("KFRAME_BROADCAST_CHANNEL");
let token = "";

CL.onmessage = e => {
  if (e.data.eventCode === 'userinfo') {
    token = e.data.data.token;
    // 获取到 token 后设置
    import { setToken } from "@szkingdom.koca/template/utils";
    setToken(token);
  }
};
```

### 3. 通道名协商

**重要：** 通道名必须与第三方平台（壳子工程）协商一致。

```ts
// 示例：通道名可以自定义
const CHANNEL_NAME = "KFRAME_BROADCAST_CHANNEL"; // 需要与第三方平台协商
const CL = new BroadcastChannel(CHANNEL_NAME);
```

### 4. 消息格式

**接收消息格式：**

```ts
CL.onmessage = e => {
  // e.data 格式示例
  // {
  //   eventCode: 'userinfo',
  //   data: {
  //     token: 'xxxxx'
  //   }
  // }
  
  if (e.data.eventCode === 'userinfo') {
    const token = e.data.data.token;
    // 处理 token
  }
};
```

### 5. 完整示例

**在 main.ts 中的完整实现：**

```ts
// main.ts
import { bootstrap } from "@szkingdom.koca/template/index";
import { setToken } from "@szkingdom.koca/template/utils";

// 创建 BroadcastChannel，通道名与壳子工程协商一致
const CL = new BroadcastChannel("KFRAME_BROADCAST_CHANNEL");
let token = "";

CL.onmessage = e => {
  if (e.data.eventCode === 'userinfo') {
    token = e.data.data.token;
    // 设置 token
    setToken(token);
  }
};

// 启动应用
async function start() {
  await bootstrap({ messages, app, settings }, async () => {
    // ... 其他初始化逻辑
  });
}

start();
```

### 6. 使用场景

- **第三方平台嵌入**：页面被嵌入到其他系统时，从父窗口获取 token
- **统一认证**：多个系统共享同一个认证 token
- **跨窗口通信**：需要与父窗口进行数据通信的场景

### 7. 注意事项

- **同源限制**：BroadcastChannel 只能在同源的页面之间使用
- **通道名协商**：通道名必须与第三方平台协商一致，避免冲突
- **消息格式**：消息格式需要与第三方平台约定好，确保数据结构一致
- **Token 验证**：获取到 token 后，应该验证 token 的有效性
- **错误处理**：应该添加错误处理逻辑，处理获取 token 失败的情况

### 8. 浏览器兼容性

BroadcastChannel API 支持现代浏览器，包括：
- Chrome 54+
- Firefox 38+
- Safari 15.4+
- Edge 79+

对于不支持 BroadcastChannel 的浏览器，可以考虑使用 `postMessage` API 作为替代方案。
