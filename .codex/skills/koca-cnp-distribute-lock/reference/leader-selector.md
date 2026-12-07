---
name: leader-selector
description: KOCA 主从选择器，涵盖LeaderHandler接口实现、Zookeeper和Hazelcast主从选举使用。
---

## 主从选择器

### 概述

主从选择器用于在分布式环境中进行Leader选举，选举成功的节点执行特定任务（如服务注册、开启消费监听等）。

### LeaderHandler 接口

```java
import com.szkingdom.koca.distributedlock.leader.LeaderHandler;

public interface LeaderHandler {

    /**
     * 当节点被授权为leader时进行操作.
     * 可以进行服务注册、kafka消费监听开启等操作.
     * @param nodeId 节点Id
     */
    void onGranted(String nodeId);

    /**
     * 当节点被撤销leader时进行处理.
     * 可以进行关闭连接，释放资源等操作，默认可以不实现.
     * @param nodeId 节点Id
     */
    default void onRevoked(String nodeId) {
        // 默认空实现
    }
}
```

### 实现示例

实现 `LeaderHandler` 接口，并通过Spring注入bean：

```java
import com.szkingdom.koca.distributedlock.leader.LeaderHandler;
import org.springframework.stereotype.Component;

@Component  // 通过spring注入bean即可
public class TestLeaderHandler implements LeaderHandler {

    @Override
    public void onGranted(String nodeId) {
        // leader选举成功后的操作
        // 如：开启kafka消费监听
        // kafkaConsumer.start();
        System.out.println(Thread.currentThread().getName() + nodeId + "现在被授权为leader");
        System.out.println(Thread.currentThread().getName() + "I am granted the leadership");
    }

    @Override
    public void onRevoked(String nodeId) {
        // leader被撤销时的处理
        // 如：关闭连接、释放资源
        System.out.println(Thread.currentThread().getName() + nodeId + "现在被撤销");
        System.out.println(Thread.currentThread().getName() + "I am revoked the leadership");
    }
}
```

### Zookeeper 主从选择器

#### 依赖和配置

依赖和配置与 Zookeeper 分布式锁相同：

```xml
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-distributed-lock-zookeeper</artifactId>
</dependency>
```

```yaml
koca:
  distributedlock:
    zk:
      path: /koca-lock
      connectString: 10.x.x.x:2181
      sessionTimeout: 60000
      connectionTimeout: 15000
```

### Hazelcast 主从选择器

#### 依赖和配置

依赖和配置与 Hazelcast 分布式锁相同：

```xml
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-distributed-lock-hazelcast</artifactId>
</dependency>
```

```yaml
spring:
  hazelcast:
    config: classpath:config/hazelcast.yaml
```

### 选举行为说明

1. **启动阶段**：启动两个服务实例，两个服务实例会进行Leader选举，选举成功的实例执行 `onGranted` 方法

2. **故障转移**：关闭选举成功的实例，另一个实例会重新选举成功，执行 `onGranted` 方法

**日志示例**：
```
// 实例1选举成功
Curator-LeaderSelector-1node222现在被授权为leader

// 实例1关闭，实例2接管
Curator-LeaderSelector-1node222现在被撤销
---
Curator-LeaderSelector-0node111现在被授权为leader
```

### 应用场景

- **服务注册**：Leader节点负责服务注册
- **消息消费**：Leader节点开启Kafka消费监听
- **定时任务**：Leader节点执行定时任务，避免重复执行
- **资源协调**：Leader节点管理共享资源
