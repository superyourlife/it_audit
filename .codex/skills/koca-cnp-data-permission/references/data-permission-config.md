---
name: data-permission-config
description: 数据权限模块的依赖引入、配置策略及接口配置方式。包含bex、config、db三种策略的配置方法。
---

## 依赖引入

引入依赖后，权限拦截器即启用：

```xml
<dependency>
  <groupId>com.szkingdom.koca.base</groupId>
  <artifactId>koca-data-permission</artifactId>
</dependency>
```

## 配置策略

在Spring配置文件中指定读取配置的方式：

```yaml
koca:
  security:
    auth:
      data-resource:
        enabled: true      # 是否启用本插件，默认为 false
        strategy: config   # bex、config、db，默认为 bex
```

**strategy选项说明：**

| 策略 | 说明 |
|------|------|
| bex | 从bex标签中读取接口数据权限配置（默认） |
| config | 从Spring配置文件中读取 |
| db | 从portal管理功能的数据库表中读取 |

## 接口权限配置

### bex策略配置

在Bex标签中添加`resourceRight`配置，格式为 `resourceRight="资源标识,过滤表名,过滤列名;..."`：

```xml
<!-- 格式 -->
<java-bex resourceRight="资源标识,过滤表名,过滤列名;资源标识,过滤表名,过滤列名;..."/>

<!-- 示例：以INT_ORG作为资源标识，通过org_id字段对user表进行数据权限控制 -->
<java-bex id="userQueryAll" name="查询所有人员" api="K10304" bean="userService" method="queryAll"
          resourceRight="INT_ORG,user,org_id"/>
```

### config策略配置

在Spring配置文件中添加`koca.security.auth.data-resource.config`配置：

```yaml
koca:
  security:
    auth:
      data-resource:
        enabled: true
        strategy: config
        config:
          - 接口代码,资源标识,过滤表名,过滤列名
          # 示例
          - /api/K10304,INT_ORG,user,org_id
```

### db策略配置

通过数据库表插入配置，建表SQL脚本位于 `db/数据库/DataPermission/Data-Permission.SQL`。

**ResourceConfig资源配置表字段：**

| 字段名称 | 说明 |
|----------|------|
| api_code | 接口代码 |
| resource_code | 资源标识 |
| filter_table | 过滤表名 |
| resource_column | 过滤列名 |
