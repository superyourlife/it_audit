---
name: bex-procedure
description: 存储过程 Bex 开发指南。调用 Oracle/MySQL/SQLServer 数据库存储过程。
---

## 存储过程 Bex 开发

::: warning
建议减少存储过程的使用，ProcBex 将减少维护。
:::

**引入依赖：**

```xml
<dependency>
    <groupId>com.szkingdom.koca.boot</groupId>
    <artifactId>koca-boot-starter-bex</artifactId>
</dependency>
<dependency>
    <groupId>com.szkingdom.koca.boot</groupId>
    <artifactId>koca-boot-starter-jdbc</artifactId>
</dependency>
```

### Oracle 存储过程

**存储过程格式要求：**

参数顺序：`p_errcode（出）` → `p_errmsg（出）` → `自定义出参` → `公共入参` → `自定义入参`

| 参数名 | 类型 | 出参/入参 | 说明 |
|--------|------|-----------|------|
| p_errcode | 整数 | 出参 | 0-正常，1-异常 |
| p_errmsg | 字符串 | 出参 | 返回消息 |
| 自定义出参 | 游标 | 出参 | 0到多个，数量需与 results 配置一致 |
| 自定义入参 | - | 入参 | 0到多个 |

**存储过程示例：**

```sql
CREATE OR REPLACE PROCEDURE up_mid_70001000(
    p_errcode     OUT       INT,
    p_errmsg      OUT       VARCHAR2,
    rc1           OUT       SYS_REFCURSOR,
    custNo        IN        VARCHAR2
) IS
BEGIN
    p_errcode := 0;
    p_errmsg := '查询成功';
    OPEN rc1 FOR SELECT * FROM USER_INFO WHERE user_no = custNo;
EXCEPTION WHEN OTHERS THEN
    p_errcode := 1;
    p_errmsg := '查询失败';
    OPEN rc1 FOR SELECT -1 AS errorcode, '查询失败' AS errormsg FROM dual;
END up_mid_70001000;
```

**Bex 配置：**

```xml
<bexs>
    <proc-bex api="queryCustInfo" id="queryCustInfo" name="查询客户信息"
              packageName="" dataSource="default" results="1"
              procedure="up_mid_70001000">
        <request>
            <param code="custNo" name="客户编号" required="false" type="string"/>
        </request>
    </proc-bex>
</bexs>
```

**配置说明：**

#### Proc Bex 专用属性

| 配置项 | 必填 | 说明 |
|--------|------|------|
| procedure | Y | 存储过程名 |
| dataSource | N | 数据源 ID（对应 jdbc.yml 配置） |
| schema | N | Oracle 用户名 / MySQL 数据库名 |
| packageName | N | Oracle 包名 |
| results | Y | 自定义游标出参数量 |

#### Bex 通用属性（所有类型共用）

| 配置项 | 必填 | 说明 |
|--------|------|------|
| api | Y | 接口 URL 路径 |
| id | N | Bex 标识，默认与 api 相同 |
| name | Y | 接口中文名称 |
| version | N | 版本号，默认 1.0 |
| apiType | N | API 类型，默认 "00" |
| allowEmptyString | N | 是否允许空字符串，默认 true |
| enableStoreLog | N | 是否支持调用日志存储，默认 true |

### SQL Server / MySQL 存储过程

SQL Server 和 MySQL 不支持游标返回，结果集通过 SELECT 语句直接返回。

**存储过程示例：**

```sql
CREATE PROCEDURE proc_get_rpt_msgcount
    @p_errcode   INT OUT,
    @p_errmsg    VARCHAR(128) OUT,
    @grouplevel  INT = 2,
    @checktype   VARCHAR(16) = 'day'
AS
    SET NOCOUNT ON
    SELECT * FROM test
    SELECT @p_errcode = 0, @p_errmsg = '查询成功'
GO
```

**Bex 配置（results 设为 0）：**

```xml
<bexs>
    <proc-bex api="get-msgcount" id="get-msgcount" name="获取消息统计"
              packageName="" dataSource="default1" results="0"
              procedure="proc_get_rpt_msgcount">
        <request>
            <param code="grouplevel" name="分组级别" type="int"/>
            <param code="checktype" name="统计类别" type="string"/>
        </request>
    </proc-bex>
</bexs>
```

### 分页存储过程（Oracle）

**存储过程示例：**

```sql
CREATE OR REPLACE PROCEDURE PRC_QUERY(
    p_errcode       OUT INT,
    p_errmsg        OUT VARCHAR,
    pageResultSet   OUT SYS_REFCURSOR,  -- 当前页结果集
    allPage         OUT SYS_REFCURSOR,  -- 总页数
    page            IN INT,             -- 第几页
    perPageCount    IN INT              -- 每页条数
) AS
    totalPage INT;
    totalCount INT;
    pageSql VARCHAR2(2000);
BEGIN
    SELECT COUNT(1) INTO totalCount FROM USER_INFO;
    totalPage := CEIL(totalCount / perPageCount);

    pageSql := 'select * from (select t.*, rownum rn from (select * from USER_INFO) t) tt
        where tt.rn between ' || (page-1) * perPageCount + 1 || ' and ' || page * perPageCount;

    p_errcode := 0;
    p_errmsg := '查询成功';
    OPEN pageResultSet FOR pageSql;
    OPEN allPage FOR SELECT totalPage AS totalPage FROM dual;
END PRC_QUERY;
```

**Bex 配置：**

```xml
<bexs>
    <proc-bex api="pagePro" id="pagePro" name="分页查询"
              packageName="" dataSource="default" results="2"
              procedure="PRC_QUERY">
        <request>
            <param code="page" name="第几页" required="true" type="int"/>
            <param code="perPageCount" name="每页条数" required="true" type="int"/>
        </request>
    </proc-bex>
</bexs>
```

**请求示例：**

```json
{
    "page": 2,
    "perPageCount": 10
}
```

::: warning
该分页案例仅供参考，具体业务逻辑需根据实际需求实现。
:::
