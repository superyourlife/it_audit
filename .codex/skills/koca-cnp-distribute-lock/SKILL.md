---
name: koca-cnp-distribute-lock
description: 必须使用于 KOCA 后端框架的分布式锁开发任务。始终 遵循分布式锁统一API的使用模式。支持多种实现方式（JDBC、Redis、Zookeeper、Hazelcast），提供主从选择器功能。适用于基于 KOCA 框架的 Spring Boot 微服务开发中需要保证分布式环境下数据一致性的场景。必须根据实际部署环境选择合适的锁实现方式 除非 有特殊需求。
---

KOCA 分布式锁提供 KOCA 后端框架的分布式锁开发指南，涵盖分布式锁基础使用、多种实现方式（JDBC、Redis、Zookeeper、Hazelcast）以及主从选择器功能，帮助开发者快速掌握 KOCA 框架的分布式锁使用模式。

### 分布式锁基础
- 如何使用分布式锁统一API（LockRegistry） → See [distributed-lock-basic](reference/distributed-lock-basic.md)
- 如何获取锁和释放锁（tryLock、unlock） → See [distributed-lock-basic](reference/distributed-lock-basic.md)

### JDBC实现
- 如何引入JDBC分布式锁依赖 → See [distributed-lock-jdbc](reference/distributed-lock-jdbc.md)
- 如何创建JDBC分布式锁表 → See [distributed-lock-jdbc](reference/distributed-lock-jdbc.md)
- 如何配置JDBC分布式锁（ttl、prefix、region） → See [distributed-lock-jdbc](reference/distributed-lock-jdbc.md)

### Redis实现
- 如何引入Redis分布式锁依赖 → See [distributed-lock-redis](reference/distributed-lock-redis.md)
- 如何配置Redis分布式锁（expireAfter） → See [distributed-lock-redis](reference/distributed-lock-redis.md)

### Zookeeper实现
- 如何引入Zookeeper分布式锁依赖 → See [distributed-lock-zookeeper](reference/distributed-lock-zookeeper.md)
- 如何配置Zookeeper分布式锁（path、connectString） → See [distributed-lock-zookeeper](reference/distributed-lock-zookeeper.md)

### Hazelcast实现
- 如何引入Hazelcast分布式锁依赖 → See [distributed-lock-hazelcast](reference/distributed-lock-hazelcast.md)
- 如何配置Hazelcast分布式锁 → See [distributed-lock-hazelcast](reference/distributed-lock-hazelcast.md)

### 主从选择器
- 如何实现LeaderHandler接口（onGranted、onRevoked） → See [leader-selector](reference/leader-selector.md)
- 如何使用Zookeeper实现主从选举 → See [leader-selector](reference/leader-selector.md)
- 如何使用Hazelcast实现主从选举 → See [leader-selector](reference/leader-selector.md)
