---
name: koca-cnp-mq
description: 必须使用于 KOCA 后端框架的消息队列开发任务。始终 遵循消息发送、消费确认、消息幂等的最佳实践。支持多种消息队列类型（Kafka、RabbitMQ、Redis发布订阅），提供统一的消息收发接口、分组消费、广播消费、消息防丢、消费幂等等功能。适用于基于 KOCA 框架的 Spring Boot 微服务开发。必须根据业务场景选择合适的消息队列类型 除非 有特殊性能需求。
---

KOCA MQ 提供 KOCA 后端框架的消息队列开发指南，涵盖消息队列基础配置、消息收发、分组消费、消息防丢、消费幂等等核心功能，帮助开发者快速掌握 KOCA 框架的消息队列使用模式。

### 消息队列基础
- 如何引入消息队列依赖（koca-mq-kafka、koca-mq-rabbit、koca-mq-redis） → See [mq-basic](reference/mq-basic.md)
- 如何使用通用接口 MessageSender 发送消息 → See [mq-basic](reference/mq-basic.md)
- 如何实现 MessageReceiver 接口消费消息 → See [mq-basic](reference/mq-basic.md)
- 如何配置 Kafka 连接信息 → See [mq-basic](reference/mq-basic.md)
- 如何配置 RabbitMQ 连接信息 → See [mq-basic](reference/mq-basic.md)
- 如何使用正则表达式监听多个通道 → See [mq-basic](reference/mq-basic.md)

### 消息消费模式
- 如何配置分组消费（koca.mq.group） → See [mq-consumption-mode](reference/mq-consumption-mode.md)
- 如何使用 @MqListener 注解指定消费者分组 → See [mq-consumption-mode](reference/mq-consumption-mode.md)
- 如何实现广播消费模式 → See [mq-consumption-mode](reference/mq-consumption-mode.md)
- 如何在无消息队列环境下启动项目 → See [mq-consumption-mode](reference/mq-consumption-mode.md)

### 消息防丢
- 如何开启消息防丢功能（avoid-lost.enabled） → See [mq-avoid-lost](reference/mq-avoid-lost.md)
- 如何配置消息发送记录持久化 → See [mq-avoid-lost](reference/mq-avoid-lost.md)
- 如何配置消息发送重试机制 → See [mq-avoid-lost](reference/mq-avoid-lost.md)
- 如何处理消费异常并发送到错误主题 → See [mq-avoid-lost](reference/mq-avoid-lost.md)
- 如何自定义消息ID生成器 → See [mq-avoid-lost](reference/mq-avoid-lost.md)

### 消费幂等
- 如何开启消费幂等（distinct.enabled） → See [mq-idempotent](reference/mq-idempotent.md)
- 如何选择幂等策略（memory、database、custom） → See [mq-idempotent](reference/mq-idempotent.md)
- 如何实现自定义幂等策略 → See [mq-idempotent](reference/mq-idempotent.md)
- 如何配置幂等数据定时清理 → See [mq-idempotent](reference/mq-idempotent.md)

### Kafka 高级配置
- 如何配置 Kafka 批量发送消息 → See [mq-kafka-advanced](reference/mq-kafka-advanced.md)
- 如何配置 Kafka 批量消费消息 → See [mq-kafka-advanced](reference/mq-kafka-advanced.md)
- 如何使用 @KafkaListener 监听多个 Topic → See [mq-kafka-advanced](reference/mq-kafka-advanced.md)
- 如何使用正则表达式匹配 Topic → See [mq-kafka-advanced](reference/mq-kafka-advanced.md)

### RabbitMQ 高级配置
- 如何配置 RabbitMQ 交换机和队列绑定 → See [mq-rabbit-advanced](reference/mq-rabbit-advanced.md)
- 如何选择交换机类型（Direct、Fanout、Topic、Headers） → See [mq-rabbit-advanced](reference/mq-rabbit-advanced.md)
- 如何使用 RabbitTemplate 发送消息 → See [mq-rabbit-advanced](reference/mq-rabbit-advanced.md)
- 如何使用 @RabbitListener 监听队列 → See [mq-rabbit-advanced](reference/mq-rabbit-advanced.md)
