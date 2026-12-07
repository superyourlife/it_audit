---
name: cache-tenant
description: KOCA 租户缓存，涵盖 TenantIdSupplier 接口实现、开启租户缓存模式和初始化加载租户数据。
---

## 租户缓存

### TenantIdSupplier 接口

需要实现获取租户 ID 接口并注入到 IOC，用来获取当前请求的租户 ID：

```java
package com.szkingdom.koca.cache.core;

public interface TenantIdSupplier {

    String get();

}
```

默认实现为返回 null，即没有租户，将使用默认缓存。

### 实现租户 ID 获取

```java
package com.szkingdom.sample.provider;

import org.springframework.stereotype.Component;

import com.szkingdom.koca.cache.core.TenantIdSupplier;

@Component
public class CustomTenantIdSupplier implements TenantIdSupplier {

    @Override
    public String get() {
        // 从上下文中获取当前租户 ID
        // 例如从 ThreadLocal、请求头、Session 等获取
        return "chinese";
    }
}
```

### 开启租户缓存

Koca Cache 缓存默认都不开启租户模式，如需在某些缓存开启租户模式，按照以下方式进行处理。

#### 方式一：使用 AbstractCache 创建缓存

实现 `isTenantEnabled` 方法，并返回 true：

```java
package com.szkingdom.sample.config;

import java.util.Map;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.szkingdom.koca.cache.core.AbstractCache;

@Configuration
public class CacheConfig {

    @Bean
    @ConditionalOnMissingBean(name = "kocaSessionCache")
    public AbstractCache<String, Object> kocaSessionCache() {
        return new AbstractCache<String, Object>() {
            @Override
            public boolean isTenantEnabled() {
                return true;
            }

            @Override
            protected Map<String, Object> load() {
                return null;
            }
        };
    }
}
```

#### 方式二：使用注解创建缓存

新增 `tenantEnabled` 属性，在注解中添加此属性，并设置值为 true。

**@Cached 注解：**

```java
package com.szkingdom.sample.service;

import java.util.List;
import java.util.concurrent.TimeUnit;

import org.springframework.stereotype.Service;

import com.szkingdom.koca.cache.core.CacheType;
import com.szkingdom.koca.cache.annotation.Cached;
import com.szkingdom.sample.model.User;

@Service
public class UserService {

    @Cached(name = "userCache", key = "'user:' + #id", tenantEnabled = true,
            expire = 60, timeUnit = TimeUnit.MINUTES, cacheType = CacheType.LOCAL)
    public User findById(String id) {
        // 业务逻辑
        return new User(id, "test");
    }
}
```

**@CachedAll 注解：**

```java
package com.szkingdom.sample.service;

import java.util.Map;

import org.springframework.stereotype.Service;

import com.szkingdom.koca.cache.core.CacheType;
import com.szkingdom.koca.cache.annotation.CachedAll;
import com.szkingdom.sample.model.User;

@Service
public class UserService {

    @CachedAll(name = "allUserCache", cacheType = CacheType.LOCAL, tenantEnabled = true)
    public Map<String, User> listAll() {
        // 业务逻辑
        return null;
    }
}
```

#### 方式三：使用 Bex 缓存

在原有 Bex 缓存配置的基础上，添加 `tenantEnabled` 配置：

```yaml
koca:
  cache:
    bexCaches:
      - cacheName: bexDemoUserCache
        bexCode: loadPageList
        cacheKey: id
        cacheValue: name
        cacheType: LOCAL
        tenantEnabled: true
```

#### 方式四：使用配置方式（级别最高）

在 `enabledCaches` 中添加缓存的名称，并设置 `tenantEnabled` 属性为 true：

```yaml
koca:
  cache:
    enabledCaches: # 需要开启的缓存，数组形式
      - cacheName: demoUserCache
        cacheType: LOCAL
        tenantEnabled: true
      - cacheName: demoUserCacheAn
        cacheType: LOCAL
        tenantEnabled: false
      - cacheName: kocaSessionCache
        cacheType: LOCAL_DISTRIBUTED
        tenantEnabled: true
```

### 初始化加载租户数据

#### 重写 loadTenant 方法

可以重写 `loadTenant` 方法，将以租户 ID 为 key 的数据返回：

```java
package com.szkingdom.sample.cache;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.szkingdom.koca.cache.core.AbstractCache;
import com.szkingdom.sample.model.DemoUser;

@Component
public class DemoUserCache extends AbstractCache<String, DemoUser> {

    @Override
    public boolean isTenantEnabled() {
        return true;
    }

    @Override
    protected Map<String, DemoUser> load() {
        Map<String, DemoUser> appUser = new HashMap<>();
        DemoUser admin = new DemoUser("0001", "admin");
        admin.setPhone("13888888888");
        admin.setRoles(new ArrayList<>());
        appUser.put(admin.getId(), admin);
        return appUser;
    }

    @Override
    protected Map<String, Map<String, DemoUser>> loadTenant() {
        Map<String, Map<String, DemoUser>> tenantUser = new HashMap<>();
        Map<String, DemoUser> chinese = loadChinese();
        tenantUser.put("chinese", chinese);
        Map<String, DemoUser> foreigner = loadForeigner();
        tenantUser.put("foreigner", foreigner);
        return tenantUser;
    }

    private Map<String, DemoUser> loadChinese() {
        // 加载中文租户数据
        return new HashMap<>();
    }

    private Map<String, DemoUser> loadForeigner() {
        // 加载外文租户数据
        return new HashMap<>();
    }
}
```

### 租户缓存数据结构

当启用租户缓存后，缓存数据会按租户 ID 进行隔离：

- `load()` 方法返回的数据为默认租户数据
- `loadTenant()` 方法返回的数据为各租户的专用数据，Map 的 key 为租户 ID
