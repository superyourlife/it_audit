---
name: mybatis-sql-check
description: KOCA MyBatis SQL 检测工具，用于检测 MyBatis XML 中 SQL 在不同数据库类型下的合法性
---

## 概述

4.0.0 版本新增 sql-check 自定义插件，用于检测 MyBatis XML 中 SQL 合法性。在 maven 插件中读取配置的文件流，使用 MyBatis 将 XML 解析成具体的 SQL，然后根据定义的规则对 SQL 进行检测。

## 配置使用

### 1. 添加 Maven 插件

```xml
<plugin>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>sql-check-maven-plugin</artifactId>
    <version>4.0.0</version>
    <configuration>
        <resources>
            <resource>
                <directory>${basedir}/src/main/resources</directory>
                <includes>
                    <include>mybatis/*.xml</include>
                    <include>mapper/*.xml</include>
                </includes>
            </resource>
        </resources>
    </configuration>
</plugin>
```

### 2. 执行检测

```bash
# 先编译
mvn clean compile

# 执行 SQL 检测（默认检测 mysql, oracle, postgresql, sqlserver 四种数据库）
mvn sql-check:check

# 仅检测指定数据库类型语法（多个数据库之间逗号分割）
mvn sql-check:check -DdbTypes=mysql,oracle
```

## 检测规则说明

| 序号 | 检测内容 | 说明 |
|------|----------|------|
| 01 | 对 SQL 中的函数名称进行检测 | 检验对应数据库是否有该函数 |
| 02 | 对 merge into 语法进行检测 | MySQL 不支持 merge into 语法 |
| 03 | 对分页语法进行检测 | Oracle 不支持 limit、MySQL 不支持 ROWNUM 等 |
| 04 | 对 (+) 连接语法进行检测 | 只有 Oracle 支持使用（+）进行连接 |
| 05 | 对 from dual 语法进行检测 | MySQL、SQLServer 不存在 DUAL 表 |

## 相关参考

- [mybatis](mybatis.md) - MyBatis 基础配置
- [heterogeneous-database](heterogeneous-database.md) - 异构数据库函数兼容
