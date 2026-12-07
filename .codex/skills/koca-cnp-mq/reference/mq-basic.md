---
name: mq-basic
description: KOCA 消息队列基础配置，涵盖依赖引入、通用接口使用、Kafka/RabbitMQ/Redis配置、消息收发。
---

## 消息队列基础

### Koca MQ 特性

- 整合了 RabbitMQ、Kafka、Redis 发布订阅三种消息队列，屏蔽底层差异
- 使用通用接口，只需切换依赖便能在三种消息队列之间切换
- 支持一对一、一对多发送，接收一个或多个队列的消息
- 使用者不需要考虑 RabbitMQ 的交换机、Kafka 的分组等具体细节，只需关心统一的通道
- 支持 Kafka、RabbitMQ 的分组消费和广播消费

### 引入依赖

#### Kafka 依赖

```xml
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-mq-kafka</artifactId>
</dependency>
```

#### RabbitMQ 依赖

```xml
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-mq-rabbit</artifactId>
</dependency>
```

#### Redis 发布订阅依赖

```xml
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-mq-redis</artifactId>
</dependency>
```

### Kafka 配置

```yaml
spring:
  kafka:
    bootstrap-servers: 127.0.0.1:9092 # Kafka Broker 地址，多个以逗号分隔
    producer:
      acks: 1 # 0-不应答，1-leader应答，all-所有leader和follower应答
      retries: 3 # 发送失败重试次数
      key-serializer: org.apache.kafka.common.serialization.StringSerializer
      value-serializer: org.springframework.kafka.support.serializer.JsonSerializer
    consumer:
      auto-offset-reset: earliest # 消费者分组最初消费进度
      key-deserializer: org.apache.kafka.common.serialization.StringDeserializer
      value-deserializer: org.springframework.kafka.support.serializer.JsonDeserializer
    listener:
      missing-topics-fatal: false # Topic不存在时不报错
```

极简配置：

```yaml
spring:
  kafka:
    bootstrap-servers: 127.0.0.1:9092
    producer:
      acks: 1
    consumer:
      auto-offset-reset: earliest
    listener:
      missing-topics-fatal: false
```

### RabbitMQ 配置

```yaml
spring:
  rabbitmq:
    host: 127.0.0.1
    port: 5672
    username: guest
    password: guest
```

### 消息发送者

引入依赖后，注入 `MessageSender` Bean 即可使用：

```java
import com.szkingdom.koca.mq.MessageSender;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
public class MessageProducer {

    @Autowired
    private MessageSender messageSender;

    public void sendMessage() {
        // 向单个通道发送消息
        messageSender.sendMessage("channel", "message");

        // 向多个通道发送消息
        messageSender.sendMessage("message", "channel1", "channel2");
    }
}
```

如果同时引入多种消息队列依赖，需使用 `@Qualifier` 指定：

```java
@Qualifier("koca-mq-kafka-sender")
@Autowired
private MessageSender kafkaSender;

@Qualifier("koca-mq-rabbit-sender")
@Autowired
private MessageSender rabbitSender;
```

### MessageSender 接口

```java
import com.szkingdom.koca.mq.MessageSender;

public interface MessageSender {
    /**
     * 向单个信道发送消息
     * @param channel 指定消息发往的信道
     * @param message 要发送的消息
     */
    void sendMessage(String channel, Object message);

    /**
     * 向多个信道发送消息
     * @param channels 指定消息发往的多个信道
     * @param message 要发送的消息
     */
    void sendMessage(Object message, String... channels);
}
```

### 消息接收者

消费者类需实现 `MessageReceiver` 接口并添加 `@Component` 注解：

```java
import com.szkingdom.koca.mq.MessageReceiver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class ReceiveMessageSample implements MessageReceiver {

    private static final Logger log = LoggerFactory.getLogger(ReceiveMessageSample.class);

    @Override
    public void receiveMessage(String message, String channel) {
        log.info("receiver from channel: {}, receiveMessage: {}", channel, message);
    }

    @Override
    public String getTopic() {
        return "channel"; // 监听的通道名称
    }
}
```

### 监听多个通道

返回通道的正则表达式即可监听多个通道：

```java
@Override
public String getTopic() {
    return "channel.*"; // 使用正则匹配多个通道
}
```

### MessageReceiver 接口

```java
import com.szkingdom.koca.mq.MessageReceiver;

public interface MessageReceiver {
    /**
     * 接收通道消息
     * @param message 消息，JSON字符串，需要进行解析处理
     * @param channel 接收通道
     */
    void receiveMessage(String message, String channel);

    /**
     * 定义消息接收主题topic，支持模糊匹配
     * @return 消息主题，* 表示接收全部主题
     */
    String getTopic();
}
```

### 主题模糊匹配规则

| 模式 | 说明 |
|------|------|
| `channel` | 精确匹配单个通道 |
| `channel.*` | 匹配 `channel.` 后接一个单词 |
| `channel.#` | 匹配 `channel.` 后接任意多个单词 |
| `*` | 接收全部主题 |
| `*.admin.*` | 匹配中间包含 admin 的通道 |
