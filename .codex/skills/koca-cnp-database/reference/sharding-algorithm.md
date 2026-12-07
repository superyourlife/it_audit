---
name: sharding-algorithm
description: ShardingSphere-JDBC 自定义分片算法和分布式主键算法扩展
---

## 概述

ShardingSphere-JDBC 使用 SPI 机制支持自定义分片算法和分布式主键算法。

## 自定义分片算法

### 1. 实现 StandardShardingAlgorithm 接口

```java
import org.apache.shardingsphere.sharding.api.sharding.standard.PreciseShardingValue;
import org.apache.shardingsphere.sharding.api.sharding.standard.RangeShardingValue;
import org.apache.shardingsphere.sharding.spi.ShardingAlgorithm;
import java.util.Collection;

public class DemoPreciseShardingAlgorithm implements StandardShardingAlgorithm {

    @Override
    public Collection<String> doSharding(Collection collection, RangeShardingValue rangeShardingValue) {
        return collection;
    }

    @Override
    public String doSharding(Collection collection, PreciseShardingValue preciseShardingValue) {
        // collection 包含配置的分片节点名称
        // preciseShardingValue 包含逻辑表名、分片字段、字段值
        Object target = collection.toArray()[
            (int) (Long.parseLong(String.valueOf(preciseShardingValue.getValue())) % collection.size())
        ];
        return String.valueOf(target);
    }

    @Override
    public void init() {
        // 初始化逻辑
    }

    @Override
    public String getType() {
        return "DEMO_SHARDING-T";  // 算法类型标识
    }
}
```

### 2. 配置 SPI

在 `META-INF/services/` 目录下创建文件：
- 文件名：`org.apache.shardingsphere.sharding.spi.ShardingAlgorithm`
- 内容：实现类全类名

```
com.szkingdom.sample.shardingsphere.strategy.DemoPreciseShardingAlgorithm
```

### 3. 配置文件中使用

```yaml
spring:
  shardingsphere:
    rules:
      sharding:
        sharding-algorithms:
          t_order_sharding:
            type: DEMO_SHARDING-T  # 对应 getType() 返回值

        tables:
          T_ORDER:
            table-strategy:
              standard:
                sharding-column: order_id
                sharding-algorithm-name: t_order_sharding
```

## 自定义分布式主键算法

### 1. 实现 KeyGenerateAlgorithm 接口

```java
import org.apache.shardingsphere.keygen.spi.KeyGenerateAlgorithm;
import java.util.Collection;
import java.util.LinkedList;

public class DemoKeyGenerateAlgorithm implements KeyGenerateAlgorithm {

    @Override
    public Collection<Long> generateKeys() {
        Collection<Long> keys = new LinkedList<>();
        keys.add(System.currentTimeMillis());
        return keys;
    }

    @Override
    public void init() {
    }

    @Override
    public String getType() {
        return "DEMO-KEY";
    }
}
```

### 2. 配置 SPI

文件名：`org.apache.shardingsphere.keygen.spi.KeyGenerateAlgorithm`

### 3. 配置文件中使用

```yaml
spring:
  shardingsphere:
    rules:
      sharding:
        key-generators:
          demokey:
            type: DEMO-KEY

        tables:
          T_ORDER:
            key-generate-strategy:
              column: order_id
              key-generator-name: demokey
```

## 内置算法

ShardingSphere-JDBC 内置了常用的分片算法和主键算法：

**分片算法：**
- MOD：取模分片
- HASH_MOD：哈希取模分片
- VOLUME_RANGE：基于分片容量的范围分片
- BOUNDARY_RANGE：基于分片边界的范围分片
- AUTO_INTERVAL：自动时间段分片
- INTERVAL：时间范围分片

**主键算法：**
- SNOWFLAKE：雪花算法
- UUID：UUID 算法

## 相关参考

- [sharding-jdbc](sharding-jdbc.md) - ShardingSphere-JDBC 配置
- [id-generator](id-generator.md) - KOCA 主键生成器
