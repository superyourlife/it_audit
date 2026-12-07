---
name: id-generator
description: KOCA 主键生成器，提供多种主键生成策略（UUID、雪花算法、数据库序列），吞吐量百万级
---

## 概述

KOCA 主键生成器提供统一的主键生成接口 `IdGenerator`，支持多种生成策略，吞吐量均在百万级。切换策略时无需修改代码，仅需配置即可。

## 依赖引入

```xml
<!-- 3.0.0 以后版本 -->
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-id-generator</artifactId>
</dependency>

<!-- 如需使用 sequence 方式（依赖数据库序列） -->
<dependency>
    <groupId>com.szkingdom.koca.admin</groupId>
    <artifactId>koca-admin-id-generator-seq</artifactId>
</dependency>
```

## IdGenerator 接口

```java
package com.szkingdom.koca.idgenerator;

public interface IdGenerator {
    /**
     * 根据 Id 名称获取一个 id 值
     */
    String getId(String idName);

    /**
     * 批量获取 id
     */
    List<String> getIdList(String idName, int count);

    /**
     * 获取数字类型 id
     */
    long getNumId(String idName);

    /**
     * 批量获取数字类型 id
     */
    List<Long> getNumIdList(String idName, int count);
}
```

## 生成策略配置

### UUID

无需额外配置，默认策略：

```yaml
koca:
  idgenerator:
    defaultStrategy: uuid
```

### idwork_snowflake（不依赖 Zookeeper）

需配置 `workId` 和 `datacenterId`，不同应用的组合不应相同：

```yaml
koca:
  idgenerator:
    defaultStrategy: idwork_snowflake
    workId: 2
    datacenterId: 12
```

### leaf_snowflake（依赖 Zookeeper）

使用美团 leaf 的雪花算法实现，自动获取唯一 workId，解决时钟回拨问题：

```xml
<!-- 额外依赖 -->
<dependency>
    <artifactId>leaf-boot-starter</artifactId>
    <groupId>com.sankuai.inf.leaf</groupId>
</dependency>
<dependency>
    <groupId>org.apache.curator</groupId>
    <artifactId>curator-recipes</artifactId>
</dependency>
```

```yaml
koca:
  idgenerator:
    defaultStrategy: leaf_snowflake

leaf:
  name: com.sankuai.leaf.opensource.test
  snowflake:
    enable: true
    address: 127.0.0.1
    prot: 2181
```

### sequence（依赖数据库）

基于数据库递增序列实现：

```yaml
koca:
  idgenerator:
    defaultStrategy: sequence
    admin-seq:
      auto-init: false  # 3.1.0 后支持，不在启动时加载序列缓存
```

**数据库表初始化：**

```sql
-- 创建序列定义
INSERT INTO koca_sys_no (noid, noname, nolength, notype, prefix, postfix, buffersize)
VALUES ('ADMIN_JOBSCHEDULE_FLOW_SEQ', '定时任务流水号', 8, 1, '', '', 10);

-- 设置初始值
INSERT INTO koca_sys_nodtl (noid, noyear, nomonth, noday, nextid, prefix, postfix)
VALUES ('ADMIN_JOBSCHEDULE_FLOW_SEQ', '0', '0', '0', '1000', NULL, NULL);
```

## 使用示例

### 单个对象 Insert

```java
import com.szkingdom.koca.idgenerator.IdGenerator;
import org.springframework.beans.factory.annotation.Autowired;

@Autowired
private IdGenerator idGenerator;

public void createOrder(Order order) {
    String id = idGenerator.getId("ADMIN_JOBSCHEDULE_FLOW_SEQ");
    order.setId(id);
    orderDao.insert(order);
}
```

### 批量 Insert

```java
@Autowired
private IdGenerator idGenerator;

public void batchCreateOrders(List<Order> orderList) {
    // 批量获取 id
    List<String> idList = idGenerator.getIdList("Order_Id", orderList.size());

    // 设置 id
    for (int i = 0; i < orderList.size(); i++) {
        orderList.get(i).setOrderId(Integer.parseInt(idList.get(i)));
    }

    // 批量 insert
    orderDao.batchInsertWithOrderList(orderList);
}
```

## 策略选择建议

| 场景 | 推荐策略 |
|------|----------|
| 主键长度较短 | sequence |
| 主键不单调递增（无规律递增） | 雪花算法（leaf_snowflake 或 idwork_snowflake） |
| 无外部依赖需求 | uuid 或 idwork_snowflake |

## 注意事项

- 当前 id 生成器仅支持全局存在一种生成方式
- 使用 sequence 方式时，适当增大 buffersize 可提高效率

## 相关参考

- [id-generator-extend](id-generator-extend.md) - 自定义主键生成策略
- [mybatis-batch](mybatis-batch.md) - 批量操作标签
