---
name: cache-bex
description: KOCA 通过 Bex 缓存数据，涵盖 Bex 缓存配置、BexCacheProvider 接口实现和缓存刷新触发配置。
---

## 通过 Bex 缓存数据

### 前置条件

首先要有对应的 Bex，对应的 Bex 返回结果可以是对象、对象列表、对象分页列表三种类型。

#### Bex 配置示例

```xml
<bexs>
    <java-bex method="test" bean="javaBex" name="获取" id="javaBex-test" api="javaBex-test">
        <response>
            <param code="id" name="id" alias="id"/>
            <param code="name" name="name" alias="name"/>
        </response>
    </java-bex>
</bexs>
```

### YAML 配置方式

添加 yml 配置，增加对应的缓存：

```yaml
koca:
  cache:
    bexCaches:
      - cacheName: javaBex-test # 缓存名
        bexCode: javaBex-test # 对应的 bex，返回结果可以是对象、对象列表、对象分页列表三种类型
        cacheKey: id # 缓存的 key 值，从 bex 中取 id 对应的值作为 cache key
        cacheValue: name # 缓存的 value，从 bex 中取 name 对应的值作为 cache value
        refreshBexCodes:
          - javaBex-testUpdate # 执行该 bex 时刷新该缓存
        cacheType: LOCAL # 缓存类型，不配置默认为 LOCAL
      - cacheName: javaBex-testList
        bexCode: javaBex-testList
        cacheKey: id
        cacheValue: name
      - cacheName: javaBex-testPageList
        bexCode: javaBex-testPageList
        cacheKey: id
        cacheValue: name
```

### BexCacheProvider 接口实现

若不想通过配置，也可以直接实现 `BexCacheProvider` 接口，并生成 Bean 以达到配置的作用：

```java
package com.szkingdom.sample.provider;

import java.util.List;

import org.springframework.stereotype.Component;

import com.google.common.collect.Lists;
import com.szkingdom.koca.cache.config.BexCacheProperties;
import com.szkingdom.koca.cache.bex.BexCacheProvider;

@Component
public class BexCacheProviderService implements BexCacheProvider {

    @Override
    public List<BexCacheProperties> collect() {
        BexCacheProperties properties = new BexCacheProperties();
        properties.setCacheName("javaBex-testInterface");
        properties.setBexCode("javaBex-test");
        properties.setCacheKey("id");
        properties.setCacheValue("name");
        return Lists.newArrayList(properties);
    }
}
```

### 获取 Bex 缓存

直接在代码中通过缓存名获取缓存：

```java
package com.szkingdom.sample.service;

import com.szkingdom.koca.cache.core.Cache;
import com.szkingdom.koca.cache.core.CacheManager;

public class BexCacheUsageExample {

    public void useBexCache() {
        // 获取通过配置添加的缓存
        Cache cache1 = CacheManager.getInstance().getCache("javaBex-test");

        // 获取通过实现 BexCacheProvider 添加的缓存
        Cache cache2 = CacheManager.getInstance().getCache("javaBex-testInterface");
    }
}
```

### 配置说明

| 配置项 | 配置说明 |
|--------|----------|
| koca.cache.bexCaches.cacheName | 对应的 bex 缓存名 |
| koca.cache.bexCaches.bexCode | 对应的 bex，返回结果可以是对象、对象列表、对象分页列表三种类型 |
| koca.cache.bexCaches.cacheKey | 缓存的 key 值，从 bex 中取对应的参数代码作为 cache key |
| koca.cache.bexCaches.cacheValue | 缓存的 value 值，从 bex 中取对应的参数代码作为 cache value |
| koca.cache.bexCaches.refreshBexCodes | 执行该配置下的 bex 时将刷新该 bex 缓存 |
| koca.cache.bexCaches.cacheType | 缓存类型，不配置默认为 LOCAL |
