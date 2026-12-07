---
name: mq-kafka-advanced
description: KOCA Kafka 高级配置，涵盖批量发送、批量消费、多Topic监听、正则匹配Topic、原生API使用。
---

## Kafka 高级配置

### Kafka 基本概念

| 概念 | 说明 |
|------|------|
| Producer | 消息生产者，向 Topic 发布消息 |
| Consumer | 消息消费者，订阅 Topic 并处理消息 |
| Consumer Group | 逻辑概念，同一 Topic 对不同 Group 广播，同 Group 内只有一个 Consumer 消费 |
| Broker | Kafka 集群中的节点 |
| Topic | 消息类别，对数据进行区分 |
| Partition | 数据存储基本单位，同一 Partition 内消息有序 |
| Replication | 副本，多个 Replica 数据一般相同 |

### 原生 Spring Kafka 依赖

如需使用原生 Kafka API：

```xml
<dependency>
    <groupId>org.springframework.kafka</groupId>
    <artifactId>spring-kafka</artifactId>
</dependency>
```

### 批量发送消息

Kafka 提供 RecordAccumulator 消息收集器，满足任一条件即批量发送：
- **数量**：`batch-size` 超过收集的消息最大条数
- **空间**：`buffer-memory` 超过收集的消息最大内存
- **时间**：`linger.ms` 超过收集的最大等待时长

```yaml
spring:
  kafka:
    producer:
      batch-size: 16384 # 每次批量发送消息的最大数量
      buffer-memory: 33554432 # 每次批量发送消息的最大内存
      properties:
        linger:
          ms: 30000 # 批处理延迟时间上限（毫秒）
```

### 批量消费消息

```yaml
spring:
  kafka:
    consumer:
      fetch-max-wait: 10000 # poll 一次拉取的阻塞最大时长（毫秒）
      fetch-min-size: 10 # poll 一次消息拉取的最小数据量（字节）
      max-poll-records: 100 # poll 一次消息拉取的最大数量
    listener:
      type: BATCH # 监听器类型：SINGLE（单条）/ BATCH（批量）
      missing-topics-fatal: false
```

### 使用 KafkaTemplate 发送消息

```java
import org.apache.kafka.clients.producer.RecordMetadata;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;
import org.springframework.util.concurrent.ListenableFuture;
import org.springframework.util.concurrent.ListenableFutureCallback;

import javax.annotation.Resource;
import java.util.concurrent.ExecutionException;

@Component
public class DemoProducer {

    @Resource
    private KafkaTemplate<Object, Object> kafkaTemplate;

    // 同步发送
    public SendResult<Object, Object> syncSend(Integer message) throws ExecutionException, InterruptedException {
        return kafkaTemplate.send("TOPIC_01", message).get();
    }

    // 异步发送
    public ListenableFuture<SendResult<Object, Object>> asyncSend(Integer message) {
        return kafkaTemplate.send("TOPIC_01", message);
    }
}
```

### 异步发送回调

```java
import org.springframework.util.concurrent.ListenableFutureCallback;

producer.asyncSend(message).addCallback(new ListenableFutureCallback<SendResult<Object, Object>>() {

    @Override
    public void onFailure(Throwable e) {
        log.info("发送异常: {}", e.getMessage());
    }

    @Override
    public void onSuccess(SendResult<Object, Object> result) {
        log.info("发送成功: {}", result);
    }
});
```

### @KafkaListener 监听消息

```java
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class DemoConsumer {

    @KafkaListener(topics = "TOPIC_01", groupId = "TOPIC_01-consumer-group")
    public void onMessage(Integer message) {
        log.info("接收消息: {}", message);
    }

    // 接收 ConsumerRecord 获取更多信息
    @KafkaListener(topics = "TOPIC_02")
    public void onMessageWithRecord(ConsumerRecord<String, String> record) {
        log.info("topic: {}, partition: {}, offset: {}, message: {}",
                record.topic(), record.partition(), record.offset(), record.value());
    }
}
```

### 监听多个 Topic

#### 使用数组指定多个 Topic

```java
@KafkaListener(topics = {"TOPIC_01", "TOPIC_02", "TOPIC_03"},
               groupId = "multi-topic-consumer")
public void onMultiTopicMessage(String message) {
    log.info("接收消息: {}", message);
}
```

#### 使用正则表达式匹配 Topic

```java
@KafkaListener(topicPattern = "TOPIC_0.", id = "pattern-consumer")
public void onPatternMessage(String message) {
    log.info("接收消息: {}", message);
}
```

::: warning
使用 `topicPattern` 时，需要配置 `id` 属性作为 groupId（当没有配置 groupId 时）。
:::

### 常用正则表达式

| 元字符 | 含义 | 示例 |
|--------|------|------|
| `.` | 除换行外的任意单个字符 | `TOPIC_0.` 匹配 TOPIC_01、TOPIC_02 |
| `[]` | 范围 | `[a-z]` 任意小写字母 |
| `*` | 0到多次 | `[0-9]*` 0个或多个数字 |
| `+` | 1到多次 | `[0-9]+` 至少1个数字 |
| `?` | 0或1次 | `[a-z]?` 0或1个小写字母 |
| `|` | 或 | `a|b` a 或 b |

### 指定分区消费

```java
@KafkaListener(topicPartitions = {
    @TopicPartition(topic = "TOPIC_01", partitions = {"0", "1"}),
    @TopicPartition(topic = "TOPIC_02", partitionOffsets = @PartitionOffset(partition = "0", initialOffset = "100"))
})
public void onPartitionMessage(String message) {
    log.info("接收消息: {}", message);
}
```

### 消费重试

Spring-Kafka 提供消费重试机制。消费失败时会重新投递消息，达到最大重试次数后进入死信队列。

```yaml
spring:
  kafka:
    listener:
      ack-mode: manual # 手动确认模式
```

### 广播消费

Kafka 不直接提供内置广播消费功能。实现方式：每个 Consumer **独有**一个 Consumer Group。

```java
// 每个实例使用唯一的 groupId
@KafkaListener(topics = "BROADCAST_TOPIC", groupId = "#{T(java.util.UUID).randomUUID().toString()}")
public void onBroadcastMessage(String message) {
    log.info("广播消息: {}", message);
}
```

### Kafka 全量配置参考

```yaml
spring:
  kafka:
    bootstrap-servers: 127.0.0.1:9092
    producer:
      acks: 1
      retries: 3
      batch-size: 16384
      buffer-memory: 33554432
      key-serializer: org.apache.kafka.common.serialization.StringSerializer
      value-serializer: org.springframework.kafka.support.serializer.JsonSerializer
      properties:
        linger:
          ms: 30000
    consumer:
      auto-offset-reset: earliest
      max-poll-records: 100
      fetch-min-size: 10
      fetch-max-wait: 10000
      key-deserializer: org.apache.kafka.common.serialization.StringDeserializer
      value-deserializer: org.springframework.kafka.support.serializer.JsonDeserializer
    listener:
      type: SINGLE
      missing-topics-fatal: false
      ack-mode: AUTO
```
