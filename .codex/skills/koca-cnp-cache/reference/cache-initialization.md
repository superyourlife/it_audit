---
name: cache-initialization
description: KOCA 系统启动初始化缓存，涵盖 AbstractCache 抽象类的使用、CacheManager 获取缓存和刷新缓存数据。
---

## 系统启动初始化缓存

### 实现方式

继承抽象类 `AbstractCache`，并实现 `load` 方法，借助 `@Component` 将其放入 Spring 容器，系统启动时会自动调用 `load` 方法完成数据缓存。

在使用 Koca Cache 时，不必关注缓存的底层实现，Koca Cache 已经屏蔽了不同缓存的使用差异，通过修改 `CacheType` 即可切换底层实现。

### 实体类定义

```java
package com.szkingdom.sample.model;

import java.io.Serializable;

public class User implements Serializable {
    private String id;
    private String name;
    private String addr;
    private String sex;

    // getter/setter 省略
}
```

### 创建缓存类

```java
package com.szkingdom.sample.cache;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.szkingdom.koca.cache.core.AbstractCache;
import com.szkingdom.koca.cache.core.CacheType;
import com.szkingdom.koca.core.context.AppContext;
import com.szkingdom.sample.model.User;
import com.szkingdom.sample.service.UserServce;

@Component
public class UserCache extends AbstractCache<String, List<User>> {

    /**
     * 系统启动时，会自动调用该方法缓存数据
     * 获得用户数据，按性别：man，woman，区分为两个 List，加载到缓存中
     */
    @Override
    protected Map<String, List<User>> load() {
        // 从 Spring 容器中获得 UserService
        UserServce userServce = AppContext.getBean(UserServce.class);
        List<User> userList = userServce.listAll();
        return userList.stream().collect(Collectors.groupingBy(User::getSex));
    }

    /**
     * 重写 getCacheType() 方法，确定使用哪种缓存
     * 默认使用 Caffeine
     */
    @Override
    public CacheType getCacheType() {
        return CacheType.REMOTE;
    }
}
```

### CacheType 说明

| CacheType | 说明 |
|-----------|------|
| LOCAL | 内存缓存 Caffeine（默认） |
| REMOTE | Redis |
| LOCAL_OFFHEAP | 堆外缓存 OHC |
| LOCAL_DISK | 磁盘缓存 Ehcache3 |
| LOCAL_DISTRIBUTED | 分布式内存缓存 Hazelcast |

### 获取缓存对象和数据

```java
package com.szkingdom.sample.service;

import java.util.List;

import com.szkingdom.koca.cache.cpre.CacheManager;
import com.szkingdom.sample.cache.UserCache;
import com.szkingdom.sample.model.User;

public class CacheUsageExample {

    public void useCache() {
        // 通过 Spring Bean Name 获得缓存对象
        UserCache userCache = (UserCache) CacheManager.getInstance().getCache("userCache");

        // 通过缓存对象类型获取缓存
        UserCache userCache1 = (UserCache) CacheManager.getInstance().getCache(UserCache.class);

        // 获得缓存中数据
        List<User> userList = userCache.get("man");
        userList.forEach(System.out::println);

        System.out.println("\n-----------------------------\n");

        // 获得缓存中数据
        List<User> userList1 = userCache1.get("woman");
        userList1.forEach(System.out::println);
    }
}
```

### 刷新缓存

```java
// 刷新缓存：清空缓存，并使用 UserCache.load() 重新加载缓存
userCache.refresh();
```

### 获取远程缓存

获取远程 Redis 上的已有缓存（仅支持 Redis 实现的缓存）：

```java
package com.szkingdom.sample.service;

import com.szkingdom.koca.cache.core.Cache;
import com.szkingdom.koca.cache.core.CacheManager;

public class RemoteCacheExample {

    public void useRemoteCache() {
        /**
         * 获取远程缓存（redis）
         * 如果缓存不存在则创建缓存
         * @param cacheName String
         */
        Cache cache = CacheManager.getInstance().getRemoteCache("cacheName");
    }
}
```
