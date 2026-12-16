package com.szkingdom.module.sync.zlw;

import com.szkingdom.module.sync.core.ApplyResult;
import com.szkingdom.module.sync.core.Digests;
import com.szkingdom.module.sync.core.PkKey;
import com.szkingdom.module.sync.core.RowApplier;
import com.szkingdom.module.sync.core.RowOp;
import com.szkingdom.module.sync.jdbc.RowStore;
import com.szkingdom.module.sync.meta.SyncRegistry;
import com.szkingdom.module.sync.meta.SyncTable;
import com.szkingdom.module.sync.remote.InternetSyncClient;
import com.szkingdom.module.sync.remote.SyncApi;
import com.szkingdom.module.sync.support.SyncAlert;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 镜像表快照（证联网 → 互联网）：菜单权限、角色、机构、部门、字典、监管端维护的基础数据、科技风险模型配置。
 * 先比整表摘要，一样就跳过；不一样再逐行比，互联网多的删、少的插、不同的整行覆盖。
 * 插入和覆盖按登记顺序，删除最后倒序做，有外键的表（科技风险配置）父表登记在前即可。
 */
public class MirrorSyncService {

    private static final Logger log = LoggerFactory.getLogger(MirrorSyncService.class);
    private static final int CHUNK = 500;

    private final InternetSyncClient client;
    private final RowStore local;
    private final SchemaGuard schemaGuard;

    public MirrorSyncService(InternetSyncClient client, RowStore local, SchemaGuard schemaGuard) {
        this.client = client;
        this.local = local;
        this.schemaGuard = schemaGuard;
    }

    public void runOnce() {
        Map<String, Map<String, String>> localDigests = new LinkedHashMap<>();
        Map<String, String> localTableDigests = new LinkedHashMap<>();
        for (SyncTable t : SyncRegistry.mirrorTables()) {
            if (schemaGuard.isBlocked(t)) {
                continue;
            }
            try {
                Map<String, String> digests = local.rowDigests(t);
                localDigests.put(t.name(), digests);
                localTableDigests.put(t.name(), Digests.tableDigest(digests));
            } catch (RuntimeException e) {
                SyncAlert.raise("MIRROR", "读取证联网 {} 失败：{}", t.name(), e.getMessage());
            }
        }
        if (localTableDigests.isEmpty()) {
            return;
        }
        SyncApi.TableDigestsResponse remote = client.call(SyncApi.TABLE_DIGESTS,
            new SyncApi.TableDigestsRequest(new ArrayList<>(localTableDigests.keySet())), SyncApi.TableDigestsResponse.class);
        // 插入、修改按登记顺序（父表在前），删除放到最后倒序执行（子表的行先删），外键不会挡住
        Map<SyncTable, List<RowOp>> deletes = new LinkedHashMap<>();
        for (Map.Entry<String, String> e : localTableDigests.entrySet()) {
            SyncTable t = SyncRegistry.require(e.getKey());
            if (remote.errors() != null && remote.errors().containsKey(t.name())) {
                SyncAlert.raise("MIRROR", "读取互联网 {} 失败：{}", t.name(), remote.errors().get(t.name()));
                continue;
            }
            if (e.getValue().equals(remote.digests().get(t.name()))) {
                continue;
            }
            try {
                deletes.put(t, syncTable(t, localDigests.get(t.name())));
            } catch (RuntimeException ex) {
                log.error("[sync] 快照 {} 失败", t.name(), ex);
                SyncAlert.raise("MIRROR", "快照 {} 失败：{}", t.name(), ex.getMessage());
            }
        }
        List<SyncTable> order = new ArrayList<>(deletes.keySet());
        Collections.reverse(order);
        for (SyncTable t : order) {
            if (!deletes.get(t).isEmpty()) {
                send(t, deletes.get(t), "删除");
            }
        }
    }

    /** 写入互联网少的、不同的行，返回互联网多出来要删的行（由调用方最后倒序删）。 */
    List<RowOp> syncTable(SyncTable t, Map<String, String> localDigests) {
        Map<String, String> remoteDigests = client.call(SyncApi.DIGESTS, new SyncApi.DigestsRequest(t.name()),
            SyncApi.DigestsResponse.class).digests();
        List<String> changed = new ArrayList<>();
        for (Map.Entry<String, String> e : localDigests.entrySet()) {
            if (!e.getValue().equals(remoteDigests.get(e.getKey()))) {
                changed.add(e.getKey());
            }
        }
        Map<String, Map<String, String>> localRows = local.fetch(t, changed);
        List<RowOp> ops = new ArrayList<>();
        for (String key : changed) {
            Map<String, String> row = localRows.get(key);
            if (row == null) {
                continue;
            }
            String rd = remoteDigests.get(key);
            if (rd == null) {
                ops.add(RowOp.insert(PkKey.parse(key), row));
            } else {
                Map<String, String> values = new LinkedHashMap<>(row);
                t.pk().forEach(values::remove);
                ops.add(RowOp.update(PkKey.parse(key), values, rd));
            }
        }
        List<RowOp> deletes = new ArrayList<>();
        for (Map.Entry<String, String> e : remoteDigests.entrySet()) {
            if (!localDigests.containsKey(e.getKey())) {
                deletes.add(RowOp.delete(PkKey.parse(e.getKey()), e.getValue()));
            }
        }
        if (!ops.isEmpty()) {
            send(t, ops, "写入");
        }
        return deletes;
    }

    private void send(SyncTable t, List<RowOp> ops, String action) {
        int ok = 0;
        int failed = 0;
        String firstError = null;
        for (int from = 0; from < ops.size(); from += CHUNK) {
            List<RowOp> chunk = ops.subList(from, Math.min(ops.size(), from + CHUNK));
            List<ApplyResult> results;
            try {
                results = client.call(SyncApi.APPLY, new SyncApi.ApplyRequest(t.name(), chunk), SyncApi.ApplyResponse.class).results();
            } catch (RuntimeException e) {
                failed += chunk.size();
                firstError = firstError == null ? RowApplier.shortMessage(e) : firstError;
                continue;
            }
            for (ApplyResult r : results) {
                if (r.success()) {
                    ok++;
                } else {
                    failed++;
                    firstError = firstError == null ? r.status() + " " + r.message() : firstError;
                }
            }
        }
        log.info("[sync] 快照 {}：互联网{} {} 行，失败 {} 行", t.name(), action, ok, failed);
        if (failed > 0) {
            SyncAlert.raise("MIRROR", "快照 {} 有 {} 行{}互联网失败，下一轮重试：{}", t.name(), failed, action, firstError);
        }
    }
}
