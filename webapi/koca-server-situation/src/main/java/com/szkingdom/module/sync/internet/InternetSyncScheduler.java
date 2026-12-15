package com.szkingdom.module.sync.internet;

import com.szkingdom.module.sync.config.SyncProperties;
import com.szkingdom.module.sync.state.SyncStateStore;
import com.szkingdom.module.sync.support.SyncTaskScheduler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * 互联网侧的定时任务：任务通知清理（sync.cleanup.enabled 打开时）、过期删除日志清理。
 * 同步本身由证联网发起，互联网不主动连证联网。
 */
public class InternetSyncScheduler {

    private static final Logger log = LoggerFactory.getLogger(InternetSyncScheduler.class);

    private final SyncProperties props;
    private final SyncTaskScheduler scheduler;
    private final InternetCleanupJob cleanup;
    private final SyncStateStore state;

    public InternetSyncScheduler(SyncProperties props, SyncTaskScheduler scheduler, InternetCleanupJob cleanup,
                                 SyncStateStore state) {
        this.props = props;
        this.scheduler = scheduler;
        this.cleanup = cleanup;
        this.state = state;
    }

    public void start() {
        Duration lease = Duration.ofHours(2);
        if (props.getCleanup().isEnabled()) {
            scheduler.cron("internet-cleanup", props.getCleanup().getCron(), lease, cleanup::runOnce);
        }
        scheduler.cron("internet-housekeeping", "0 10 3 * * ?", lease, () -> {
            int n = state.purgeDeleteLogs(LocalDateTime.now().minusDays(props.getDeleteLogRetentionDays()));
            log.info("[sync] 清理过期删除日志 {} 条", n);
        });
        log.info("[sync] 互联网同步接口已启用，路径前缀 {}，任务通知清理{}", props.getPathPrefix(),
            props.getCleanup().isEnabled() ? "已开启" : "未开启");
    }
}
