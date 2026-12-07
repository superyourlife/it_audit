---
name: koca-cnp-websocket
description: 必须使用于 KOCA 后端框架的 WebSocket 开发任务。始终 遵循统一通道或基本常规两种使用模式。采用 SockJS 协议提高兼容性，使用 STOMP 作为子协议支持发布-订阅消息传递。适用于基于 KOCA 框架的 Spring Boot 微服务开发中需要实时双向通信的场景。必须根据业务场景选择合适的使用方式 除非 有特殊需求。
---

KOCA Websocket 提供 KOCA 后端框架的 WebSocket 开发指南，涵盖 WebSocket 基础概念、统一发送通道、基本常规方式、事件监听和移动端开发，帮助开发者快速掌握 KOCA 框架的 WebSocket 使用模式。

### WebSocket基础
- 如何理解 WebSocket 协议（全双工双向通信） → See [websocket-basic](reference/websocket-basic.md)
- 如何使用 SockJS 协议提高兼容性 → See [websocket-basic](reference/websocket-basic.md)
- 如何使用 STOMP 子协议进行发布-订阅消息传递 → See [websocket-basic](reference/websocket-basic.md)

### 统一发送通道方式
- 如何配置统一发送通道（stomp-endpoint、simple-broker） → See [websocket-unity-channel](reference/websocket-unity-channel.md)
- 如何使用 WsMessageSender 发送消息（广播、个人） → See [websocket-unity-channel](reference/websocket-unity-channel.md)
- 如何配置集群模式（cluster、redis-topic） → See [websocket-unity-channel](reference/websocket-unity-channel.md)

### 基本常规方式
- 如何配置基本常规方式（stompEndpoint、simpleBroker、destinationPrefix） → See [websocket-standard](reference/websocket-standard.md)
- 如何使用 SimpMessagingTemplate 发送消息 → See [websocket-standard](reference/websocket-standard.md)
- 如何使用 @MessageMapping 和 @SendTo 处理消息 → See [websocket-standard](reference/websocket-standard.md)

### 事件监听
- 如何监听用户连接事件（SessionConnectedEvent） → See [websocket-event-listener](reference/websocket-event-listener.md)
- 如何监听用户断开连接事件（SessionDisconnectEvent） → See [websocket-event-listener](reference/websocket-event-listener.md)
- 如何获取用户会话信息（simpSessionId） → See [websocket-event-listener](reference/websocket-event-listener.md)

### 移动端开发
- 如何在 Flutter 中使用 STOMP 客户端 → See [websocket-mobile](reference/websocket-mobile.md)
- 如何在移动端建立连接、订阅和发送消息 → See [websocket-mobile](reference/websocket-mobile.md)
