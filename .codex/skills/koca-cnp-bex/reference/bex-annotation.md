---
name: bex-annotation
description: Bex 注解开发方式。使用 @BexClass、@BexMethod、@BexParam 快速开发接口。
---

## Bex 注解开发

使用注解方式开发 Bex 接口，无需 XML 配置。

### 核心注解

**@BexClass** - 业务类注解，声明该类包含 Bex 接口

```java
@BexClass
@Service
public class UserService {
    // 业务方法
}
```

**@BexMethod** - 业务接口注解，声明方法为 Bex 接口

| 属性 | 说明 | 默认值 |
|------|------|--------|
| api | 接口 URL 路径 | "" |
| id | 接口标识 | - |
| name | 接口中文名 | - |
| version | 版本号 | "1.0" |
| apiType | API 类型（api/fsapi/00） | "00" |

**@BexParam** - 参数注解，指定参数名称

| 属性 | 说明 |
|------|------|
| value | 传参名称 |
| name | 参数中文名 |

### 基本用法

**参数名与传参名称一致（省略 @BexParam）：**

```java
package com.szkingdom.sample.service;

import com.szkingdom.koca.bex.annotation.BexClass;
import com.szkingdom.koca.bex.annotation.BexMethod;
import com.szkingdom.koca.core.protocol.Result;
import org.springframework.stereotype.Service;

@BexClass
@Service
public class UserService {

    @BexMethod(api = "add-user", name = "添加用户", id = "addUser")
    public Result<String> addUser(String userName) {
        Result<String> result = new Result<>();
        result.setMsg("成功添加用户：" + userName);
        return result;
    }
}
```

**请求示例：**

```json
{
    "userName": "admin"
}
```

### 参数名不一致（使用 @BexParam）

```java
@BexClass
@Service
public class UserService {

    @BexMethod(api = "get-user", name = "获取用户", id = "getUser")
    public Result<User> getUser(@BexParam(value = "userId", name = "用户ID") String id) {
        Result<User> result = new Result<>();
        result.setBody(new User(id, "用户"));
        return result;
    }
}
```

**请求示例：**

```json
{
    "userId": "001"
}
```

### 实体类参数

```java
@BexClass
@Service
public class UserService {

    @BexMethod(api = "query-user", name = "查询用户", id = "queryUser")
    public ListResult<User> queryUser(@BexParam(value = "userName") QueryUserVo queryUserVo) {
        ListResult<User> result = new ListResult<>();
        // 业务逻辑
        return result;
    }
}
```

**QueryUserVo 实体：**

```java
package com.szkingdom.sample.vo;

import lombok.Data;

@Data
public class QueryUserVo {
    private String userName;
}
```

**请求示例（两种方式都支持）：**

```json
{
    "userName": "admin"
}
```

或使用注解指定的名称：

```json
{
    "username": "admin"
}
```

### API 类型配置

```java
@BexClass(apiType = "api")      // 类级别：只能通过 /api 访问
@Service
public class ApiService {

    @BexMethod(api = "test", name = "测试", id = "test")
    public Result<String> test() {
        return new Result<>("OK");
    }

    @BexMethod(apiType = "fsapi", api = "test2", name = "测试2", id = "test2")
    public Result<String> test2() {
        // 方法级别覆盖：只能通过 /fsapi 访问
        return new Result<>("OK");
    }

    @BexMethod(apiType = "00", api = "test3", name = "测试3", id = "test3")
    public Result<String> test3() {
        // 方法级别覆盖：可通过 /api 和 /fsapi 访问
        return new Result<>("OK");
    }
}
```

### 版本号配置

```java
@BexClass
@Service
public class UserService {

    @BexMethod(api = "getUser", name = "获取用户V1", id = "getUserV1", version = "1.0")
    public Result<User> getUserV1(String userId) {
        // V1.0 实现
        return new Result<>(new User(userId, "V1用户"));
    }

    @BexMethod(api = "getUser", name = "获取用户V2", id = "getUserV2", version = "2.0")
    public Result<User> getUserV2(String userId) {
        // V2.0 实现
        return new Result<>(new User(userId, "V2用户"));
    }
}
```

**访问方式：**
- `/api/getUser` - 调用 V2.0（最新版本）
- `/api/1.0/getUser` - 调用 V1.0
- `/api/2.0/getUser` - 调用 V2.0

### 多个参数

```java
@BexClass
@Service
public class UserService {

    @BexMethod(api = "update-user", name = "更新用户", id = "updateUser")
    public Result<String> updateUser(@BexParam(value = "userId") String id,
                                     @BexParam(value = "userName") String name) {
        Result<String> result = new Result<>();
        result.setMsg("更新用户：" + id + ", " + name);
        return result;
    }
}
```

**请求示例：**

```json
{
    "userId": "001",
    "userName": "admin"
}
```
