---
name: jdbc-helper
description: KOCA JdbcHelper 数据库操作工具类，基于 Spring JdbcTemplate 封装，支持简单的 ORM 映射
---

## 概述

JdbcHelper 是 KOCA 基于 Spring JdbcTemplate 封装的数据库操作工具类，用于减少对 ORM 框架的依赖，提升数据库操作效率。

## 核心 API

### 更新操作

```java
package com.szkingdom.koca.jdbc;

public final class JdbcHelper {

    // 无参更新
    int update(String sql) {}

    // 带参更新（param 可以是 Map 或自定义业务对象）
    int update(String sql, Object param) {}

    // 批量更新
    int[] batchUpdate(String sql, List<? extends Object> paramList) {}

    // 批量更新（支持分批提交）
    void batchUpdate(String sql, List<? extends Object> paramList, int batchCommitRow) {}
}
```

### 查询操作

```java
package com.szkingdom.koca.jdbc;

public final class JdbcHelper {

    // 查询多行数据，返回指定类型 List
    <T> List<T> queryForList(String sql, Object param, Class<T> clazz) {}

    // 查询多行数据，返回 Map List
    List<Map<String, Object>> queryForList(String sql, Object param) {}

    // 查询单行记录，返回指定类型
    <T> T queryForBean(String sql, Object param, Class<T> clazz) {}

    // 查询单行记录，返回 Map
    Map queryForMap(String sql, Object param) {}

    // 分页查询
    <T> PageListResult<T> queryByPage(String bizSql, QueryPageParam queryPageParam, Class<T> clazz) {}

    PageListResult<Map<String, Object>> queryByPage(String bizSql, QueryPageParam queryPageParam) {}

    // 递归查询
    List<Map<String, Object>> recursiveQueryWithListKeyParam(String sql, Map<String, Object> param, String propertyKey,
        String paramKey, int depth) {}
}
```

## ORM 映射

使用 `@Column` 注解解决业务对象和数据库列名的映射问题：

```java
import com.szkingdom.koca.jdbc.orm.annotation.Column;
import java.sql.Types;

public class JdbcModel {

    @Column(value = "orderId", type = Types.VARCHAR)
    private String orderId;

    @Column(value = "ant", type = Types.VARCHAR)
    private String ant;

    @Column(value = "orderNumber", type = Types.VARCHAR)
    private String orderNumber;

    // get set toString
}
```

## 分页配置

分页时优先根据配置方言解析生成分页 SQL，2.6.0 版本后默认按数据源连接数据库类型自动生成：

```yaml
koca:
  jdbc:
    dialect: mysql # 可选值：oracle、mysql、mariadb、sqlite、sqlserver、sqlserver2008、h2
```

## 使用示例

### 单条更新

```java
public void update() {
    String insertSql = "insert into JDBC_TEST2 (orderId, ant, orderNumber) values (001, 001, 001)";
    JdbcHelper.update(insertSql);
}
```

### 带参数更新

```java
public void update2() {
    String updateSql = "update JDBC_TEST2 set ant=:ant, orderNumber=:orderNumber where orderId=001";
    Map<String, Object> paramMap = new HashMap<>(16);
    paramMap.put("ant", "123");
    paramMap.put("orderNumber", "orderNumber");
    JdbcHelper.update(updateSql, paramMap);
}
```

### 批量更新

```java
public void batchUpdate() {
    String updateSql = "update JDBC_TEST2 set ant=:ant where orderId=:orderId";
    List<Map<String, Object>> list = new ArrayList<>();
    for (int i = 1; i < 5; i++) {
        Map<String, Object> paramMap = new HashMap<>(16);
        paramMap.put("orderId", "00" + i);
        paramMap.put("ant", String.valueOf(i));
        list.add(paramMap);
    }
    JdbcHelper.batchUpdate(updateSql, list);
}
```

### 查询返回 POJO 列表

```java
public void queryForList() {
    String sql = "select orderId, orderNumber from JDBC_TEST1";
    Map<String, Object> map = new HashMap<>(16);
    List<JdbcModel> list = JdbcHelper.queryForList(sql, map, JdbcModel.class);
}
```

### 分页查询

```java
public void queryByPage() {
    String bizSql = "select * from JDBC_TEST1 where orderId like :orderId";
    QueryPageParam queryPageParam = new QueryPageParam();
    Map<String, Object> map = new HashMap<>(16);
    map.put("orderId", "%00%");
    queryPageParam.setParam(map);
    queryPageParam.setPageSize(10);
    queryPageParam.setPageNum(1);
    PageListResult<JdbcModel> resultList = JdbcHelper.queryByPage(bizSql, queryPageParam, JdbcModel.class);
}
```

## 相关参考

- [db-stream](db-stream.md) - 大数据量流式处理
- [multi-datasource](multi-datasource.md) - 多数据源管理
