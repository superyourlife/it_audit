---
name: sharding-jdbc
description: KOCA 集成 ShardingSphere-JDBC 分库分表，支持分片、读写分离、分布式主键
---

## 概述

ShardingSphere-JDBC 是一款开源的分库分表工具，当单个表数据量增大时，可通过分库分表分担数据库压力。开发者无需修改业务代码，仅需配置分片规则即可。

## 依赖引入

```xml
<dependency>
    <groupId>org.apache.shardingsphere</groupId>
    <artifactId>shardingsphere-jdbc-spring-namespace-infra</artifactId>
    <version>${sharding-sphere.version}</version>
</dependency>

<dependency>
    <groupId>org.apache.shardingsphere</groupId>
    <artifactId>shardingsphere-jdbc-core-spring-boot-starter</artifactId>
    <version>${sharding-sphere.version}</version>
</dependency>
```

推荐使用 5.0.0 GA 版本。

## 名词解释

| 术语 | 说明 |
|------|------|
| 分片键 | 用于分片的数据库字段 |
| 逻辑表 | 水平拆分的相同结构表的总称，如 t_order |
| 真实表 | 数据库中实际存在的表，如 t_order_0、t_order_1 |
| 绑定表 | 分片规则一致的主表和子表，关联查询效率高 |
| 广播表 | 所有分片数据源中都存在的表，如字典表 |
| 数据节点 | 数据分片最小单元，如 mydatabase1.t_order_0 |

## 配置说明

### 数据源配置

```yaml
spring:
  shardingsphere:
    datasource:
      names: mydatabase0,mydatabase1
      mydatabase0:
        type: com.alibaba.druid.pool.DruidDataSource
        driver-class-name: com.mysql.cj.jdbc.Driver
        url: jdbc:mysql://localhost:3306/db0
        username: root
        password: 123456
      mydatabase1:
        type: com.alibaba.druid.pool.DruidDataSource
        driver-class-name: com.mysql.cj.jdbc.Driver
        url: jdbc:mysql://localhost:3306/db1
        username: root
        password: 123456
```

### 绑定表及广播表配置

```yaml
spring:
  shardingsphere:
    rules:
      sharding:
        # 绑定表配置
        binding-tables:
          - T_ORDER,T_ORDER_DETAIL_
        # 广播表配置
        broadcast-tables: demo_sequence,t_typedemo_1
```

### 分库分表规则配置

```yaml
spring:
  shardingsphere:
    rules:
      sharding:
        tables:
          T_ORDER:
            logic-table: T_ORDER
            # 实际数据节点
            actual-data-nodes: mydatabase$->{0..1}.t_order_$->{0..1}
            # 分表策略
            table-strategy:
              standard:
                sharding-column: order_id
                sharding-algorithm-name: t_order_sharding
            # 分库策略
            database-strategy:
              standard:
                sharding-column: order_id
                sharding-algorithm-name: db_sharding
            # 分布式主键策略
            key-generate-strategy:
              column: order_id
              key-generator-name: demokey

        # 自定义算法配置
        sharding-algorithms:
          t_order_sharding:
            type: DEMO_SHARDING-T
          db_sharding:
            type: DEMO_SHARDING-DB

        # 分布式主键配置
        key-generators:
          snowflake:
            type: SNOWFLAKE
          demokey:
            type: DEMO-KEY
```

## 与 koca-jdbc 一起使用

将默认数据源设置为 ShardingSphere-JDBC 的数据源：

```yaml
koca:
  jdbc:
    defaultDataSourceId: shardingSphereDataSource
    dataSources:
```

## 使用建议

### 主键使用

如果主键是分片键，insert 语句中不能使用数据库序列或函数获取主键，需：
1. 使用 ShardingSphere-JDBC 的分布式主键功能
2. 或在代码中设置主键值

**使用分布式主键时，insert SQL 不需要写主键列：**

```sql
insert into t_order (order_type, order_price, order_time, oper)
values (?, ?, ?, ?)
```

### 函数和序列

仅调用函数或序列的 SQL，ShardingSphere-JDBC 会随机访问其中一个数据源，需考虑随机性影响。

### Calcite 解析

部分复杂 SQL 由 Apache Calcite 解析执行，可能存在类型处理问题：
- Blob 类型使用 Object 接收
- 时间类型可能处理错误

可通过配置控制：

```yaml
spring:
  shardingsphere:
    props:
      sql-federation-enabled: true
```

### Oracle 逻辑表配置

使用 Oracle 时，建议逻辑表名配置为大写。

## 不支持的 SQL

- UNION 和 UNION ALL
- 多表查询时使用表名而非别名调用聚合函数
- SQLServer 查询时聚合函数结果列无别名

## 相关参考

- [sharding-algorithm](sharding-algorithm.md) - 自定义分片算法
- [id-generator](id-generator.md) - 主键生成器
