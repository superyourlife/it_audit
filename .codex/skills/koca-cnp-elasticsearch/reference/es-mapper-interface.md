---
name: es-mapper-interface
description: ES Mapper 接口定义。使用 @EsMapper 和 @EsParam 注解定义 ES 操作接口。
---

## ES Mapper 接口定义

Mapper 接口与 Mybatis 的 mapper 类似，声明为接口，使用注解标记参数。

### 核心注解

**@EsMapper** - 标记接口为 ES Mapper

```java
package com.szkingdom.es.demo.mapper;

import com.szkingdom.koca.elasticsearch.annotation.EsMapper;
import com.szkingdom.koca.elasticsearch.annotation.EsParam;
import com.alibaba.fastjson.JSONObject;
import java.util.Map;

@EsMapper("testEsMapper")
public interface TestEsMapper {
    // 方法定义
}
```

**@EsParam** - 标记方法参数，便于在 XML 中引用

| 属性 | 说明 |
|------|------|
| value | 参数名称，在 XML 中通过 `${paramName}` 引用 |

### 接口方法示例

```java
package com.szkingdom.es.demo.mapper;

import com.szkingdom.koca.elasticsearch.annotation.EsMapper;
import com.szkingdom.koca.elasticsearch.annotation.EsParam;
import com.alibaba.fastjson.JSONObject;
import java.util.Map;

@EsMapper("testEsMapper")
public interface TestEsMapper {

    /**
     * 创建索引
     * @param indexName 索引名称
     * @param mapping mapping 配置
     * @return 操作结果
     */
    String createIndex(@EsParam("indexName") String indexName,
                       @EsParam("mapping") Map<String, String> mapping);

    /**
     * 插入文档
     * @param indexName 索引名称
     * @param timeout 超时时间
     * @param doc 文档内容
     * @return 操作结果
     */
    String index(@EsParam("indexName") String indexName,
                 @EsParam("timeout") String timeout,
                 @EsParam("doc") JSONObject doc);

    /**
     * 查询文档
     * @param indexName 索引名称
     * @param param 查询参数
     * @param pageSize 每页条数
     * @param pageNum 页码
     * @return 查询结果
     */
    String query(@EsParam("indexName") String indexName,
                 @EsParam("param") JSONObject param,
                 @EsParam("pageSize") Integer pageSize,
                 @EsParam("pageNum") Integer pageNum);

    /**
     * 聚合查询
     * @param indexName 索引名称
     * @param param 查询参数
     * @return 聚合结果
     */
    String aggregate(@EsParam("indexName") String indexName,
                     @EsParam("param") JSONObject param);

    /**
     * 删除索引
     * @param indexName 索引名称
     * @return 操作结果
     */
    String deleteIndex(@EsParam("indexName") String indexName);
}
```

### 使用示例

在 Service 中注入 Mapper 使用：

```java
package com.szkingdom.es.demo.service;

import com.alibaba.fastjson.JSONObject;
import com.szkingdom.es.demo.mapper.TestEsMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class TestEsService {

    @Autowired
    private TestEsMapper testEsMapper;

    public void testAll() {
        Map<String, String> mapping = new HashMap<>();
        mapping.put("username", "keyword");
        mapping.put("gender", "text");
        mapping.put("age", "long");
        String indexName = "test-index";

        // 创建索引
        String result = testEsMapper.createIndex(indexName, mapping);
        log.info("创建索引: {}", result);

        // 插入数据
        for (int i = 0; i < 50; i++) {
            JSONObject doc = new JSONObject()
                .fluentPut("username", "" + i)
                .fluentPut("gender", Math.random() > 0.5 ? "女" : "男")
                .fluentPut("age", (long) i % 5);
            result = testEsMapper.index(indexName, "3s", doc);
            log.info("插入数据: {}", result);
        }

        // 查询
        JSONObject param = new JSONObject().fluentPut("gender", "男");
        result = testEsMapper.query(indexName, param, 5, 1);
        log.info("查询结果: {}", result);

        // 聚合
        result = testEsMapper.aggregate(indexName, param);
        log.info("聚合结果: {}", result);

        // 删除索引
        result = testEsMapper.deleteIndex(indexName);
        log.info("删除索引: {}", result);
    }
}
```
