---
name: distributed-lock-basic
description: KOCA 分布式锁基础使用，涵盖统一API接口、锁的获取与释放操作。
---

## 分布式锁基础

### 概述

分布式环境下，多进程之间需要协调资源访问。分布式锁将标记存储在所有进程都能看到的地方，解决数据一致性问题。

### 统一API使用

KOCA框架提供统一的分布式锁接口 `LockRegistry`，所有实现方式（JDBC、Redis、Zookeeper、Hazelcast）使用相同的API。

### 基本使用方式

```java
import java.util.concurrent.locks.Lock;
import com.szkingdom.koca.distributedlock.core.LockRegistry;
import org.springframework.beans.factory.annotation.Autowired;

@Autowired
private LockRegistry lockRegistry;

public void doWork(String businessKey) {
    Lock lock = lockRegistry.obtain(businessKey); // 获取指定标识的锁
    try {
        boolean lockAcquired = lock.tryLock(); // 尝试获取锁
        if (lockAcquired) {
            // 获取锁成功，执行业务逻辑
            // do some work
        }
    } finally {
        lock.unlock(); // 释放锁
    }
}
```

### 带超时的锁获取

```java
import java.util.concurrent.TimeUnit;

public void doWorkWithTimeout(String businessKey, Long waitTime) {
    String key = businessKey;
    Lock lock = lockRegistry.obtain(key);

    boolean lockAcquired = lock.tryLock(1, TimeUnit.SECONDS); // 带超时的获取锁
    if (lockAcquired) {
        try {
            // 执行业务逻辑
            doBusiness();
        } finally {
            lock.unlock();
        }
    }
}
```

### 完整使用示例

```java
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;
import com.szkingdom.koca.distributedlock.core.LockRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Autowired
private LockRegistry lockRegistry;

private static final Logger log = LoggerFactory.getLogger(YourService.class);

public Reservation update(Integer id, String name, Long time) {
    String key = Integer.toString(id);
    Lock lock = lockRegistry.obtain(key);

    boolean lockAcquired = lock.tryLock(1, TimeUnit.SECONDS);
    if (lockAcquired) {
        log.info("name={},获得锁", name);
        try {
            doUpdateFor(id, name);
            log.info("name={},更新完成", name);
            Thread.sleep(time);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            log.info("name={},释放锁", name);
            lock.unlock();
        }
    }
    return repository.findById(id).orElse(null);
}
```

### 注意事项

- 始终 在 `finally` 块中释放锁，确保锁一定会被释放
- 使用带超时的 `tryLock` 避免长时间等待
- 锁的 key 应该与业务场景相关，不同资源使用不同的锁
