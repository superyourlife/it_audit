---
name: koca-cnp-remote
description: 必须使用于 KOCA 后端框架的服务间远程调用任务。始终 使用 koca-client 或 RpcClient 进行服务间调用，支持声明式接口调用、Bex 接口调用和多协议远程调用。包含声明式 Feign 客户端、BexClient、RpcClient 等多种调用方式，支持 HTTP、KGBP、HARE、KCBP 等协议。适用于基于 KOCA 框架的 Spring Boot 微服务开发。必须遵守 KOCA 远程调用规范 除非 有特殊性能需求使用直连模式。
---

KOCA Remote 提供 KOCA 后端框架的服务间远程调用完整指南，涵盖声明式接口调用、Bex 接口调用、RpcClient 多协议调用以及特殊调用场景，帮助开发者快速掌握 KOCA 框架的统一远程调用模式。

### 声明式接口调用
- 如何使用 @ServiceClient 声明式接口进行服务间调用 → See [declarative-interface-call](reference/declarative-interface-call.md)
- 如何配置本地服务信息（无注册中心场景） → See [declarative-interface-call](reference/declarative-interface-call.md)
- 如何使用 ServiceClientBuilder 动态构建客户端 → See [declarative-interface-call](reference/declarative-interface-call.md)
- 如何指定服务实例进行调用 → See [declarative-interface-call](reference/declarative-interface-call.md)
- 如何进行广播式调用（调用所有实例） → See [declarative-interface-call](reference/declarative-interface-call.md)

### Bex 接口调用
- 如何使用 BexClient 调用本地/远程 Bex 接口 → See [bex-interface-call](reference/bex-interface-call.md)
- 如何调用多版本号的 Bex 接口 → See [bex-interface-call](reference/bex-interface-call.md)
- 如何配置 Bex 接口支持 HTTP2 协议调用 → See [bex-interface-call](reference/bex-interface-call.md)
- 如何实现 Local+Remote 兼容的接口调用 → See [bex-interface-call](reference/bex-interface-call.md)

### RpcClient 基础用法
- 如何使用 RpcClient 进行注册中心服务调用 → See [rpc-client-basics](reference/rpc-client-basics.md)
- 如何配置本地服务实例列表（无注册中心） → See [rpc-client-basics](reference/rpc-client-basics.md)
- 如何配置本地多协议实例服务 → See [rpc-client-basics](reference/rpc-client-basics.md)
- 如何指定服务实例进行调用 → See [rpc-client-basics](reference/rpc-client-basics.md)

### RpcClient 多协议调用
- 如何使用 JSTP 协议进行 TCP 直连调用 → See [rpc-client-multi-protocol](reference/rpc-client-multi-protocol.md)
- 如何使用 KGBP 协议进行 TCP 直连调用 → See [rpc-client-multi-protocol](reference/rpc-client-multi-protocol.md)
- 如何通过 HARE 通道发送消息 → See [rpc-client-multi-protocol](reference/rpc-client-multi-protocol.md)
- 如何通过 KCXP 发送 KCBP 消息 → See [rpc-client-multi-protocol](reference/rpc-client-multi-protocol.md)

### RpcClient 高级特性
- 如何添加协议头信息（KGBP/HTTP） → See [rpc-client-advanced](reference/rpc-client-advanced.md)
- 如何添加 Bex 公参到远程调用请求 → See [rpc-client-advanced](reference/rpc-client-advanced.md)
- 如何指定调用协议和业务协议类型 → See [rpc-client-advanced](reference/rpc-client-advanced.md)
- 如何自定义 API 路径、版本号和 contextPath → See [rpc-client-advanced](reference/rpc-client-advanced.md)
- 如何配置远程调用认证（koca-auth/透传/参数传递） → See [rpc-client-advanced](reference/rpc-client-advanced.md)
- 如何扩展自定义消息格式、协议选择规则和 contextPath 处理器 → See [rpc-client-advanced](reference/rpc-client-advanced.md)

### 特殊调用场景
- 如何实现本地 API 短路调用 → See [rpc-client-special-scenarios](reference/rpc-client-special-scenarios.md)
- 如何使用直连模式绕过注册中心 → See [rpc-client-special-scenarios](reference/rpc-client-special-scenarios.md)
- 如何通过 KGMS 网关代理进行调用 → See [rpc-client-special-scenarios](reference/rpc-client-special-scenarios.md)
- 如何自定义本地 API 判断逻辑 → See [rpc-client-special-scenarios](reference/rpc-client-special-scenarios.md)
