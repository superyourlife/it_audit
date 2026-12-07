---
name: websocket-unity-channel
description: KOCA WebSocket 统一发送通道方式，涵盖配置、WsMessageSender 使用和集群模式。
---

## 统一发送通道方式

统一发送通道通过约定 BizCode 区分数据使用场景，避免多次配置 WebSocket 或 destination 参数填写错误。

### 引入依赖

```xml
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-websocket</artifactId>
</dependency>
```

### 配置说明

```yaml
koca:
  websocket:
    sender:
      stomp-endpoint: /unity-socket  # 服务端websocket的endpoint，默认值/unity-socket
      simple-broker: /unity          # 订阅broker，默认值/unity
      cluster: false                 # 是否为集群，集群需引入koca的redis-mq包
      broad-topic: /broad            # 默认广播通道/broad
      redis-topic:                   # 集群模式下redis监听通道
```

### 前端连接示例

```js
import SockJS from "sockjs-client";
import Stomp from "stompjs";

// 对应配置文件 stompEndpoint
let sockjsClient = new SockJS("/unity-socket");
let stompClient = Stomp.over(sockjsClient);

stompClient.connect({}, (frame) => {
    console.log('Connected: ' + frame);
    // 订阅广播通道 = simpleBroker + broadTopic
    stompClient.subscribe('/unity/broad', (response) => {
        console.log('data: ' + JSON.parse(response.body));
    });
    // 订阅个人通道 = simpleBroker + userId
    stompClient.subscribe('/unity/' + 'userId', (response) => {
        console.log('data: ' + JSON.parse(response.body));
    });
});
```

### 后端发送消息

```java
import com.szkingdom.koca.websocket.bean.Message;
import com.szkingdom.koca.websocket.sender.WsMessageSender;
import org.springframework.beans.factory.annotation.Autowired;

@Autowired
private WsMessageSender wsMessageSender;

// 向广播通道发送消息
public void sendBroadcast() {
    Message<String> message = new Message<>();
    message.setBizCode("notice");
    message.setData("通知：周六加班");
    wsMessageSender.sendMessage(message);
}

// 向个人通道发送消息
public void sendToUser(String userId) {
    Message<String> message = new Message<>();
    message.setBizCode("user");
    message.setData("发给userId的消息");
    wsMessageSender.sendMessage(message, userId);
}
```

### 后端接收前端消息

```java
import com.szkingdom.koca.websocket.bean.Message;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WebsocketController {
    /*
     * @MessageMapping：接收 "destination = /broad/recever" 通道消息
     * @SendTo：将返回值发送到 "destination = /unity/broad" 通道
     */
    @MessageMapping("/broad/recever")
    @SendTo("/unity/broad")
    public Message<String> serverToClient(String msg) {
        System.out.println("客户端发来消息：" + msg);
        Message<String> message = new Message<>();
        message.setBizCode("notice");
        message.setData(msg);
        return message;
    }
}
```

### 前端发送消息

```js
stompClient.send("/unity/broad/recever", {}, "通知：周六加班");
```

### 集群模式配置

```yaml
koca:
  websocket:
    sender:
      cluster: true           # 开启集群模式
      redis-topic: your-topic # 配置redis监听通道
```

集群模式需要引入 koca 的 redis-mq 包。

### 配置项说明

| 配置项 | 说明 | 默认值 |
|--------|------|--------|
| stomp-endpoint | WebSocket端点 | /unity-socket |
| simple-broker | 订阅broker | /unity |
| cluster | 是否为集群模式 | false |
| broad-topic | 广播通道 | /broad |
| redis-topic | 集群模式下redis监听通道 | - |
