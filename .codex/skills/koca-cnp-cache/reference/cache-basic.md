---
name: cache-basic
description: KOCA 缓存基础配置，涵盖依赖引入、缓存类型选择、Redis 配置和 Hazelcast 分布式缓存配置。
---

## 缓存基础

### Koca Cache 特性

- 支持无缝切换缓存，通过配置选择使用内存缓存或 Redis 缓存
- 支持注解进行缓存数据，对业务代码零入侵
- 提供分布式缓存场景性能解决方案

### 引入依赖

#### 核心依赖

```xml
<dependency>
    <groupId>com.szkingdom.koca.boot</groupId>
    <artifactId>koca-boot-starter-cache</artifactId>
</dependency>
```

::: tip
koca-cache 中仅有 Caffeine（cacheType=LOCAL）依赖，若需要使用其他类型缓存，需自行按照需要添加对应 mvn 坐标。
:::

#### Redis 远程缓存依赖

```xml
<!-- cacheType=REMOTE 远程缓存 -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-redis</artifactId>
    <exclusions>
        <exclusion>
            <groupId>io.lettuce</groupId>
            <artifactId>lettuce-core</artifactId>
        </exclusion>
    </exclusions>
</dependency>
<dependency>
    <groupId>redis.clients</groupId>
    <artifactId>jedis</artifactId>
</dependency>
```

#### Hazelcast 分布式缓存依赖

```xml
<!-- cacheType=LOCAL_DISTRIBUTED 内存缓存、分布式集群 -->
<dependency>
    <groupId>com.hazelcast</groupId>
    <artifactId>hazelcast</artifactId>
</dependency>
```

#### Ehcache 磁盘缓存依赖

```xml
<!-- cacheType=LOCAL_DISK 磁盘缓存 -->
<dependency>
    <groupId>org.ehcache</groupId>
    <artifactId>ehcache</artifactId>
</dependency>
```

#### OHC 堆外缓存依赖

```xml
<!-- cacheType=LOCAL_OFFHEAP 堆外缓存 -->
<dependency>
    <groupId>org.caffinitas.ohc</groupId>
    <artifactId>ohc-core</artifactId>
</dependency>
```

### 缓存类型说明

| CacheType | 说明 | 底层实现 |
|-----------|------|----------|
| LOCAL | 内存缓存 | Caffeine |
| REMOTE | 远程缓存 | Redis |
| LOCAL_DISTRIBUTED | 分布式内存缓存 | Hazelcast |
| LOCAL_DISK | 磁盘缓存 | Ehcache3 |
| LOCAL_OFFHEAP | 堆外缓存 | OHC |
| BOTH | 多级缓存 | 内存 + 集中式缓存 |

### Redis 配置

在 application.yml 或 resources/config 目录下增加 redis.yml：

```yaml
spring:
  redis:
    host: 10.202.63.27
    port: 6379
    password:
    timeout: 5000
    jedis:
      pool:
        # 最小空闲连接数
        minIdle: 5
        # 最大空闲连接数
        maxIdle: 10
        # 最大连接数
        maxTotal: 10
    # Sentinel 模式配置
    # sentinel:
      # master: mymaster
      # nodes: 10.202.63.27:6379,10.202.63.27:6380,10.202.63.27:6381
    # Cluster 模式配置
    # cluster:
      # nodes: 10.202.63.27:6379,10.202.63.27:6380,10.202.63.27:6381
      # maxRedirects: 5
```

### Hazelcast 配置

配置分布式缓存时在 resources 目录下增加 Hazelcast.yaml：

```yaml
hazelcast:
  cluster-name: prod # 集群名字
  network:
    join: # hazelcast 提供多种分布式集群组建的方式
      multicast: # 广播模式，使用该模式节点启动时会向同一个网络下其他节点广播来自动加入集群
        enabled: false
        multicast-group: 224.2.2.3 # 当在同一网络下需要组建多个不同的集群时配置该项来区分
        multicast-port: 54327
      tcp-ip: # tcp-ip 模式，在启动时向配置的 member 发送请求来加入
        enabled: false
        interface: 127.0.0.1
        required-member: 10.0.0.1
        member-list:
          - 10.0.0.2
          - 10.0.0.3
```

Hazelcast 参考资料：
- [hazelcast 全量配置参考](https://github.com/hazelcast/hazelcast/blob/master/hazelcast/src/main/resources/hazelcast-full-example.yaml)
- [hazelcast IMDG 文档](https://docs.hazelcast.com/imdg/4.2/)
