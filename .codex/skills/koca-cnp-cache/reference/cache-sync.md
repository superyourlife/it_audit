---
name: cache-sync
description: KOCA 分布式缓存同步，涵盖缓存同步配置、消息队列同步和远程调用同步的实现方法。
---

## 分布式缓存同步

### 缓存问题场景

在使用缓存时可能面临以下问题：

1. 使用内存缓存时，一旦应用重启后，由于缓存数据丢失，缓存雪崩，给数据库造成巨大压力，导致应用堵塞
2. 使用内存缓存时，多个应用节点无法共享缓存数据
3. 使用集中式缓存，由于大量的数据通过缓存获取，导致缓存服务的数据吞吐量太大，带宽跑满

### 解决方案

**二选一**：

- 使用 BOTH 内存 + 集中式缓存进行处理
- 使用 Koca Cache 提供的 LOCAL 类型**缓存同步**机制，在内存缓存更新时才进行缓存同步，可以减少缓存服务器的吞吐量

### 缓存同步配置

Koca Cache 支持同步的缓存操作：`put`、`remove`、`clear`、`refresh`、`refreshKey`

使用 koca-mq 消息队列、koca-client 远程调用进行内存缓存同步。

```yaml
koca:
  cache:
    # local cache 同步配置
    sync:
      enabled: true # 开启同步开关，默认 false
      type: rpc # 同步方式，支持 mq、rpc；默认为 mq
      sync-caches: user1 # 参与缓存同步的缓存名称，多个以逗号隔开。只对缓存类型为 LOCAL 的缓存生效，REMOTE 和 BOTH 类型不需要进行该策略进行同步
      channel: test # MQ 自定义通道名称，同步节点配置保持一致，避免和其它通道冲突
```

### 消息队列同步

koca-mq 支持 Redis、Kafka、RabbitMQ 三种消息队列，使用者通过**引入对应的 koca-mq 包**选择缓存同步底层实现。

#### 引入消息队列依赖

```xml
<!-- Kafka -->
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-mq-kafka</artifactId>
</dependency>

<!-- RabbitMQ -->
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-mq-rabbit</artifactId>
</dependency>

<!-- Redis -->
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-mq-redis</artifactId>
</dependency>
```

::: tip
目前不引入消息队列包则无法使用缓存同步功能。
:::

#### 配置示例

```yaml
koca:
  cache:
    sync:
      enabled: true
      type: mq
      sync-caches: userCache,orderCache
      channel: cache_sync_channel
```

### 远程调用同步

使用 koca-client 直接进行远程调用，广播进行缓存同步。

#### 依赖要求

- koca-client（用于远程调用）
- spring-cloud-commons（用于服务发现）

#### 服务映射接口

基于不同缓存可能需要同步的服务不同，提供 `CacheServiceMappingProvider` 接口用于根据缓存名获取同步服务：

```java
package com.szkingdom.koca.cache.ext;

import java.util.List;

public interface CacheServiceMappingProvider {
    /**
     * 获取缓存服务映射的服务
     *
     * @param cacheName 缓存名称
     * @return 缓存服务映射的服务
     */
    List<String> listServiceByCacheName(String cacheName);
}
```

#### 实现示例

```java
package com.szkingdom.sample.provider;

import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Component;

import com.szkingdom.koca.cache.ext.CacheServiceMappingProvider;

@Component
public class CustomCacheServiceMappingProvider implements CacheServiceMappingProvider {

    @Override
    public List<String> listServiceByCacheName(String cacheName) {
        // 根据缓存名返回需要同步的服务列表
        if ("userCache".equals(cacheName)) {
            return Arrays.asList("user-service", "auth-service");
        }
        // 返回 null 使用默认本服务名
        return null;
    }
}
```

#### metadata 映射

当服务引入 koca-cloud-registry-client 依赖，则使用根据注册中心的 metadata 中注册的缓存名进行映射。

::: warning
使用 metadata 映射，要求整个系统缓存名唯一，缓存名一样代表缓存的内容就是一致的，不区分服务。
:::

当根据缓存名未获取映射服务时，则使用兜底本服务名。

#### 配置示例

```yaml
koca:
  cache:
    sync:
      enabled: true
      type: rpc
      sync-caches: userCache,orderCache
```

### 配置说明

| 配置项 | 配置说明 |
|--------|----------|
| koca.cache.sync.enabled | 缓存同步开关，默认 false |
| koca.cache.sync.type | 同步方式，支持 mq、rpc；默认为 mq |
| koca.cache.sync.sync-caches | 参与缓存同步的缓存名称，多个以逗号隔开。只对缓存类型为 LOCAL 的缓存生效 |
| koca.cache.sync.channel | 自定义通道名称，同步节点配置保持一致，避免和其它通道冲突 |
