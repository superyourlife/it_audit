---
name: declarative-interface-call
description: 基于 Feign 封装的声明式接口调用，支持本地和远程调用透明切换
---

## 声明式接口调用

KOCA 的声明式接口调用基于 Feign 封装，提供类似 OpenFeign 的开发体验，同时支持本地和远程调用透明切换。

### 添加依赖

```xml
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-client</artifactId>
</dependency>
```

### 基本用法

#### 1. 定义接口

```java
import com.szkingdom.koca.client.ServiceClient;
import com.szkingdom.koca.core.protocol.Result;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@ServiceClient("${proivder.service:provider}")
public interface SampleClient {
    @GetMapping("/query")
    List<Coffee> queryAll();

    @PostMapping("/add")
    void addCoffee(@RequestBody Coffee coffee);

    @PutMapping("/coffee/{id}")
    ResponseEntity<Coffee> getCoffeeByName(@PathVariable("id") String name);

    @PostMapping("/sample/info")
    Result getInfo(@RequestBody Map params);
}
```

#### 2. 启用声明式调用

在启动类添加 `@EnableServiceClients` 注解：

```java
import com.szkingdom.koca.client.EnableServiceClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@EnableServiceClients
@SpringBootApplication
public class ConsumerApplication {
    public static void main(String[] args) {
        SpringApplication.run(ConsumerApplication.class, args);
    }
}
```

#### 3. 注入并使用

```java
import com.szkingdom.koca.core.protocol.Result;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;

@Service
public class SampleService {

    @Resource
    private SampleClient sampleClient;

    public Result doService() {
        Map<String, String> map = new HashMap(16);
        map.put("code", "10000");
        Result result = sampleClient.getInfo(map);
        return result;
    }
}
```

### 配置本地服务信息

无注册中心时，需要在 `application.yml` 中配置服务实例信息：

```yaml
koca:
  registry:
    type: local
  client:
    services:                      # 本地维护服务信息
      - name: coffee              # 服务名
        instances:                 # 服务实例
          - address: 127.0.0.1:8083   # 服务实例IP和端口
          - address: 127.0.0.1:8084

# 配置提供方地址（用于 @ServiceClient 占位符）
provider:
  service: provider
  ribbon:
    listOfServers: 127.0.0.1:8081   # 配置服务路由地址（兼容 ribbon）
```

### 动态构建客户端

使用 `ServiceClientBuilder` 可以更灵活地构建客户端，支持动态服务名和 URL 前缀：

```java
import com.szkingdom.koca.client.ServiceClientBuilder;
import com.szkingdom.koca.core.protocol.ListResult;

@RestController
@Validated
public class ServiceClientController {

    @GetMapping("/test-service-client")
    public ListResult<RoleInfoResultVo> test() {
        RoleInfoClient client = ServiceClientBuilder.newBuilder(RoleInfoClient.class, "admin")
                .path("admin")
                .build();
        ListResult<RoleInfoResultVo> list = client.queryRole(new RoleParamVo());
        return list;
    }
}
```

### 指定服务实例调用

需要调用特定实例时（如服务监控场景），使用 `ServiceClientContext` 设置实例 ID：

```java
import com.szkingdom.koca.client.ServiceClientContext;

public class ServiceClientController {

    @Autowired
    private RoleInfoClient client;

    @GetMapping("/test-service-client")
    public ListResult<RoleInfoResultVo> test(@RequestParam String instanceId) {
        // 这里的instanceId可以通过服务发现接口获取
        // 可以传入多个实例ID，会依次调用
        ServiceClientContext.setInstanceIds(instanceId);

        ListResult<RoleInfoResultVo> list = client.queryRole(new RoleParamVo());
        return list;
    }
}
```

### 广播式调用

需要调用服务下所有实例时（如刷新缓存场景），使用广播式调用：

```java
import com.szkingdom.koca.client.ServiceClientContext;

public class ServiceClientController {

    @Autowired
    private RoleInfoClient client;

    @GetMapping("/test-service-client")
    public ListResult<RoleInfoResultVo> test() {
        // 广播式调用
        ServiceClientContext.setLoadBalance(false);

        ListResult<RoleInfoResultVo> list = client.queryRole(new RoleParamVo());
        // 注意：广播式调用的返回结果不能保证是业务需要的
        return list;
    }
}
```

**注意**：广播式调用不推荐在需要获取业务返回结果的场景使用。

### 接口实现模块

服务提供方需要实现接口并添加 `@Primary` 注解，避免 Bean 冲突：

```java
import org.springframework.web.bind.annotation.*;
import org.springframework.stereotype.Controller;
import org.springframework.context.annotation.Primary;

@RestController
@Primary  // 添加@Primary，确保在引入实现模块时不报bean冲突
public class SampleClientImpl implements SampleClient {
    @Override
    public Result getInfo(Map params) {
        LogUtils.info("参数:{}", params);
        return Result.success("调用getInfo执行成功");
    }
}
```

### 超时配置

```yaml
feign:  # 远程调用全局超时配置，V1.8.1生效
  client:
    config:
      default:
        connectTimeout: 20000          # 连接超时时间，单位毫秒
        readTimeout: 50000             # 读取超时时间，单位毫秒
        retryer: feign.Retryer.Default  # 设置重试处理器，默认不重试
```
