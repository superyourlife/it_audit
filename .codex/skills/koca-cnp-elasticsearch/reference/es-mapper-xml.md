---
name: es-mapper-xml
description: ES Mapper XML 映射文件。配置 ES REST API 的 URL、参数和查询体。
---

## ES Mapper XML 映射文件

XML 映射文件与 Mybatis 类似，用于定义 ES REST API 的具体实现。

### 文件结构

XML 文件放置在 `resources/es/mapper/` 目录下（与 application.yml 中 `mapper-locations` 配置对应）。

### 基本结构

```xml
<?xml version="1.0" encoding="UTF-8" ?>
<es-mapper namespace="com.szkingdom.es.demo.mapper.TestEsMapper">

    <!-- HTTP 方法节点：get/post/put/delete -->
    <get id="query">
        <url>/${indexName}/_search</url>
        <params>
            <param name="from" value="(pageNum - 1) * pageSize" optional="false" type="integer" default="0"/>
            <param name="size" value="pageSize" optional="false" type="integer" default="5"/>
        </params>
        <query>
            <!-- 查询 JSON -->
        </query>
    </get>

</es-mapper>
```

### 节点说明

| 节点 | 说明 |
|------|------|
| es-mapper | 根节点，`namespace` 属性指定对应 Mapper 接口全限定名 |
| get/post/put/delete | HTTP 方法节点，`id` 属性对应 Mapper 接口方法名 |
| url | API URI，使用 `${paramName}` 引用参数 |
| params | URL 参数配置 |
| query | 请求体 JSON |

### HTTP 方法对应

子节点名对应 ES REST API 的 HTTP 方法：
- `get` - 查询操作
- `post` - 创建/更新操作
- `put` - 创建索引/映射
- `delete` - 删除操作

### 完整示例

```xml
<?xml version="1.0" encoding="UTF-8" ?>
<es-mapper namespace="com.szkingdom.es.demo.mapper.TestEsMapper">

    <!-- 创建索引 -->
    <put id="createIndex">
        <url>/${indexName}</url>
        <query>
            <if test="mapping != null and !mapping.isEmpty()">
                {
                    "mappings": {
                        "properties": {
                <foreach collection="mapping.entrySet()" separator="," index="index" item="item">
                            "${item.key}": { "type": "${item.value}" }
                </foreach>
                        }
                    }
                }
            </if>
        </query>
    </put>

    <!-- 插入文档 -->
    <post id="index">
        <url>/${indexName}/_doc</url>
        <params>
            <param name="timeout" value="timeout" optional="false" default="3s"/>
        </params>
        <query>
            ${@com.alibaba.fastjson.JSON@toJSONString(doc)}
        </query>
    </post>

    <!-- 查询文档 -->
    <get id="query">
        <url>/${indexName}/_search</url>
        <params>
            <param name="from" value="(pageNum - 1) * pageSize" optional="false" type="integer" default="0"/>
            <param name="size" value="pageSize" optional="false" type="integer" default="5"/>
        </params>
        <query>
            <if test="param != null and !param.isEmpty()">
                {
                    "query": {
                        "bool": {
                            "must": [
                <foreach collection="param.entrySet()" separator="," index="index" item="item">
                                {"match": {"${item.key}": "${item.value}"}}
                </foreach>
                            ]
                        }
                    }
                }
            </if>
        </query>
    </get>

    <!-- 聚合查询 -->
    <get id="aggregate">
        <url>/${indexName}/_search</url>
        <params>
            <param name="size" value="0" optional="false" type="integer" default="0"/>
        </params>
        <query>
            <if test="param != null and !param.isEmpty()">
                {
                    "query": {
                        "bool": {
                            "must": [
                <foreach collection="param.entrySet()" separator="," index="index" item="item">
                                {"match": {"${item.key}": "${item.value}"}}
                </foreach>
                            ]
                        }
                    },
                    "aggs": {
                        "group_by_path": {
                            "terms": {
                                "field": "age"
                            }
                        }
                    }
                }
            </if>
        </query>
    </get>

    <!-- 删除索引 -->
    <delete id="deleteIndex">
        <url>/${indexName}</url>
    </delete>

</es-mapper>
```

### param 节点属性

| 属性 | 说明 |
|------|------|
| name | URL 参数名 |
| value | 参数值，支持 OGNL 表达式，变量引用不需要 `${}` |
| optional | 是否可选 |
| type | 参数类型（integer/string 等） |
| default | 默认值 |

### 动态 SQL 标签

支持与 Mybatis 类似的动态 SQL 标签：

**if 标签** - 条件判断

```xml
<if test="param != null and !param.isEmpty()">
    <!-- 内容 -->
</if>
```

**foreach 标签** - 遍历集合

```xml
<foreach collection="mapping.entrySet()" separator="," index="index" item="item">
    "${item.key}": { "type": "${item.value}" }
</foreach>
```

### 表达式支持

| 表达式类型 | 说明 | 示例 |
|------|------|------|
| `${paramName}` | 变量引用 | `${indexName}` |
| OGNL 表达式 | 用于 test、value、collection 属性 | `param != null` |
| 静态方法调用 | 调用静态方法 | `${@com.alibaba.fastjson.JSON@toJSONString(doc)}` |

### 日志输出

执行时会输出 HTTP 方法、URI、参数和请求体：

```text
2021-01-12 17:47:49.405  INFO 15567 --- [main] c.s.k.e.binding.EsMapperProxy : Elasticsearch: PUT /test-index
{
    "mappings": {
        "properties": {
            "gender": { "type": "text" },
            "age": { "type": "long" },
            "username": { "type": "keyword" }
        }
    }
}
```
