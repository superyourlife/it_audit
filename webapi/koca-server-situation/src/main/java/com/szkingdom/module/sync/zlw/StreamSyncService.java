package com.szkingdom.module.sync.zlw;

import com.szkingdom.module.sync.config.SyncProperties;
import com.szkingdom.module.sync.core.ApplyResult;
import com.szkingdom.module.sync.core.PkKey;
import com.szkingdom.module.sync.core.RowApplier;
import com.szkingdom.module.sync.core.RowOp;
import com.szkingdom.module.sync.deletelog.DeleteLogReader;
import com.szkingdom.module.sync.jdbc.RowStore;
import com.szkingdom.module.sync.meta.SyncRegistry;
import com.szkingdom.module.sync.meta.SyncTable;
import com.szkingdom.module.sync.remote.InternetSyncClient;
import com.szkingdom.module.sync.remote.SyncApi;
import com.szkingdom.module.sync.state.SyncStateStore;
import com.szkingdom.module.sync.state.SyncStateStore.Cursor;
import com.szkingdom.module.sync.support.SyncAlert;
import com.szkingdom.module.sync.support.SyncTimes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 业务表增量同步（证联网发起）。每轮：
 * <ol>
 *   <li>/changes：取互联网各表最大更新时间和表结构签名，同时把本端拉取进度告诉互联网（它清理前核对）</li>
 *   <li>删除：拉互联网的删除日志在本地删；把本地删除日志推给互联网删</li>
 *   <li>逐表拉取：互联网有变化的行 → 和本地同主键的行合并 → 两边写</li>
 *   <li>逐表推送：本地有变化的行 → 取互联网同主键的行合并 → 两边写</li>
 * </ol>
 */
public class StreamSyncService {

    private static final Logger log = LoggerFactory.getLogger(StreamSyncService.class);

    static final String PULL_PREFIX = "pull.";
    static final String PUSH_PREFIX = "push.";
    static final String PULL_DELETES = "pull.deletes";
    static final String PUSH_DELETES = "push.deletes";

    /** 两边数据库时间相差超过这个秒数告警。 */
    private static final long CLOCK_SKEW_ALERT_SECONDS = 60;

    private final SyncProperties props;
    private final InternetSyncClient client;
    private final RowStore local;
    private final RowApplier localApplier;
    private final MergeRunner merger;
    private final SyncStateStore state;
    private final DeleteLogReader localDeleteLogs;
    private final SchemaGuard schemaGuard;

    public StreamSyncService(SyncProperties props, InternetSyncClient client, RowStore local, RowApplier localApplier,
                             MergeRunner merger, SyncStateStore state, DeleteLogReader localDeleteLogs,
                             SchemaGuard schemaGuard) {
        this.props = props;
        this.client = client;
        this.local = local;
        this.localApplier = localApplier;
        this.merger = merger;
        this.state = state;
        this.localDeleteLogs = localDeleteLogs;
        this.schemaGuard = schemaGuard;
    }

    public void runOnce() {
        Map<String, SyncApi.Cursor> pullCursors = new LinkedHashMap<>();
        for (SyncTable t : SyncRegistry.streamTables()) {
            Cursor c = state.getCursor(PULL_PREFIX + t.name());
            if (c != null) {
                pullCursors.put(t.name(), new SyncApi.Cursor(c.time(), c.pk()));
            }
        }
        SyncApi.ChangesResponse changes = client.call(SyncApi.CHANGES, new SyncApi.ChangesRequest(pullCursors),
            SyncApi.ChangesResponse.class);
        String localNow = local.dbNow();
        checkClock(localNow, changes.now());
        schemaGuard.refresh(changes.columnSignatures(), changes.errors());

        try {
            pullDeletes(changes.now());
            pushDeletes(localNow);
        } catch (RuntimeException e) {
            log.error("[sync] 删除同步失败", e);
            SyncAlert.raise("DELETE", "删除同步失败，下一轮重试：{}", e.getMessage());
        }

        for (SyncTable t : SyncRegistry.streamTables()) {
            if (schemaGuard.isBlocked(t)) {
                continue;
            }
            try {
                MergeRunner.Stats pulled = pull(t, changes.maxTimes().get(t.name()), changes.now());
                local.fixNullTimes(t);
                MergeRunner.Stats pushed = push(t, local.dbNow());
                MergeRunner.Stats total = pulled.plus(pushed);
                if (total.toZlw() + total.toInternet() + total.failed() > 0) {
                    log.info("[sync] {}：写入证联网 {} 行，写入互联网 {} 行，失败 {} 行", t.name(), total.toZlw(),
                        total.toInternet(), total.failed());
                }
            } catch (RuntimeException e) {
                log.error("[sync] {} 增量同步失败", t.name(), e);
                SyncAlert.raise("TABLE", "{} 增量同步失败：{}", t.name(), e.getMessage());
            }
        }
    }

    private MergeRunner.Stats pull(SyncTable t, String remoteMax, String remoteNow) {
        if (!hasChanges(PULL_PREFIX + t.name(), remoteMax)) {
            return MergeRunner.Stats.EMPTY;
        }
        MergeRunner.Stats[] total = {MergeRunner.Stats.EMPTY};
        CursorWalker.walk(state, PULL_PREFIX + t.name(), props.getLookbackSeconds(), props.getLookbackMaxPages(),
            props.getMaxPagesPerRun(), remoteNow,
            (afterTime, afterPk) -> {
                SyncApi.RowsResponse r = client.call(SyncApi.PULL, new SyncApi.PullRequest(t.name(), afterTime, afterPk,
                    props.getPageMaxRows(), props.getPageMaxBytes()), SyncApi.RowsResponse.class);
                return new CursorWalker.Batch<>(r.rows(), r.more());
            },
            row -> row.get(t.timeColumn()), row -> row.get(t.pk().get(0)),
            rows -> {
                Map<String, Map<String, String>> remote = byKey(t, rows);
                Map<String, Map<String, String>> localRows = local.fetch(t, remote.keySet());
                total[0] = total[0].plus(merger.sync(t, remote.keySet(), localRows, remote));
            });
        return total[0];
    }

    private MergeRunner.Stats push(SyncTable t, String localNow) {
        if (!hasChanges(PUSH_PREFIX + t.name(), local.maxTime(t))) {
            return MergeRunner.Stats.EMPTY;
        }
        MergeRunner.Stats[] total = {MergeRunner.Stats.EMPTY};
        CursorWalker.walk(state, PUSH_PREFIX + t.name(), props.getLookbackSeconds(), props.getLookbackMaxPages(),
            props.getMaxPagesPerRun(), localNow,
            (afterTime, afterPk) -> {
                RowStore.Page p = local.pageByTime(t, afterTime, afterPk, props.getPageMaxRows(), props.getPageMaxBytes());
                return new CursorWalker.Batch<>(p.rows(), p.more());
            },
            row -> row.get(t.timeColumn()), row -> row.get(t.pk().get(0)),
            rows -> {
                Map<String, Map<String, String>> localRows = byKey(t, rows);
                Map<String, Map<String, String>> remote = merger.fetchRemote(t, localRows.keySet());
                total[0] = total[0].plus(merger.sync(t, localRows.keySet(), localRows, remote));
            });
        return total[0];
    }

    /** 数据源最大更新时间落在“游标 − 回看”之后才需要读。 */
    private boolean hasChanges(String cursorKey, String maxTime) {
        if (maxTime == null) {
            return false;
        }
        Cursor c = state.getCursor(cursorKey);
        return c == null || SyncTimes.compare(maxTime, SyncTimes.minusSeconds(c.time(), props.getLookbackSeconds())) >= 0;
    }

    /** 互联网删掉的行在证联网删除。 */
    private void pullDeletes(String remoteNow) {
        CursorWalker.walk(state, PULL_DELETES, props.getLookbackSeconds(), props.getLookbackMaxPages(),
            props.getMaxPagesPerRun(), remoteNow,
            (afterTime, afterId) -> {
                SyncApi.DeletesResponse r = client.call(SyncApi.DELETES, new SyncApi.DeletesRequest(afterTime,
                    afterId == null ? null : Long.valueOf(afterId), props.getPageMaxRows()), SyncApi.DeletesResponse.class);
                return new CursorWalker.Batch<>(r.logs(), r.more());
            },
            SyncApi.DeleteLog::time, l -> String.valueOf(l.id()),
            logs -> applyDeletes(logs, true));
    }

    /** 证联网删掉的行在互联网删除。 */
    private void pushDeletes(String localNow) {
        CursorWalker.walk(state, PUSH_DELETES, props.getLookbackSeconds(), props.getLookbackMaxPages(),
            props.getMaxPagesPerRun(), localNow,
            (afterTime, afterId) -> {
                List<SyncApi.DeleteLog> logs = localDeleteLogs.read(afterTime, afterId == null ? null : Long.valueOf(afterId),
                    props.getPageMaxRows() + 1);
                boolean more = logs.size() > props.getPageMaxRows();
                return new CursorWalker.Batch<>(more ? logs.subList(0, props.getPageMaxRows()) : logs, more);
            },
            SyncApi.DeleteLog::time, l -> String.valueOf(l.id()),
            logs -> applyDeletes(logs, false));
    }

    private void applyDeletes(List<SyncApi.DeleteLog> logs, boolean toLocal) {
        Map<String, List<String>> keysByTable = new LinkedHashMap<>();
        for (SyncApi.DeleteLog l : logs) {
            SyncTable t = SyncRegistry.find(l.table());
            if (!l.stillExists() && t != null) {
                keysByTable.computeIfAbsent(t.name(), k -> new ArrayList<>()).add(l.key());
            }
        }
        keysByTable.forEach((table, keys) -> {
            SyncTable t = SyncRegistry.require(table);
            List<RowOp> ops = keys.stream().map(k -> RowOp.delete(PkKey.parse(k), null)).toList();
            List<ApplyResult> results;
            if (toLocal) {
                results = localApplier.applyBatch(t, ops);
            } else {
                results = client.call(SyncApi.APPLY, new SyncApi.ApplyRequest(t.name(), ops), SyncApi.ApplyResponse.class).results();
            }
            List<String> done = new ArrayList<>();
            int deleted = 0;
            String firstError = null;
            for (int i = 0; i < keys.size(); i++) {
                ApplyResult r = results.get(i);
                if (r.success()) {
                    state.removeBase(t.name(), keys.get(i));
                    done.add(keys.get(i));
                    deleted += r.status() == ApplyResult.Status.OK ? 1 : 0;
                } else if (firstError == null) {
                    firstError = keys.get(i) + "：" + r.message();
                }
            }
            state.clearErrors(t.name(), done);
            if (deleted > 0) {
                log.info("[sync] {}：{}删除 {} 行", t.name(), toLocal ? "证联网" : "互联网", deleted);
            }
            if (firstError != null) {
                // 不推进删除游标，下一轮整页重做（删除可重复执行）
                throw new IllegalStateException(t.name() + " 删除失败 " + firstError);
            }
        });
    }

    private void checkClock(String localNow, String remoteNow) {
        if (localNow == null || remoteNow == null) {
            return;
        }
        long diff = Math.abs(Duration.between(SyncTimes.parse(localNow), SyncTimes.parse(remoteNow)).getSeconds());
        if (diff > CLOCK_SKEW_ALERT_SECONDS) {
            SyncAlert.raise("CLOCK", "证联网和互联网数据库时间相差 {} 秒（证联网 {}，互联网 {}），请检查时钟同步",
                diff, localNow, remoteNow);
        }
    }

    /** 行列表转 主键文本 → 行。 */
    static Map<String, Map<String, String>> byKey(SyncTable t, List<Map<String, String>> rows) {
        Map<String, Map<String, String>> map = new LinkedHashMap<>();
        for (Map<String, String> row : rows) {
            map.put(PkKey.of(t, row), row);
        }
        return map;
    }
}
