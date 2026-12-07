---
name: kcbp-kesb
description: 通过 KESB（金证企业服务总线）调用 LBM 服务，支持服务域方式调用。
---

## KESB 调用

KCBP 模块支持通过 KESB（金证企业服务总线）调用 LBM 服务。KESB 调用配置与 KCBP 调用配置基本相同，区别在于发送队列和接收队列配置值不同。

### 配置说明

```yaml
koca:
  kcbp:
    services:
      - id: kesb1
        servers:
          - servername: KESB01
            host: 10.202.63.14
            port: 21000
            send-queue: req_all      # KESB 使用 req_all
            receive-queue: ans_all   # KESB 使用 ans_all
            username: KCXP00
            password: 888888
            testOnBorrow: false      # 关闭心跳检验机制
```

### KESB 配置要点

| 配置项 | KESB 特殊值 | 说明 |
|--------|------------|------|
| send-queue | req_all | KESB 发送队列 |
| receive-queue | ans_all | KESB 接收队列 |
| testOnBorrow | false | 关闭心跳检验机制 |

### 调用方式

通过 KESB 调用时，LBM 功能号前面需要加服务域，格式为：`服务域.LBM功能号`

```java
import com.szkingdom.koca.kcbp.client.KcbpClient;
import com.szkingdom.koca.kcbp.model.KcbpRequest;
import com.szkingdom.koca.kcbp.model.KcbpResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class KesbDemo {
    @Autowired
    private KcbpClient kcbpClient;

    public void callKesb() {
        KcbpRequest request = new KcbpRequest();
        // KESB 调用：服务域.LBM功能号
        request.setFuncId("KBOS.L0302800");  // KBOS 为服务域，L0302800 为 LBM 功能号
        request.setTimeout(5);

        Map<String, Object> parameters = new HashMap<>();
        parameters.put("param1", "value1");
        request.setParameters(parameters);

        // 指定使用 KESB 服务
        request.setServiceId("kesb1");

        KcbpResponse response = kcbpClient.execute(request);
    }
}
```

### 功能号格式

```
服务域.LBM功能号

示例：
- KBOS.L0302800  （KBOS 为服务域，L0302800 为功能号）
- UAPSRV.L2100408
```

### 使用场景

- 需要通过企业服务总线统一管理服务调用
- 跨系统服务集成
- 需要服务编排和路由的场景
