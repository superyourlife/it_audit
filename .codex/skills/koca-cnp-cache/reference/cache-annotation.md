---
name: cache-annotation
description: KOCA 缓存注解开发，涵盖 @EnableCaching、@CachedAll、@Cached、@CachePut、@CacheRemove 注解的使用方法和属性说明。
---

## 缓存注解开发

### 注解类型说明

| 注解类型 | 功能说明 | 属性 |
|----------|----------|------|
| @EnableCaching | 缓存注解生效开关 | / |
| @CachedAll | 缓存所有，该注解只对返回格式为 Map 的方法生效 | name, cacheType |
| @Cached | 缓存单项，缓存不存在时创建缓存对象 | name, key, condition, cacheType, expire, timeUnit |
| @CachePut | 缓存项创建或更新 | name, key, condition, value |
| @CacheRemove | 缓存项移除 | name, key, condition |

::: tip
除 @EnableCaching 作用在启动类上，其它注解均作用在 public 方法上，且保证该方法所属对象被 Spring 容器管理。
:::

### 属性说明

| 属性名 | 是否必须 | 说明 |
|--------|----------|------|
| name | 缓存名称 | 标志所属 |
| key | 缓存项 key，SpEL 表达式 | 缓存项 |
| value | 缓存值，SpEL 表达式 | 缓存值 |
| condition | 生效条件，SpEL 表达式 | 缓存的执行条件 |
| cacheType | 缓存类型 | LOCAL（ehcache）、REMOTE（redis）、BOTH（多级缓存） |
| expire | 缓存失效时间 | 设置某缓存项过期时间 |
| timeUnit | 缓存失效时间单位 | 默认为 TimeUnit.SECONDS |

### 启用缓存注解

在启动类上添加 `@EnableCaching`：

```java
package com.szkingdom.sample;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.szkingdom.koca.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class SampleApplication {

    public static void main(String[] args) {
        SpringApplication.run(SampleApplication.class, args);
    }
}
```

### 缓存注解开发示例

```java
package com.szkingdom.sample.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.szkingdom.koca.cache.core.CacheType;
import com.szkingdom.koca.cache.annotation.Cached;
import com.szkingdom.koca.cache.annotation.CachedAll;
import com.szkingdom.koca.cache.annotation.CachePut;
import com.szkingdom.koca.cache.annotation.CacheRemove;
import com.szkingdom.sample.model.Order;
import com.szkingdom.sample.model.PageParams;

@Service
public class OrderService {

    /**
     * 系统启动初始化缓存数据，一次性加载所有数据
     * 应用启动时加载解析，目前只支持返回类型为 Map，以及无参的方法
     */
    @CachedAll(name = "order", cacheType = CacheType.REMOTE)
    public Map<String, Order> listAll() {
        System.out.println("listAll：从数据库获得数据");
        List<Order> orderList = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            orderList.add(new Order(i, "收件人" + i, "电话" + i));
        }
        return orderList.stream().collect(Collectors.toMap(order -> "order:" + order.getId(), order -> order));
    }

    /**
     * 模拟分页获取数据
     * key 使用 SpEL 表达式
     */
    @Cached(name = "order", key = "'order:' + #pageParams.getPageNum() + ':' + #pageParams.getPageSize()",
            expire = 60, timeUnit = TimeUnit.MINUTES, cacheType = CacheType.REMOTE)
    public List<Order> listByPage(PageParams pageParams) {
        System.out.println("listByPage：从数据库获得数据");
        List<Order> orderList = new ArrayList<>();
        for (int i = 0; i < pageParams.getPageSize(); i++) {
            orderList.add(new Order(pageParams.getPageNum() * pageParams.getPageSize() + i, "收件人" + i, "电话" + i));
        }
        return orderList;
    }

    /**
     * 根据ID查询
     */
    @Cached(name = "order", key = "'order:' + #order.getId()", expire = 60, timeUnit = TimeUnit.MINUTES, cacheType = CacheType.REMOTE)
    public Order findById(Order order) {
        System.out.println("findById：从数据库获得数据");
        return order;
    }

    /**
     * 模拟添加数据
     */
    @CachePut(name = "order", key = "'order:' + #order.getId()")
    public Order add(Order order) {
        System.out.println("add：数据库操作数据");
        return order;
    }

    /**
     * 删除缓存中的数据
     */
    @CacheRemove(name = "order", key = "'order:' + #order.getId()")
    public boolean delete(Order order) {
        System.out.println("delete：数据库操作数据");
        return true;
    }

    /**
     * 模拟修改数据
     */
    @CachePut(name = "order", key = "'order:' + #order.getId()")
    public Order update(Order order) {
        System.out.println("update：数据库操作数据");
        return order;
    }
}
```

### 获取注解创建的缓存数据

```java
package com.szkingdom.sample.controller;

import java.util.List;

import com.szkingdom.koca.cache.core.Cache;
import com.szkingdom.koca.cache.core.CacheManager;
import com.szkingdom.sample.model.Order;

public class CacheQueryExample {

    public void queryCache() {
        // 通过注解 name 属性获得缓存对象
        Cache cache = CacheManager.getInstance().getCache("order");

        // 获得数据
        List<Order> orderList = (List<Order>) cache.get("order:1:10");
        System.out.println("orderList:" + orderList);

        Order order = (Order) cache.get("order:5");
        System.out.println("\norder:" + order);
    }
}
```

### SpEL 表达式说明

在 `key` 和 `condition` 属性中可以使用 SpEL 表达式引用方法参数：

```java
// 引用参数对象
#order.getId()

// 引用参数对象的属性
#pageParams.getPageNum()

// 字符串拼接
'order:' + #order.getId()
```
