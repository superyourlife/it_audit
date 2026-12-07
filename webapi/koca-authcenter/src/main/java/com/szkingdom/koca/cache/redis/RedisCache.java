//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package com.szkingdom.koca.cache.redis;

import com.szkingdom.koca.cache.core.BaseLoadingCache;
import com.szkingdom.koca.cache.core.CacheType;
import com.szkingdom.koca.core.context.AppContext;
import org.springframework.beans.BeansException;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

public class RedisCache<V> extends BaseLoadingCache<String, V> {
    private static final String REDIS_KEY_SEPARATOR = ":";
    private RedisTemplate<String, V> redisTemplate;
    private RedisTemplate<String, String> redisTemplate2;

    public RedisCache() {
        super.setCacheType(CacheType.REMOTE);
    }

    @Override
    public void initialize() {
        try {
            this.redisTemplate = (RedisTemplate) AppContext.getBean("cacheRedisTemplate");
            this.redisTemplate2 = (RedisTemplate) AppContext.getBean("cacheRedisTemplate");
        } catch (BeansException var2) {
            throw new RuntimeException("找不到cacheRedisTemplate bean对象");
        }
    }

    @Override
    public V get(String key) {
        return this.redisTemplate.opsForValue().get(this.buildRealKey(key));
    }

    @Override
    public Map<String, V> getAll() {
        String matchKey = this.buildRealKey("set");
        Set<String> keys = this.scan(matchKey);
        Map<String, V> map = new HashMap(keys.size());
        if (keys != null) {
            keys.forEach((realKey) -> {
                V value = this.redisTemplate.opsForValue().get(realKey);
                map.put(this.reappearKey(realKey), value);
            });
        }

        return map;
    }

    @Override
    public void put(String key, V value, long expireAfterWrite, TimeUnit timeUnit) {
        String realKey = this.buildRealKey(key);
        String setKey = this.buildRealKey("set");
        this.redisTemplate2.opsForSet().add(setKey, realKey);
        this.redisTemplate.opsForValue().set(realKey, value, expireAfterWrite, timeUnit);
        // super.afterPut(key, value, expireAfterWrite, timeUnit);
    }

    @Override
    public void putAll(Map<? extends String, ? extends V> entries) {
        Map<String, V> map = (Map) entries.entrySet().stream().collect(Collectors.toMap(this.castKey().compose(Map.Entry::getKey), Map.Entry::getValue));
        this.redisTemplate.opsForValue().multiSet(map);
        String setKey = this.buildRealKey("set");
        List<String> collect = new ArrayList<>(map.keySet());
        collect.forEach(e -> this.redisTemplate2.opsForSet().add(setKey, e));
        // super.afterPutAll();
    }

    private Function<String, String> castKey() {
        return this::buildRealKey;
    }

    @Override
    public void remove(String key) {
        String realKey = this.buildRealKey(key);
        this.redisTemplate.delete(realKey);
        String setKey = this.buildRealKey("set");
        this.redisTemplate2.opsForSet().remove(setKey, realKey);
        // super.afterRemove(key);
    }

    @Override
    public boolean containsKey(String key) {
        return this.redisTemplate.hasKey(this.buildRealKey(key));
    }

    @Override
    public void clear() {
        String matchKey = this.buildRealKey("set");
        Set<String> keys = this.scan(matchKey);
        if (keys != null) {
            this.redisTemplate.delete(keys);
            this.redisTemplate2.delete(matchKey);
        }

        // super.afterClear();
    }

    private Set<String> scan(String matchKey) {
        // 使用redisTemplate opsForSet 获取这个 matchKey 中的所有的值，转换成 Set<String>
        Set<String> members = this.redisTemplate2.opsForSet().members(matchKey);
        return members;

    }

    private String buildRealKey(String key) {
        String cacheName = super.getCacheName();
        String realKey = key;
        if (null != cacheName && cacheName.trim().length() > 0) {
            realKey = cacheName + ":" + key;
        }

        return realKey;
    }

    private String reappearKey(String realKey) {
        String cacheName = super.getCacheName();
        return realKey.substring(cacheName.length() + 1);
    }

    public RedisTemplate<String, V> getRedisTemplate() {
        return this.redisTemplate;
    }
}
