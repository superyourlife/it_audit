---
name: kcxp-client
description: KcxpClient 发送和接收 KCXP 消息，用于与金证通讯交换平台直接通信。
---

## KcxpClient 调用

KcxpClient 用于直接与 KCXP（金证通讯交换平台）进行消息通信，不必与 KCBP 关联。支持向 XP 队列发送消息和接收消息。

### 发送消息

```java
import com.szkingdom.koca.kcxp.KcxpClient;
import com.szkingdom.koca.kcxp.KcxpMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class KcxpClientTest {

    @Autowired
    private KcxpClient client;

    public void sendMessage() {
        Map<String, String> params = new HashMap<>();
        params.put("SERVICE_DOMAIN", "UAPSRV");
        params.put("YMT_CODE", "");

        KcxpMessage kcxpMessage = new KcxpMessage();
        kcxpMessage.setMacId("123456789012"); // macId，最开始的一串0后面的
        kcxpMessage.setFuncId("L2100408");    // 功能号
        kcxpMessage.setParams(params);        // 具体业务数据

        // 发送消息
        boolean success = client.send(kcxpMessage);
        System.out.println(success);
    }
}
```

### 监听接收消息

```java
import com.szkingdom.koca.kcxp.KcxpClient;
import com.szkingdom.koca.kcxp.MessageUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

public class KcxpReceiver {

    @Autowired
    private KcxpClient client;

    public void getMessage() throws InterruptedException {
        String msg = null;

        while (StringUtils.isEmpty(msg)) {
            // 接收消息
            msg = client.getMessageString(null);
            System.out.println(msg);

            Thread.sleep(1000);
        }

        // 将消息转换成 Map 对象
        Map<String, String> map = MessageUtils.parseAnsPacket(msg);
        System.out.println(map);
    }
}
```

### KcxpClient 接口

```java
import com.szkingdom.koca.kcxp.KcxpMessage;

public class KcxpClient {
    /**
     * 向 XP 队列发送消息。
     * @param kcxpMessage kcxp 消息体
     * @return 是否发送成功
     */
    public boolean send(KcxpMessage kcxpMessage)

    /**
     * 向 XP 队列发送消息。
     * @param serviceId serviceId
     * @param kcxpMessage kcxp 消息体（单行数据）
     * @param packetType  2 请求，3 应答
     * @param retCode  错误码
     * @param retMsg  错误消息
     * @return 是否发送成功
     */
    public boolean send(String serviceId, KcxpMessage kcxpMessage, String packetType, String retCode, String retMsg)

    /**
     * 获取指定 XP 队列内消息。
     * @param serviceId serviceId，为 null 时使用默认 serviceId
     * @return 消息字符串
     */
    public String getMessageString(String serviceId)

    /**
     * 获取 XP 消息数据，包括 msgId 等信息。
     * @param serviceId serviceId
     * @return kcxpMessage
     */
    public KcxpMessage getKcxpMessage(String serviceId)
}
```

### KcxpMessage 消息结构

```java
import java.util.Map;

public class KcxpMessage {
    /** mac id 地址，默认为中登网关 mac 地址 */
    private String macId = "123456789012";

    /** 功能号 */
    private String funcId = "L2100408";

    /** 消息头信息 */
    private String head;

    /** 结构体标识，默认 "KCXP" */
    private String strStrucId = "KCXP";

    /** group Id */
    private String groupId = "";

    /** 消息的 ID */
    private String strMsgId = "000000830001D50D24CFED1D";

    /** 消息类型 */
    private byte cbMsgType = KCXPC.KCXP_MT_DATAGRAM;

    /** 消息的生命周期，单位毫秒 */
    private int lifeTime = 10800000;

    /** 应答队列管理器名 */
    private String strReplyToMgr = "000c2973894a";

    /** 报告消息相关联的消息 ID */
    private String strCorrId = "0";

    /** 超时时间，单位秒，默认 30 秒 */
    private int timeout = 30;

    /** 数据参数 */
    private Map<String, String> params;
}
```

### 使用说明

- serviceId 对应 YAML 配置中的 `koca.kcbp.services.id`
- 调用时 serviceId 为 null，使用默认 serviceId
- 消息接收使用轮询方式，需要配合 `Thread.sleep()` 避免空转
- 使用 `MessageUtils.parseAnsPacket()` 解析响应消息为 Map
