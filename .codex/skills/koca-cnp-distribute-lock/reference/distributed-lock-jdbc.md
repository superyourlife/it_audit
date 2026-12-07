---
name: distributed-lock-jdbc
description: KOCA 基于JDBC实现的分布式锁，涵盖依赖引入、建表语句和配置说明。
---

## JDBC 分布式锁

### 引入依赖

```xml
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-distributed-lock-jdbc</artifactId>
</dependency>
```

### 创建锁表

使用JDBC分布式锁需要在数据库中创建锁表：

```sql
DROP TABLE IF EXISTS `int_lock`;
CREATE TABLE INT_LOCK  (
    LOCK_KEY CHAR(255),
    REGION VARCHAR(255),
    CLIENT_ID CHAR(255),
    CREATED_DATE TIMESTAMP NOT NULL,
    constraint INT_LOCK_PK primary key (LOCK_KEY, REGION)
);
```

### 配置说明

```yaml
koca:
  distributedlock:
    jdbc:
      ttl: 10000      # 锁的超时时间，单位毫秒，默认10000
      prefix: INT_    # 锁的表前缀，默认 INT_，修改此配置需调整SQL建表语句
      region: DEFAULT # 锁的区域，默认 DEFAULT
```

还需要提供JDBC数据源配置。

### 使用示例

```java
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;
import com.szkingdom.koca.distributedlock.core.LockRegistry;
import org.springframework.beans.factory.annotation.Autowired;

@Autowired
private LockRegistry lockRegistry;

public void updateReservation(Integer id, String name) {
    String key = Integer.toString(id);
    Lock lock = lockRegistry.obtain(key);

    boolean lockAcquired = lock.tryLock(1, TimeUnit.SECONDS);
    if (lockAcquired) {
        try {
            // 执行更新操作
            doUpdate(id, name);
        } finally {
            lock.unlock();
        }
    }
}
```

### 测试场景说明

当在不同端口（如8080和8081）启动两个实例，同时对相同资源进行操作时：
- 获得锁的请求会成功执行更新
- 未获得锁的请求在超时后放弃，不执行更新
- 不同资源（不同id）使用不同的锁，互不影响

### 配置项说明

| 配置项 | 说明 | 默认值 |
|--------|------|--------|
| ttl | 锁的超时时间（毫秒） | 10000 |
| prefix | 锁表前缀 | INT_ |
| region | 锁的区域 | DEFAULT |
