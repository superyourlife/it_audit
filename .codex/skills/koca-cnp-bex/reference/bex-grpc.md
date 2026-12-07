---
name: bex-grpc
description: Bex gRPC 远程调用。通过 gRPC 协议调用 Bex 服务。
---

## Bex gRPC 调用

bex-grpc 基于 gRPC 提供远程调用能力，已有的 Bex 接口零代码修改支持 gRPC 协议。

### 服务端配置

**引入依赖：**

```xml
<dependency>
    <groupId>szkingdom.yf.koca.base</groupId>
    <artifactId>koca-bex-grpc-server</artifactId>
    <version>${koca.version}</version>
</dependency>
```

**配置文件（使用默认配置）：**

```yaml
grpc:
  server:
    port: 9090            # gRPC 服务端口，默认 9090
```

**完整配置示例：**

```yaml
grpc:
  server:
    enableKeepAlive: false              # 是否保持连接，默认 false
    healthServiceEnabled: true          # 健康检查，默认 true
    inProcessName: yourInProcessName    # 进程内服务器名
    keepAliveTime: 60                   # 保持连接时间（秒），默认 60
    keepAliveTimeout: 20                # ping 检测超时（秒），默认 20
    maxInboundMessageSize: 4M           # 最大请求字节数，默认 4M
    permitKeepAliveTime: 5              # 客户端最长连接时长（分钟），默认 5
    permitKeepAliveWithoutCalls: false  # 无调用时是否 ping，默认 false
    port: 9090                          # 服务端口，默认 9090
    reflectionServiceEnabled: true      # 是否启用反射服务，默认 true

spring:
  application:
    name: grpc-demo     # 服务名
```

### 客户端配置

**引入依赖：**

```xml
<dependency>
    <groupId>szkingdom.yf.koca.base</groupId>
    <artifactId>koca-bex-grpc-client</artifactId>
    <version>${koca.version}</version>
</dependency>
```

**配置文件：**

```yaml
grpc:
  client:
    grpc-demo:                 # gRPC server 端服务名
      negotiationType: plaintext
```

**完整配置示例：**

```yaml
grpc:
  client:
    local-grpc-server:                    # 服务名
      address: 'static://127.0.0.1:9898'  # 地址格式
      defaultLoadBalancingPolicy: round_robin  # 负载均衡：round_robin/pick_first
      enableKeepAlive: true               # 是否保持连接，默认 false
      keepAliveTime: 60                   # 保持连接时长（秒）
      keepAliveTimeout: 20                # ping 超时（秒）
      keepAliveWithoutCalls: false        # 无调用时保持连接
      maxInboundMessageSize: 4M           # 最大消息字节数
      negotiationType: PLAINTEXT          # 连接类型：TLS/PLAINTEXT_UPGRADE/PLAINTEXT
```

**地址格式示例：**

| 格式 | 说明 |
|------|------|
| `static://10.0.0.10:9090` | 静态地址 |
| `static://10.0.0.10:9090,10.0.0.11:9090` | 多地址 |
| `dns://example.com` | DNS 解析 |
| `dns://example.com:9090` | DNS 解析指定端口 |
| `discovery://foo-service` | 服务发现 |

### 客户端调用

**使用 BexGrpcClient 调用：**

```java
import com.szkingdom.koca.bex.grpc.client.BexGrpcClient;
import com.szkingdom.koca.core.protocol.Result;
import java.util.HashMap;
import java.util.Map;

public class TestService {

    public Result testGrpc() {
        Map<String, Object> map = new HashMap<>();
        map.put("code", 1);
        return BexGrpcClient.invokeBex("grpc-demo", "bex-test", map);
    }
}
```

**方法签名：**

```java
/**
 * gRPC 调用 Bex
 *
 * @param serverName gRPC server 名称
 * @param apiCode    Bex api code
 * @param params     请求参数
 * @return 执行返回结果
 */
public static Result<Object> invokeBex(String serverName, String apiCode, Object params)
```

**特别注意：** `BexGrpcClient#invokeBex` 返回 Result 的 body 是 fastJson 对象，需要进一步处理。

**完整示例：**

```java
public void callGrpcService() {
    Map<String, Object> params = new HashMap<>();
    params.put("userId", "001");

    Result result = BexGrpcClient.invokeBex("grpc-demo", "getUserInfo", params);

    if ("0".equals(result.getCode())) {
        // body 是 fastJson 对象
        JSONObject body = (JSONObject) result.getBody();
        String userName = body.getString("userName");
        // 处理结果...
    }
}
```

### 负载均衡策略

| 策略 | 说明 |
|------|------|
| round_robin | 轮询 |
| pick_first | 选择第一个可用服务 |

```yaml
grpc:
  client:
    grpc-demo:
      defaultLoadBalancingPolicy: round_robin
```

### 安全配置（可选）

```yaml
grpc:
  client:
    grpc-demo:
      negotiationType: TLS
      security:
        clientAuthEnabled: false       # 是否客户端证书校验
        certificateChain: null         # SSL 证书链
        privateKey: null               # 证书私钥
        privateKeyPassword: null       # 私钥密码
        trustCertCollection: null      # 授信证书集合
        authorityOverride: null        # 服务端证书校验重写
        ciphers: null                  # 加密组件
        protocols: null                # 传输层协议
```
