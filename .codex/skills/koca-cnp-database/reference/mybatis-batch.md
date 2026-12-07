---
name: mybatis-batch
description: KOCA 自定义 MyBatis 批量操作标签（batch），底层使用 JdbcTemplate 批量操作提升性能
---

## 概述

KOCA 自定义了 batch 标签，底层使用 JdbcTemplate 的批量操作方法，性能优于原生 MyBatis 批量操作。

## 依赖引入

```xml
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-multi-datasource</artifactId>
</dependency>
```

## 配置开启

```yaml
koca:
  jdbc:
    mapper:
      enabled: true
```

## 使用步骤

### 1. 定义 Dao 接口

入参必须为一个 List：

```java
public interface BaseDao {
    int baseBatch(List<JdbcTestOrder> jdbcTestOrders);
}
```

### 2. 修改 Mapper XML

修改 `<!DOCTYPE>` 标签为 KOCA 扩展版本：

```xml
<?xml version="1.0" encoding="UTF-8" ?>
<!DOCTYPE mapper PUBLIC "-//koca-jdbc-mybatis//DTD Mapper" "koca-jdbc-mybatis-mapper.dtd" >
<mapper namespace="com.szkingdom.koca.support.mybatis.dao.BaseDao">

    <batch id="baseInsertBatch" fetchSize="1">
        insert into t_order (order_id, order_type, order_price, order_time, oper)
        values (#{orderId}, #{orderType}, #{orderPrice}, #{oper})
    </batch>

    <batch id="baseUpdateBatch" fetchSize="1">
        update t_order
        set order_price = #{orderPrice}
        <where>
            <if test="orderType!=null">
                and order_type = #{orderType}
            </if>
            <if test="orderId!=null">
                and order_id = #{orderId}
            </if>
        </where>
    </batch>

</mapper>
```

### 3. 调用示例

从 3.2.0 版本开始，兼容使用 `@DataSource` 注解切换数据源：

```java
import com.szkingdom.koca.idgenerator.IdGenerator;

@Autowired
BaseDao baseDao;

@Autowired
IdGenerator idGenerator;

public void testBaseBatch() {
    List<JdbcTestOrder> jdbcTestOrderList = new ArrayList<>();
    jdbcTestOrderList.add(new JdbcTestOrder(idGenerator.getId("demo_no"), null, 1000., null, null));
    jdbcTestOrderList.add(new JdbcTestOrder(idGenerator.getId("demo_no"), "s", 999., null, null));
    jdbcTestOrderList.add(new JdbcTestOrder(idGenerator.getId("demo_no"), "s", 777., null, "3"));
    int i = baseDao.baseBatch(jdbcTestOrderList);
}
```

## 属性说明

| 属性 | 说明 |
|------|------|
| fetchSize | 单次执行条数，每批量执行多少条提交一次事务。如入参 List 的 size 为 100，fetchSize 为 20，则会每执行 20 次提交一次事务，共提交 5 次。可不配置 |

## 相关参考

- [jdbc-helper](jdbc-helper.md) - JdbcHelper 数据库操作
- [id-generator](id-generator.md) - 主键生成器
