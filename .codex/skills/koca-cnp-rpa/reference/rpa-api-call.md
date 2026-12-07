---
name: rpa-api-call
description: KOCA RPA 接口调用，涵盖 RpaRequestService 使用、KRpaApiEnum 枚举、RpaApi 接口自定义实现。
---

## 接口调用

除了调用流程外，KOCA RPA 额外提供了调用 K-RPA 服务端接口的组件，可按需使用。

### 注入 RpaRequestService

```java
import com.szkingdom.koca.rpa.RpaRequestService;
import org.springframework.beans.factory.annotation.Autowired;

@Autowired
RpaRequestService rpaRequestService;
```

### RpaRequestService 接口

```java
import com.szkingdom.koca.rpa.RpaApi;
import java.util.Map;

/**
 * 调用 RPA 的接口
 */
public interface RpaRequestService {

    /**
     * 调用一个 RPA 接口，并返回 Map 类型的调用结果
     * @param rpaApi 提供调用接口信息的类
     * @param params 调用该 RPA 接口的传参
     * @return 调用结果
     */
    Map<String, Object> executeRpa(RpaApi rpaApi, Object... params);

    /**
     * 调用一个 RPA 接口，并返回指定类型的调用结果
     * @param rpaApi 提供调用接口信息的类
     * @param clazz 指定的返回类型
     * @param params 调用该 RPA 接口的传参
     * @return 调用结果
     */
    <T> T executeRpa(RpaApi rpaApi, Class<T> clazz, Object... params);
}
```

### 使用预置接口（KRpaApiEnum）

`KRpaApiEnum` 枚举类中已提供查询流程、查询节点、执行流程等接口：

```java
import com.szkingdom.koca.rpa.RpaRequestService;
import com.szkingdom.koca.rpa.krpa.KRpaApiEnum;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.HashMap;
import java.util.Map;

@Autowired
RpaRequestService rpaRequestService;

public void queryFlowObjectInfo(String flowId) {
    Map<String, Object> param = new HashMap<>();
    param.put("FlowID", flowId);
    Map<String, Object> result = rpaRequestService.executeRpa(KRpaApiEnum.GET_FLOW_OBJECT_INFO, param);
}
```

### 自定义实现 RpaApi 接口

如需调用的接口 `KRpaApiEnum` 不包含，可自行实现 `RpaApi` 接口：

```java
import com.szkingdom.koca.rpa.RpaApi;

/**
 * RPA 接口定义
 */
public interface RpaApi {

    /**
     * 返回模块名
     * @return 模块名
     */
    String getModel();

    /**
     * 返回 api
     * @return api
     */
    String getApi();

    /**
     * 返回调用 uri
     * @return uri
     */
    String getUri();
}
```

#### 自定义接口实现示例

```java
import com.szkingdom.koca.rpa.RpaApi;

public enum CustomRpaApi implements RpaApi {

    CUSTOM_QUERY("module", "api", "/custom/query");

    private final String model;
    private final String api;
    private final String uri;

    CustomRpaApi(String model, String api, String uri) {
        this.model = model;
        this.api = api;
        this.uri = uri;
    }

    @Override
    public String getModel() {
        return model;
    }

    @Override
    public String getApi() {
        return api;
    }

    @Override
    public String getUri() {
        return uri;
    }
}
```

### 参数说明

调用时，参数应为 Map 类型或对象类型，组件会自动将传入的参数转换成 K-RPA 接收的参数格式。

### 完整调用示例

```java
import com.szkingdom.koca.rpa.RpaRequestService;
import com.szkingdom.koca.rpa.krpa.KRpaApiEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

@Service
public class RpaApiService {

    @Autowired
    private RpaRequestService rpaRequestService;

    /**
     * 查询流程节点信息
     */
    public Map<String, Object> getFlowObjectInfo(String flowId) {
        Map<String, Object> param = new HashMap<>();
        param.put("FlowID", flowId);
        return rpaRequestService.executeRpa(KRpaApiEnum.GET_FLOW_OBJECT_INFO, param);
    }

    /**
     * 查询并转换为指定类型
     */
    public FlowInfo getFlowInfo(String flowId) {
        Map<String, Object> param = new HashMap<>();
        param.put("FlowID", flowId);
        return rpaRequestService.executeRpa(KRpaApiEnum.GET_FLOW_OBJECT_INFO, FlowInfo.class, param);
    }
}
```
