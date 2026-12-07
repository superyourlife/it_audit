---
name: tracing-biz
description: 必须用于业务层方法间调用的链路埋点. 包含依赖引入、全链路配置、bex埋点扩展策略. 适用于需要追踪业务方法调用链的场景.
---

## 依赖引入

```xml
<dependency>
    <groupId>com.szkingdom.koca.cloud</groupId>
    <artifactId>koca-cloud-tracing-biz</artifactId>
    <version>${revision}</version>
</dependency>
```

## 全链路配置

业务层埋点基于切面实现,切面范围由`packages`配置决定:

```yaml
koca:
  monitor:
    trace:
      all-trace:
        enable: on                              # 开启全链路
        packages:
          - com.szkingdom.koca.bex.demo.*       # 需要记录全链路的模块包路径
        bex:
          tag-strategy: KOCA                    # bex结果解析策略
          common-param-tag-strategy: KOCA       # bex公共参数解析策略
        status-fail-code: FAILED                # 异常链路的status值
```

## BEX埋点扩展

当默认的`KOCA`策略无法满足需求时,可使用`OTHER`策略自定义实现。

### 配置修改

```yaml
koca:
  monitor:
    trace:
      all-trace:
        bex:
          tag-strategy: OTHER                   # 自定义bex结果解析策略
          common-param-tag-strategy: OTHER      # 自定义公共参数解析策略
```

### 实现BexTagStrategy

```java
import com.szkingdom.koca.monitor.tracing.strategy.BexTagStrategy;
import com.szkingdom.koca.bex.ServiceRequest;
import com.szkingdom.koca.bex.ServiceResponse;
import java.util.Map;
import java.util.HashMap;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;

public class MyBexTagStrategy implements BexTagStrategy {

    @Override
    public Map<String, Object> tagBexInfo(ServiceRequest request, ServiceResponse response) {
        Map<String, Object> tags = new HashMap<>();
        tags.put("key", "value");
        return tags;
    }

    @Override
    public boolean needHandleException(Exception throwable) {
        try {
            JSONObject jsonObject = JSON.parseObject(throwable.getMessage());
            Integer code = jsonObject.getInteger("code");
            if (code != null && code != 100 && code != 0) {
                return true;
            }
        } catch (Exception e) {
            log.error("json解析失败");
        }
        return false;
    }
}
```

### 实现BexCommonParamTagStrategy

```java
import com.szkingdom.koca.monitor.tracing.strategy.BexCommonParamTagStrategy;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.alibaba.fastjson.JSON;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class MyCommonParamStrategy implements BexCommonParamTagStrategy {

    @Override
    public String tagValue(Map<String, Object> map) {
        if (map == null) {
            return "";
        }
        Object reqMsgHdr = map.get("reqMsgHdr");
        if (reqMsgHdr != null) {
            try {
                map.put("reqMsgHdr", new ObjectMapper().writeValueAsString(reqMsgHdr));
            } catch (JsonProcessingException e) {
                log.error(e.getMessage(), e);
            }
        }
        return JSON.toJSONString(map);
    }
}
```

### 注册Bean

```java
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BexStrategyConfig {

    @Bean
    public BexTagStrategy bexTagStrategy() {
        return new MyBexTagStrategy();
    }

    @Bean
    public BexCommonParamTagStrategy bexCommonParamTagStrategy() {
        return new MyCommonParamStrategy();
    }
}
```

## 注意事项

- `packages`配置必须准确,否则切面不会生效
- `status-fail-code`需要能够匹配AMO的`koca.amo.tracing.status-exception-reg`值
- 自定义策略必须注册到Spring上下文,否则启动会失败
