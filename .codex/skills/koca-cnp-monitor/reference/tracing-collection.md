---
name: tracing-collection
description: 必须用于配置链路日志采集方式. 包含ELK日志采集配置和轻量化HTTP上报配置. 适用于需要将链路数据上报到AMO的场景.
---

## 采集方式

KOCA支持两种链路采集方式:
1. **日志异步采集**: 链路日志写入文件,通过ELK采集到ES
2. **HTTP实时上报**(轻量化): 直接通过REST API上报给AMO,无需ELK

## 日志异步采集配置

使用`koca-logging`做日志隔离,在`bootstrap.yml`中配置(注意不是application.yml):

```yaml
koca:
  logging:
    spaces:
      koca-tracing:
        file:
          path: /var/log/app/koca-amo/koca-trace
```

日志空间ID为`com.szkingdom.koca.monitor.tracing`,可指定该组件的日志路径。

### Filebeat采集配置

```yaml
type: log
enabled: true
paths:
  - ../koca-trace.log
fields:
  koca_app.code: test_app
  koca_env.code: TEST_ENV
  koca_service.code: test_service
  log.type: trace
fields_under_root: true
```

## 轻量化HTTP上报

适用于不希望引入ELK或链路日志不多的场景。

### 1. 引入依赖

```xml
<!-- zipkin客户端 -->
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-zipkin</artifactId>
</dependency>

<!-- koca-tracing仍然需要 -->
<dependency>
    <groupId>szkingdom.yf.koca.base</groupId>
    <artifactId>koca-tracing</artifactId>
</dependency>
```

### 2. 配置Zipkin

```yaml
spring:
  zipkin:
    enabled: true                              # 默认开启
    base-url: http://localhost:8090/amo/tracing  # AMO的地址
```

### 3. 配置应用信息

**重要**: 应用、环境代码是必填参数,未指定时链路信息将被归类到未知应用:

```yaml
koca:
  monitor:
    trace:
      app-code: UNKNOWN                        # 应用代码,必填
      env-code: UNKNOWN                        # 环境代码,必填
      service-code: ${spring.application.name} # 服务代码,默认spring.application.name
```

## 链路扩展字段

`koca-tracing`扩展了符合KOCA标准规范的链路字段:

```json
{
  "koca_app": {
    "code": "应用编码"
  },
  "koca_env": {
    "code": "环境编码"
  },
  "koca_service": {
    "code": "服务编码"
  },
  "koca_trace": {
    "tags": {
      "destination": "目标服务编码",
      "source": "源服务编码"
    },
    "localEndpoint": {
      "serviceName": "本地服务编码"
    },
    "remoteEndpoint": {
      "serviceName": "远端服务编码"
    },
    "kind": "SERVER/CLIENT"
  }
}
```

### 服务拓扑绘制

`koca_trace.tag.source`和`koca_trace.tag.destination`用于标识源服务和目标服务,服务拓扑图以此为依据绘制:
- `kind=CLIENT`时: source=当前服务code, destination=远端服务code
- `kind=SERVER`时: source=调用方服务code, destination=当前服务code

## 常用配置汇总

```yaml
koca:
  monitor:
    application:
      version: 2.1.0
    trace:
      enabled: true
      req-data-enabled: true
      req-data-url-patterns: /*
      req-content-type: application/json,application/x-www-form-urlencoded
      rep-data-enabled: true
      rep-data-url-patterns: /*
      rep-content-type: application/json
      rep-status-strategy: KOCA
      prefer-networks: 192.168.8              # localIp偏好设置
      app-code: UNKNOWN
      env-code: UNKNOWN
      service-code: ${spring.application.name}
      database:
        enabled: true
        include: CONNECTION,QUERY,FETCH
        default-name: default-datasource
        name-mapping:
          a: a-name
          b: b-name

spring:
  sleuth:
    web:
      skip-pattern: /*                         # 忽略的请求正则
      additional-skip-pattern: /*              # 额外忽略的请求
    sampler:
      probability: 1                           # 采样率0-1
```

## 原生Sleuth配置

koca-tracing兼容所有原生`spring-cloud-sleuth`配置,详见官方文档。
