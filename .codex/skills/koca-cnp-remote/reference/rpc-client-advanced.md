---
name: rpc-client-advanced
description: RpcClient 高级特性，包括协议头、业务公参、路径定制、认证和扩展接口
---

## RpcClient 高级特性

RpcClient 提供丰富的自定义能力，包括协议头、业务公参、路径定制、认证和扩展接口。

### 添加协议头信息

通过 `protocolHeader` 参数可在远程调用时添加协议头信息。

#### KGBP 协议头

```java
import com.szkingdom.koca.client.entity.RpcInvokeContext;
import com.szkingdom.koca.client.entity.RpcType;
import com.szkingdom.koca.biz.jstp.KgbpConstants;
import org.springframework.http.HttpHeaders;

public void callWithKgbpHeader() {
    HashMap<String, Object> params = new HashMap<>();
    params.put("bizId", "123");

    // KGBP协议头信息
    HashMap<String, String> protocolHeader = new HashMap<>();
    // 方式1：通过常量类设置
    protocolHeader.put(KgbpConstants.CUST_ID, "1");
    protocolHeader.put(KgbpConstants.NODE_ID, "1");
    protocolHeader.put(KgbpConstants.SERVICE_NAME, "testService");
    // 方式2：直接使用字符串
    protocolHeader.put("custId", "1");
    protocolHeader.put("nodeId", "1");
    protocolHeader.put("serviceName", "testService");

    rpcClient.invoke(RpcInvokeContext.builder()
            .serviceName("rpc-server")
            .api("O18001001")
            .requestParam(params)
            .protocol(RpcType.KGBP.getValue())
            .protocolHeader(protocolHeader)
            .build());
}
```

#### HTTP 协议头

```java
import org.springframework.http.HttpHeaders;

public void callWithHttpHeader() {
    HashMap<String, Object> params = new HashMap<>();
    params.put("bizId", "123");

    // HTTP协议头信息
    HashMap<String, String> protocolHeader = new HashMap<>();
    // 方式1：通过HttpHeaders类设置
    protocolHeader.put(HttpHeaders.AUTHORIZATION, "eyJhbGciOiJIUzUxMiJ9...");
    protocolHeader.put(HttpHeaders.CONTENT_TYPE, "application/json");
    // 方式2：直接使用字符串
    protocolHeader.put("Authorization", "Bearer eyJhbGci...");
    protocolHeader.put("Content-Type", "application/json");

    rpcClient.invoke(RpcInvokeContext.builder()
            .serviceName("rpc-server")
            .api("O18001001")
            .requestParam(params)
            .protocol(RpcType.HTTP.getValue())
            .protocolHeader(protocolHeader)
            .build());
}
```

### 添加 Bex 公参

当 pack 类型为 `KOCA` 时，远程调用会自动添加 Bex 公参到请求中。可通过 `businessHeaders` 参数添加额外的 Bex 公参。

```java
public void callWithBexHeader() {
    HashMap<String, Object> params = new HashMap<>();
    params.put("bizId", "123");

    // Bex公参
    HashMap<String, Object> businessHeaders = new HashMap<>();
    businessHeaders.put("gUserWay", "1");
    businessHeaders.put("gUserId", "8888");

    rpcClient.invoke(RpcInvokeContext.builder()
            .serviceName("rpc-server")
            .api("O18001001")
            .requestParam(params)
            .businessHeaders(businessHeaders)
            .build());
}
```

**服务端获取公参**：

```java
import com.szkingdom.koca.bex.bean.BexContext;

public class BexService {
    public Result handle() {
        // 获取请求公参
        Map<String, Object> commonParam = BexContext.commonParam.get();
        String userId = (String) commonParam.get("gUserId");
        // ...
    }
}
```

### 指定调用协议和业务协议

#### 指定传输协议

当服务注册多协议时，可通过 `protocol` 参数设置优先使用的协议：

```java
public void callWithSpecificProtocol() {
    HashMap<String, Object> params = new HashMap<>();
    params.put("bizId", "123");

    // 设置优先通过HTTP调用
    rpcClient.invoke(RpcInvokeContext.builder()
            .serviceName("multi-protocol-service")
            .api("O18001001")
            .requestParam(params)
            .protocol(RpcType.HTTP.getValue())
            .build());
}
```

#### 指定业务协议类型

业务协议类型通过注册中心的 `pack` 字段确认。对于未注册 pack 字段的服务，可通过配置指定默认业务协议：

```yaml
koca:
  rpc:
    default-pack-type: KOCA  # 默认按KOCA格式序列化
```

**通过参数指定**：

```java
public void callWithSpecificPackType() {
    HashMap<String, Object> params = new HashMap<>();
    params.put("bizId", "123");

    // 指定使用FS消息格式
    rpcClient.invoke(RpcInvokeContext.builder()
            .serviceName("rpc-server")
            .api("O18001001")
            .packType("FS")
            .requestParam(params)
            .build());
}
```

**KOCA 消息格式**：

```json
// 请求格式
{
  "head": {
    "head1": "v1"
  },
  "body": {
    ...
  }
}

// 响应格式
{
  "code": "200",
  "msg": "请求处理成功",
  "detail": "",
  "head": {},
  "body": {}
}
```

### API 路径与版本定制

#### 配置全局 contextPath

```yaml
koca:
  rpc:
    api-path: /api  # 默认context path为/api
```

#### 调用时覆盖 contextPath

```java
public void remoteCallWithContextPath() {
    HashMap<String, Object> params = new HashMap<>();
    params.put("bizId", "123");

    // 默认调用URL：http://rpc-server:port/api/O18001001
    rpcClient.invoke(RpcInvokeContext.builder()
            .serviceName("rpc-server")
            .api("O18001001")
            .requestParam(params)
            .build());

    // 调用URL：http://rpc-server:port/base/O18001001
    rpcClient.invoke(RpcInvokeContext.builder()
            .serviceName("rpc-server")
            .contextPath("/base")
            .api("O18001001")
            .requestParam(params)
            .build());
}
```

#### 添加版本号

```java
public void remoteCallWithContextPathAndVersion() {
    HashMap<String, Object> params = new HashMap<>();
    params.put("bizId", "123");

    // 调用URL：http://rpc-server/api/1.0.0/O18001001
    rpcClient.invoke(RpcInvokeContext.builder()
            .serviceName("rpc-server")
            .api("O18001001")
            .requestParam(params)
            .version("1.0.0")
            .build());
}
```

**默认拼接格式**：`http://{ip}:{port}/{contextPath}/{version}/{apiCode}`

### 认证配置

#### 使用 koca-auth 统一认证

**添加依赖**：

```xml
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-auth-core</artifactId>
</dependency>
```

**配置**：

```yaml
koca:
  client:
    auth:
      type: koca  # 使用koca-auth统一认证中心
```

#### 透传认证信息

```yaml
koca:
  client:
    auth:
      type: spring  # 透传前端请求的认证token（默认行为）
```

#### 通过参数传递认证信息

```java
public void callWithAuthHeader() {
    HashMap<String, Object> params = new HashMap<>();
    params.put("bizId", "123");

    rpcClient.invoke(RpcInvokeContext.builder()
            .serviceName("rpc-server")
            .api("O18001001")
            .requestParam(params)
            .protocolHeader("Authorization", "Bearer eyxxxxxxxxx")
            .build());
}
```

### 扩展自定义接口

当内置行为无法满足需求时，可通过实现以下接口并注册为 Spring Bean 来自定义行为。

#### 1. 自定义消息格式（MessageFormatCustomizer）

```java
import com.szkingdom.koca.client.entity.RpcInvokeContext;
import com.szkingdom.koca.client.rpc.MessageFormatCustomizer;
import org.springframework.stereotype.Component;

@Component
public class DemoJsonCustomizer implements MessageFormatCustomizer {

    @Override
    public void customizeRequest(RpcInvokeContext context) {
        // 将请求包装成自定义协议体
        context.setRequestParam(Map.of(
            "head", Map.of("traceId", "t1"),
            "body", context.getRequestParam()
        ));
    }

    @Override
    public void toGenericResponse(Object response, RpcInvokeContext context) {
        // 将自定义响应转回Result<Object>
        Result<Object> result = (Result<Object>) response;
        context.setResponse(result);
    }

    @Override
    public String getPackType() {
        return "DEMO_JSON";  // 与packType配置保持一致
    }

    @Override
    public boolean supportProtocol(String rpcType) {
        return true;  // 或按需限制HTTP/KGBP等
    }
}
```

**使用方式**：配置 `koca.rpc.default-pack-type=DEMO_JSON` 或在 `RpcInvokeContext.setPackType("DEMO_JSON")`

#### 2. 自定义协议选择规则（ProtocolChooseRule）

```java
import com.szkingdom.koca.client.entity.RpcInvokeContext;
import com.szkingdom.koca.client.rpc.ProtocolChooseRule;
import com.szkingdom.koca.client.rpc.ProtocolProvider;
import org.springframework.stereotype.Component;

@Component
public class PreferHttpThenKgbpRule implements ProtocolChooseRule {

    @Override
    public ProtocolProvider choose(RpcInvokeContext context,
                                   Map<String, String> protocolMap,
                                   List<ProtocolProvider> supported) {
        // 先看业务显式protocol，其次HTTP，再次KGBP，最后回退默认
        if (StringUtils.hasText(context.getProtocol())) {
            return supported.stream()
                .filter(p -> p.getType().equalsIgnoreCase(context.getProtocol()))
                .findFirst()
                .orElseThrow(() -> new RpcInvokeException(
                    RpcInvokeExceptionMessage.UNSUPPORTED_PROTOCOL_TYPE,
                    context.getProtocol()));
        }

        // 优先HTTP
        for (String candidate : List.of("HTTP", "KGBP")) {
            Optional<ProtocolProvider> provider = supported.stream()
                .filter(p -> candidate.equalsIgnoreCase(p.getType())
                        && protocolMap.containsKey(candidate))
                .findFirst();
            if (provider.isPresent()) {
                return provider.get();
            }
        }

        // 保留框架默认兜底
        return new SimpleProtocolChooseRule().choose(context, protocolMap, supported);
    }
}
```

#### 3. 自定义 contextPath 处理（ContextPathHandler）

```java
import com.szkingdom.koca.client.entity.RpcInvokeContext;
import com.szkingdom.koca.client.rpc.ContextPathHandler;
import com.szkingdom.koca.client.util.ServiceUrlUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class DemoContextPathHandler implements ContextPathHandler {

    @Override
    public void handle(RpcInvokeContext context) {
        String base = "/api";
        // 优先业务传入的contextPath
        if (StringUtils.hasText(context.getContextPath())) {
            base = context.getContextPath();
        }
        context.setContextPath(ServiceUrlUtils.concatPath(List.of(base, "v2")));
    }
}
```

### RpcInvokeContext Builder

```java
RpcInvokeContext context = RpcInvokeContext.builder()
    .serviceName("service-name")          // 服务名
    .api("O18001001")                     // API编号
    .requestParam(params)                  // 请求参数
    .protocol(RpcType.HTTP.getValue())     // 传输协议
    .packType("KOCA")                      // 业务协议
    .protocolHeader(headers)               // 协议头
    .businessHeaders(commonParams)         // Bex公参
    .contextPath("/api")                   // context路径
    .version("1.0.0")                      // 版本号
    .retryNum(3)                           // 重试次数
    .timeout(5000)                         // 超时时间(ms)
    .build();
```
