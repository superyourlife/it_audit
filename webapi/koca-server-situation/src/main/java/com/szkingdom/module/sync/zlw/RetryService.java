package com.szkingdom.module.sync.zlw;

import com.szkingdom.module.sync.jdbc.RowStore;
import com.szkingdom.module.sync.meta.SyncRegistry;
import com.szkingdom.module.sync.meta.SyncTable;
import com.szkingdom.module.sync.state.SyncStateStore;
import com.szkingdom.module.sync.state.SyncStateStore.ErrorEntry;
import com.szkingdom.module.sync.support.SyncAlert;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 失败行重试：按当时两边的最新数据重新合并（不是重放旧操作），成功后从失败表删除。
 * 同一行失败 10 次起告警，之后每 50 次再告警一次。
 */
public class RetryService {

    private static final Logger log = LoggerFactory.getLogger(RetryService.class);

    private final RowStore local;
    private final MergeRunner merger;
    private final SyncStateStore state;
    private final SchemaGuard schemaGuard;
    private final int batchSize;

    public RetryService(RowStore local, MergeRunner merger, SyncStateStore state, SchemaGuard schemaGuard, int batchSize) {
        this.local = local;
        this.merger = merger;
        this.state = state;
        this.schemaGuard = schemaGuard;
        this.batchSize = batchSize;
    }

    public void runOnce() {
        List<ErrorEntry> errors = state.pendingErrors(batchSize);
        if (errors.isEmpty()) {
            return;
        }
        Map<String, List<String>> keysByTable = new LinkedHashMap<>();
        for (ErrorEntry e : errors) {
            if (e.attempts() == 10 || e.attempts() > 10 && e.attempts() % 50 == 0) {
                SyncAlert.raise("APPLY", "{} {} 已失败 {} 次：{}", e.table(), e.key(), e.attempts(), e.message());
            }
            keysByTable.computeIfAbsent(e.table(), k -> new ArrayList<>()).add(e.key());
        }
        keysByTable.forEach((table, keys) -> {
            SyncTable t = SyncRegistry.find(table);
            if (t == null) {
                state.clearErrors(table, keys);
                return;
            }
            if (schemaGuard.isBlocked(t)) {
                return;
            }
            try {
                MergeRunner.Stats s = merger.sync(t, keys, local.fetch(t, keys), merger.fetchRemote(t, keys));
                log.info("[sync] 重试 {}：{} 行，仍失败 {} 行", t.name(), keys.size(), s.failed());
            } catch (RuntimeException e) {
                log.warn("[sync] 重试 {} 失败：{}", t.name(), e.getMessage());
            }
        });
    }
}
