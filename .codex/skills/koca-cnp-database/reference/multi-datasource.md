---
name: multi-datasource
description: KOCA 多数据源管理，支持通过注解或工具类动态切换数据源
---

## 概述

KOCA-Multi-Datasource 使开发人员可以通过 `@DataSource` 注解或 `DataSourceUtils` 工具类设置需要使用的数据源，达到运行时自动切换数据源的效果。

## 依赖引入

```xml
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-multi-datasource</artifactId>
</dependency>
```

## 数据源配置

### List 方式配置

```yaml
koca:
  jdbc:
    defaultDataSourceId: oracle  # 默认数据源
    dataSources:
      - id: oracle
        pool:
          driverClassName: oracle.jdbc.OracleDriver
          url: jdbc:oracle:thin:@127.0.0.1:1521:orcl
          username: test
          password: test
          initialSize: 1
          minIdle: 1
          maxActive: 20
          maxWait: 60000
        mybatisPath: classpath*:mybatis/oracle/*.xml  # 可选，覆盖原生配置
        configLocation: classpath:config/oracle/mybatis.xml
      - id: mysql
        pool:
          type: com.zaxxer.hikari.HikariDataSource  # 可选，默认 Druid
          url: jdbc:mysql://127.0.0.1:3306/test
          username: root
          password: 123456
          maximum-pool-size: 1000
          idleTimeout: 600000
```

### Map 方式配置（4.0.0 版本开始支持）

```yaml
koca:
  jdbc:
    defaultDataSourceId: default1
    dataSourceMap:
      default1:
        url: jdbc:oracle:thin:@10.202.63.26:1521/orclpdb
        username: koca_admin_test1
        password: koca_admin_test1
        initialSize: 5
        minIdle: 10
        maxActive: 30
        mybatisPath: classpath*:mybatis/*.xml
```

## 数据源切换

### @DataSource 注解方式

```java
import com.szkingdom.koca.support.datasource.annotation.DataSource;

// 类级别 - 整个类使用 default2 数据源
@Service
@DataSource("default2")
public class SysDictionaryService {

    // 使用类级别配置的 default2 数据源
    public List<SysDictionaryItemVo> querySysDictionaryItem2() {
        return sysDictionaryItemDao.selectByPrimaryKey(paramMap);
    }

    // 方法级别覆盖 - 使用 default1 数据源
    @DataSource("default1")
    public List<SysDictionaryItemVo> querySysDictionaryItem1() {
        return sysDictionaryItemDao.selectByPrimaryKey(paramMap);
    }
}

// Dao 接口级别
@DataSource("default1")
public interface TestDao {
    Long total();
}
```

### DataSourceUtils 工具类方式

**重要：`set()` 和 `reset()` 必须搭配使用，否则会造成内存泄漏。**

```java
import com.szkingdom.koca.support.datasource.DataSourceUtils;

@Service
@Transactional
public class TestService {

    @Autowired
    private TestDao testDao;

    public Long total() {
        DataSourceUtils.set("default1");
        try {
            return testDao.total();
        } finally {
            DataSourceUtils.reset();
        }
    }
}
```

### DataSourceUtils 方法说明

```java
// 设置使用哪个数据源
public static void set(String dataSourceId)

// 获取当前数据源
public static DataSource get()

// 重置数据源为默认设置
public static void reset()

// 设置并返回数据源
public static DataSource setAndGet(String dataSourceId)

// 获取指定数据源
public static DataSource get(String dataSourceId)
```

## 配置说明

| 配置项 | 说明 |
|--------|------|
| koca.jdbc.defaultDataSourceId | 默认数据源 id |
| koca.jdbc.dataSources[n].id | 数据源 id |
| koca.jdbc.dataSources[n].pool.type | 数据源类型，默认 Druid |
| koca.jdbc.dataSources[n].pool.* | 数据源连接池配置 |
| koca.jdbc.dataSources[n].mybatisPath | MyBatis mapper 扫描路径（覆盖原生配置） |
| koca.jdbc.dataSources[n].configLocation | MyBatis configLocation 路径（覆盖原生配置） |

## 注意事项

- 数据源 ID 为 `default1` 或 `default1DataSource` 效果完全一致
- 统一生成 beanName 为 `default1DataSource` 的数据源
- 对应 beanName 为 `default1TransManager` 的事务管理器
- 对应 beanName 为 `default1JdbcTemplate` 的 JdbcTemplate

## 相关参考

- [transaction-manager](transaction-manager.md) - 事务管理
- [mybatis](mybatis.md) - MyBatis 配置
