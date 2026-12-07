---
name: websocket-standard
description: KOCA WebSocket 基本常规方式，涵盖配置、SimpMessagingTemplate 使用和消息处理。
---

## 基本常规方式

KOCA 简化了 Spring Websocket 配置方式，开发人员可更快开箱使用 WebSocket。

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
    configs:
      - stompEndpoint: /chatroom       # endpoint
        simpleBroker: /room            # 广播
        destinationPrefix: /chatroom   # 匹配前缀，前端发送消息时匹配该前缀
      - stompEndpoint: /chatroom
        simpleBroker: /user            # 用户
        destinationPrefix: /user
```

### 实现 WebsocketProperties 接口

也可以通过实现接口来配置：

```java
import com.szkingdom.koca.websocket.config.WebsocketProperties;

public class CustomWebsocketProperties implements WebsocketProperties {

    @Override
    public String getStompEndpoint() {
        return "/chatroom";
    }

    @Override
    public String getDestinationPrefix() {
        return "/chatroom";
    }

    @Override
    public String getSimpleBroker() {
        return "/room";
    }
}
```

### 前端连接示例

```js
import SockJS from "sockjs-client";
import Stomp from "stompjs";

// 对应配置文件 stompEndpoint
let sockjsClient = new SockJS("/chatroom");
let stompClient = Stomp.over(sockjsClient);

stompClient.connect({}, (frame) => {
    console.log('Connected: ' + frame);
    // 订阅广播通道 = simpleBroker + 自定义字符串
    stompClient.subscribe('/room/message', (response) => {
        console.log('data: ' + JSON.parse(response.body));
    });
    // 订阅个人通道 = simpleBroker + userId + 自定义字符串
    stompClient.subscribe('/user/' + "userId" + '/message', (response) => {
        console.log('data: ' + JSON.parse(response.body));
    });
});
```

### 后端发送消息

```java
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.beans.factory.annotation.Autowired;

@Autowired
private SimpMessagingTemplate simpMessagingTemplate;

// 向广播通道发消息
public void sendBroadcast() {
    simpMessagingTemplate.convertAndSend("/room/message", "通知：下午3点开会");
}

// 向个人通道发消息
public void sendToUser(String userId) {
    // 等同于 simpMessagingTemplate.convertAndSend("/user/userId/message", "消息内容");
    simpMessagingTemplate.convertAndSendToUser(userId, "/message", "userId：开会迟到了，下不为例");
}
```

### 后端接收前端消息

```java
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WebsocketController {
    /*
     * @MessageMapping：接收客户端发送到 "destination = /room/recever" 的消息
     * @SendTo：将消息发送到所有订阅 "destination = /room/message" 的客户端
     */
    @MessageMapping("/room/recever")
    @SendTo("/room/message")
    public String serverToClient(String userMessage) {
        System.out.println("客户端发来消息：" + userMessage);
        return userMessage;
    }
}
```

### 前端发送消息

```js
// '/chatroom'在配置文件中为前缀，最后会路由到destination = /room/recever处
stompClient.send("/chatroom/room/recever", {}, "Hello World!!!");
```

### 配置项说明

| 配置项 | 说明 |
|--------|------|
| stompEndpoint | WebSocket端点 |
| simpleBroker | 消息代理 |
| destinationPrefix | 订阅前缀 |
