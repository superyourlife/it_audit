package com.szkingdom.module.sync.zlw;

import com.szkingdom.module.sync.core.Digests;
import com.szkingdom.module.sync.core.PkKey;
import com.szkingdom.module.sync.jdbc.RowStore;
import com.szkingdom.module.sync.meta.SyncRegistry;
import com.szkingdom.module.sync.meta.SyncTable;
import com.szkingdom.module.sync.remote.InternetSyncClient;
import com.szkingdom.module.sync.remote.SyncApi;
import com.szkingdom.module.sync.state.SyncStateStore;
import com.szkingdom.module.sync.support.SyncAlert;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * 用户表双向同步（全表比对）。用户表没有可靠的更新时间，两边又都能建用户、改密码，
 * 所以每轮比较两边每行的摘要，只把有差异的行取过来按列合并；一边删了的跟着删。
 * 登录失败次数（koca_user_pwd.wrong_time）不参与。
 */
public class ScanSyncService {

    private static final Logger log = LoggerFactory.getLogger(ScanSyncService.class);
    private static final int CHUNK = 500;

    private final InternetSyncClient client;
    private final RowStore local;
    private final MergeRunner merger;
    private final SyncStateStore state;
    private final SchemaGuard schemaGuard;

    public ScanSyncService(InternetSyncClient client, RowStore local, MergeRunner merger, SyncStateStore state,
                           SchemaGuard schemaGuard) {
        this.client = client;
        this.local = local;
        this.merger = merger;
        this.state = state;
        this.schemaGuard = schemaGuard;
    }

    public void runOnce() {
        for (SyncTable t : SyncRegistry.scanTables()) {
            if (schemaGuard.isBlocked(t)) {
                continue;
            }
            try {
                syncTable(t);
            } catch (RuntimeException e) {
                log.error("[sync] {} 比对同步失败", t.name(), e);
                SyncAlert.raise("TABLE", "{} 比对同步失败：{}", t.name(), e.getMessage());
            }
        }
    }

    void syncTable(SyncTable t) {
        Map<String, String> remoteDigests = client.call(SyncApi.DIGESTS, new SyncApi.DigestsRequest(t.name()),
            SyncApi.DigestsResponse.class).digests();
        Map<String, Map<String, String>> localRows = new HashMap<>();
        Map<String, String> localDigests = new HashMap<>();
        for (Map<String, String> row : local.loadAll(t)) {
            String key = PkKey.of(t, row);
            localRows.put(key, row);
            localDigests.put(key, Digests.rowDigest(row));
        }
        Map<String, String> baseDigests = state.loadBaseDigests(t.name());

        Set<String> candidates = new LinkedHashSet<>();
        Set<String> allKeys = new LinkedHashSet<>(localDigests.keySet());
        allKeys.addAll(remoteDigests.keySet());
        allKeys.addAll(baseDigests.keySet());
        for (String key : allKeys) {
            String l = localDigests.get(key);
            String r = remoteDigests.get(key);
            String b = baseDigests.get(key);
            // 两边不同；或两边相同但基准缺失/过期（要补基准）；或两边都没了但还留着基准
            if (!Objects.equals(l, r) || l != null && !l.equals(b) || l == null && b != null) {
                candidates.add(key);
            }
        }
        if (candidates.isEmpty()) {
            return;
        }
        List<String> list = new ArrayList<>(candidates);
        MergeRunner.Stats total = MergeRunner.Stats.EMPTY;
        for (int from = 0; from < list.size(); from += CHUNK) {
            List<String> chunk = list.subList(from, Math.min(list.size(), from + CHUNK));
            Map<String, Map<String, String>> remote = merger.fetchRemote(t, chunk);
            Map<String, Map<String, String>> localChunk = new HashMap<>();
            for (String key : chunk) {
                Map<String, String> row = localRows.get(key);
                if (row != null) {
                    localChunk.put(key, row);
                }
            }
            total = total.plus(merger.sync(t, chunk, localChunk, remote));
        }
        if (total.toZlw() + total.toInternet() + total.failed() > 0) {
            log.info("[sync] {}：写入证联网 {} 行，写入互联网 {} 行，失败 {} 行", t.name(), total.toZlw(),
                total.toInternet(), total.failed());
        }
    }
}
