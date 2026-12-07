---
name: project-db-scripts
description: 需要调整数据库表结构或数据时，使用本技能提供数Flyway据库脚本，包含命名规范、脚本规范和数据字典等内容。
metadata:
  author: koca
  version: "7.0.1"
---

# 概述

本规范定义了系统中Flyway数据库迁移脚本的命名和编写标准，整体遵循Flyway规范。

## 脚本存放位置

所有Flyway脚本必须放置在以下目录：

```
src/main/resources/db/migration/
```

## 脚本命名规范

### DDL脚本文件名

**格式**: `V{version}_0_{YYYYMMDD}_{HHMISS}__{subject}_{author}.sql`

**组成部分**:
- `{version}` - 根据pom.xml中的version决定，注意去掉后缀，比如`1.0-SNAPSHOT->1.0`，并且各个版本段之间修改为下划线连接，如`1.0->1_0`
- `0`：固定值，DDL脚本优先执行
- `{YYYYMMDD}` - 当前日期，如 20251205
- `{HHMISS}` - 当前时间，如 094200
- `{subject}` - 脚本主题概述，不超过30字符，仅英文字母，单词之间用下划线连接，如`create_user_table`
- `{author}` - 用户名，从当前系统用户目录取
- `.sql` - 文件扩展名

**示例**:
```
V1_0_0_20251205_094200__create_user_table_zhangsan.sql
```

### DML脚本文件名

**格式**: `V{version}_1_{YYYYMMDD}_{HHMISS}__{subject}_{author}.sql`

**组成部分**:
- `{version}` - 根据pom.xml中的version决定，注意去掉后缀，比如`1.0-SNAPSHOT->1.0`，并且各个版本段之间修改为下划线连接，如`1.0->1_0`
- `1`：固定值，DML脚本在DDL脚本执行后再执行
- `{YYYYMMDD}` - 当前日期，如 20251205
- `{HHMISS}` - 当前时间，如 094200
- `{subject}` - 脚本主题概述，不超过30字符，仅英文字母，单词之间用下划线连接，如`create_user_table`
- `{author}` - 用户名，从当前系统用户目录取
- `.sql` - 文件扩展名

**示例**:
```
V1_0_1_20251205_094200__insert_dicitem_table_zhangsan.sql
```

## 脚本编写规范

### 字段命名规范

- 表名和字段名都要**小写**
- 表名、字段名、索引名等所有对象名称长度不能超过30个字符
- 使用下划线分隔单词（如：`claim_timeout_flag`）

### 数据字典更新

- 数据字典存储在`koca_sys_dictionary`，字典项存储在`koca_sys_dictionary_item`，字典表和字典项操作：
  ```sql
  -- 插入字典
  INSERT INTO koca_sys_dictionary (dict_code, dict_name) VALUES ('USER_TYPE', '用户类型');

  -- 插入字典项
  INSERT INTO koca_sys_dictionary_item(dict_code, org_code, dict_item, dict_item_name, dict_ord) VALUES ('USER_TYPE', '-1', 'NORMAL', '普通', 0);
  INSERT INTO koca_sys_dictionary_item(dict_code, org_code, dict_item, dict_item_name, dict_ord) VALUES ('USER_TYPE', '-1', 'NORMAL', 'VIP', 1);
  INSERT INTO koca_sys_dictionary_item(dict_code, org_code, dict_item, dict_item_name, dict_ord) VALUES ('USER_TYPE', '-1', 'NORMAL', 'SVIP', 1);
  ```