---
name: bex-request-config
description: Bex 请求参数配置说明。包含类型校验、默认值、参数处理器等配置项。
---

## Bex 请求参数配置

### 基本配置

**请求参数配置示例：**

```xml
<bexs>
    <java-bex method="test" bean="testService" name="测试" api="test">
        <request>
            <param code="userId" name="用户ID" type="string" required="true"/>
            <param code="userName" name="用户名" type="string" required="false"/>
        </request>
    </java-bex>
</bexs>
```

**配置项说明：**

| 配置项 | 说明 | 必填 |
|--------|------|------|
| code | 内部字段名称 | 是（自定义类型可省略） |
| name | 字段中文名 | 否 |
| alias | 外部字段名称 | 否 |
| type | 字段类型 | 是 |
| required | 是否必输，默认 false | 否 |
| recursive | 是否递归（树形结构），默认 false | 否 |
| length | 字符串长度或数字最大值 | 否 |
| min | 最小值校验 | 否 |
| max | 最大值校验 | 否 |
| default-val | 默认值 | 否 |
| from | 取值来源（session） | 否 |
| source | 表达式取值，如 source="user.name" | 否 |
| dict | 字典名称（需实现 BexParamHandler） | 否 |
| handler | 参数处理器（BexParamHandler 实现） | 否 |
| spellcode | 拼音转换（设置与 code 相同时启用） | 否 |
| scale | 参数缩放比例 | 否 |
| generic-type | 泛型具体类型 | 否 |

### 简化类型配置

`type` 支持简化别名：

| type | Java 类型 |
|------|-----------|
| string | java.lang.String |
| int / _int / integer | int / java.lang.Integer |
| long / _long | long / java.lang.Long |
| float / _float | float / java.lang.Float |
| double / _double | double / java.lang.Double |
| boolean / _boolean | boolean / java.lang.Boolean |
| short / _short | short / java.lang.Short |
| byte / _byte | byte / java.lang.Byte |
| date | java.util.Date |
| decimal / bigdecimal | java.math.BigDecimal |
| biginteger | java.math.BigInteger |
| object | java.lang.Object |
| map / hashmap | java.util.Map / java.util.HashMap |
| list / arraylist | java.util.List / java.util.ArrayList |
| collection | java.util.Collection |

### 复杂对象参数

**单个对象：**

```xml
<java-bex method="singleObject" bean="testService" name="测试" api="single">
    <request>
        <param code="user" type="com.szkingdom.sample.entity.User">
            <param code="userId" name="用户ID" required="true" type="string"/>
            <param code="userName" name="用户名" required="true" type="string"/>
        </param>
    </request>
</java-bex>
```

**多个对象：**

```xml
<java-bex method="multiObject" bean="testService" name="测试" api="multi">
    <request>
        <param code="org" type="com.szkingdom.sample.entity.Org">
            <param code="orgId" name="机构ID" required="true" type="string"/>
            <param code="orgName" name="机构名称" required="true" type="string"/>
        </param>
        <param code="user" type="com.szkingdom.sample.entity.User">
            <param code="userId" name="用户ID" required="true" type="string"/>
            <param code="userName" name="用户名" required="true" type="string"/>
        </param>
    </request>
</java-bex>
```

**请求示例：**

```json
{
    "org": {
        "orgId": "001",
        "orgName": "总部"
    },
    "user": {
        "userId": "U001",
        "userName": "admin"
    }
}
```

### List 类型参数

```xml
<java-bex method="paramList" bean="testService" name="测试" api="list">
    <request>
        <param code="codes" name="编码列表" type="list" generic-type="string"/>
    </request>
</java-bex>
```

**请求示例：**

```json
{
    "codes": ["001", "002", "003"]
}
```

### Map 类型参数

```xml
<java-bex method="paramMap" bean="testService" name="测试" api="map">
    <request>
        <param code="mapData" name="Map数据" required="true" type="map"/>
    </request>
</java-bex>
```

**请求示例：**

```json
{
    "mapData": {
        "key1": "value1",
        "key2": "value2"
    }
}
```

### 自定义参数处理器

实现 `BexParamHandler` 接口：

```java
package com.szkingdom.sample.handler;

import com.szkingdom.koca.bex.entity.Bex;
import com.szkingdom.koca.bex.entity.RequestParam;
import com.szkingdom.koca.bex.handler.BexParamHandler;

public class DefaultValueHandler implements BexParamHandler {

    @Override
    public Object handle(Bex bex, RequestParam config, Object value) {
        if (value == null) {
            value = config.getDefaultVal();
        }
        return value;
    }

    @Override
    public String getName() {
        return "DefaultValueHandler";
    }

    @Override
    public int getOrder() {
        return 100;
    }
}
```

**配置使用：**

```xml
<java-bex method="handlerTest" bean="testService" name="测试" api="handler">
    <request>
        <param code="userId" name="用户ID" required="true" type="string"
               handler="DefaultValueHandler" default-val="admin"/>
        <param code="userName" name="用户名" required="true" type="string"
               handler="DefaultValueHandler" default-val="管理员"/>
    </request>
</java-bex>
```

### 参数列表复用（param-list）

从 V3.4.0 版本起支持，用于复用重复参数定义：

```xml
<bexs>
    <!-- 定义参数列表 -->
    <param-list id="common-params">
        <param code="id" name="ID" type="string"/>
        <param code="name" name="名称" type="string"/>
        <param code="tel" name="电话" type="string"/>
    </param-list>

    <!-- 引用参数列表 -->
    <java-bex api="test1" method="test1" bean="testService" name="测试1">
        <request>
            <param param-list="common-params"/>
            <param code="extra" name="额外参数" type="string"/>
        </request>
    </java-bex>
</bexs>
```

**注意事项：**
- param-list 仅对当前 XML 文件有效
- request 和 response 的 param 属性不同，建议不要混用

### 简化配置

**request 和 response 可以为空**，起到简化配置的效果。

**无参数时可省略 request：**

```xml
<!-- 不配置 request -->
<java-bex method="sayHello" bean="testService" name="问好" api="hello">
</java-bex>
```

```java
public String sayHello() {
    return "Hello";
}
```

**单个对象返回时可省略 response：**

```xml
<!-- 不配置 response，自动根据方法返回类型处理 -->
<java-bex method="getUser" bean="testService" name="获取用户" api="user">
</java-bex>
```

```java
public User getUser() {
    return new User("001", "admin");
}
```

::: warning
省略 request 配置后，缺失的参数会使用 null 或默认值；传入多余参数会导致后端出错。
:::
