---
name: cache-manager
description: KOCA 缓存管理，涵盖启用/禁用缓存配置、缓存更新监听器实现和获取远程缓存。
---

## 缓存管理

### 启用/禁用缓存

关闭缓存指的是关闭启动时自动加载的缓存（启动时自动加载的缓存包含继承 AbstractCache、@CachedAll、通过 bex 缓存数据这三种类型的缓存形式），默认 jar 包中的启动时加载的缓存全部生效。

#### 配置说明

```yaml
koca:
  cache:
    allEnabled: false # 关闭启动时自动加载全部缓存
    enabledCaches: # 需要开启的缓存，数组形式
      - cacheName: stringCache # 缓存名
        cacheType: LOCAL # 设置该值可以改变缓存原来类型，不设置就不改变
      - cacheName: redisUser
      - cacheName: javaBex-testList
      - cacheName: javaBex-test
      - cacheName: javaBex-testPageList
      - cacheName: javaBex-testInterface # 通过实现 BexCacheProvider 定义的 bex 缓存
    disabledCaches: # 禁用缓存，只要在此配置中的缓存，都直接禁用
      - demoUserCache
```

#### 配置项说明

| 配置项 | 配置说明 |
|--------|----------|
| koca.cache.allEnabled | 启动时自动加载全部缓存开关，默认 true |
| koca.cache.cacheType | 全局缓存类型，默认为 LOCAL。缓存类型优先级：配置 enabledCaches 的缓存类型 >> 代码配置的缓存类型 >> 全局缓存 >> LOCAL |
| koca.cache.enabledCaches.cacheName | 启动时开启的缓存名 |
| koca.cache.enabledCaches.cacheType | 设置该值可以改变缓存原来类型，不设置就不改变 |
| koca.cache.disabledCaches | 禁用缓存列表 |

#### 注意事项

- 未配置的缓存未生效，无法通过 CacheManager 获取
- 关闭缓存后，缓存注解（@Cached、@CachePut、@CacheRemove）将不再生效
- 同理，也可通过上述配置修改缓存类型

### 缓存更新监听器

新增缓存加载刷新监听器，业务可以实现此接口，当缓存初始化加载、刷新的时候，将会同步调用此接口。

#### 支持的操作

针对以下操作进行通知：`put`、`remove`、`clear`、`refresh`、`refreshKey`、`initLoad`、`initLoadTenant`

#### CacheUpdateListener 接口

```java
package com.szkingdom.koca.cache.notify;

import com.szkingdom.koca.cache.notify.CacheUpdateEvent;

/**
 * 缓存更新监听器
 */
public interface CacheUpdateListener {

    /**
     * 是否支持此缓存监听
     *
     * @param cacheName 缓存名
     * @return 支持/不支持
     */
    default boolean support(String cacheName) {
        return true;
    }

    /**
     * 缓存更新监听
     *
     * @param cacheUpdateEvent 缓存更新事件
     */
    void onEvent(CacheUpdateEvent cacheUpdateEvent);
}
```

#### 实现示例

```java
package com.szkingdom.sample.listener;

import org.springframework.stereotype.Component;

import com.szkingdom.koca.cache.notify.CacheUpdateEvent;
import com.szkingdom.koca.cache.notify.CacheUpdateListener;

@Component
public class CustomCacheUpdateListener implements CacheUpdateListener {

    @Override
    public boolean support(String cacheName) {
        // 只监听特定缓存
        return "userCache".equals(cacheName) || "orderCache".equals(cacheName);
    }

    @Override
    public void onEvent(CacheUpdateEvent cacheUpdateEvent) {
        String cacheName = cacheUpdateEvent.getCacheName();
        String operation = cacheUpdateEvent.getOperation();
        Object key = cacheUpdateEvent.getKey();
        Object value = cacheUpdateEvent.getValue();

        // 处理缓存更新事件
        System.out.println("Cache updated: " + cacheName + ", operation: " + operation);

        // 可以在此进行日志记录、监控上报等操作
    }
}
```

### 获取远程缓存

获取远程 Redis 上的已有缓存（仅支持 Redis 实现的缓存）：

```java
package com.szkingdom.sample.service;

import com.szkingdom.koca.cache.core.Cache;
import com.szkingdom.koca.cache.core.CacheManager;

public class RemoteCacheService {

    /**
     * 获取远程缓存（Redis）
     * 如果缓存不存在则创建缓存
     */
    public Cache getRemoteCache(String cacheName) {
        return CacheManager.getInstance().getRemoteCache(cacheName);
    }
}
```

### CacheManager 常用方法

```java
package com.szkingdom.sample.service;

import com.szkingdom.koca.cache.core.Cache;
import com.szkingdom.koca.cache.core.CacheManager;

public class CacheManagerUsage {

    public void demonstrateCacheManager() {
        CacheManager cacheManager = CacheManager.getInstance();

        // 通过 Bean Name 获取缓存
        Cache cache1 = cacheManager.getCache("userCache");

        // 通过 Class 获取缓存
        Cache cache2 = cacheManager.getCache(UserCache.class);

        // 获取远程缓存
        Cache remoteCache = cacheManager.getRemoteCache("remoteCacheName");
    }
}
```
