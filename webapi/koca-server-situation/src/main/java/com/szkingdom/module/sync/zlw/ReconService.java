package com.szkingdom.module.sync.zlw;

import com.szkingdom.module.sync.config.SyncProperties;
import com.szkingdom.module.sync.jdbc.ReconQueries;
import com.szkingdom.module.sync.jdbc.SyncDb;
import com.szkingdom.module.sync.meta.SyncRegistry;
import com.szkingdom.module.sync.meta.SyncTable;
import com.szkingdom.module.sync.remote.InternetSyncClient;
import com.szkingdom.module.sync.remote.SyncApi;
import com.szkingdom.module.sync.support.SyncAlert;
import com.szkingdom.module.sync.support.SyncTimes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeSet;

/**
 * 每日对账（只告警不修复）：增量表按创建日期比两边行数，统计到昨天为止的 N 天。
 * 不一致说明有数据漏同步或误删，告警后人工排查；用户表和镜像表每轮都整表比对，不在这里。
 */
public class ReconService {

    private static final Logger log = LoggerFactory.getLogger(ReconService.class);

    private final SyncProperties props;
    private final SyncDb db;
    private final InternetSyncClient client;
    private final SchemaGuard schemaGuard;

    public ReconService(SyncProperties props, SyncDb db, InternetSyncClient client, SchemaGuard schemaGuard) {
        this.props = props;
        this.db = db;
        this.client = client;
        this.schemaGuard = schemaGuard;
    }

    public void runOnce() {
        LocalDate today = LocalDate.now();
        String from = today.minusDays(props.getRecon().getDays()).toString();
        // 早于“保留期 − 1 天”创建的任务通知两边都不计，互联网清理不会造成误报
        String noticeCutoff = SyncTimes.format(LocalDateTime.now()
            .minusMonths(props.getCleanup().getRetentionMonths()).plusDays(1).withNano(0));
        int mismatched = 0;
        for (SyncTable t : SyncRegistry.streamTables()) {
            if (t.createdColumn() == null || schemaGuard.isBlocked(t)) {
                continue;
            }
            try {
                Map<String, Long> local = ReconQueries.countByDay(db.jdbc(), t, from, noticeCutoff);
                Map<String, Long> remote = client.call(SyncApi.COUNT, new SyncApi.CountRequest(t.name(), from, noticeCutoff),
                    SyncApi.CountResponse.class).counts();
                List<String> diffs = new ArrayList<>();
                TreeSet<String> days = new TreeSet<>(local.keySet());
                days.addAll(remote.keySet());
                for (String day : days) {
                    if (day.compareTo(today.toString()) >= 0) {
                        continue;
                    }
                    long l = Objects.requireNonNullElse(local.get(day), 0L);
                    long r = Objects.requireNonNullElse(remote.get(day), 0L);
                    if (l != r) {
                        diffs.add(day + " 证联网 " + l + " / 互联网 " + r);
                    }
                }
                if (!diffs.isEmpty()) {
                    mismatched++;
                    SyncAlert.raise("RECON", "{} 两边行数不一致（共 {} 天）：{}", t.name(), diffs.size(),
                        diffs.subList(0, Math.min(5, diffs.size())));
                }
            } catch (RuntimeException e) {
                SyncAlert.raise("RECON", "{} 对账失败：{}", t.name(), e.getMessage());
            }
        }
        log.info("[sync] 对账完成，不一致的表 {} 张", mismatched);
    }
}
