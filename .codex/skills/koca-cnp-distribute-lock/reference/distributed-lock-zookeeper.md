---
name: distributed-lock-zookeeper
description: KOCA 基于Zookeeper实现的分布式锁，涵盖依赖引入和完整配置说明。
---

## Zookeeper 分布式锁

### 引入依赖

```xml
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-distributed-lock-zookeeper</artifactId>
</dependency>
```

### 配置说明

```yaml
koca:
  distributedlock:
    zk:
      path: /koca-lock              # zookeeper锁在zookeeper上的根路径，默认/koca-lock
      # 以下zk连接配置在使用zookeeper作为注册中心时，可以不配置
      connectString: 10.x.x.x:2181  # zookeeper连接地址
      sessionTimeout: 60000         # zookeeper会话超时时间，默认60000，单位毫秒
      connectionTimeout: 15000      # zookeeper连接超时时间，默认15000，单位毫秒
      # 重试策略
      baseSleepTimeMs: 50
      maxRetries: 10
      maxSleepMs: 500
      # zk认证信息
      scheme: acl    # 认证方式，默认空，不认证
      username: xxx
      password: xx
```

### 使用方式

Zookeeper分布式锁在编码层面上与其他实现方式相同。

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

### 配置项说明

| 配置项 | 说明 | 默认值 |
|--------|------|--------|
| path | zookeeper锁的根路径 | /koca-lock |
| connectString | zookeeper连接地址 | - |
| sessionTimeout | 会话超时时间（毫秒） | 60000 |
| connectionTimeout | 连接超时时间（毫秒） | 15000 |
| baseSleepTimeMs | 重试基础睡眠时间 | 50 |
| maxRetries | 最大重试次数 | 10 |
| maxSleepMs | 最大睡眠时间 | 500 |
| scheme | 认证方式 | 空（不认证） |
| username | 认证用户名 | - |
| password | 认证密码 | - |

### 注意事项

- 如果已经使用zookeeper作为注册中心，连接配置可以省略
- 认证信息在需要ACL访问控制时配置
