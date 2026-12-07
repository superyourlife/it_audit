---
name: websocket-mobile
description: KOCA WebSocket 移动端开发，涵盖 Flutter 中 STOMP 客户端的使用方法。
---

## 移动端 WebSocket 开发

KOCA 移动端采用 Flutter 开发，使用 `stomp_dart_client` 包对接后端 WebSocket。

### 安装依赖

```bash
flutter pub add stomp_dart_client
```

项目 `pubspec.yaml` 文件会添加：

```yaml
dependencies:
  stomp_dart_client: ^0.4.3
```

### 引入依赖

```dart
import 'package:stomp_dart_client/parser.dart';
import 'package:stomp_dart_client/sock_js/sock_js_parser.dart';
import 'package:stomp_dart_client/sock_js/sock_js_utils.dart';
import 'package:stomp_dart_client/stomp.dart';
import 'package:stomp_dart_client/stomp_config.dart';
import 'package:stomp_dart_client/stomp_exception.dart';
import 'package:stomp_dart_client/stomp_frame.dart';
import 'package:stomp_dart_client/stomp_handler.dart';
import 'package:stomp_dart_client/stomp_parser.dart';
```

### 客户端初始化

```dart
import 'package:stomp_dart_client/stomp.dart';
import 'package:stomp_dart_client/stomp_config.dart';
import 'package:stomp_dart_client/stomp_frame.dart';

var stompClient = StompClient(
    config: StompConfig.SockJS(
        url: "http://服务器IP:服务器Port/chatroom",  // 连接url
        onConnect: _onConnect,                       // 连接成功执行方法
        onDisconnect: _onDisconnect,                 // 断开连接执行方法
        beforeConnect: () async {                    // 建立连接前执行方法
            print('waiting to connect...');
            await Future.delayed(Duration(milliseconds: 200));
            print('connecting...');
        },
        onWebSocketError: (dynamic error) => print(error.toString()),  // 异常处理
    )
);
```

### 建立连接

```dart
stompClient.activate();
```

### 连接成功并订阅通道

```dart
import 'dart:convert';

void _onConnect(StompFrame frame) {
    print("连接成功");
    // 订阅用户通道
    stompClient.subscribe(
        destination: '/user/${this.userId}/message',
        callback: (frame) {
            res.add(json.decode(frame.body));
            print("服务端：" + frame.body);
            setState(() {});
        }
    );
    // 订阅广播通道
    stompClient.subscribe(
        destination: '/room/message',
        callback: (frame) {
            res.add(json.decode(frame.body));
            print("服务端：" + frame.body);
            setState(() {});
        }
    );
    setState(() {});
}
```

### 发送消息到后端

```dart
import 'dart:convert';

stompClient.send(
    destination: '/chatroom/room/recever',
    body: json.encode({
        "name": this.userId,
        "msg": this.msg,
        "datetime": datetime
    }),
);
```

### 断开连接

```dart
stompClient.deactivate();
```

### 断开连接回调

```dart
void _onDisconnect(StompFrame frame) {
    print("断开连接");
    setState(() {
        status = "断开连接";
    });
}
```

### 注意事项

- 后端有安全认证配置时，需开放对应路径白名单
- 前端请求代理中有 WebSocket 开关配置，需验证是否开启
