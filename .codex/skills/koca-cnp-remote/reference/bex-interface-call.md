---
name: bex-interface-call
description: BexClient 远程调用能力，支持本地调用、远程调用、多版本号调用和 HTTP2 协议
---

## Bex 接口调用

BexClient 提供 Bex 业务执行引擎的远程调用能力，支持本地调用、远程调用和多版本号调用。

### 基本调用方法

```java
import com.szkingdom.koca.client.bex.BexClient;
import com.szkingdom.koca.core.protocol.Result;
```

#### 1. 本地调用

```java
// serviceName传null或本应用服务名进行本地调用
Result result = BexClient.invokeBex(null, "cf-confirm-check-biz-lock", new HashMap<>());
```

#### 2. 远程调用

```java
// 调用account服务的P100010接口
Result result = BexClient.invokeBex("account", "P100010", requestParams);
```

#### 3. 直接获取返回 body

```java
// 调用Bex，返回数据体body
User user = BexClient.invokeBex("account", "P100010", requestParams, User.class);
```

### API 方法

#### invokeBex - 基础调用

```java
/**
 * 调用bex
 *
 * @param serviceName 服务名，传null或本应用服务名进行本地调用
 * @param apiUrl bex api code
 * @param requestParams 请求参数
 * @return 响应结果
 */
public static Result<Object> invokeBex(String serviceName, String apiUrl, Object requestParams)
```

#### invokeBex(Class) - 返回指定类型

```java
/**
 * 调用Bex，返回数据体body
 *
 * @param serviceName 服务名，传null或本应用服务名进行本地调用
 * @param reqCode bex api code
 * @param requestParams 请求参数
 * @param classType 返回body类型
 * @param <T> 泛型
 * @return 响应body可能为null
 * @since 1.3
 */
public static <T> T invokeBex(String serviceName, String reqCode, Object requestParams, Class<T> classType)
```

#### invokeBexWithVersion - 多版本号调用

```java
/**
 * 调用多版本号的bex
 *
 * @param serviceName 服务名，为null时进行本地调用
 * @param apiUrl 接口方法路径
 * @param version bex版本号
 * @param requestParams 请求参数
 * @return 响应结果
 * @since 3.3.0
 */
public static Result<Object> invokeBexWithVersion(String serviceName, String apiUrl, String version, Object requestParams)
```

```java
/**
 * 调用多版本号的Bex，返回数据体body
 *
 * @param serviceName 服务名，为null时进行本地调用
 * @param reqCode 接口路径或者bex api编号
 * @param version 接口版本号
 * @param requestParams 请求参数
 * @param classType 返回body类型
 * @param <T> 泛型
 * @return 响应body可能为null
 * @since 3.3.0
 */
public static <T> T invokeBexWithVersion(String serviceName, String reqCode, String version,
                                        Object requestParams, Class<T> classType)
```

### 多版本号调用示例

```java
// 调用account服务的P100010接口的1.2版本
Result result = BexClient.invokeBexWithVersion("account", "P100010", "1.2", requestParams);

// 调用并返回指定类型
User user = BexClient.invokeBexWithVersion("account", "P100010", "1.2", requestParams, User.class);
```

### HTTP2 协议支持

要支持 HTTP2 协议调用 Bex 接口，需要：

#### 1. 添加依赖

```xml
<dependency>
    <groupId>com.squareup.okhttp3</groupId>
    <artifactId>okhttp</artifactId>
</dependency>
```

#### 2. 配置接口级服务注册

**对于 Bex 接口，需以接口级服务注册的方式注册到注册中心，且注册信息的调用协议为 "HTTP2" 即可。**

### Local + Remote 兼容调用

通过模块化设计实现同一套接口代码兼容本地和远程调用：

#### 模块划分

- **接口定义模块**（provider-sample）：只包含接口定义
- **接口实现模块**（provider-impl-sample）：包含接口实现
- **接口调用模块**（consumer-sample）：消费接口

#### 远程调用模式

调用模块引入接口定义模块：

```xml
<dependency>
    <groupId>szkingdom.yf.sample</groupId>
    <artifactId>provider-sample</artifactId>
    <version>${sample.version}</version>
</dependency>
```

```yaml
# application.yml
provider:
  service: provider  # 指向服务提供者
```

```java
@Service
public class SampleService {
    @Resource
    private SampleClient sampleClient;

    @Value("${provider.service}")
    private String sampleServiceName;

    public Result doBex() {
        Map<String, Object> map = new HashMap(16);
        map.put("code", 10000);
        map.put("name", "复核");
        // 远程调用
        Result result = BexClient.invokeBex(sampleServiceName, "bex-test", map);
        return result;
    }
}
```

#### 本地调用模式

调用模块引入接口实现模块：

```xml
<dependency>
    <groupId>szkingdom.yf.sample</groupId>
    <artifactId>provider-impl-sample</artifactId>
    <version>${sample.version}</version>
</dependency>
```

```yaml
# application.yml
provider:
  service: demo-consumer  # 修改为本应用服务名
```

```java
@Service
public class SampleService {
    @Resource
    private SampleClient sampleClient;

    @Value("${provider.service}")
    private String sampleServiceName;

    public Result doBex() {
        Map<String, Object> map = new HashMap(16);
        map.put("code", 10000);
        map.put("name", "复核");
        // serviceName为本应用名时进行本地调用
        Result result = BexClient.invokeBex(sampleServiceName, "bex-test", map);
        return result;
    }
}
```

#### 接口实现模块 Bex 配置

```xml
<!-- java-bex.xml -->
<?xml version="1.0" encoding="UTF-8"?>
<bexs>
    <java-bex api="bex-test" id="bex-test" method="checkBizLock"
              bean="java-child-one-bex-service" name="通用复核-检查复核锁">
        <request>
            <param code="code" name="复核功能号" required="false" type="string"
                   handler="core-bex-param-basic-validation-handler" />
            <param code="name" name="名称" required="false" type="string"/>
        </request>
    </java-bex>
</bexs>
```

```java
@Service("java-child-one-bex-service")
public class JavaChildOneBex {
    public MockUser checkBizLock(MockUser mockUser) {
        System.out.println("child one");
        if (mockUser.getCode() == null) {
            throw new BaseRuntimeException(new MutableCodeMessage("190111", "code不能为空"));
        }
        return mockUser;
    }
}
```

**关键优势**：业务调用端无需关注接口实现方式，根据依赖关系自动确定调用方式（本地或远程）。
