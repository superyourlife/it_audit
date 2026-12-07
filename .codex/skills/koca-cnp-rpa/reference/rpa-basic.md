---
name: rpa-basic
description: KOCA RPA 基础配置，涵盖依赖引入、K-RPA 服务端连接配置、长效令牌配置、异步轮询配置。
---

## RPA 基础配置

### RPA 简介

机器人流程自动化（Robotic process automation，简称 RPA）是以软件机器人及人工智能（AI）为基础的业务过程自动化科技。RPA 系统通过模仿最终用户在电脑的手动操作方式，使最终用户手动操作流程自动化。

KOCA RPA 模块提供对接**金智维 K-RPA**的功能：

- **调用流程**：调用 RPA 服务中定制好的流程
- **执行结果回调**：定时获取流程执行结果，并进行相应的回调处理
- **调用接口**：提供调用 K-RPA 服务端接口的功能

### 引入依赖

模块开始版本为 **4.0.0**：

```xml
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-rpa-client</artifactId>
</dependency>
```

### 配置说明

```yaml
koca:
  rpa:
    krpa:
      # K-RPA 服务端的长效令牌的 appName
      # 该模块中使用长效令牌向服务端验证身份
      app-name: wangsy-pc
      # 长效令牌的 appPass
      app-pass: D892B9E6C47F48D8BF9267AEAAEE56B7
      # K-RPA 服务端的地址
      host: http://10.21.6.90:9000
      # 定时获取流程执行状态并回调的时间间隔，单位/秒，默认15秒
      asyn-polling-delay-time: 100
```

### 配置项说明

| 配置项 | 说明 | 必填 |
|--------|------|------|
| `app-name` | 长效令牌的 appName，用于身份验证 | 是 |
| `app-pass` | 长效令牌的 appPass | 是 |
| `host` | K-RPA 服务端地址 | 是 |
| `asyn-polling-delay-time` | 异步轮询回调时间间隔（秒），默认 15 秒 | 否 |
