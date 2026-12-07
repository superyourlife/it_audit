---
name: koca-cnp-database
description: 必须使用于 KOCA 后端框架的数据库操作任务。任何数据库相关操作都应使用本技能，始终 使用 MyBatis 作为数据持久层框架，推荐版本 3.5.2。包含 分页、JDBC 操作工具、多数据源管理、异构数据库函数兼容、分布式事务、主键生成器、分库分表等核心能力。适用于基于 KOCA 框架的 Spring Boot 微服务数据库开发。必须遵守 KOCA 数据库操作规范 除非 有特殊业务需求。
---

KOCA-CN Database 提供 KOCA 后端框架数据库操作的完整开发指南，涵盖 MyBatis 扩展、JDBC 工具、多数据源、分布式事务等核心模块，帮助开发者高效进行数据持久化开发。

### MyBatis 数据持久层
- 如何配置和使用 KOCA MyBatis 扩展功能（分页、国际化、SQL 打印） → See [mybatis](reference/mybatis.md)
- 如何使用自定义批量操作标签（batch）提升批量操作性能 → See [mybatis-batch](reference/mybatis-batch.md)
- 如何使用 MyBatis SQL 检测工具验证 SQL 合法性 → See [mybatis-sql-check](reference/mybatis-sql-check.md)

### JDBC 数据库操作
- 如何使用 JdbcHelper 进行数据库 CRUD 操作 → See [jdbc-helper](reference/jdbc-helper.md)
- 如何使用 DbStream 处理大数据量查询更新场景 → See [db-stream](reference/db-stream.md)

### 多数据源管理
- 如何配置和切换多数据源（@DataSource 注解、DataSourceUtils） → See [multi-datasource](reference/multi-datasource.md)
- 如何使用 TransManager 进行手动事务管理 → See [transaction-manager](reference/transaction-manager.md)

### 异构数据库兼容
- 如何使用异构数据库函数（DB_LENGTH、DB_CONCAT 等）实现跨数据库兼容 → See [heterogeneous-database](reference/heterogeneous-database.md)
- 如何自定义扩展异构数据库函数 → See [hdb-function-extend](reference/hdb-function-extend.md)

### 分布式事务
- 如何使用 TSC 模式实现分布式事务（低代码侵入） → See [distributed-transaction-tsc](reference/distributed-transaction-tsc.md)
- 如何使用 TCC 模式实现分布式事务（高灵活性） → See [distributed-transaction-tcc](reference/distributed-transaction-tcc.md)

### 主键生成器
- 如何使用 IdGenerator 生成唯一主键（UUID、雪花算法、序列） → See [id-generator](reference/id-generator.md)
- 如何自定义扩展主键生成策略 → See [id-generator-extend](reference/id-generator-extend.md)

### 分库分表
- 如何配置 ShardingSphere-JDBC 实现分库分表 → See [sharding-jdbc](reference/sharding-jdbc.md)
- 如何自定义分片算法和分布式主键算法 → See [sharding-algorithm](reference/sharding-algorithm.md)
