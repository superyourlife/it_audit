---
name: heterogeneous-database
description: KOCA 异构数据库函数兼容，通过统一函数名（DB_ 前缀）实现跨数据库 SQL 兼容
---

## 概述

异构数据库函数兼容模块解决 MySQL、MSSQL、Oracle、PostgreSQL 等数据库的常规函数兼容问题，所有兼容函数均以 `DB_` 开头。

## 依赖引入

3.2 版本开始，koca-mybatis 和 koca-jdbc 已包含此功能。单独使用：

```xml
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-hdb-function</artifactId>
</dependency>
```

## 配置开启

```yaml
koca:
  jdbc:
    sql-function:
      replace:
        enabled: true  # 开启 SQL 函数替换，默认关闭
        cacheSize: -1  # SQL 缓存条数，默认 -1 不限制
        remove-decode: true  # 关闭解析 decode 等函数，默认 true
```

## 常用函数列表

### 字符串函数

| 函数定义 | 说明 |
|----------|------|
| `DB_LENGTH(str)` | 获取字符串长度 |
| `DB_SUBSTR(str, index, length)` | 字符串切割 |
| `DB_CONCAT(str1, str2, ...)` | 字符串拼接 |
| `DB_CHAR_INDEX(str, subStr)` | 字符串查找 |
| `DB_LPAD(source, length, pad)` | 字符串左填充 |
| `DB_STR_ADD_COMMA(str)` | 字符串两端添加逗号 |

### 日期函数

| 函数定义 | 说明 |
|----------|------|
| `DB_DATE_FORMAT(date)` | 日期格式化为 `yyyy-mm-dd hh24:mi:ss` |
| `DB_DATE_FORMAT(date, 'yyyymmdd')` | 日期格式化为指定格式 |
| `DB_NOW_DATE()` | 获取当前日期 |
| `DB_NOW_DATE_INT()` | 获取当前日期整型（如 20220923） |
| `DB_STR_TO_DATE(str)` | 字符串转日期 |
| `DB_STR_TO_TIME(dateStr, timeStr)` | 日期时间字符串转日期 |
| `DB_DATE_ADD_INTERVAL(date, int)` | 日期往后推迟若干天 |
| `DB_DATE_ADD_MONTH(date, int)` | 日期往后推迟若干月 |
| `DB_DAY_DIFF(date1, date2)` | 日期相减获取天数 |

### 条件函数

| 函数定义 | 说明 |
|----------|------|
| `DB_IF_EQUALS(a, b, c, d)` | 相等判断：若 a=b 返回 c，否则返回 d |
| `DB_IF_NOT_EQUALS(a, b, c, d)` | 不相等判断 |
| `DB_IF_NULL(str1, str2)` | 判空：若 str1 为 null 返回 str2 |
| `DB_IF_NULL_OR_EMPTY(str1, str2)` | 判空或空字符串 |
| `DB_IS_NULL_OR_EMPTY(str)` | 判断是否为 null 或空字符串 |
| `DB_IS_NOT_NULL_AND_NOT_EMPTY(str)` | 判断不为 null 且不为空字符串 |

### 类型转换函数

| 函数定义 | 说明 |
|----------|------|
| `DB_NUM_TO_CHAR(num)` | 数字转字符串 |
| `DB_STR_TO_INT(str)` | 字符串转整数 |
| `DB_NUM_TO_DURATION_STR(int)` | 数字转时间间隔（如"37天9小时57分14秒"） |

### 其他函数

| 函数定义 | 说明 |
|----------|------|
| `DB_BIT_AND(num1, num2)` | 位与运算 |
| `DB_BIT_OR(num1, num2)` | 位或运算 |
| `DB_CHR(num)` | 数值对应 ASCII 字符 |
| `DB_GUID()` | 生成 UUID（不推荐，建议使用主键生成器） |

## 使用示例

```sql
-- 字符串长度和拼接
SELECT DB_LENGTH(NAME_), DB_CONCAT('hello', 'world') FROM table_name;

-- 日期格式化
SELECT DB_DATE_FORMAT(create_time) FROM table_name;
SELECT DB_DATE_FORMAT(create_time, 'yyyymmdd') FROM table_name;

-- 条件判断
SELECT DB_IF_EQUALS(status, 1, '有效', '无效') FROM table_name;

-- 判空处理
SELECT DB_IF_NULL(name, '默认名称') FROM table_name;
```

## 注意事项

### DB_CONCAT 括号问题

参数中出现成对括号或大括号时解析失败，可借助 DB_SUBSTR 绕过：

```sql
-- 解析错误
DB_CONCAT(version, '(', timestamp, ')')

-- 正确写法
DB_CONCAT(version, DB_SUBSTR('()', 1, 1), timestamp, DB_SUBSTR('()', 2, 1))
```

### MyBatis 参数问题

部分函数会导致 MyBatis 参数变化，需添加配置：

```yaml
mybatis:
  defaultScriptingLanguageDriver: com.szkingdom.koca.mybatis.scripting.xmltags.XmlLanguageDriver
```

会导致参数变化的情况：
- Oracle 的 `DB_BIT_OR`：参数增加
- MSSQL 的 `DB_LPAD`、`DB_CHAR_INDEX`：参数顺序变化
- `DB_NUM_TO_DURATION_STR`、`DB_DAY_DIFF`：参数增加或顺序变化

## 相关参考

- [hdb-function-extend](hdb-function-extend.md) - 自定义函数扩展
- [mybatis-sql-check](mybatis-sql-check.md) - SQL 检测工具
