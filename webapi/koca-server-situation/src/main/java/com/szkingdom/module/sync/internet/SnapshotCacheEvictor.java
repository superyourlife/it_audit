package com.szkingdom.module.sync.internet;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 菜单、权限、角色、字典等镜像表在互联网被覆盖后，清掉框架在 Redis 里的缓存，让新权限尽快生效。
 * 要清的 key 模式由 sync.snapshot.evict-cache-patterns 配置，为空则不清（等缓存自然过期或重新登录）。
 * 一次快照会写多张表，这里合并成写完后 5 秒清一次。
 */
public class SnapshotCacheEvictor {

    private static final Logger log = LoggerFactory.getLogger(SnapshotCacheEvictor.class);

    private final List<String> patterns;
    private final ObjectProvider<StringRedisTemplate> redis;
    private final AtomicBoolean pending = new AtomicBoolean();
    private final ScheduledExecutorService executor;

    public SnapshotCacheEvictor(List<String> patterns, ObjectProvider<StringRedisTemplate> redis) {
        this.patterns = patterns == null ? List.of() : List.copyOf(patterns);
        this.redis = redis;
        this.executor = this.patterns.isEmpty() ? null : Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "sync-cache-evict");
            t.setDaemon(true);
            return t;
        });
    }

    public void evictLater() {
        if (executor == null || !pending.compareAndSet(false, true)) {
            return;
        }
        executor.schedule(() -> {
            pending.set(false);
            evictNow();
        }, 5, TimeUnit.SECONDS);
    }

    void evictNow() {
        StringRedisTemplate template = redis.getIfAvailable();
        if (template == null) {
            log.warn("[sync] 配置了缓存清理模式但没有 Redis，跳过");
            return;
        }
        for (String pattern : patterns) {
            List<String> keys = new ArrayList<>();
            try (Cursor<String> cursor = template.scan(ScanOptions.scanOptions().match(pattern).count(500).build())) {
                cursor.forEachRemaining(keys::add);
            } catch (RuntimeException e) {
                log.warn("[sync] 扫描缓存 {} 失败：{}", pattern, e.getMessage());
                continue;
            }
            if (!keys.isEmpty()) {
                template.delete(keys);
                log.info("[sync] 镜像表有变化，清理缓存 {}：{} 个 key", pattern, keys.size());
            }
        }
    }

    public void shutdown() {
        if (executor != null) {
            executor.shutdownNow();
        }
    }
}
