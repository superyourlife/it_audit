---
name: tracing-web
description: 必须用于KOCA微服务应用的Web链路追踪配置. 包含依赖引入、请求/响应记录配置、结果解析策略、自定义策略实现. 适用于所有需要接入链路追踪的微服务.
---

## 依赖引入

微服务应用直接引入`koca-cloud-msa-starter`会自动依赖koca-cloud-tracing:

```xml
<dependency>
    <groupId>com.szkingdom.koca.cloud</groupId>
    <artifactId>koca-cloud-msa-starter</artifactId>
    <version>${koca.version}</version>
</dependency>
```

单独使用时引入:

```xml
<dependency>
    <groupId>com.szkingdom.koca.cloud</groupId>
    <artifactId>koca-cloud-tracing</artifactId>
    <version>${koca.version}</version>
</dependency>
```

## 必需配置

sleuth开关必须打开,否则koca-cloud-tracing配置不会加载:

```yaml
spring:
  sleuth:
    enabled: true  # 默认打开
```

## 请求/响应记录配置

```yaml
koca:
  monitor:
    trace:
      enabled: true                                              # 是否开启koca链路跟踪扩展,默认开启
      req-data-enabled: true                                     # 是否记录请求信息
      req-data-url-patterns: /*                                  # 允许记录请求信息的接口
      req-content-type: application/json,application/x-www-form-urlencoded  # 记录请求的content-type
      rep-data-enabled: true                                     # 是否记录返回信息
      rep-data-url-patterns: /*                                  # 允许记录返回信息的接口
      rep-content-type: application/json                         # 记录返回的content-type
      rep-status-strategy: KOCA                                  # 结果解析策略
```

## 结果解析策略

`rep-status-strategy`用于判断请求成功或失败:

| 策略 | 说明 |
|-----|------|
| `KOCA` | 根据koca result code判断,适用于使用koca-base标准协议的服务 |
| `HTTP` | 根据HTTP返回码判断,适用于通用响应 |
| `OTHER` | 自定义策略,需实现接口并注册 |

## 自定义结果解析策略

实现`ResponseStatusStrategy`接口:

```java
import com.szkingdom.koca.monitor.tracing.strategy.ResponseStatusStrategy;
import com.szkingdom.koca.monitor.tracing.strategy.ResponseStatus;
import com.szkingdom.koca.core.protocol.Result;
import javax.servlet.http.HttpServletResponse;

public class MyStatusStrategy implements ResponseStatusStrategy {

    @Override
    public ResponseStatus status(HttpServletResponse response, Object responseBody) {
        if (responseBody instanceof Result) {
            Result result = (Result) responseBody;
            String code = result.getCode();
            return "0".equals(code) ? ResponseStatus.success(code) : ResponseStatus.failed(code);
        } else {
            int status = response.getStatus();
            return status >= 200 && status < 300 ? ResponseStatus.success(status + "") : ResponseStatus.failed(status + "");
        }
    }
}
```

注册到Spring上下文:

```java
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MyAutoConfiguration {
    @Bean
    public ResponseStatusStrategy myResultStrategy() {
        return new MyStatusStrategy();
    }
}
```

## 支持的客户端

`spring-cloud-sleuth`原生支持:
- RestTemplate
- FeignClient
- ServiceClient(koca)
- HttpClient
- WebClient

### 禁用客户端链路

```yaml
spring:
  sleuth:
    feign:
      enabled: false        # 禁用FeignClient链路
    web:
      client:
        enabled: false      # 禁用其他Web客户端链路
```

### 禁用服务端链路

```yaml
spring:
  sleuth:
    web:
      enabled: false        # 禁用Web服务端链路
```

## 实现原理

基于Filter和ResponseBodyAdvice实现,避免多次序列化和流读取:

1. Filter doFilter前: 拦截请求参数和body,使用`ContentCachingRequestWrapper`保证body可重复读取
2. ResponseBodyAdvice: 拦截body对象写入ThreadLocal
3. Filter doFilter后: 从ThreadLocal获取body记录

## 性能影响

链路追踪不会对性能产生明显影响,无输入输出流的读取写入、无序列化反序列化操作。如需排查影响,可关闭`koca.monitor.trace.enabled`。
