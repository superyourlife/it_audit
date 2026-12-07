---
name: metrics-datasource
description: 必须用于监控数据库连接池状态. 包含连接池指标定义、支持的连接池类型(Hikari/Druid). 适用于需要排查数据库连接问题的场景.
---

## 连接池指标

`koca-metrics`定义了统一的连接池指标,支持Hikari和Druid两种数据库连接池:

| 指标名称 | 类型 | 说明 |
|---------|------|------|
| `database_connections_max` | Gauge | 连接池最大连接数 |
| `database_connections_min` | Gauge | 连接池最少连接数 |
| `database_connections_usage` | Timer | 连接使用次数、时间、最长时间(get connection到return connection) |
| `database_connections_timeout` | Counter | 获取连接超时数量 |
| `database_connections_acquire` | Timer | 获取连接次数、时间、最长时间(get connection耗时) |
| `database_connections_idle` | Gauge | 连接池空闲连接数 |
| `database_connections_pending` | Gauge | 正在等待连接池返回连接的线程数(队列长度) |
| `database_connections` | Gauge | 连接池中当前所有连接数(active + idle) |
| `database_connections_active` | Gauge | 连接池中活跃连接数(正在被使用) |
| `database_connections_creation` | Timer | 创建连接次数、时间、最长时间 |

## 启用/禁用

默认开启,禁用需配置:

```yaml
koca:
  monitor:
    metric:
      enabled: false  # 禁用所有metrics扩展,包括连接池监控
```

## 支持的连接池

目前仅支持:
- **HikariCP**: Spring Boot默认连接池
- **Druid**: 阿里开源连接池

## 自定义连接池支持

参考`com.szkingdom.koca.boot.actuator.autoconfigure.metrics.db.DatasourceConnectionPoolConfig`实现其他连接池的支持。

## 性能影响

数据库连接池监控不会对性能产生明显影响,无流读取写入、无序列化操作。如需排查监控是否影响性能,可临时关闭`koca.monitor.metric.enabled`。
