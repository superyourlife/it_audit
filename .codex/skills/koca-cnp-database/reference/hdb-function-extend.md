---
name: hdb-function-extend
description: KOCA 异构数据库函数自定义扩展，通过实现接口或配置文件添加自定义兼容函数
---

## 概述

KOCA 提供两种方式扩展异构数据库函数：正则匹配方式和直接替换方式。

## 方式一：正则匹配方式扩展

适用于参数个数、顺序、意义在不同数据库间不一致的函数。

### 1. 实现 FunctionConverter 接口

```java
import com.szkingdom.koca.hdb.function.FunctionConverter;

@FunctionalInterface
public interface FunctionConverter {
    /**
     * 将 KOCA 函数转换为数据库可执行 SQL
     * @param functionName 函数名称
     * @param args 参数
     * @return 数据库可执行的 SQL
     */
    String convert(String functionName, String... args);
}
```

### 2. 添加函数到 FunctionCollections

```java
import com.szkingdom.koca.hdb.function.Function;
import com.szkingdom.koca.hdb.function.FunctionCollections;
import com.szkingdom.koca.hdb.function.DbTypeEnum;
import java.util.EnumMap;

@Configuration
public class FunctionConfig {

    static {
        EnumMap<DbTypeEnum, Class<? extends FunctionConverter>> concatMap = new EnumMap<>(DbTypeEnum.class);
        concatMap.put(DbTypeEnum.mysql, MysqlConcat.class);
        concatMap.put(DbTypeEnum.sqlserver, MssqlConcat.class);
        concatMap.put(DbTypeEnum.oracle, OracleConcat.class);
        concatMap.put(DbTypeEnum.postgresql, OracleConcat.class);

        Function concat = new Function("DB_CONCAT_TEST", -1, concatMap);
        FunctionCollections.addFunction(concat);
    }
}
```

### Function 类构造参数说明

```java
public Function(String name,                        // 函数名称
                int argsNum,                         // 参数个数，-1 表示不定参数
                EnumMap<DbTypeEnum, Class<? extends FunctionConverter>> functionConverterMap,
                Class<? extends FunctionConverter> defaultFunctionConverter)  // 默认处理器
```

## 方式二：直接替换方式扩展

适用于参数个数、顺序、意义完全一致的函数。

### 通过配置文件扩展

在 `resources/func_replace/` 目录下创建 properties 文件，文件名为数据库类型：

**mysql.properties:**
```properties
DB_CUSTOM_LENGTH=LENGTH
DB_CUSTOM_SUBSTR=SUBSTRING
```

**oracle.properties:**
```properties
DB_CUSTOM_LENGTH=LENGTH
DB_CUSTOM_SUBSTR=SUBSTR
```

### 通过实现接口扩展

实现 `SqlFunctionCollector` 接口：

```java
import com.szkingdom.koca.hdb.function.colletorSqlFunctionCollector;
import com.szkingdom.koca.hdb.function.DbTypeEnum;
import org.springframework.stereotype.Component;
import com.google.common.collect.Maps;

@Component
public class MyFunCollector implements SqlFunctionCollector {

    @Override
    public Map<String, String> collect() {
        return Maps.newHashMap("KOCA_CONCAT1", "CONCAT");
    }

    @Override
    public String getDbType() {
        return DbTypeEnum.sqlserver.name();
    }
}
```

## 转换示例

配置后，SQL 执行时自动替换：

```sql
-- 原始 SQL
INSERT INTO table_name (name, value) VALUES (KOCA_CONCAT1(:name, 'ss'), KOCA_SUBSTR(:value, 1, 2))

-- 替换后（SQLServer）
INSERT INTO table_name (name, value) VALUES (CONCAT(:name, 'ss'), SUBSTRING(:value, 1, 2))
```

## 相关参考

- [heterogeneous-database](heterogeneous-database.md) - 异构数据库函数列表
