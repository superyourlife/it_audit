---
name: rpc-client-special-scenarios
description: RpcClient 特殊调用场景，包括本地 API 短路、直连模式和 KGMS 网关代理
---

## 特殊调用场景

RpcClient 支持本地 API 短路、直连模式和网关代理等特殊调用场景，适用于不同部署和性能需求。

### 本地 API 短路

默认情况下，当服务自身提供与 `RpcClient.api` 参数相同的接口时，会直接执行本地调用，不通过注册中心查找服务。

#### 配置本地 Bex 接口

```xml
<?xml version="1.0" encoding="UTF-8"?>
<bexs>
    <java-bex id="local-api" method="local-api" bean="LocalBexService"
              name="本地API" api="local-api">
    </java-bex>
</bexs>
```

#### 本地短路调用

```java
public void localApiCall() {
    HashMap<String, Object> params = new HashMap<>();
    params.put("bizId", "123");

    // 直接调用本地的"local-api" bex接口，不经过注册中心
    rpcClient.invoke("local-api", params);
}
```

#### 自定义本地 API 判断逻辑

默认通过 Bex 上下文判断本地 API。可通过实现 `CheckLocalApi` Bean 修改该逻辑：

```java
import com.szkingdom.koca.client.rpc.CheckLocalApi;
import com.szkingdom.koca.client.entity.RpcInvokeContext;
import com.szkingdom.koca.bex.utils.BexClientUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import java.util.Objects;

@Component
public class CustomCheckLocalApi implements CheckLocalApi {

    @Override
    public boolean isLocalApi(String api) {
        return BexClientUtils.isLocalApi(api);
    }

    @Override
    public boolean isLocalService(String serviceName) {
        return !StringUtils.hasText(serviceName)
            || Objects.equals(serviceName, getLocalServiceName());
    }

    @Override
    public boolean isLocalInvoke(RpcInvokeContext context) {
        return isLocalService(context.getServiceName())
            && isLocalApi(context.getApi());
    }

    private synchronized String getLocalServiceName() {
        return AppContext.getDefaultConfigProperty("spring.application.name");
    }
}
```

### 直连模式

当不接入注册中心或需要绕过负载均衡直连指定地址时，可使用 `directInvoke` 系列方法。

#### HTTP 协议直连

```java
public void callByAddress() {
    HashMap<String, Object> params = new HashMap<>();
    params.put("bizId", "123");

    // 直连HTTP，使用配置的默认重试和超时
    rpcClient.directInvoke("10.211.55.2:8090", "O18001001", params);

    // 覆盖重试/超时并附带协议头
    HashMap<String, String> protocolHeader = new HashMap<>();
    protocolHeader.put("Authorization", "Bearer token");

    rpcClient.directInvoke("10.211.55.2:8090", "O18001001", params,
                          protocolHeader, 1, 5000);
}
```

#### 非 HTTP 协议直连

使用 `RpcInvokeContext` 指定协议和直连地址：

```java
import com.szkingdom.koca.client.entity.RpcType;

public void callDirectWithProtocol() {
    HashMap<String, Object> params = new HashMap<>();
    params.put("bizId", "123");

    rpcClient.directInvoke(RpcInvokeContext.builder()
            .serviceName("demo-service")          // 用于日志、拦截器标识
            .api("O18001001")
            .protocol(RpcType.KGBP.getValue())     // 直连协议
            .protocolConfig("10.211.55.2:21006")   // 直连地址
            .protocolHeader(new HashMap<>(0))
            .retryNum(1)
            .timeout(5000)
            .requestParam(params)
            .build());
}
```

**注意**：使用 `RpcInvokeContext` 直连时，必须指定 `protocol` 和 `protocolConfig`，否则会抛出 `UNSUPPORTED_PROTOCOL_TYPE` 异常。

#### 保留协议选择规则的直连

直连时仍保留 `ProtocolChooseRule` 的协议选择逻辑（如 KGMS 网关场景）：

```java
public void callDirectPreserveRule() {
    HashMap<String, Object> params = new HashMap<>();
    params.put("bizId", "123");

    rpcClient.directInvokePreserveChooseRule(RpcInvokeContext.builder()
            .serviceName("demo-service")
            .api("O18001001")
            .requestParam(params)
            .protocol(RpcType.KGBP)
            .build());
}
```

### 通过 KGMS 网关代理调用

如果需要通过 KGMS 网关代理消息，添加以下依赖：

#### 添加依赖

```xml
<dependency>
    <groupId>com.szkingdom.koca.biz</groupId>
    <artifactId>koca-rpc-kgms-plugin</artifactId>
</dependency>
```

#### 配置网关服务

```yaml
koca:
  rpc:
    kgms:
      enabled: true              # 引用依赖默认开启，可配置关闭
      service-name: demo-gateway  # 注册中心中KGMS的服务名
```

#### 注册中心场景

```java
public void callViaGateway() {
    HashMap<String, Object> params = new HashMap<>();
    params.put("bizId", "123");

    // 通过KGMS网关代理调用
    rpcClient.invoke(RpcInvokeContext.builder()
            .serviceName("rpc-server")
            .api("O18001001")
            .requestParam(params)
            .build());
}
```

调用时会在选择协议阶段查询并选择 KGMS 网关的协议进行调用。

#### 无注册中心场景

还需要配置 KGMS 网关地址：

```yaml
koca:
  registry:
    type: local
  client:
    services:
      - name: demo-gateway
        instances:
          - host: 127.0.0.1
            instance-id: demo-gateway-1
            address-list:
              - protocol: HTTP
                port: 8080
              - protocol: KGBP
                port: 21006
```

```java
public void callViaGatewayLocal() {
    HashMap<String, Object> params = new HashMap<>();
    params.put("bizId", "123");

    // 不连接注册中心时，使用directInvokePreserveChooseRule
    // 保留KGMS网关代理调用逻辑
    rpcClient.directInvokePreserveChooseRule(RpcInvokeContext.builder()
            .serviceName("rpc-server")
            .api("O18001001")
            .requestParam(params)
            .protocol(RpcType.KGBP)
            .build());
}
```

### 直连模式 vs 注册中心模式

| 场景 | 推荐方式 | 优势 |
|------|----------|------|
| 生产环境微服务调用 | 注册中心模式 | 自动负载均衡、服务发现、故障转移 |
| 开发测试环境 | 本地配置模式 | 无需部署注册中心，配置简单 |
| 性能敏感场景 | 直连模式 | 绕过注册中心和网络层，延迟更低 |
| 特定实例调用（监控） | 指定实例ID | 精确获取实例信息 |
| 内网高性能调用 | 直连 KGBP | TCP 长连接，性能优于 HTTP |

### 直连方法对比

| 方法 | 适用场景 | 协议要求 |
|------|----------|----------|
| `directInvoke(String address, String api, Object params, ...)` | HTTP 直连 | 默认 HTTP |
| `directInvoke(RpcInvokeContext)` | 非 HTTP 协议直连 | 必须指定 protocol 和 protocolConfig |
| `directInvokePreserveChooseRule(RpcInvokeContext)` | 直连保留协议选择 | KGMS 网关场景 |

### 配置说明

#### 超时和重试配置

```yaml
koca:
  rpc:
    timeout: 30000        # 全局超时时间（毫秒）
    retry-times: 2         # 全局重试次数
```

#### API 路径配置

```yaml
koca:
  rpc:
    api-path: /api         # 全局context path
```

#### 默认业务协议配置

```yaml
koca:
  rpc:
    default-pack-type: KOCA  # 默认业务协议类型
```
