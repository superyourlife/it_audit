package com.szkingdom.module.sync.support;

import com.szkingdom.module.sync.state.SyncStateStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.scheduling.support.CronTrigger;

import java.lang.management.ManagementFactory;
import java.net.InetAddress;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

/**
 * 同步自己的定时线程池，不占用应用 @Scheduled 的默认单线程，避免同步耗时影响业务定时任务。
 * 每个任务执行前抢数据库锁（SYNC_LOCK），多节点部署时同一时间只有一个节点在跑。
 */
public class SyncTaskScheduler {

    private static final Logger log = LoggerFactory.getLogger(SyncTaskScheduler.class);

    private final ThreadPoolTaskScheduler scheduler;
    private final SyncStateStore state;
    private final String owner;

    public SyncTaskScheduler(SyncStateStore state, int poolSize) {
        this.state = state;
        this.owner = ownerName();
        this.scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(poolSize);
        scheduler.setThreadNamePrefix("sync-");
        scheduler.setDaemon(true);
        scheduler.setWaitForTasksToCompleteOnShutdown(false);
        scheduler.initialize();
    }

    /** 固定间隔执行（上一次结束后再等 delay），启动后先等 initialDelay。 */
    public void fixedDelay(String lockName, long delayMs, long initialDelayMs, Duration lease, Runnable task) {
        scheduler.scheduleWithFixedDelay(() -> runLocked(lockName, lease, task),
            Instant.now().plusMillis(initialDelayMs), Duration.ofMillis(delayMs));
    }

    /** 按 cron 执行。 */
    public void cron(String lockName, String cron, Duration lease, Runnable task) {
        scheduler.schedule(() -> runLocked(lockName, lease, task), new CronTrigger(cron));
    }

    private void runLocked(String lockName, Duration lease, Runnable task) {
        boolean locked;
        try {
            locked = state.tryLock(lockName, owner, lease);
        } catch (RuntimeException e) {
            log.error("[sync] 获取锁 {} 失败（SYNC_LOCK 表是否已建？）：{}", lockName, e.getMessage());
            return;
        }
        if (!locked) {
            log.debug("[sync] {} 由其他节点执行", lockName);
            return;
        }
        try {
            task.run();
        } catch (RuntimeException e) {
            log.error("[sync] {} 执行失败", lockName, e);
        } finally {
            try {
                state.unlock(lockName, owner);
            } catch (RuntimeException e) {
                log.warn("[sync] 释放锁 {} 失败：{}", lockName, e.getMessage());
            }
        }
    }

    public void shutdown() {
        scheduler.shutdown();
    }

    private static String ownerName() {
        String host;
        try {
            host = InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            host = "unknown";
        }
        String name = host + "/" + ManagementFactory.getRuntimeMXBean().getName() + "/" + UUID.randomUUID().toString().substring(0, 8);
        return name.length() > 120 ? name.substring(name.length() - 120) : name;
    }
}
