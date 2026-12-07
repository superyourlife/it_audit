---
name: websocket-event-listener
description: KOCA WebSocket 事件监听，涵盖用户连接、断开连接事件的监听和处理。
---

## 事件监听

可应用于 WebSocket 在线用户信息管理、统计在线用户数量等场景。

### 监听用户连接事件

用户连接成功事件：`SessionConnectedEvent`

```java
import org.springframework.context.ApplicationListener;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.stereotype.Component;

@Component
public class SessionConnectedEventListener implements ApplicationListener<SessionConnectedEvent> {

    @Override
    public void onApplicationEvent(SessionConnectedEvent sessionConnectedEvent) {
        System.out.printf("----------%s----------\n", "SessionConnectedEvent");
        System.out.println(sessionConnectedEvent);
    }
}
```

### 前端传递自定义信息

前端建立连接时，可传递自定义信息：

```javascript
stompClient.connect({"username":"oldwu"}, (frame) => {
    // 连接成功回调
});
```

### 连接事件信息解析

后端控制台可观察到以下信息：

```
----------SessionConnectedEvent----------
SessionConnectedEvent[GenericMessage [payload=byte[0], headers={
    simpMessageType=CONNECT_ACK,
    simpConnectMessage=GenericMessage [payload=byte[0], headers={
        simpMessageType=CONNECT,
        stompCommand=CONNECT,
        nativeHeaders={username=[oldwu], accept-version=[1.1,1.0], heart-beat=[10000,10000]},
        simpSessionAttributes={},
        simpHeartbeat=[J@370b099,
        simpSessionId=3ndxmvys
    }],
    simpSessionId=3ndxmvys
}]]
```

**关键字段**：
- `nativeHeaders`：前端建立连接的参数
- `simpSessionId`：用户 sessionId，可用作客户端标识

### 监听用户断开连接事件

用户断开连接事件：`SessionDisconnectEvent`

```java
import org.springframework.context.ApplicationListener;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import org.springframework.stereotype.Component;

@Component
public class SessionDisconnectEventListener implements ApplicationListener<SessionDisconnectEvent> {

    @Override
    public void onApplicationEvent(SessionDisconnectEvent sessionDisconnectEvent) {
        System.out.printf("----------%s----------\n", "sessionDisconnectEvent");
        System.out.println(sessionDisconnectEvent);
    }
}
```

### 断开连接事件信息解析

用户断开连接时，后端控制台可观察到：

```
----------sessionDisconnectEvent----------
SessionDisconnectEvent[sessionId=3ndxmvys, CloseStatus[code=1000, reason=null]]
```

**关键字段**：
- `sessionId`：与建立连接时的 `simpSessionId` 一致，可用作用户下线时的标识
- `CloseStatus`：关闭状态码和原因

### 应用场景

- 在线用户信息管理
- 统计在线用户数量
- 用户上下线日志记录
- 资源清理和释放
