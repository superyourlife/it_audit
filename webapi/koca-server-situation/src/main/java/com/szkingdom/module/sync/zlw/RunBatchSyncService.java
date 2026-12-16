package com.szkingdom.module.sync.zlw;

import com.szkingdom.module.sync.config.SyncProperties;
import com.szkingdom.module.sync.core.ApplyResult;
import com.szkingdom.module.sync.core.Digests;
import com.szkingdom.module.sync.core.PkKey;
import com.szkingdom.module.sync.core.RowOp;
import com.szkingdom.module.sync.jdbc.RowStore;
import com.szkingdom.module.sync.meta.SyncRegistry;
import com.szkingdom.module.sync.meta.SyncTable;
import com.szkingdom.module.sync.remote.InternetSyncClient;
import com.szkingdom.module.sync.remote.SyncApi;
import com.szkingdom.module.sync.support.SyncAlert;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 科技风险跑批结果（证联网 → 互联网）：每个模型只推页面会用到的那个批次。
 *
 * <p>只在证联网跑批（互联网的科技风险服务配 {@code techrisk.run.enabled=false}）。整体风险、机构风险页面固定取
 * 模型的最新成功批次，不能选历史批次（12-16 确认只看最新结果），所以互联网只保留每个模型的最新成功批次：
 * 和页面一样，按批次状态为成功、创建时间倒序取第一个。互联网没有或不一样时整组推过去：先在一个事务里清掉互联网上
 * 这个批次的全部结果，批次行先以“运行中”插入（明细的外键要它），明细按表、按主键分页推送，最后把批次行改成
 * 证联网的样子并读回核对。新批次推完后再删互联网上的其他批次；推送失败时保留旧批次，页面不会变空，
 * 批次行停在“运行中”，下一轮整组重推。推送期间页面仍显示旧批次（页面只取成功批次）。</p>
 *
 * <p>在镜像快照之后执行（{@link ZlwSyncScheduler}），新批次用到的模型配置先到互联网。</p>
 */
public class RunBatchSyncService {

    private static final Logger log = LoggerFactory.getLogger(RunBatchSyncService.class);

    static final String STATUS_COLUMN = "BATCH_STATUS";
    static final String STAT_STATUS_COLUMN = "STAT_STATUS";
    static final String CREATED_COLUMN = "GMT_CREATED";
    static final String MODEL_COLUMN = "MODEL_ID";
    static final String TENANT_COLUMN = "TENANT_ID";
    /** 页面展示的批次状态。 */
    static final String SHOWN_STATUS = "SUCCESS";
    /** 推送中批次行在互联网上的状态。 */
    static final String PUSHING_STATUS = "RUNNING";

    private final InternetSyncClient client;
    private final RowStore local;
    private final SchemaGuard schemaGuard;
    private final SyncProperties.RunBatch config;
    private final long maxBytes;
    /** 推送后互联网读回的批次行和证联网仍不一致的批次（主键文本 → 证联网摘要），不再重推，避免每轮整组重推。 */
    private final Map<String, String> unstable = new ConcurrentHashMap<>();

    public RunBatchSyncService(InternetSyncClient client, RowStore local, SchemaGuard schemaGuard, SyncProperties props) {
        this.client = client;
        this.local = local;
        this.schemaGuard = schemaGuard;
        this.config = props.getRunBatch();
        this.maxBytes = props.getPageMaxBytes();
    }

    public void runOnce() {
        if (!config.isEnabled()) {
            return;
        }
        List<SyncTable> tables = SyncRegistry.batchTables();
        for (SyncTable t : tables) {
            if (schemaGuard.isBlocked(t)) {
                log.debug("[sync] 科技风险结果表 {} 结构不一致或不可读，本轮不推送", t.name());
                return;
            }
        }
        SyncTable header = tables.get(0);
        String idColumn = header.pk().get(0);
        List<Map<String, String>> batches = local.loadAll(header);
        Map<String, String> remote = client.call(SyncApi.BATCH_LIST, new SyncApi.BatchListRequest(),
            SyncApi.BatchListResponse.class).digests();

        Map<String, Map<String, String>> byKey = new HashMap<>();
        for (Map<String, String> batch : batches) {
            byKey.put(PkKey.of(header, batch), batch);
        }
        Map<String, Map<String, String>> latest = latestPerModel(batches);
        Set<String> targets = new HashSet<>();
        Set<String> failedModels = new HashSet<>();
        for (Map.Entry<String, Map<String, String>> e : latest.entrySet()) {
            Map<String, String> batch = e.getValue();
            String key = PkKey.of(header, batch);
            targets.add(key);
            String digest = Digests.rowDigest(batch);
            if (digest.equals(remote.get(key)) || digest.equals(unstable.get(key))) {
                continue;
            }
            try {
                push(tables, batch);
            } catch (RuntimeException ex) {
                failedModels.add(e.getKey());
                log.error("[sync] 推送科技风险批次 {} 失败", batch.get(idColumn), ex);
                SyncAlert.raise("RUNBATCH", "推送科技风险批次 {} 失败，互联网保留旧批次，下一轮整组重推：{}",
                    batch.get(idColumn), ex.getMessage());
            }
        }
        // 互联网上的其他批次：这个模型的最新批次推送失败时先保留，其余删除
        for (String key : remote.keySet()) {
            if (targets.contains(key)) {
                continue;
            }
            Map<String, String> zlw = byKey.get(key);
            if (zlw != null && failedModels.contains(modelKey(zlw))) {
                continue;
            }
            String batchId = PkKey.parse(key).get(0);
            try {
                clear(batchId, zlw == null ? "证联网没有这个批次" : "不是最新成功批次");
            } catch (RuntimeException ex) {
                SyncAlert.raise("RUNBATCH", "删除互联网科技风险批次 {} 失败，下一轮重试：{}", batchId, ex.getMessage());
            }
        }
    }

    /** 每个模型的最新成功批次：模型 → 批次行。和页面取法一致：状态为成功，按创建时间倒序（同一时间按 ID）取第一个。 */
    static Map<String, Map<String, String>> latestPerModel(List<Map<String, String>> batches) {
        Comparator<Map<String, String>> newer = Comparator
            .comparing((Map<String, String> b) -> Objects.toString(b.get(CREATED_COLUMN), ""))
            .thenComparing(b -> Objects.toString(b.get("ID"), ""));
        Map<String, Map<String, String>> latest = new LinkedHashMap<>();
        for (Map<String, String> batch : batches) {
            if (!SHOWN_STATUS.equals(batch.get(STATUS_COLUMN)) || "RUNNING".equals(batch.get(STAT_STATUS_COLUMN))) {
                continue;
            }
            latest.merge(modelKey(batch), batch, (a, b) -> newer.compare(a, b) >= 0 ? a : b);
        }
        return latest;
    }

    private static String modelKey(Map<String, String> batch) {
        return Objects.toString(batch.get(TENANT_COLUMN), "") + '\u0001' + Objects.toString(batch.get(MODEL_COLUMN), "");
    }

    void push(List<SyncTable> tables, Map<String, String> batch) {
        SyncTable header = tables.get(0);
        List<String> pk = PkKey.values(header, batch);
        String batchId = pk.get(0);
        long started = System.currentTimeMillis();
        clear(batchId, null);

        Map<String, String> placeholder = new LinkedHashMap<>(batch);
        placeholder.put(STATUS_COLUMN, PUSHING_STATUS);
        apply(header, RowOp.insert(pk, placeholder));
        long rows = 0;
        for (SyncTable t : tables.subList(1, tables.size())) {
            rows += pushTable(t, batchId);
        }
        Map<String, String> values = new LinkedHashMap<>(batch);
        header.pk().forEach(values::remove);
        apply(header, RowOp.update(pk, values, null));

        // 读回核对：两边取值格式不一致时摘要永远对不上，会每轮整组重推，这里发现就停推并告警
        String key = PkKey.of(header, batch);
        List<Map<String, String>> back = client.call(SyncApi.ROWS, new SyncApi.RowsRequest(header.name(), List.of(key)),
            SyncApi.RowsResponse.class).rows();
        String digest = Digests.rowDigest(batch);
        if (back.size() != 1 || !digest.equals(Digests.rowDigest(back.get(0)))) {
            unstable.put(key, digest);
            SyncAlert.raise("RUNBATCH", "科技风险批次 {} 已推送，但互联网读回的批次行和证联网不一致，停止重推这个批次，"
                + "请核对两边的列：{}", batchId, back.size() == 1 ? differentColumns(batch, back.get(0)) : "读不到批次行");
            return;
        }
        log.info("[sync] 科技风险批次 {} 已推送到互联网：明细 {} 行，用时 {} 毫秒", batchId, rows,
            System.currentTimeMillis() - started);
    }

    private static Map<String, String> differentColumns(Map<String, String> zlw, Map<String, String> internet) {
        Map<String, String> diff = new LinkedHashMap<>();
        Set<String> cols = new HashSet<>(zlw.keySet());
        cols.addAll(internet.keySet());
        for (String c : cols) {
            if (!Objects.equals(zlw.get(c), internet.get(c))) {
                diff.put(c, zlw.get(c) + " / " + internet.get(c));
            }
        }
        return diff;
    }

    private long pushTable(SyncTable t, String batchId) {
        String after = null;
        long total = 0;
        while (true) {
            RowStore.Page page = local.pageByBatch(t, batchId, after, Math.max(1, config.getPageRows()), maxBytes);
            if (!page.rows().isEmpty()) {
                client.call(SyncApi.BATCH_INSERT, new SyncApi.BatchInsertRequest(t.name(), page.rows()),
                    SyncApi.BatchInsertResponse.class);
                total += page.rows().size();
                after = page.rows().get(page.rows().size() - 1).get(t.pk().get(0));
            }
            if (!page.more()) {
                return total;
            }
        }
    }

    private void clear(String batchId, String reason) {
        Map<String, Integer> deleted = client.call(SyncApi.BATCH_CLEAR, new SyncApi.BatchClearRequest(batchId),
            SyncApi.BatchClearResponse.class).deleted();
        if (reason != null) {
            log.info("[sync] 互联网科技风险批次 {} 已删除（{}）：{}", batchId, reason, deleted);
        }
    }

    private void apply(SyncTable t, RowOp op) {
        List<ApplyResult> results = client.call(SyncApi.APPLY, new SyncApi.ApplyRequest(t.name(), List.of(op)),
            SyncApi.ApplyResponse.class).results();
        ApplyResult r = results.isEmpty() ? null : results.get(0);
        if (r == null || !r.success()) {
            throw new IllegalStateException("写互联网 " + t.name() + " 失败：" + (r == null ? "无结果" : r.status() + " " + r.message()));
        }
    }
}
