---
name: mq-rabbit-advanced
description: KOCA RabbitMQ 高级配置，涵盖交换机类型、队列绑定、RabbitTemplate使用、@RabbitListener监听、原生配置。
---

## RabbitMQ 高级配置

### RabbitMQ 基本概念

| 概念 | 说明 |
|------|------|
| Connection | 网络连接，如 TCP/IP 套接字连接 |
| Channel | 多路复用连接中的独立双向数据流通道 |
| Exchange | 服务器实体，接收生产者消息并路由给队列 |
| Queue | 命名实体，保存消息直到发送给消费者 |
| Binding | 消息队列和交换器之间的关联 |
| Routing Key | 消息头，交换器用于决定如何路由消息 |
| Virtual Host | 一批交换器、消息队列和相关对象 |

### 四种交换机类型

#### Direct Exchange（直连交换机）

根据消息携带的路由键（routing key）将消息投递给对应队列：

```java
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public static class DirectExchangeConfiguration {

    @Bean
    public Queue directQueue() {
        return new Queue("DIRECT_QUEUE", true, false, false);
    }

    @Bean
    public DirectExchange directExchange() {
        return new DirectExchange("DIRECT_EXCHANGE", true, false);
    }

    @Bean
    public Binding directBinding() {
        return BindingBuilder.bind(directQueue()).to(directExchange()).with("DIRECT_ROUTING_KEY");
    }
}
```

#### Fanout Exchange（扇型交换机）

将消息路由给绑定到它身上的所有队列，路由键不启作用：

```java
import org.springframework.amqp.core.FanoutExchange;

@Bean
public FanoutExchange fanoutExchange() {
    return new FanoutExchange("FANOUT_EXCHANGE", true, false);
}

@Bean
public Binding fanoutBinding1() {
    return BindingBuilder.bind(queue1()).to(fanoutExchange());
}

@Bean
public Binding fanoutBinding2() {
    return BindingBuilder.bind(queue2()).to(fanoutExchange());
}
```

#### Topic Exchange（主题交换机）

队列通过路由键绑定到交换机，交换机根据路由值将消息路由给绑定队列：

```java
import org.springframework.amqp.core.TopicExchange;

@Bean
public Queue topicQueue() {
    return new Queue("TOPIC_QUEUE", true, false, false);
}

@Bean
public TopicExchange topicExchange() {
    return new TopicExchange("TOPIC_EXCHANGE", true, false);
}

@Bean
public Binding topicBinding() {
    return BindingBuilder.bind(topicQueue()).to(topicExchange()).with("TOPIC_ROUTING_KEY");
}
```

::: tip
Topic Exchange 和 Fanout Exchange 区别：
- Fanout：路由键无意义，只要有消息就发送到所有绑定队列
- Topic：路由规则由路由键决定，满足规则才能路由
:::

#### Headers Exchange（头交换机）

使用多个消息属性代替路由键建立路由规则，通过 `x-match` 参数控制匹配方式：

- `x-match: any` - 任意一个消息头匹配即可
- `x-match: all` - 所有消息头都需匹配

### 原生 Spring AMQP 依赖

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-amqp</artifactId>
</dependency>
```

### 队列绑定配置

```java
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public static class TopicExchangeKocaConfiguration {

    // 创建 Queue
    @Bean
    public Queue kocaTestQueue() {
        return new Queue("KocaTestQUEUE",
                true,   // durable: 是否持久化
                false,  // exclusive: 是否排它
                false); // autoDelete: 是否自动删除
    }

    // 创建 Topic Exchange
    @Bean
    public TopicExchange kocaTestExchange() {
        return new TopicExchange("KocaTestEXCHANGE",
                true,   // durable: 是否持久化
                false); // exclusive: 是否排它
    }

    // 创建 Binding
    @Bean
    public Binding kocaTestBinding() {
        return BindingBuilder.bind(kocaTestQueue()).to(kocaTestExchange()).with("KocaTest_ROUTING_KEY");
    }
}
```

### 使用 RabbitTemplate 发送消息

```java
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class KocaTestProducer {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    public void syncSend() {
        rabbitTemplate.convertAndSend("KocaTestEXCHANGE", "KocaTest_ROUTING_KEY", "koca_test_message");
    }
}
```

### @RabbitListener 监听队列

```java
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RabbitListener(queues = "KocaTestQUEUE")
public class KocaTestConsumer {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @RabbitHandler
    public void onMessage(String message) {
        logger.info("[onMessage][线程编号:{} 消息内容：{}]", Thread.currentThread().getId(), message);
    }
}
```

### @RabbitListener 属性说明

| 属性 | 说明 |
|------|------|
| `id` | 容器唯一标识符，未指定则自动生成 |
| `queues` | 监听的队列名称数组 |
| `queuesToDeclare` | 声明队列（可与 RabbitAdmin 配合自动创建） |
| `exclusive` | 是否独占队列，要求并发为1 |
| `priority` | 消费者优先级，需要 RabbitMQ 3.2+ |
| `group` | 容器集合 Bean 名称 |
| `concurrency` | 并发消费者数量 |
| `autoStartup` | 是否自动启动 |

### RabbitMQ 全量配置

```yaml
spring:
  rabbitmq:
    host: 127.0.0.1 # IP
    port: 5672 # 端口
    username: guest # 账号
    password: guest # 密码
    virtual-host: # 虚拟主机
    addresses: 127.0.0.1:5672 # 多个以逗号分隔
    requested-heartbeat: 60 # 心跳超时（秒）
    publisher-confirm-type: correlated # 发布确认类型
    publisher-returns: true # 发布返回
    connection-timeout: 0 # 连接超时（毫秒），0表示不超时
    # SSL 配置
    ssl:
      enabled: false
      algorithm: TLSv1.1
    # 缓存配置
    cache:
      channel:
        size: # 缓存 channel 数量
        checkout-timeout: # 获取 channel 超时
      connection:
        mode: CHANNEL # CHANNEL 或 CONNECTION
        size: # 缓存连接数
    # 监听器配置
    listener:
      type: SIMPLE # SIMPLE 或 DIRECT
      simple:
        concurrency: # 最小消费者数量
        max-concurrency: # 最大消费者数量
        acknowledge-mode: auto # 确认模式：none/manual/auto
        prefetch: # 一次请求处理消息数
        default-requeue-rejected: true # 被拒绝消息是否重新入队
        retry:
          enabled: false # 是否开启重试
          max-attempts: 3 # 最大重试次数
          initial-interval: 1000 # 重试间隔
    # 模板配置
    template:
      mandatory: false # 是否启用强制信息
      receive-timeout: # receive() 超时
      reply-timeout: # sendAndReceive() 超时
      exchange: # 默认交换机
      routing-key: # 默认路由键
```

### 消费确认模式

| 模式 | 说明 |
|------|------|
| none | 不确认 |
| manual | 手动确认 |
| auto | 自动确认（默认） |

### 测试示例

```java
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.concurrent.CountDownLatch;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = Application.class)
public class KocaTestMessageSend {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private KocaTestProducer producer;

    @Test
    public void testSyncSendSuccess() throws InterruptedException {
        producer.syncSend();
        logger.info("发送成功");
        // 阻塞等待，保证消费
        new CountDownLatch(1).await();
    }
}
```
