---
name: bex-java-client
description: 使用 Java 代码调用 Bex 接口。支持本地调用和远程调用。
---

## BexClient 调用

使用 `BexClient` 在 Java 代码中调用 Bex 接口，支持本地调用和远程调用。

### 引入依赖

```xml
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-client</artifactId>
</dependency>
```

### 基本调用

**方法签名：**

```java
/**
 * 调用 Bex 接口
 *
 * @param serviceName 服务名，null 或本应用服务名进行本地调用
 * @param apiUrl      Bex api code
 * @param requestParams 请求参数
 * @return 响应结果
 */
public static Result<Object> invokeBex(String serviceName, String apiUrl, Object requestParams)
```

**本地调用：**

```java
import com.szkingdom.koca.client.bex.BexClient;
import com.szkingdom.koca.core.protocol.Result;
import java.util.HashMap;

public class BizService {

    public void doSomething() {
        // 本地调用：serviceName 传 null
        Map<String, Object> params = new HashMap<>();
        params.put("userId", "001");
        Result result = BexClient.invokeBex(null, "getUserInfo", params);

        if ("0".equals(result.getCode())) {
            Object user = result.getBody();
            // 处理返回结果
        }
    }
}
```

**远程调用：**

```java
// 调用 account 服务的 P100010 接口
Map<String, Object> params = new HashMap<>();
params.put("accountNo", "123456");
Result result = BexClient.invokeBex("account", "P100010", params);
```

### 带返回类型的调用

**方法签名：**

```java
/**
 * 调用 Bex，返回数据体 body
 *
 * @param serviceName   服务名，null 或本应用服务名进行本地调用
 * @param reqCode       Bex api code
 * @param requestParams 请求参数
 * @param classType     返回 body 类型
 * @param <T>           泛型
 * @return 响应 body，可能为 null
 */
public static <T> T invokeBex(String serviceName, String reqCode,
                               Object requestParams, Class<T> classType)
```

**使用示例：**

```java
import com.szkingdom.koca.client.bex.BexClient;
import com.szkingdom.sample.entity.User;
import java.util.HashMap;

public class BizService {

    public User getUser() {
        Map<String, Object> params = new HashMap<>();
        params.put("userId", "001");

        // 直接获取 body，自动转换为 User 类型
        User user = BexClient.invokeBex(null, "getUser", params, User.class);
        return user;
    }
}
```

### 完整示例

**调用远程服务：**

```java
package com.szkingdom.sample.service;

import com.szkingdom.koca.client.bex.BexClient;
import com.szkingdom.koca.core.protocol.Result;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

@Service
public class OrderService {

    /**
     * 创建订单，需要调用用户服务获取用户信息
     */
    public void createOrder(String userId, String productId) {
        // 调用用户服务
        Map<String, Object> params = new HashMap<>();
        params.put("userId", userId);
        Result userResult = BexClient.invokeBex("user-service", "getUserInfo", params);

        if (!"0".equals(userResult.getCode())) {
            throw new RuntimeException("获取用户信息失败：" + userResult.getMsg());
        }

        // 处理业务逻辑...
    }

    /**
     * 直接获取 body
     */
    public UserInfo getUserInfo(String userId) {
        Map<String, Object> params = new HashMap<>();
        params.put("userId", userId);

        UserInfo userInfo = BexClient.invokeBex("user-service", "getUserInfo",
                params, UserInfo.class);
        return userInfo;
    }
}
```

### 服务名配置

**本地调用：**
- serviceName 传 `null`
- serviceName 传本应用名称（通过 `spring.application.name` 配置）

**远程调用：**
- serviceName 传目标服务名称
- 需要配置注册中心（Eureka/Nacos/Zookeeper）

**注册中心配置示例：**

```yaml
spring:
  application:
    name: order-service

eureka:
  client:
    serviceUrl:
      defaultZone: http://127.0.0.1:8761/eureka/
```

### 异常处理

```java
public void safeCall() {
    Map<String, Object> params = new HashMap<>();
    Result result = BexClient.invokeBex("user-service", "getUserInfo", params);

    // 检查返回码
    if (!"0".equals(result.getCode())) {
        // 处理错误情况
        String errorCode = result.getCode();
        String errorMsg = result.getMsg();
        throw new BusinessException(errorCode, errorMsg);
    }

    // 处理正常结果
    Object body = result.getBody();
}
```
