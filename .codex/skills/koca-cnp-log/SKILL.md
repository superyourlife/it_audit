---
name: koca-cnp-log
description: 必须使用于 KOCA 后端框架的日志相关开发任务。始终 使用日志脱敏保护敏感信息，使用日志隔离实现模块间日志独立配置，使用日志轻量化客户端实现无需 ELK 的日志监控。包含 Logback 和 Log4j2 两种日志框架的配置规范、日志脱敏、日志隔离、日志采集等功能。适用于基于 KOCA 框架的 Spring Boot 微服务开发。必须遵守日志配置规范 除非 有特殊业务需求。
---

KOCA-CN Log 提供 KOCA 后端框架日志系统的完整开发指南，涵盖日志脱敏、日志隔离、日志轻量化客户端、Logback 和 Log4j2 配置规范，帮助开发者构建安全、可维护的日志系统。

### 日志脱敏
- 如何配置 Logback 日志自动脱敏敏感字段 → See [log-mask](reference/log-mask.md)
- 如何在代码中使用 MaskUtils 手动脱敏 → See [log-mask](reference/log-mask.md)

### 日志隔离
- 如何使用 koca-logging 实现模块间日志隔离 → See [log-separation](reference/log-separation.md)
- 如何为 KOCA 功能模块配置独立日志空间 → See [log-separation](reference/log-separation.md)
- 如何使用 MultiAppLoggerSpaceManager 获取隔离日志器 → See [log-separation](reference/log-separation.md)

### 日志轻量化客户端
- 如何使用 koca-log-agent 实现轻量级日志监控 → See [log-agent](reference/log-agent.md)
- 如何配置日志文件的实时查看和历史下载 → See [log-agent](reference/log-agent.md)
- 如何调用日志查询和下载 API 端点 → See [log-agent](reference/log-agent.md)

### 日志框架配置规范
- 如何配置 Logback 异步日志、日志脱敏、滚动策略 → See [logback-config](reference/logback-config.md)
- 如何配置 Log4j2 异步日志、日志脱敏、滚动策略 → See [log4j2-config](reference/log4j2-config.md)
