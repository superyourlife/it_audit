---
name: db-stream
description: KOCA DbStream 大数据量流式处理工具，支持游标方式处理大量数据避免 OOM
---

## 概述

DbStream 基于 JdbcTemplate 封装，支持对原始游标进行自定义操作，适用于数据量比较大的场景，避免 OOM 问题。

## 核心 API

```java
package com.szkingdom.koca.jdbc;

public class DbStream {

    // 打开数据库操作
    public void open(String sql){}

    public void open(String sql, int sqlBufferSize){}

    // 设置参数
    public void setParam(String fieldName, Object fieldValue){}

    public void setParam(Object param){}

    // 将参数加入缓存
    public void moveParamNext(){}

    // 执行 SQL
    public int execute(){}

    public int execute(Object param){}

    // 游标操作
    public boolean next(){}

    public Map<String, Object> getRowData(){}

    public <T> T getRowData(Class<T> T){}

    public Object getRowValue(String fieldName){}

    // 关闭数据流
    public void close(){}
}
```

## 使用示例

### 查询并遍历数据

```java
import com.szkingdom.koca.jdbc.DbStream;

public class Demo{

    public static void main(String[] args) {
        DbStream dbStream = new DbStream();
        try {
            String querySql = "select * from JDBC_TEST1";
            dbStream.open(querySql);
            dbStream.execute();
            while (dbStream.next()) {
                Map<String, Object> rowDataMap = dbStream.getRowData();
                System.out.println(rowDataMap);
            }
        } finally {
            dbStream.close();
        }
    }
}

```

### 单条更新

```java
String sql = "insert into JDBC_TEST1 (orderId, ant, orderNumber, orderType, beginDate) " +
    "values (:orderId, :ant, :orderNumber, :orderType, :beginDate)";
Map<String, Object> map = new HashMap<>();
map.put("orderId", "55878");
map.put("ant", new BigDecimal("12000000002124.123456"));
map.put("orderNumber", "10005540550");
map.put("orderType", "2");
map.put("beginDate", new Date());

DbStream stream = new DbStream();
try {
    stream.open(sql);
    stream.setParam(map);
    stream.execute();
} finally {
    stream.close();
}
```

### 大数据处理场景（分项设置）

```java
DbStream queryStream = new DbStream();
DbStream insertStream = new DbStream();
try {
    String querySql = "select * from JDBC_TEST1";
    String insertSql = "insert into JDBC_TEST2 (orderId, ant, orderNumber, orderType, beginDate) " +
        "values (:orderId, :ant, :orderNumber, :orderType, :beginDate)";

    queryStream.open(querySql);
    queryStream.execute();
    insertStream.open(insertSql, 10000); // 缓存 10000 条

    while (queryStream.next()) {
        insertStream.setParam("orderId", queryStream.getRowValue("orderId"));
        insertStream.setParam("ant", queryStream.getRowValue("ant"));
        insertStream.setParam("orderNumber", queryStream.getRowValue("orderNumber"));
        insertStream.setParam("orderType", queryStream.getRowValue("orderType"));
        insertStream.setParam("beginDate", queryStream.getRowValue("beginDate"));
        insertStream.moveParamNext();
    }
    insertStream.execute();
} finally {
    queryStream.close();
    insertStream.close();
}
```

### 大数据处理场景（整体设置）

注意：若使用 `setParam(queryStream.getRowData())` 方式传参，绑定的参数名必须大写：

```java
DbStream queryStream = new DbStream();
DbStream insertStream = new DbStream();
try {
    String querySql = "select * from JDBC_TEST1";
    String insertSql = "insert into JDBC_TEST2 (orderId, ant, orderNumber) " +
        "values (:ORDERID, :ANT, :ORDERNUMBER)";

    queryStream.open(querySql);
    queryStream.execute();
    insertStream.open(insertSql, 10000);

    while (queryStream.next()) {
        insertStream.setParam(queryStream.getRowData());
        insertStream.moveParamNext();
    }
    insertStream.execute();
} finally {
    queryStream.close();
    insertStream.close();
}
```

### 获取自定义对象

```java
DbStream queryStream = new DbStream();
try {
    String querySql = "select * from JDBC_TEST1";
    queryStream.open(querySql);
    queryStream.execute();
    while (queryStream.next()) {
        JdbcExample testData = queryStream.getRowData(JdbcExample.class);
        System.out.println(testData.toString());
    }
} finally {
    queryStream.close();
}
```

## 相关参考

- [jdbc-helper](jdbc-helper.md) - JdbcHelper 数据库操作
