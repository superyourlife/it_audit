package com.szkingdom.module.sync.zlw;

import com.szkingdom.module.sync.config.SyncProperties;
import com.szkingdom.module.sync.file.ZlwFileSync;
import com.szkingdom.module.sync.state.SyncStateStore;
import com.szkingdom.module.sync.support.SyncAlert;
import com.szkingdom.module.sync.support.SyncTaskScheduler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * 证联网同步调度：
 * <ul>
 *   <li>每 sync.interval-ms（默认 1 分钟）：增量拉取推送 → 用户比对 → 失败重试</li>
 *   <li>每 sync.snapshot-interval-ms（默认 10 分钟）：镜像表快照，然后推送科技风险最新批次（配置先到，结果后到）</li>
 *   <li>每 sync.file.interval-ms（默认 30 秒）：附件下载任务</li>
 *   <li>每天 sync.recon.cron：对账；每天 3:10：清理过期删除日志和已完成的下载任务</li>
 * </ul>
 * 连续 sync.alert.stuck-minutes 分钟没有成功跑完一轮时告警。
 */
public class ZlwSyncScheduler {

    private static final Logger log = LoggerFactory.getLogger(ZlwSyncScheduler.class);
    private static final long STARTUP_DELAY_MS = 30_000;

    private final SyncProperties props;
    private final SyncTaskScheduler scheduler;
    private final StreamSyncService stream;
    private final ScanSyncService scan;
    private final RetryService retry;
    private final MirrorSyncService mirror;
    private final RunBatchSyncService runBatch;
    private final ReconService recon;
    private final ZlwFileSync files;
    private final SyncStateStore state;

    private volatile LocalDateTime lastSuccess = LocalDateTime.now();
    private volatile LocalDateTime lastStuckAlert;

    public ZlwSyncScheduler(SyncProperties props, SyncTaskScheduler scheduler, StreamSyncService stream, ScanSyncService scan,
                            RetryService retry, MirrorSyncService mirror, RunBatchSyncService runBatch, ReconService recon,
                            ZlwFileSync files, SyncStateStore state) {
        this.props = props;
        this.scheduler = scheduler;
        this.stream = stream;
        this.scan = scan;
        this.retry = retry;
        this.mirror = mirror;
        this.runBatch = runBatch;
        this.recon = recon;
        this.files = files;
        this.state = state;
    }

    public void start() {
        Duration lease = Duration.ofMinutes(30);
        scheduler.fixedDelay("zlw-sync", props.getIntervalMs(), STARTUP_DELAY_MS, lease, this::syncCycle);
        scheduler.fixedDelay("zlw-snapshot", props.getSnapshotIntervalMs(), STARTUP_DELAY_MS * 2, lease, this::snapshotCycle);
        scheduler.fixedDelay("zlw-file", props.getFile().getIntervalMs(), STARTUP_DELAY_MS * 3, Duration.ofHours(2),
            files::runDownloads);
        scheduler.cron("zlw-recon", props.getRecon().getCron(), lease, recon::runOnce);
        scheduler.cron("zlw-housekeeping", "0 10 3 * * ?", lease, this::housekeeping);
        log.info("[sync] 证联网同步已启动：增量 {} 毫秒，快照 {} 毫秒，对端 {}", props.getIntervalMs(),
            props.getSnapshotIntervalMs(), props.getRemoteBaseUrl());
    }

    void syncCycle() {
        try {
            stream.runOnce();
            scan.runOnce();
            retry.runOnce();
            lastSuccess = LocalDateTime.now();
        } catch (RuntimeException e) {
            log.error("[sync] 本轮同步失败", e);
            checkStuck();
        }
    }

    /** 镜像快照，然后推送科技风险最新批次；快照失败不影响推送（批次推送自己核对表结构）。 */
    void snapshotCycle() {
        try {
            mirror.runOnce();
        } catch (RuntimeException e) {
            log.error("[sync] 本轮快照失败", e);
        }
        try {
            runBatch.runOnce();
        } catch (RuntimeException e) {
            log.error("[sync] 本轮科技风险批次推送失败", e);
            SyncAlert.raise("RUNBATCH", "科技风险批次推送失败，下一轮重试：{}", e.getMessage());
        }
    }

    private void checkStuck() {
        LocalDateTime now = LocalDateTime.now();
        int minutes = props.getAlert().getStuckMinutes();
        if (lastSuccess.isBefore(now.minusMinutes(minutes))
            && (lastStuckAlert == null || lastStuckAlert.isBefore(now.minusMinutes(minutes)))) {
            lastStuckAlert = now;
            SyncAlert.raise("STUCK", "同步已连续 {} 分钟以上没有成功（最近一次成功 {}）", minutes, lastSuccess);
        }
    }

    void housekeeping() {
        int logs = state.purgeDeleteLogs(LocalDateTime.now().minusDays(props.getDeleteLogRetentionDays()));
        int tasks = state.purgeDoneFileTasks(LocalDateTime.now().minusDays(30));
        log.info("[sync] 清理过期删除日志 {} 条、已完成下载任务 {} 条", logs, tasks);
    }
}
