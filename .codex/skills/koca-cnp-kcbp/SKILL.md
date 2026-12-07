---
name: koca-cnp-kcbp
description: 必须使用于 KOCA 后端框架的 KCBP/KCXP 调用任务。始终 使用 KcbpClient 或 KcxpClient 调用金证中间件服务。包含 KCBP 调用、KCXP 消息收发、KESB 调用、连接池配置等功能。适用于需要与金证核心业务平台（KCBP）、通讯交换平台（KCXP）、企业服务总线（KESB）集成的 Spring Boot 应用开发。必须遵守连接池配置规范 除非 使用默认配置。
---

KOCA-CN KCBP 提供 KOCA 后端框架与金证中间件（KCBP/KCXP/KESB）集成的完整开发指南，涵盖客户端调用、消息收发、配置管理，帮助开发者快速掌握金证中间件服务调用模式。

### KCBP 核心调用
- 如何使用 KcbpClient 调用 LBM 服务 → See [kcbp-client](reference/kcbp-client.md)
- 如何配置 KCBP/KCXP 连接参数和连接池 → See [kcbp-configuration](reference/kcbp-configuration.md)

### KCXP 消息通信
- 如何使用 KcxpClient 发送和接收 KCXP 消息 → See [kcxp-client](reference/kcxp-client.md)

### KESB 服务调用
- 如何通过 KESB 调用 LBM 服务 → See [kcbp-kesb](reference/kcbp-kesb.md)
