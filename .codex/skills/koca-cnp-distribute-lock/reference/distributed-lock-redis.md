---
name: distributed-lock-redis
description: KOCA 基于Redis实现的分布式锁，涵盖依赖引入和配置说明。
---

## Redis 分布式锁

### 引入依赖

```xml
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-distributed-lock-redis</artifactId>
</dependency>
```

### 配置说明

```yaml
koca:
  distributedlock:
    redis:
      expireAfter: 60000  # 锁的超时时间，单位毫秒，默认60000
```

还需要提供Redis连接配置，推荐使用 `spring.redis`：

```yaml
spring:
  redis:
    host: 10.x.x.x
    port: 6379
    password:
    timeout: 5000
```

### 使用方式

Redis分布式锁在编码层面上与其他实现方式相同，主要区别在于依赖和配置。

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
| expireAfter | 锁的超时时间（毫秒） | 60000 |
