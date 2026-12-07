---
name: mq-consumption-mode
description: KOCA 消息队列消费模式配置，涵盖分组消费、广播消费、注解分组、无消息队列环境启动。
---

## 消息消费模式

### 分组消费与广播消费

Koca-mq 支持 Kafka、RabbitMQ 的分组消费和广播消费模式。

#### 消费模式说明

- **广播消费**：每个消费者都能收到全量消息（默认模式）
- **分组消费**：同一组内只有一个消费者能消费消息，由消费策略决定

#### 配置分组消费

```yaml
koca:
  mq:
    group: "my-group" # 配置分组名称，启用分组消费
```

如果不配置 `koca.mq.group`，则使用广播消费模式。

### 注解分组

使用 `@MqListener` 注解在监听器上指定分组：

```java
import com.szkingdom.koca.mq.MqListener;
import com.szkingdom.koca.mq.MessageReceiver;
import org.springframework.stereotype.Component;

@Component
@MqListener(group = "order-consumer-group")
public class OrderMessageReceiver implements MessageReceiver {

    @Override
    public void receiveMessage(String message, String channel) {
        // 处理订单消息
    }

    @Override
    public String getTopic() {
        return "order.*";
    }
}
```

### 分组消费原理

消息队列对**组级别是广播**的：
- 每个组都能分到一条消息
- 每个组内只有一个监听能拿到分给该组的那条消息

RabbitMQ 原生并没有直接实现分组消费，但 koca-mq 通过调节队列参数实现匹配。

### 无消息队列环境启动

自 `koca-mq 4.0.0` 起，RabbitMQ 和 Kafka 客户端支持在没有消息队列环境时正常启动。

#### 全局开关（5.0.1+）

```yaml
koca:
  mq:
    enabled: false # 全局开关，默认 true
```

#### 版本兼容规则（5.0.1 之前）

在无消息队列环境时，**不要配置连接地址**：

- RabbitMQ：不配置 `spring.rabbitmq.host`
- Kafka：不配置 `spring.kafka.bootstrap-servers`

示例（注释掉配置）：

```yaml
# spring:
#   rabbitmq:
#     host: 127.0.0.1
#     port: 5672
#     username: guest
#     password: guest
#   kafka:
#     bootstrap-servers: 127.0.0.1:9092
```

::: warning
连接地址不能配置任何值，包括空字符串或 `null` 值。
:::

### 与原生实现的差异

koca-mq 在简化操作与屏蔽差异中，产生了与原生消息队列概念的区别：

- 在逻辑概念上，koca-mq 与 Kafka 相近，指定信道与消费者分组都是原生概念
- RabbitMQ 原生的 queue、routingkey、exchange 由 koca-mq 帮使用者指定
- 使用者只需关心 channel 与分组策略

### RabbitMQ 消息确认

选型为 RabbitMQ 时支持：
- 发送消息确认
- 消费消息手动确认

详见 [mq-avoid-lost](mq-avoid-lost.md)。
