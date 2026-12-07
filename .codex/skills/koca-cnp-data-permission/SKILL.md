---
name: koca-cnp-data-permission
description: 必须使用于需要按用户权限过滤SQL查询结果的场景。当实现不同用户只能查看特定范围数据的功能时，必须使用此技能。包含数据权限配置策略（bex/config/db）、必须实现的扩展接口（ResourceCode、DataResourceQueryService）、可选实现的转换接口（ResourceConvertor、SqlTransformer）。适用于基于MyBatis的数据权限拦截场景。
---

KOCA数据权限模块通过MyBatis拦截器实现对接口查询结果的自动过滤，使不同用户只能查看其权限范围内的数据。

### 配置与启用

- 如何引入依赖并启用数据权限拦截器 → See [data-permission-config](reference/data-permission-config.md)

### 扩展接口实现

- 如何定义资源标识（ResourceCode接口） → See [resource-code-impl](reference/resource-code-impl.md)
- 如何查询用户权限数据（DataResourceQueryService接口） → See [data-resource-query](reference/data-resource-query.md)
- 如何加工授权数据（ResourceConvertor接口） → See [resource-convertor](reference/resource-convertor.md)
- 如何自定义SQL条件生成（SqlTransformer接口） → See [sql-transformer](reference/sql-transformer.md)
