---
name: startup-report
description: KOCA启动耗时检测模块，用于统计Spring Bean创建耗时和多数据源初始化耗时，帮助排查启动性能问题。
---

## 背景

用于排查项目启动耗时过高问题，统计各个Bean创建耗时，提供过滤功能筛选耗时过高的Bean。

## Bean加载耗时统计

### 依赖引入

```xml
<dependency>
    <groupId>com.szkingdom.koca.boot</groupId>
    <artifactId>koca-boot-startup-report</artifactId>
</dependency>
```

### 访问统计页面

启动后访问：`http://localhost:8081/startup-report`

### 显示字段说明

| 字段名 | 说明 |
|--------|------|
| Name | 当前记录所处的阶段，`spring.beans.instantiate` 为bean的创建实例化 |
| duration | 构建此bean耗费的时间，单位ms |
| durationWithChildren | 构建此bean以及所有依赖bean耗费的时间，单位ms |
| Details | 具体信息，包含bean名称等 |

### 筛选功能

页面搜索框 **Minimum duration** 使用 `durationWithChildren` 进行过滤，可进行时间上的筛查。

## 多数据源创建时间展示

### 依赖引入

```xml
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-multi-datasource</artifactId>
</dependency>
```

### 控制台输出

创建时会在控制台打印各个数据源 `SqlSessionFactory` 创建耗时：

```
[2025-09-16 16:44:09.941] INFO [admin,,,] 15644 --- [main] c.s.k.s.d.mybatis.MybatisAutoConfig      243: koca createSqlSessionFactory (defaultDataSource) cost: 462 ms
[2025-09-16 16:44:10.480] INFO [admin,,,] 15644 --- [main] c.s.k.s.d.mybatis.MybatisAutoConfig      243: koca createSqlSessionFactory (default2DataSource) cost: 538 ms
```

输出信息包含：
- 数据源ID（如 `defaultDataSource`）
- 创建耗时（单位ms）
