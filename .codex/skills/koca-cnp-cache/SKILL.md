---
name: koca-cnp-cache
description: 必须使用于 KOCA 后端框架的缓存开发任务。始终 遵循缓存初始化、注解缓存、分布式缓存同步的最佳实践。支持多种缓存类型（Caffeine、Redis、Hazelcast、Ehcache、OHC），提供注解式缓存操作、Bex缓存、租户缓存等功能。适用于基于 KOCA 框架的 Spring Boot 微服务开发。必须根据业务场景选择合适的缓存类型 除非 有特殊性能需求。
---

KOCA Cache 提供 KOCA 后端框架的缓存开发指南，涵盖缓存基础配置、系统启动初始化缓存、注解缓存开发、分布式缓存同步、Bex缓存、租户缓存等核心功能，帮助开发者快速掌握 KOCA 框架的缓存使用模式。

### 缓存基础
- 如何引入缓存依赖（koca-boot-starter-cache） → See [cache-basic](reference/cache-basic.md)
- 如何选择缓存类型（LOCAL、REMOTE、LOCAL_DISTRIBUTED 等） → See [cache-basic](reference/cache-basic.md)
- 如何配置 Redis 缓存连接信息 → See [cache-basic](reference/cache-basic.md)
- 如何配置 Hazelcast 分布式缓存 → See [cache-basic](reference/cache-basic.md)

### 系统启动初始化缓存
- 如何继承 AbstractCache 实现系统启动时自动加载缓存 → See [cache-initialization](reference/cache-initialization.md)
- 如何通过 CacheManager 获取缓存对象和数据 → See [cache-initialization](reference/cache-initialization.md)
- 如何刷新缓存数据（refresh） → See [cache-initialization](reference/cache-initialization.md)

### 注解缓存开发
- 如何使用 @CachedAll 缓存所有数据（Map 返回类型） → See [cache-annotation](reference/cache-annotation.md)
- 如何使用 @Cached 缓存单项数据（支持 SpEL 表达式） → See [cache-annotation](reference/cache-annotation.md)
- 如何使用 @CachePut 创建或更新缓存项 → See [cache-annotation](reference/cache-annotation.md)
- 如何使用 @CacheRemove 移除缓存项 → See [cache-annotation](reference/cache-annotation.md)
- 如何设置缓存过期时间（expire、timeUnit） → See [cache-annotation](reference/cache-annotation.md)

### 分布式缓存同步
- 如何配置内存缓存同步（解决缓存雪崩和带宽问题） → See [cache-sync](reference/cache-sync.md)
- 如何使用消息队列同步（MQ） → See [cache-sync](reference/cache-sync.md)
- 如何使用远程调用同步（RPC） → See [cache-sync](reference/cache-sync.md)

### Bex缓存
- 如何通过 Bex 配置缓存数据 → See [cache-bex](reference/cache-bex.md)
- 如何实现 BexCacheProvider 接口自定义缓存配置 → See [cache-bex](reference/cache-bex.md)
- 如何配置缓存刷新触发（refreshBexCodes） → See [cache-bex](reference/cache-bex.md)

### 缓存管理
- 如何启用/禁用特定缓存（enabledCaches、disabledCaches） → See [cache-manager.md](reference/cache-manager.md)
- 如何实现缓存更新监听器（CacheUpdateListener） → See [cache-manager.md](reference/cache-manager.md)
- 如何获取远程缓存（getRemoteCache） → See [cache-manager.md](reference/cache-manager.md)

### 租户缓存
- 如何实现 TenantIdSupplier 接口获取租户ID → See [cache-tenant](reference/cache-tenant.md)
- 如何开启租户缓存模式（tenantEnabled） → See [cache-tenant](reference/cache-tenant.md)
- 如何初始化加载租户数据（loadTenant） → See [cache-tenant](reference/cache-tenant.md)
