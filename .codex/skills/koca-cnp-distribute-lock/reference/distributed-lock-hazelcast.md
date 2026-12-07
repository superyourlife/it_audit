---
name: distributed-lock-hazelcast
description: KOCA 基于Hazelcast实现的分布式锁，涵盖依赖引入和配置说明。
---

## Hazelcast 分布式锁

### 引入依赖

```xml
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-distributed-lock-hazelcast</artifactId>
</dependency>
```

### 配置说明

在 application.yml 中指定 Hazelcast 配置文件：

```yaml
spring:
  hazelcast:
    config: classpath:config/hazelcast.yaml
```

在 `resources/config/hazelcast.yaml` 中配置：

```yaml
hazelcast:
  network:
    ip: 10.x.x.x       # 本机ip
    port: 5701         # 端口，默认5701
    join:
      multicast:       # 组播发现机制
        enabled: false
        multicast-group: 224.x.x.x  # 组播地址
        multicast-port: 54327       # 组播端口
      # tcp-ip:        # tcp发现机制（可选）
      #   enabled: true
      #   member-list:
      #     - 192.x.x.x  # 集群中的其他节点ip
```

### 使用方式

Hazelcast分布式锁在编码层面上与其他实现方式相同。

```java
import java.util.concurrent.locks.Lock;
import com.szkingdom.koca.distributedlock.core.LockRegistry;
import org.springframework.beans.factory.annotation.Autowired;

@Autowired
private LockRegistry lockRegistry;

public void doWork(String businessKey) {
    Lock lock = lockRegistry.obtain(businessKey);
    try {
        if (lock.tryLock()) {
            // 执行业务逻辑
        }
    } finally {
        lock.unlock();
    }
}
```

### 集群发现机制

Hazelcast 提供两种集群发现机制：

1. **组播发现（Multicast）**：通过组播自动发现集群节点
2. **TCP-IP发现**：通过配置节点列表加入集群

### 注意事项

- 组播模式适合同一网络环境
- TCP-IP模式适合跨网络或有固定节点地址的场景
- 详细配置参考 [Hazelcast 官方文档](https://docs.hazelcast.com/imdg/4.2/)
