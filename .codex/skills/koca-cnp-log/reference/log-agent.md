---
name: log-agent
description: 日志轻量化客户端。基于 spring-boot-actuator 扩展，提供日志文件实时查看、滚动浏览、历史下载等功能，无需依赖 ELK 组件。
---

## 日志轻量化客户端

`koca-log-agent` 基于 `spring-boot-actuator` 扩展，提供轻量级日志监控能力，支持日志实时查看、滚动浏览、历史下载，无需依赖 ELK 等外部组件。

### 依赖配置

```xml
<dependency>
    <groupId>com.szkingdom.koca.boot</groupId>
    <artifactId>koca-boot-starter-actuator</artifactId>
    <version>${koca.version}</version>
</dependency>
```

### 配置说明

```yaml
management:
  endpoint:
    koca:
      enabled: true                    # 暴露 koca 端点，优先级高于 log-agent.enable
  endpoints:
    web:
      exposure:
        include: koca, logfile         # 打开暴露端点

koca:
  monitor:
    log-agent:
      enable: true                     # 启用 log-agent
      step-length: 51200               # 增量读取大小(bytes)，默认 50KB
      init-length: 307200              # 首次读取大小(bytes)，默认 300KB

      # 实时查看日志列表
      logs:
        - name: Log_Info               # 对外显示名称
          file-path: /var/log/myapp    # 日志文件路径
          file-name: info.log          # 日志文件名
        - file-path: /var/log/myapp    # 不指定 name 时使用 file-name
          file-name: warn.log
        - name: Log_Error              # 支持文件通配符(Ant Pattern)
          file-pattern: /var/log/**/error.*

      # 历史日志下载列表
      history-logs:
        - file-pattern: /var/log/**/*
        - name: Log_Info
          file-path: /var/log/myapp
          file-name: info.log
```

### 简化配置

如果使用 actuator 的 `logfile` 端点，可简化配置：

```yaml
management:
  endpoint:
    logfile:
      enabled: true
    koca:
      enabled: true

# 日志文件配置
logging:
  file:
    name: /var/log/myapp/info.log
```

log-agent 会自动将该文件同时加入实时文件列表和历史文件列表。

**注意事项：**

- `logging.file.path` 和 `logging.file.name` 只能存在一个
- `logging.file.name` 优先级高于 `logging.file.path`
- `logging.file.path` 默认日志文件名为 `spring.log`
- 运行时需提前创建日志目录并开启读写权限

### API 端点

所有端点返回值满足 KOCA Result 规范：

```json
{
  "code": "0",      // 非0表示失败
  "msg": "操作成功",
  "data": {}
}
```

#### 查询日志文件列表

**GET** `/actuator/koca/logList`

查询所有可在线实时浏览的日志列表。

**Response：**

```json
{
  "code": "0",
  "msg": "操作成功",
  "data": [
    {
      "id": "sdfiosfngkldg",    // 日志文件 UID
      "name": "info.log"        // 日志文件名称
    },
    {
      "id": "sdfiosfsdfssdfsngkldg",
      "name": "error.log"
    }
  ]
}
```

#### 查询日志内容

**POST** `/actuator/koca/logfile`

增量查询指定日志文件内容。

**Request：**

```json
{
  "fileId": "sdfsdfsdfsdfs",    // 日志文件 UID
  "start": 123,                 // 起始字节（可选）
  "end": 223                    // 终止字节（可选）
}
```

| 参数 | 必填 | 说明 |
|------|------|------|
| fileId | 是 | 日志文件 UID |
| start | 否 | 开始读取位置(Bytes) |
| end | 否 | 读取截止位置(Bytes) |

**Response：**

```json
{
  "code": "0",
  "msg": "操作成功",
  "data": {
    "start": 123,               // 修正后的真实开始位置
    "end": 223,                 // 修正后的真实终止位置
    "total": 12345,             // 文件大小(Bytes)
    "content": "[2021-04-22 13:52:13.913] INFO - ..."
  }
}
```

#### 查询历史日志列表

**GET** `/actuator/koca/logHistoryList`

查询所有支持下载的日志文件列表。

**Response：**

```json
{
  "code": "0",
  "msg": "操作成功",
  "data": [
    {
      "id": "sdfiosfngkldg",
      "name": "info.log"
    }
  ]
}
```

#### 下载日志文件

**POST** `/actuator/koca/downloadLog`

下载指定的日志文件。

**Request：** `form-data` 格式，参数 `fileId`

**Response：** 文件流 (`application/octet-stream`)

### 日志查询逻辑

1. **首次加载**：调用 `koca/logfile`，仅传 `fileId`，返回文件末尾 300KB 日志
2. **向前滚动**：传 `start` 参数（上次返回的 `end` 值），向后读取新日志
3. **向后滚动**：传 `end` 参数（上次返回的 `start` 值），向前读取历史日志

**中文字符处理：** 返回内容会自动处理 UTF-8 中文字符截取不完整问题，删除首尾不完整的行。

### 使用场景

| 场景 | 适用性 |
|------|--------|
| 小型系统无需 ELK | 推荐 |
| AMO 系统日志监控 | 支持 |
| 开发环境日志调试 | 支持 |
| 历史日志下载分析 | 支持 |
