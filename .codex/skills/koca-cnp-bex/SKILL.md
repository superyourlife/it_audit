---
name: koca-cnp-bex
description: 必须使用于 KOCA 后端框架的 Bex 引擎开发任务。始终 使用 Bex 引擎作为统一服务接入接口，支持配置化快速开发。包含 Java Bex、MyBatis Bex、存储过程 Bex、KCBP Bex 等多种实现类型，以及 Dubbo、gRPC、WebService、Swagger 等远程调用和文档生成能力。适用于基于 KOCA 框架的 Spring Boot 微服务开发。必须遵守 Bex 配置规范 除非 使用注解方式开发。
---

KOCA-CNP Bex 提供 KOCA 后端框架 Bex 业务执行引擎的完整开发指南，涵盖多种 Bex 类型、远程调用协议、配置方式和注解开发，帮助开发者快速掌握 Bex 统一服务接入模式。

### Bex 核心引擎
- 如何使用 Java Bex 开发业务接口（XML 配置和注解方式） → See [bex-java](reference/bex-java.md)
- 如何使用 MyBatis Bex 直接调用 Mapper 接口 → See [bex-mybatis](reference/bex-mybatis.md)
- 如何使用存储过程 Bex 调用数据库存储过程 → See [bex-procedure](reference/bex-procedure.md)
- 如何使用 KCBP Bex 调用 LBM 服务 → See [bex-kcbp](reference/bex-kcbp.md)
- 如何使用 KJDP Bex 调用遗留系统服务 → See [bex-kjdp](reference/bex-kjdp.md)
- 如何自定义扩展 Bex 类型 → See [bex-custom](reference/bex-custom.md)

### Bex 配置与开发
- 如何配置 Bex 全局参数（开关、扫描路径、URL 前缀） → See [bex-configuration](reference/bex-configuration.md)
- 如何配置请求参数（类型校验、默认值、参数处理器） → See [bex-request-config](reference/bex-request-config.md)
- 如何配置响应参数（字段翻译、数据脱敏、格式化） → See [bex-response-config](reference/bex-response-config.md)
- 如何使用注解方式开发 Bex（@BexClass、@BexMethod） → See [bex-annotation](reference/bex-annotation.md)
- 如何配置和使用公共参数 → See [bex-common-params](reference/bex-common-params.md)
- 如何使用多 Bex 聚合调用（并行/串行） → See [bex-multi-call](reference/bex-multi-call.md)
- 如何使用 Java 代码调用 Bex 接口（本地/远程） → See [bex-java-client](reference/bex-java-client.md)

### Bex 远程调用
- 如何使用 Dubbo 远程调用 Bex 服务 → See [bex-dubbo](reference/bex-dubbo.md)
- 如何使用 gRPC 远程调用 Bex 服务 → See [bex-grpc](reference/bex-grpc.md)
- 如何使用 WebService 调用 Bex 服务 → See [bex-webservice](reference/bex-webservice.md)

### Bex 文档生成
- 如何生成 Swagger 在线接口文档 → See [bex-swagger](reference/bex-swagger.md)
