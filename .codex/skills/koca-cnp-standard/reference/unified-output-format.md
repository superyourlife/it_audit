---
name: unified-output-format
description: KOCA 统一出参格式的使用方法，涵盖 Result、PageListResult、MapResult、ListResult 等返回类型的定义和使用场景。
---

## 统一出参格式

### 返回数据格式定义

KOCA 提供统一的返回数据格式定义，所有服务均使用该格式返回结果。

#### 标准返回格式

```json
{
    "code": "0",
    "msg": "请求处理成功",
    "detail": "",
    "head": {},
    "body": {}
}
```

**字段说明：**
- `code`：错误码，"0" 表示成功
- `msg`：返回消息
- `detail`：消息详情
- `head`：头信息，包含请求公参或功能号等
- `body`：返回数据体，可以为字符串、对象或数组

#### 定义类

```java
package com.szkingdom.koca.core.protocol;

import java.util.HashMap;
import java.util.Map;

public class Result<T> {

    private String code = "0";

    private String msg = "请求处理成功";

    private String detail = "";

    private Map<String, Object> head = new HashMap<>();

    private T body;

    public Result() {

    }

    public Result(T body) {
        this();
        this.body = body;
    }
}
```

### 扩展返回格式类型

KOCA 在基础 Result 上扩展了多种格式类型：

#### ListResult - 列表结果

```java
package com.szkingdom.koca.core.protocol;

public class ListResult<T> extends Result<List<T>> {
    // body 为 List 类型
}
```

#### MapResult - Map 结果

```java
package com.szkingdom.koca.core.protocol;

public class MapResult extends Result<Map<String, Object>> {
    // body 为 Map 类型
}
```

#### PageListResult - 分页结果

```java
package com.szkingdom.koca.core.protocol;

import java.util.ArrayList;
import java.util.List;

public class PageListResult<T> extends Result<PageBody<T>> {

    public PageListResult() {
        super();
        super.setBody(new PageBody<>());
    }

    public PageListResult(List<T> list) {
        super(new PageBody<T>(list));
    }
}
```

#### PageBody - 分页数据体

```java
package com.szkingdom.koca.core.protocol.page;

import java.util.ArrayList;
import java.util.List;

public class PageBody<T> {

    private long total = 0;

    private List<T> data = new ArrayList<>();

    public PageBody() {
    }

    public PageBody(List<T> list) {
        if (list instanceof PageList) {
            PageList pageList = (PageList) list;
            this.total = pageList.getTotal();
            this.data = pageList;
        } else {
            total = list.size();
            this.data = list;
        }
    }
}
```

**分页返回格式示例：**

```json
{
    "code": "0",
    "msg": "请求处理成功",
    "detail": "",
    "head": {},
    "body": {
        "total": 100,
        "data": []
    }
}
```

### 请求参数格式

#### 简易请求参数

只传 body 的参数请求：

```json
{
    "name": "zhangsan"
}
```

等价于：

```json
{
    "head": {},
    "body": {
        "name": "zhangsan"
    }
}
```

#### 分页请求参数

```json
{
    "head": {},
    "body": {
        "name": "zhangsan",
        "pageSize": 10,
        "pageNum": 1
    }
}
```

#### BEX 标准请求参数

```json
{
    "head": {
        "funId": "L000001"
    },
    "body": {
        "name": "zhangsan",
        "pageSize": 10,
        "pageNum": 1
    }
}
```

### 使用示例

```java
package com.szkingdom.sample.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.szkingdom.koca.core.protocol.ListResult;
import com.szkingdom.koca.core.protocol.PageListResult;
import com.szkingdom.koca.core.protocol.Result;
import com.szkingdom.sample.model.SysDictionaryItemVo;
import com.szkingdom.sample.service.SysDictionaryService;

@RestController
public class SysDictionaryController {

    @Autowired
    private SysDictionaryService sysDictionaryService;

    @GetMapping("list")
    public ListResult<SysDictionaryItemVo> query() {
        List<SysDictionaryItemVo> list = sysDictionaryService.querySysDictionaryItem2();
        return new ListResult<>(list);
    }

    @GetMapping("page")
    public PageListResult<SysDictionaryItemVo> queryPage() {
        List<SysDictionaryItemVo> list = sysDictionaryService.querySysDictionaryItem2();
        return new PageListResult<>(list);
    }

}
```

### 适配 KCXP/KCBP 返回结果集

在查询数据时，查询列表为空时仍返回列头。KOCA 协议约定，在 head 中添加 `dataColumns` 定义返回数据列头。

#### 设置数据列头

```java
import com.szkingdom.koca.core.protocol.Result;

@GetMapping("page")
public PageListResult<SysDictionaryItemVo> queryWithColumns() {
    List<SysDictionaryItemVo> list = sysDictionaryService.querySysDictionaryItem2();
    PageListResult result = new PageListResult<>(list);
    // 设置数据列头
    result.setDataColumns("col1", "col2", "col3");
    return result;
}
```

### 返回信息动态自定义

部分场景下，如相同的系统在不同客户环境中运行时，希望能够对相同的 code 自定义返回不同的信息（message 字段）。

#### 实现 ResultMsgCustomProvider 接口

```java
package com.szkingdom.koca.support.exception;

import java.util.Locale;

import com.szkingdom.koca.core.exception.ResultMessage;

public interface ResultMsgCustomProvider {

    /**
     * 获取自定义信息
     *
     * @param msgCode 信息编码
     * @param locale  系统语言
     * @return ResultMessage 接口实现，如需使用默认信息返回 null
     */
    ResultMessage getCustomResultMessage(String msgCode, Locale locale);

}
```

#### 使用示例

```java
package com.szkingdom.sample.provider;

import java.util.Locale;

import org.springframework.stereotype.Component;

import com.szkingdom.koca.core.exception.ResultMessage;
import com.szkingdom.koca.support.exception.ResultMsgCustomProvider;

@Component
public class CustomResultMsgProvider implements ResultMsgCustomProvider {

    @Override
    public ResultMessage getCustomResultMessage(String msgCode, Locale locale) {
        // 根据数据库查询结果返回自定义信息
        // 如需使用代码内默认信息，返回 null
        return null;
    }

}
```

### 配置

```xml
<dependency>
    <groupId>com.szkingdom.koca.boot</groupId>
    <artifactId>koca-boot-starter-web</artifactId>
</dependency>
```
