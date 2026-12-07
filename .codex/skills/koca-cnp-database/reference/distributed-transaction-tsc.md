---
name: distributed-transaction-tsc
description: KOCA 分布式事务 TSC 模式，低代码侵入的分布式事务解决方案
---

## 概述

TSC 模式对代码影响小，只需在相关业务方法增加 `@TscTransaction` 注解即可。通过 AOP 拦截方法，使用代理 JDBC Connection 对象控制事务。

## 特点

**优点：**
- 开发便捷，上手快
- 满足常见业务场景
- 事务提交、回滚由本地事务控制，数据一致性有保障

**缺点：**
- 仅限本地存在连接对象且可通过连接对象控制事务的模块
- 代理连接需要随事务发起方一同释放，增加连接占用时间

## 环境搭建

### 事务管理器搭建

1. **添加依赖：**

```xml
<dependency>
    <groupId>com.szkingdom.koca.dtc</groupId>
    <artifactId>koca-admin-dtc-manager</artifactId>
</dependency>
```

2. **创建启动类：**

```java
import com.szkingdom.koca.dtc.tm.config.EnableTransactionManagerServer;

@SpringBootApplication
@EnableTransactionManagerServer
public class DtcApplication {
    public static void main(String[] args) {
        SpringApplication.run(DtcApplication.class, args);
    }
}
```

3. **配置 application.yml：**

```yaml
server:
  port: 7001

spring:
  application:
    name: tx-manager
  redis:
    host: 127.0.0.1
    port: 6379
    password: 123456

dtc:
  manager:
    host: 127.0.0.1
    port: 10001
  logger:
    enabled: false
    only-error: false
```

### 业务服务接入

1. **添加客户端依赖：**

```xml
<dependency>
    <groupId>com.szkingdom.koca.dtc</groupId>
    <artifactId>koca-admin-dtc-client</artifactId>
</dependency>
```

2. **启动类添加注解：**

```java
import com.szkingdom.koca.dtc.client.config.EnableDistributedTransaction;

@SpringBootApplication
@EnableDistributedTransaction
public class DtcDemoServiceAApplication {
    public static void main(String[] args) {
        SpringApplication.run(DtcDemoServiceAApplication.class, args);
    }
}
```

3. **配置 application.yml：**

```yaml
spring:
  redis:
    host: 127.0.0.1
    port: 6379
    password: 123456

dtc:
  logger:
    enabled: true
    only-error: false
  client:
    manager-address: 127.0.0.1:10001
  message:
    netty:
      wait-time: 10000
```

## 使用方式

只需在业务方法上添加 `@TscTransaction` 注解：

```java
import com.szkingdom.koca.dtc.client.annotation.TscTransaction;

@Service
public class OrderService {

    @TscTransaction
    public void createOrder(Order order) {
        orderDao.insert(order);
        inventoryService.reduceStock(order.getProductId(), order.getQuantity());
    }
}
```

## 传播行为

| 传播行为类型 | 说明 |
|--------------|------|
| DTXPropagation.REQUIRED | 如果当前没有事务，新建一个事务；如果已存在事务，加入到这个事务中（默认） |
| DTXPropagation.SUPPORTS | 支持当前事务，如果当前没有事务，以非事务方式执行 |

## 注意事项

1. **启动顺序：** 应先启动 dtc-manager 服务，再启动引入 dtc-client 的微服务
2. **高可用：** dtc-manager 支持多实例同时运行，任意实例宕机不影响整体服务

## 相关参考

- [distributed-transaction-tcc](distributed-transaction-tcc.md) - TCC 模式分布式事务
