---
name: mq-avoid-lost
description: KOCA 消息队列消息防丢配置，涵盖发送确认、消费确认、重试机制、消息持久化、自定义消息ID。
---

## 消息防丢

Koca-mq 防丢功能目前**仅支持 RabbitMQ 和 Kafka**。组件采用发布确认和消费确认机制保证消息投递可靠性，同时采用错误主题/队列收集错误消息。

### 防丢功能特性

- 消息发送记录支持数据库持久化
- 支持生产端发送失败重试及最大重试次数配置
- 支持消息发送超时时间配置
- 支持消息发送结果存储（仅失败或全部保存）
- 支持消息发送成功记录定期清理
- 支持消费端幂等操作（内存、数据库、自定义策略）

### 引入依赖

```xml
<!-- RabbitMQ 基本依赖（和 Kafka 二选一） -->
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-mq-rabbit</artifactId>
</dependency>

<!-- Kafka 基本依赖（和 RabbitMQ 二选一） -->
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-mq-kafka</artifactId>
</dependency>

<!-- 消息发送记录持久化、幂等数据库策略实现（必须） -->
<dependency>
    <groupId>com.szkingdom.koca.admin</groupId>
    <artifactId>koca-admin-mq-client</artifactId>
</dependency>
```

### 开启防丢功能

```yaml
koca:
  mq:
    avoid-lost:
      enabled: true # 防丢开关
```

### RabbitMQ 防丢配置

```yaml
spring:
  rabbitmq:
    host: 127.0.0.1
    port: 5672
    username: guest
    password: guest
    publisher-confirm-type: correlated # 开启发布确认
    publisher-returns: true # 开启消息回退
    template:
      mandatory: true # 消息强制回退
```

### Kafka 防丢配置

```yaml
spring:
  kafka:
    bootstrap-servers: 127.0.0.1:9092
    producer:
      acks: 1 # 0-不应答，1-leader应答，all-所有应答
    listener:
      missing-topics-fatal: false
```

### 生产端发送消息

```java
import com.szkingdom.koca.mq.rabbit.RabbitSender;
import com.szkingdom.koca.mq.kafka.KafkaSender;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class MessageProducer {

    @Autowired
    private RabbitSender rabbitSender;

    @Autowired
    private KafkaSender kafkaSender;

    public void produceRabbitMessage() {
        rabbitSender.sendMessage("channel", "message");
    }

    public void produceKafkaMessage() {
        kafkaSender.sendMessage("channel", "message");
    }
}
```

### 消费端处理消息

为方便定位问题，**强制要求业务在消费消息时手动捕获异常并抛出自定义业务异常**：

```java
import com.szkingdom.koca.mq.MessageReceiver;
import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.koca.core.util.JsonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class ReceiveMessageSample implements MessageReceiver {

    private static final Logger log = LoggerFactory.getLogger(ReceiveMessageSample.class);

    @Override
    public void receiveMessage(String message, String channel) {
        log.info("receiver from channel: {}, receiveMessage: {}", channel, message);

        try {
            // 1. JSON 格式消息体反序列化
            BusinessDto businessDto = JsonUtils.fromJson(message, BusinessDto.class);

            // 2. 业务处理
            bussinessHandler(businessDto);

        } catch (Exception e) {
            log.error("消费异常，消息为：{}", message);
            // 3. 抛出合理的异常信息，方便定位问题
            throw new BizException("业务异常：" + e.getMessage());
        }
    }

    @Override
    public String getTopic() {
        return "channel";
    }
}
```

### 数据库建表

检查数据库中是否已有数据表 `koca_message_record`、`koca_message_distinct`，若没有，执行 db 文件夹下 `admin_mq` 模块的脚本。

### 防丢全量配置

```yaml
koca:
  mq:
    enabled: true # 全局开关，默认 true
    group: "" # 全局分组名称，默认为空
    # 防丢（用于生产端）
    avoid-lost:
      enabled: true # 防丢开关，默认关闭
      full-record: false # 全量记录开关，false只记录失败消息，true全部记录
      message-timeout: 300000 # 消息超时时间，默认300000ms
      clean-enabled: false # 消息定时清理开关
      message-store-time: 7 # 消息保留时间，默认7天
      clean-time: 0 0 8 ? * * # 清理任务触发时间，cron表达式
    # 重试（用于生产端）
    retry:
      enabled: true # 消息重试开关
      retry-max-attempts: 3 # 最大重试次数
```

### 自定义消息ID生成

消息ID默认为32位UUID，可自定义实现：

```java
import com.szkingdom.koca.amc.core.support.MessageIdGenerator;
import org.springframework.stereotype.Component;

@Component
public class CustomMessageIdGenerator implements MessageIdGenerator {

    @Override
    public String getMessageId(String channel) {
        // 自定义消息ID生成逻辑
        return "custom-prefix-" + UUID.randomUUID().toString().replace("-", "");
    }
}
```

接口定义：

```java
import com.szkingdom.koca.amc.core.support.MessageIdGenerator;

public interface MessageIdGenerator {
    /**
     * 获得消息的唯一标识ID
     * @param channel 发送消息的信道名（可选）
     * @return 消息ID
     */
    String getMessageId(String channel);
}
```
