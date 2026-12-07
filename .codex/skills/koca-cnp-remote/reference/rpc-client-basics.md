---
name: rpc-client-basics
description: RpcClient 基础用法，基于注册中心和本地配置的服务调用
---

## RpcClient 基础用法

RpcClient 是 KOCA 远程调用的统一入口，提供基于注册中心和本地配置的服务调用能力。

### 添加依赖

```xml
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-client</artifactId>
</dependency>
```

### 注册中心服务调用

#### 1. 添加注册中心依赖

**使用 Zookeeper 作为注册中心：**

```xml
<dependency>
    <groupId>com.szkingdom.koca.cloud</groupId>
    <artifactId>koca-cloud-registry-api-zookeeper-discovery</artifactId>
    <version>${koca-version}</version>
</dependency>
```

**使用 Eureka 作为注册中心：**

```xml
<dependency>
    <groupId>com.szkingdom.koca.cloud</groupId>
    <artifactId>koca-cloud-registry-api-eureka-discovery</artifactId>
    <version>${koca-version}</version>
</dependency>
```

**使用 Nacos 作为注册中心：**

```xml
<dependency>
    <groupId>com.szkingdom.koca.cloud</groupId>
    <artifactId>koca-cloud-registry-api-nacos-discovery</artifactId>
    <version>${koca-version}</version>
</dependency>
```

#### 2. 配置业务协议

```yaml
koca:
  discovery:
    instance:
      pack: KOCA  # 注册业务协议名
```

#### 3. 通过 API 路由调用

```java
import com.szkingdom.koca.client.rpc.client.RpcClient;
import javax.annotation.Resource;

@Service
public class RpcCallService {

    @Resource
    private RpcClient rpcClient;

    public void sampleCall() {
        HashMap<String, Object> params = new HashMap<>();
        params.put("biz_id", "123");
        params.put("g_serverid", "456");

        // 通过API路由
        rpcClient.invoke("O18001001", params);
    }
}
```

#### 4. 通过服务名路由调用

```java
public void sampleCall() {
    HashMap<String, Object> params = new HashMap<>();
    params.put("biz_id", "123");
    params.put("g_serverid", "456");

    // 通过服务名路由
    rpcClient.invoke("rpc-server", "O18001001", params);
}
```

### 本地配置服务调用

无注册中心时，通过本地配置服务实例列表来代替。

#### 1. 配置本地服务实例

```yaml
koca:
  registry:
    type: local
  client:
    services:
      - name: local-service
        pack-type: FS           # 业务协议类型
        rpc-type: HTTP          # 传输协议类型
        api-list:               # API列表
          - local-111
        instances:
          - address: 10.211.55.2:8090   # 服务实例IP和端口
```

#### 2. 通过本地配置的 API 调用

```java
public void localConfigCall() {
    HashMap<String, Object> params = new HashMap<>();
    params.put("bizId", "123");
    params.put("g_serverid", "456");

    // 通过本地配置服务API路由
    rpcClient.invoke("local-111", params);
}
```

#### 3. 通过本地配置服务名调用

```java
public void localConfigCall() {
    HashMap<String, Object> params = new HashMap<>();
    params.put("bizId", "123");
    params.put("g_serverid", "456");

    // 通过本地配置服务名路由
    rpcClient.invoke("local-service", "O18001001", params);
}
```

### 本地配置多协议实例

当一个服务同时注册了多种协议时，可通过配置多个实例实现：

#### 1. 配置多协议实例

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
              - protocol: KGBP      # 协议类型1
                port: 21006
              - protocol: HTTP      # 协议类型2
                port: 9098
```

#### 2. 调用时指定协议

```java
import com.szkingdom.koca.client.entity.RpcInvokeContext;
import com.szkingdom.koca.client.entity.RpcType;

public void localConfigCall() {
    HashMap<String, Object> params = new HashMap<>();
    params.put("bizId", "123");
    params.put("g_serverid", "456");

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
}
```

### 指定服务实例调用

需要调用特定服务实例时，可以传递实例 ID：

```java
public void specificInstanceCall() {
    HashMap<String, Object> params = new HashMap<>();
    params.put("bizId", "123");
    params.put("g_serverid", "456");

    // 通过指定实例调用
    // 格式：serviceName + ":" + instanceId + "," + api
    rpcClient.invoke("rpc-server", "10.61.60.211:8090", "O18001001", params);
}
```

### 配置说明

| 配置项 | 配置说明 |
|--------|----------|
| koca.client.enabled | 开启本地静态路由 |
| koca.client.services[0].name | 服务名 |
| koca.client.services[0].api-list | API列表 |
| koca.client.services[0].pack-type | 远程调用业务协议 |
| koca.client.services[0].rpc-type | 远程调用传输协议 |
| koca.client.services[0].instances[0].instance-id | 服务实例ID，指定实例调用时必须配置 |
| koca.client.services[0].instances[0].host | 服务主机地址 |
| koca.client.services[0].instances[0].port | 服务端口 |
| koca.client.services[0].instances[0].address | 服务地址 = host + ":" + port |
