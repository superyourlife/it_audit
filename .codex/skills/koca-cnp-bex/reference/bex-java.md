---
name: bex-java
description: Java Bex 开发指南。包含 XML 配置方式和注解方式两种开发模式。
---

## Java Bex 开发

Java Bex 使用 Java SpringBean 方法作为业务实现，支持 XML 配置和注解两种开发方式。

### XML 配置方式

**引入依赖：**

```xml
<dependency>
    <groupId>com.szkingdom.koca.boot</groupId>
    <artifactId>koca-boot-starter-bex</artifactId>
</dependency>
<dependency>
    <groupId>com.szkingdom.koca.boot</groupId>
    <artifactId>koca-boot-starter-web</artifactId>
</dependency>
```

**编写业务方法：**

```java
package com.szkingdom.sample.service;

import org.springframework.stereotype.Service;

@Service("java-bex-service")
public class JavaBex {

    public String sayHello() {
        return "Hello Koca Bex";
    }

    public User getUser(String userId, String userName) {
        return new User(userId, userName);
    }
}
```

**定义 Bex 接口（在 src/main/resources/bex 目录下创建 xxx-bex.xml）：**

```xml
<bexs>
    <java-bex method="sayHello" bean="java-bex-service" name="Hello KOCA" id="hello" api="hello">
    </java-bex>

    <java-bex method="getUser" bean="java-bex-service" name="获取用户" id="getUser" api="getUser">
        <request>
            <param code="userId" name="用户ID" required="true" type="string"/>
            <param code="userName" name="用户名" required="true" type="string"/>
        </request>
        <response>
            <param code="userId" name="用户ID" alias="userId"/>
            <param code="userName" name="用户名" alias="userName"/>
        </response>
    </java-bex>
</bexs>
```

**配置说明：**

#### Java Bex 专用属性

| 配置项 | 必填 | 说明 |
|--------|------|------|
| method | Y | Java 方法名 |
| bean | Y* | Spring Bean 名称（与 type 二选一） |
| type | Y* | Java 类全路径（与 bean 二选一） |

#### Bex 通用属性

| 配置项 | 必填 | 说明 |
|--------|------|------|
| api | Y | 接口 URL 路径（如 queryUserList，遵循 web URI 规范，不可有子路径，/a❌，a/b❌），不同版本可重复 |
| id | N | Bex 标识，默认与 api 相同 |
| name | Y | 接口中文名称 |
| version | N | 版本号，默认 1.0 |
| apiType | N | API 类型，默认 "00"（api/fsapi/00） |
| returnType | N | 响应数据体 body 类型 |
| paramPostProcessor | N | 请求参数后置处理器（bean name） |
| resultPostProcessor | N | 响应结果后置处理器（bean name） |
| allowEmptyString | N | 是否允许空字符串，默认 true |
| enableStoreLog | N | 是否支持调用日志存储，默认 true |
| customExt | N | 自定义扩展属性，格式如 "a=1,b=2" |
| remark | N | 备注说明 |

**请求示例：**

```bash
curl -X POST -d '{"userId":"001","userName":"admin"}' http://127.0.0.1:8080/api/getUser
```

**响应示例：**

```json
{
    "code":"0",
    "msg":"请求处理成功",
    "detail":"",
    "head":{},
    "body":{
        "userId":"001",
        "userName":"admin"
    }
}
```

### 注解开发方式

使用 `@BexClass` 和 `@BexMethod` 注解快速开发接口，无需 XML 配置。

**核心注解：**

- `@BexClass` - 业务类注解，声明该类包含 Bex 接口
- `@BexMethod` - 业务接口注解，声明方法为 Bex 接口
- `@BexParam` - 参数注解，指定参数名称和描述

**基本用法：**

```java
package com.szkingdom.sample.service;

import com.szkingdom.koca.bex.annotation.BexClass;
import com.szkingdom.koca.bex.annotation.BexMethod;
import com.szkingdom.koca.bex.annotation.BexParam;
import com.szkingdom.koca.core.protocol.Result;
import org.springframework.stereotype.Service;

@BexClass
@Service
public class AnnotationBexService {

    // 参数名与传参名称一致，可省略 @BexParam
    @BexMethod(api = "add-user", name = "添加用户", id = "addUser")
    public Result<String> addUser(String userName) {
        Result<String> result = new Result<>();
        result.setMsg("成功添加用户：" + userName);
        return result;
    }

    // 参数名与传参名称不一致，需使用 @BexParam 指定
    @BexMethod(api = "get-user", name = "获取用户", id = "getUser")
    public Result<User> getUser(@BexParam(value = "userId", name = "用户ID") String id) {
        Result<User> result = new Result<>();
        result.setBody(new User(id, "用户"));
        return result;
    }

    // 实体类参数
    @BexMethod(api = "query-user", name = "查询用户", id = "queryUser")
    public ListResult<User> queryUser(@BexParam(value = "userName") QueryUserVo queryUserVo) {
        ListResult<User> result = new ListResult<>();
        // 业务逻辑...
        return result;
    }
}
```

**注解属性说明：**

**@BexMethod：**

| 属性 | 说明 |
|------|------|
| api | 接口 URL 路径 |
| id | 接口标识 |
| name | 接口中文名 |
| version | 版本号，默认 1.0 |
| apiType | API 类型，默认 "00"（同时支持 /api 和 /fsapi） |

**@BexParam：**

| 属性 | 说明 |
|------|------|
| value | 传参名称 |
| name | 参数中文名 |

### 参数传递规则

1. **方法参数名与传参名称相同**：可省略 `@BexParam`
2. **方法参数名与传参名称不同**：必须使用 `@BexParam` 指定
3. **实体类参数**：
   - 无 `@BexParam`：使用实体类属性名
   - 有 `@BexParam`：注解定义的名称优先级更高
