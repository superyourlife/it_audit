---
name: kcbp-configuration
description: KCBP/KCXP 连接配置说明，包含服务配置、连接池配置、响应容错配置等。
---

## KCBP 配置说明

### 基本配置

```yaml
koca:
  kcbp:
    default-service-id: sys1 # 默认 service id，当请求没有指定 service 时，使用默认 service 作为数据源
    services:
      - id: sys1  # service id，自定义
        servers:
          - servername: KCBP01 # kcbp 服务名
            host: 10.202.63.14 # ip 地址，默认 localhost
            port: 21000        # 端口，默认 21000
            send-queue: req_zhang # 发送队列名
            receive-queue: ans_zhang # 接收队列名
            username: KCXP00 # 连接用户名
            password: 888888 # 连接密码
```

### 完整配置示例

```yaml
koca:
  kcbp:
    default-service-id: sys1
    services:
      - id: sys1
        load-balance: ha # 负载方式，默认 ha（轮询）；random（随机）
        # 分页参数配置（V1.4.0及以上支持）
        page-params:
          pageNum: pageOffset # 请求分页参数 pageNum 对应字段
          pageSize: size      # 请求分页参数 pageSize 对应字段
          pageMode: 1 # 分页处理模式，1: total 取第一结果集数据; 2: 取第二结果集 total 数据
          total: row_count   # 响应 total 对应实际字段
        # 响应容错配置（V1.4.0及以上支持）
        response-head:
          code: MSG_CODE # 响应 code，默认: CODE
          level: MSG_LEVEL # 响应 level，默认: LEVEL
          message: MSG_TEXT # 响应 message，默认: TEXT
          keyCase: none  # 响应 key 大小写处理，默认: lower（转小写），upper（转大写），none（不处理）
          ignoreBlank: true # 响应 key 是否忽略空格，默认 false（V1.7.0及以上支持）
        servers:
          - servername: KCBP01
            host: 10.202.63.14
            port: 21000
            send-queue: req_zhang
            receive-queue: ans_zhang
            username: KCXP00
            password: 888888
            send-timeout: 60 # 发送超时时间，单位秒，默认 60
            minIdle: 5    # 最小空闲连接数，默认 5
            maxIdle: 10   # 最大空闲连接数，默认 10
            maxTotal: 20  # 最大连接数，默认 20
            testOnBorrow: true # 心跳检验机制，默认 true 开启
            crypt: 0      # 加密方式，默认 0 不加密
            compress: 0   # 压缩方式，默认 0 不压缩

          - servername: KCBP02
            host: 10.202.63.14
            port: 21000
            send-queue: req_zhang
            receive-queue: ans_zhang
            username: KCXP00
            password: 888888

      - id: sys2
        load-balance: random
        servers:
          - host: 10.202.63.15
            port: 21000
            send-queue: req1
            receive-queue: ans1
            username: KCXP00
            password: 888888
```

### 配置项说明

#### 服务级配置

| 配置项 | 说明 |
|--------|------|
| default-service-id | 默认 service 的 id |
| load-balance | 负载策略，ha（轮询默认），random（随机） |

#### 服务器配置

| 配置项 | 说明 | 默认值 |
|--------|------|--------|
| servername | 服务名称 | - |
| host | 服务地址 | localhost |
| port | 端口号 | 21000 |
| send-queue | 发送队列 | - |
| receive-queue | 接收队列 | - |
| username | 用户名 | - |
| password | 密码 | - |
| send-timeout | 发送超时时间（秒） | 60 |
| minIdle | 最小空闲连接数 | 5 |
| maxIdle | 最大空闲连接数 | 10 |
| maxTotal | 最大连接数 | 20 |
| testOnBorrow | 心跳检验机制 | true |
| crypt | 加密方式 | 0 |
| compress | 压缩方式 | 0 |

#### 响应容错配置（response-head）

| 配置项 | 说明 | 默认值 |
|--------|------|--------|
| code | 响应 code 字段名 | CODE |
| level | 响应 level 字段名 | LEVEL |
| message | 响应 message 字段名 | TEXT |
| keyCase | key 大小写处理 | lower |
| ignoreBlank | 是否忽略空格 | false |

#### 分页配置（page-params）

| 配置项 | 说明 |
|--------|------|
| pageNum | 请求分页参数 pageNum 对应字段 |
| pageSize | 请求分页参数 pageSize 对应字段 |
| pageMode | 分页处理模式：1-取第一结果集，2-取第二结果集 |
| total | 响应 total 对应字段名 |
