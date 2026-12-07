---
name: rpc-client-multi-protocol
description: RpcClient 多协议调用，支持 HTTP、JSTP、KGBP、HARE、KCBP 等多种协议
---

## RpcClient 多协议调用

RpcClient 支持 HTTP、JSTP、KGBP、HARE、KCBP 等多种协议的统一调用，通过配置即可实现协议切换。

### 基础依赖

```xml
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-client</artifactId>
</dependency>
```

### JSTP 协议调用

JSTP（Java Socket Transfer Protocol）是基于 TCP 的直连协议。

#### 添加依赖

```xml
<dependency>
    <groupId>com.szkingdom.koca.biz</groupId>
    <artifactId>koca-rpc-jstp-client</artifactId>
</dependency>
```

#### 使用示例

```java
import com.szkingdom.koca.client.entity.RpcInvokeContext;
import com.szkingdom.koca.client.entity.RpcType;

public void jstpCall() {
    HashMap<String, Object> params = new HashMap<>();
    params.put("bizId", "123");

    // 调用JSTP协议
    rpcClient.invoke(RpcInvokeContext.builder()
            .serviceName("demo-service")
            .api("O18001001")
            .requestParam(params)
            .protocol(RpcType.JSTP.getValue())
            .build());
}
```

### KGBP 协议调用

KGBP（Kingdom Generic Business Protocol）是 KOCA 框架的通用业务协议。

#### 添加依赖

```xml
<dependency>
    <groupId>com.szkingdom.koca.biz</groupId>
    <artifactId>koca-rpc-kgbp-client</artifactId>
</dependency>
```

#### 使用示例

```java
import com.szkingdom.koca.client.entity.RpcInvokeContext;
import com.szkingdom.koca.client.entity.RpcType;
import com.szkingdom.koca.biz.jstp.KgbpConstants;

public void kgbpCall() {
    HashMap<String, Object> params = new HashMap<>();
    params.put("bizId", "123");

    // KGBP协议头信息
    HashMap<String, String> protocolHeader = new HashMap<>();
    protocolHeader.put(KgbpConstants.CUST_ID, "1");
    protocolHeader.put(KgbpConstants.NODE_ID, "1");
    protocolHeader.put(KgbpConstants.SERVICE_NAME, "testService");

    // 调用KGBP协议
    rpcClient.invoke(RpcInvokeContext.builder()
            .serviceName("demo-service")
            .api("O18001001")
            .requestParam(params)
            .protocol(RpcType.KGBP.getValue())
            .protocolHeader(protocolHeader)
            .build());
}
```

### HARE 协议调用

HARE 是 KOCA 的消息队列通道协议。

#### 添加依赖

```xml
<dependency>
    <groupId>com.szkingdom.koca.biz</groupId>
    <artifactId>koca-rpc-hare-client</artifactId>
</dependency>
```

#### 使用示例

```java
import com.szkingdom.koca.client.entity.RpcInvokeContext;
import com.szkingdom.koca.client.entity.RpcType;

public void hareCall() {
    HashMap<String, Object> params = new HashMap<>();
    params.put("bizId", "123");

    // 通过HARE通道发送消息
    rpcClient.invoke(RpcInvokeContext.builder()
            .serviceName("demo-service")
            .api("O18001001")
            .requestParam(params)
            .protocol(RpcType.HARE.getValue())
            .build());
}
```

### KCBP 协议调用

KCBP（Kingdom Core Business Protocol）通过 KCXP 发送消息。

#### 添加依赖

```xml
<dependency>
    <groupId>com.szkingdom.koca.biz</groupId>
    <artifactId>koca-rpc-kcbp-client</artifactId>
</dependency>
```

#### 使用示例

```java
import com.szkingdom.koca.client.entity.RpcInvokeContext;
import com.szkingdom.koca.client.entity.RpcType;

public void kcbpCall() {
    HashMap<String, Object> params = new HashMap<>();
    params.put("bizId", "123");

    // 通过KCXP发送KCBP消息
    rpcClient.invoke(RpcInvokeContext.builder()
            .serviceName("demo-service")
            .api("O18001001")
            .requestParam(params)
            .protocol(RpcType.KCBP.getValue())
            .build());
}
```

### 本地配置多协议实例

当一个服务同时支持多种协议时，可在本地配置中定义多个协议实例：

```yaml
koca:
  registry:
    type: local
  client:
    services:
      - name: demo
        instances:
          - host: 127.0.0.1
            instance-id: demo-1
            address-list:
              - protocol: KGBP      # 协议1
                port: 21006
              - protocol: HTTP      # 协议2
                port: 9098
```

调用时通过 `protocol` 参数选择具体协议：

```java
// 调用KGBP协议
rpcClient.invoke(RpcInvokeContext.builder()
        .serviceName("demo")
        .api("O18001001")
        .requestParam(params)
        .protocol(RpcType.KGBP.getValue())
        .build());

// 调用HTTP协议
rpcClient.invoke(RpcInvokeContext.builder()
        .serviceName("demo")
        .api("O18001001")
        .requestParam(params)
        .protocol(RpcType.HTTP.getValue())
        .build());
```

### RpcType 枚举

```java
public enum RpcType {
    HTTP("HTTP"),
    JSTP("JSTP"),
    KGBP("KGBP"),
    HARE("HARE"),
    KCBP("KCBP"),
    KGMS("KGMS"),
    FS("FS");

    private final String value;

    RpcType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
```

### 协议选择规则

当设置协议未找到或没有对应调用实现时，RpcClient 会寻找服务支持的协议来尝试调用。可通过实现 `ProtocolChooseRule` Bean 自定义协议选择规则。

**默认实现逻辑**：

1. 如果上下文中指定了 protocol，且服务支持该协议，则使用该协议
2. 如果服务不支持指定协议，则从服务支持的协议中选择第一个可用协议
3. 如果没有找到任何可用协议，抛出 `UNSUPPORTED_PROTOCOL_TYPE` 异常
