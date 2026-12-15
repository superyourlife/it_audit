package com.szkingdom.module.sync.deletelog;

import com.szkingdom.module.sync.jdbc.RowStore;
import com.szkingdom.module.sync.meta.SyncMode;
import com.szkingdom.module.sync.meta.SyncRegistry;
import com.szkingdom.module.sync.meta.SyncTable;
import com.szkingdom.module.sync.remote.SyncApi;
import com.szkingdom.module.sync.state.SyncStateStore;
import com.szkingdom.module.sync.state.SyncStateStore.DeleteLogEntry;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 读取本端删除日志，并标出“删除后又用同一主键重建”的行——这些不能让对方删。
 */
public class DeleteLogReader {

    private final SyncStateStore state;
    private final RowStore store;

    public DeleteLogReader(SyncStateStore state, RowStore store) {
        this.state = state;
        this.store = store;
    }

    public List<SyncApi.DeleteLog> read(String afterTime, Long afterId, int limit) {
        List<DeleteLogEntry> entries = state.deleteLogs(afterTime, afterId, limit);
        Map<String, Set<String>> keysByTable = new HashMap<>();
        for (DeleteLogEntry e : entries) {
            SyncTable t = SyncRegistry.find(e.table());
            if (t != null && t.mode() == SyncMode.STREAM) {
                keysByTable.computeIfAbsent(t.name(), k -> new HashSet<>()).add(e.key());
            }
        }
        Map<String, Set<String>> existing = new HashMap<>();
        keysByTable.forEach((table, keys) -> existing.put(table, store.existing(SyncRegistry.require(table), keys)));
        List<SyncApi.DeleteLog> logs = new ArrayList<>(entries.size());
        for (DeleteLogEntry e : entries) {
            SyncTable t = SyncRegistry.find(e.table());
            boolean skip = t == null || t.mode() != SyncMode.STREAM
                || existing.getOrDefault(t.name(), Set.of()).contains(e.key());
            logs.add(new SyncApi.DeleteLog(e.id(), e.time(), t == null ? e.table() : t.name(), e.key(), skip));
        }
        return logs;
    }
}
