---
name: websocket-basic
description: KOCA WebSocket 基础概念，涵盖 WebSocket 协议、SockJS 协议和 STOMP 子协议。
---

## WebSocket 基础

### WebSocket 协议

WebSocket 协议提供了通过单个 TCP 连接，在客户端和服务器之间建立全双工双向通信通道的标准化方法。

它是一种不同于 HTTP 的 TCP 协议，但设计用于在 HTTP 上工作。WebSocket 交互从 HTTP 请求开始，使用 HTTP 升级头切换到 WebSocket 协议。

### SockJS 协议

SockJS 用于解决浏览器不支持 WebSocket 或被限制使用的问题。

**工作原理**：
1. 首先尝试使用 WebSocket 建立连接
2. 如果失败，退回 HTTP 长轮询方式模拟 WebSocket 交互

**URL 结构**：
```
https://host:port/{my-app}/{my-endpoint}/{server-id}/{session-id}/{transport}
```

- `{my-app}`：项目配置的 server.context-path
- `{my-endpoint}`：WebSocket 配置的 Endpoint
- `{server-id}`：集群中路由请求使用
- `{session-id}`：关联 SockJS 会话的 HTTP 请求
- `{transport}`：传输类型（websocket、xhr 等）

### STOMP 协议

STOMP（Simple Text Orientated Messaging Protocol）是简单面向文本的消息传递协议，可在 WebSocket 之上定义消息类型、格式和内容。

**帧结构**：
```
COMMAND
header1:value1
header2:value2

Body^@
```

**主要命令**：
- `SEND`：发送消息
- `SUBSCRIBE`：订阅消息
- `MESSAGE`：服务器广播消息

**目的地约定**：
- `/topic/..`：发布-订阅（一对多）
- `/queue/`：点对点（一对一）

### 使用 STOMP 的优势

- 无需发明自定义消息传递协议和消息格式
- STOMP 客户端广泛可用
- 可使用消息代理（RabbitMQ、ActiveMQ 等）管理订阅和广播
- 应用程序逻辑可组织在多个 `@Controller` 实例中
- 可使用 Spring Security 保护消息
