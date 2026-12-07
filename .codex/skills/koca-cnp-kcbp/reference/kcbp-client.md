---
name: kcbp-client
description: KcbpClient 调用 LBM 服务，基于连接池管理 KCXP 连接，简化金证核心业务平台服务调用。
---

## KcbpClient 调用

KcbpClient 用于调用 KCBP（金证核心业务平台）的 LBM（Loadable Business Module）服务，通过消息队列与后端系统通信，利用连接池管理 KCXP 连接。

### 引入依赖

```xml
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-kcbp</artifactId>
</dependency>
```

### 基本调用示例

```java
import com.szkingdom.koca.kcbp.client.KcbpClient;
import com.szkingdom.koca.kcbp.model.KcbpRequest;
import com.szkingdom.koca.kcbp.model.KcbpResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class KcbpDemo {
    @Autowired
    private KcbpClient kcbpClient;

    public void test() {
        KcbpRequest request = new KcbpRequest();
        // lbm功能号
        request.setFuncId("100005");
        // 超时时间（秒）
        request.setTimeout(5);
        // 业务参数
        Map<String, Object> parameters = new HashMap<String, Object>();
        parameters.put("g_funcid", "100005");
        parameters.put("USER_ROLE", "1");
        request.setParameters(parameters);

        // 执行请求
        KcbpResponse response = kcbpClient.execute(request);
        // 对返回结果进行处理
    }
}
```

### KcbpClient 接口

```java
import com.szkingdom.koca.kcbp.client.KcbpClient;
import com.szkingdom.koca.kcbp.model.KcbpRequest;
import com.szkingdom.koca.kcbp.model.KcbpResponse;
import com.szkingdom.koca.kcbp.connection.KcbpPool;

public class KcbpClient {
    /**
     * 执行 LBM 调用。
     * @param request kcbp 请求数据
     * @return 包装后的 kcbp 应答数据
     */
    public KcbpResponse execute(KcbpRequest request) {}

    /**
     * 获取连接池信息。
     * @param serviceId 服务 ID
     */
    public KcbpPool getKcbpPool(String serviceId) {}
}
```

### KcbpRequest 请求参数

```java
import java.util.Map;
import java.util.Set;

public class KcbpRequest {
    /**
     * 服务 ID。使用指定 serviceId 时传入，为空时使用配置的默认 serviceId
     */
    private String serviceId;

    /**
     * 功能号。
     */
    private String funcId;

    /**
     * 请求参数。
     */
    private Map<String, Object> parameters;

    /**
     * 请求超时时间（秒）。
     */
    private int timeout = 0;

    /**
     * clob/blob 结果对应列名，针对大字段的处理
     */
    private Set<String> byteColumns;
}
```

### 使用说明

| 字段 | 说明 |
|------|------|
| serviceId | 指定使用的服务 ID，为空时使用默认配置 |
| funcId | LBM 功能号 |
| parameters | 业务请求参数 |
| timeout | 超时时间（秒），默认 0 表示不超时 |
| byteColumns | 需要特殊处理的大字段列名 |
