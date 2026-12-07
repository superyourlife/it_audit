---
name: mybatis
description: KOCA MyBatis 数据持久层框架配置和使用，包括分页、国际化、SQL 打印、多租户、数据脱敏等扩展功能
---

## 概述

KOCA 基于 MyBatis 通过拦截器机制扩展功能，推荐使用 MyBatis 3.5.2 版本。

## 依赖引入

```xml
<!-- koca-mybatis -->
<dependency>
    <groupId>com.szkingdom.koca.boot</groupId>
    <artifactId>koca-boot-starter-mybatis</artifactId>
</dependency>
```

## 核心功能

### 分页查询

框架使用 PageHelper 实现分页，默认切入点为 `com.szkingdom` 下所有 package 为 dao 的 java 类。

**分页要素：**
- 参数类是 `PageParam` 的子类，或参数为 Map 但包含 `pageNum`、`pageSize` 两个字段
- dao 方法返回类型为 List

**自定义切入点配置：**

```yaml
koca:
  mybatis:
    page-advisor: execution(* com.myproject..*dao..*(..)) || execution(* com.szkingdom..*dao..*(..))
```

**多数据源分页配置：**

```yaml
pagehelper:
  autoRuntimeDialect: true
```

**分页示例：**

```java
// 分页请求参数
import com.szkingdom.koca.core.protocol.page.PageParam;

public class RoleParamPageVo extends PageParam {
    private String roleNo;
    private String roleName;
    // get set...
}

// Dao 接口
public interface RoleInfoDao {
    List<RoleInfoResultVo> findListPage(RoleParamPageVo roleParamPageVo);
}

// Controller 返回分页结果
@PostMapping("/query-page")
public PageListResult<RoleInfoResultVo> page(@RequestBody RoleParamPageVo roleParamPageVo) {
    List<RoleInfoResultVo> list = roleInfoService.findListPage(roleParamPageVo);
    return new PageListResult<>(list);
}
```

### SQL 打印

基于安全和性能考虑，默认关闭。开启配置：

```yaml
logging:
  level:
    com.szkingdom.koca.support.mybatis: debug
koca:
  mybatis:
    sql-log:
      debug:
        enabled: true
```

### 国际化

在 mapper.xml 中通过 `#{_language}` 使用语言标识：

```xml
<select id="get" resultMap="baseResultMap" parameterType="java.lang.String">
    select dict_code, dict_name, language_type
    from sys_dictionary_i18n
    where dict_code = #{dictCode,jdbcType=VARCHAR}
    and language_type = #{_language,jdbcType=VARCHAR}
</select>
```

### 多租户

基于数据行的租户隔离实现，需实现 `TenantHandler` 接口：

```java
import com.szkingdom.koca.support.mybatis.tenant.TenantHandler;

@Component
public class PreTenantHandler implements TenantHandler {

    private String[] tables = {"koca_role_xxx", "xxx1"};

    @Override
    public String getTenantId(boolean where) {
        String orgCode = "1"; // 从请求中获取当前租户机构号
        return orgCode;
    }

    @Override
    public String getTenantIdColumn() {
        return "org_code";
    }

    @Override
    public boolean isHandle(String tableName) {
        return Arrays.asList(tables).contains(tableName);
    }
}
```

### 数据脱敏存储

基于 MyBatis 实现字段加解密：

```yaml
koca:
  jdbc:
    crypto:
      enabled: true
      algorithm:
        type: aes
        secretKey: 123456
      tables:
        - tableName: ACT_GE_PROPERTY
          columns:
            - columnName: VALUE_
        - tableName: t_order0
          columns:
            - columnName: status
              algorithm:
                type: aes
                secretKey: 123456
```

**注意事项：**
- 支持单表的增删改查、分页查询
- 不支持批量插入（Oracle）
- 多表查询不支持使用表别名、列别名、列缺省格式
- 使用建议：如果 SQL 中有字段需要加解密，该条 SQL 不要使用任何别名

### 多数据源下的 MyBatis 区别配置

```yaml
koca:
  jdbc:
    defaultDataSourceId: default
    dataSources:
      - id: default
        mybatisPath: classpath*:mybatis/oracle/*.xml
        configLocation: classpath:config/oracle/mybatis.xml
      - id: default1
        mybatisPath: classpath*:mybatis/mysql/*.xml
        configLocation: classpath:config/mysql/mybatis.xml
```

## 相关参考

- [mybatis-batch](mybatis-batch.md) - 自定义批量操作标签
- [mybatis-sql-check](mybatis-sql-check.md) - SQL 检测工具
