---
name: bex-dubbo
description: Bex Dubbo 远程调用。通过 Dubbo 协议调用 Bex 服务。
---

## Bex Dubbo 调用

bex-dubbo 基于 Dubbo 提供远程调用能力，已有的 Bex 接口无需改动即可通过 Dubbo 调用。

### 服务端配置

**引入依赖：**

```xml
<dependency>
    <groupId>szkingdom.yf.koca.base</groupId>
    <artifactId>koca-bex-dubbo-server</artifactId>
</dependency>
```

**配置文件：**

```yaml
spring:
  application:
    name: bex-dubbo-server    # 必须配置，否则运行报错

dubbo:
  registry:
    address: spring-cloud://127.0.0.1   # 注册中心地址
    # zookeeper: zookeeper://127.0.0.1:2181
    # nacos: nacos://127.0.0.1:8848
```

**定义 Bex 接口：**

```xml
<java-bex method="BexDubboTest" bean="demoServiceImpl" name="Dubbo测试"
          id="BexDubboTest" api="BexDubboTest">
    <response>
        <param code="userName" name="登录用户" alias="userName"/>
        <param code="userId" name="用户ID" alias="userId"/>
    </response>
</java-bex>
```

**业务方法：**

```java
package com.szkingdom.sample.service;

import com.szkingdom.sample.entity.User;

@Service("demoServiceImpl")
public class DemoServiceImpl {

    public User BexDubboTest() {
        return new User("demo22", "demo22");
    }
}
```

### 客户端配置

**引入依赖：**

```xml
<dependency>
    <groupId>szkingdom.yf.koca.base</groupId>
    <artifactId>koca-bex-dubbo-client</artifactId>
</dependency>
```

**配置文件：**

```yaml
dubbo:
  registry:
    address: spring-cloud://127.0.0.1
```

### 客户端调用

**使用 BexDubboClient 调用：**

```java
import com.szkingdom.koca.bex.dubbo.client.BexDubboClient;
import com.szkingdom.koca.core.protocol.Result;
import java.util.HashMap;

public class TestService {

    public Result<Object> testBexDubbo() {
        return BexDubboClient.invokeBex("bexDubboServer", "BexDubboTest", new HashMap<>());
    }
}
```

**方法签名：**

```java
/**
 * Dubbo 调用 Bex
 *
 * @param serverName 服务端应用名称
 * @param apiCode    Bex api code
 * @param params     请求参数
 * @return 执行返回结果
 */
public static Result<Object> invokeBex(String serverName, String apiCode, Object params)
```

**请求示例：**

```json
{}
```

**响应示例：**

```json
{
    "code": "0",
    "msg": "服务执行成功",
    "detail": "",
    "head": {},
    "body": {
        "userName": "demo22",
        "userId": "demo22"
    }
}
```

### 无参数调用

对于不需要入参的 Bex 服务，传入 null 即可：

```java
Result result = BexDubboClient.invokeBex("bexDubboServer", "noParamBex", null);
```

### 注册中心配置

**Eureka：**

```yaml
dubbo:
  registry:
    address: spring-cloud://127.0.0.1
```

**Zookeeper：**

```yaml
dubbo:
  registry:
    address: zookeeper://127.0.0.1:2181
```

**Nacos：**

```yaml
dubbo:
  registry:
    address: nacos://127.0.0.1:8848
```
