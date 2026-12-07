---
name: metrics-basic
description: 必须用于KOCA微服务应用的指标采集基础配置. 包含依赖引入、prometheus端点配置、HTTP流量指标说明. 适用于所有需要接入监控的微服务.
---

## 依赖引入

微服务应用直接引入`koca-cloud-msa-starter`会自动依赖koca-metrics:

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
    <groupId>com.szkingdom.koca.boot</groupId>
    <artifactId>koca-boot-starter-actuator</artifactId>
    <version>${koca.version}</version>
</dependency>
```

## 必需配置

必须打开prometheus web端点,否则prometheus无法抓取metrics信息:

```yaml
management:
  endpoints:
    web:
      exposure:
        include: prometheus # 至少要打开prometheus的web端点并加入认证白名单
```

## 扩展配置

```yaml
koca:
  monitor:
    application:
      version: 2.1.0  # 应用的版本
    metric:
      enabled: true           # 是否开启koca metrics扩展,默认true
      url-patterns: /*        # 需要记录metrics的URI,默认/*
      metrics:
        total: true           # 是否记录koca_requests_total指标
        duration: true        # 是否记录请求耗时指标
        request-bytes: true   # 是否记录请求流量指标
        response-bytes: true  # 是否记录返回流量指标
      labels:
        koca-code: true                    # 是否记录koca result code
        koca-code-content-type: application/json  # 记录koca result code的content type
```

## HTTP流量指标

基于Servlet Filter实现,在请求前后拦截记录指标:

| 指标名称 | 类型 | 说明 |
|---------|------|------|
| `koca_requests_total` | Counter | HTTP请求数量 |
| `koca_request_duration_seconds_max` | Counter | 最大请求耗时 |
| `koca_request_duration_seconds` | Histogram | 请求耗时分布 |
| `koca_request_bytes` | Histogram | 请求流量分布 |
| `koca_response_bytes` | Histogram | 返回流量分布 |

### 指标标签

- `method`: 请求方法
- `uri`: 请求路径
- `code`: HTTP code
- `koca_code`: koca result code
- `reporter`: `source/destination`,表明流量是输入还是输出
- `protocol`: 协议,默认HTTP
- `source_service`: 源服务名
- `source_version`: 源服务版本
- `destination_service`: 目标服务名
- `destination_version`: 目标服务版本

## 客户端配置

服务间调用时需要在客户端header添加服务来源信息:

### FeignClient/ServiceClient

`KocaFeignClientRequestInterceptor`已自动处理,无需额外配置。

### RestTemplate

必须使用`KocaRestTemplateRequestInterceptor`,否则将失去传递关系:

```java
import com.szkingdom.koca.monitor.core.interceptor.KocaRestTemplateRequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;
import java.util.Collections;

@Configuration
public class RestTemplateConfig {
    @Bean
    public RestTemplate restTemplate(KocaRestTemplateRequestInterceptor interceptor) {
        RestTemplate restTemplate = new RestTemplate();
        restTemplate.setInterceptors(Collections.singletonList(interceptor));
        return restTemplate;
    }
}
```

## 最大请求耗时指标实现

`koca_request_duration_seconds_max`基于滑动时间窗口实现:
- 时间窗口数组长度: `koca.monitor.metric.metrics.duration-max-window`,默认20
- 滑动距离: `koca.monitor.metric.metrics.duration-max-expire`,单位毫秒
- 时间窗口长度 = 数组长度 * 滑动距离
