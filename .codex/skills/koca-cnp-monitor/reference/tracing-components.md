---
name: tracing-components
description: 必须用于配置消息队列/Redis/数据库/ES的链路追踪. 包含各组件的启用/禁用配置、数据库链路详细配置. 适用于需要追踪中间件调用的场景.
---

## 消息队列链路

`koca-mq`扩展自`spring-messaging`,天然支持消息队列链路跟踪。

### 启用/禁用

```yaml
spring:
  sleuth:
    messaging:
      enabled: false          # 禁用所有消息队列链路
      rabbit:
        enabled: false        # 禁用RabbitMQ链路
```

## Redis链路

`koca-mq`和原生spring-redis都默认支持链路跟踪。

### 启用/禁用

```yaml
spring:
  sleuth:
    redis:
      enabled: false          # 禁用Redis链路
```

## 数据库链路

基于[datasource-proxy](https://github.com/ttddyy/datasource-proxy)实现,数据库无关。

### 配置

```yaml
koca:
  monitor:
    trace:
      database:
        enabled: true                           # 是否开启数据库链路跟踪
        include: CONNECTION,QUERY,FETCH         # 记录链路信息的阶段
        default-name: default-datasource        # 数据库SPAN默认名称
        name-mapping:                           # 多数据源时指定不同span名称
          a: a-name                             # key-beanName, value-span name
          b: b-name
```

### include阶段说明

| 阶段 | 说明 |
|-----|------|
| `CONNECTION` | 获取连接 |
| `QUERY` | 执行SQL |
| `FETCH` | 遍历结果 |

### 启用/禁用

```yaml
koca:
  monitor:
    trace:
      database:
        enabled: false          # 禁用数据库链路
```

## ElasticSearch链路

KOCA自己实现的ES客户端,使用HTTP REST请求访问ES服务端,通过手动埋点实现。

### 配置

```yaml
koca:
  monitor:
    trace:
      elastic-search:
        enabled: true                 # 是否开启ES链路跟踪,默认开启
        default-name: default-es-client  # ES链路span名称
```

### 启用/禁用

```yaml
koca:
  monitor:
    trace:
      elastic-search:
        enabled: false          # 禁用ES链路
```

## 禁用所有koca扩展

如果想使用sleuth但不希望引入koca相关支持:

```yaml
koca:
  monitor:
    trace:
      enabled: false            # 禁用koca扩展,表现与原生spring-cloud-sleuth一致
```

或直接删除`koca-cloud-tracing`依赖并单独引入`spring-cloud-sleuth`。
