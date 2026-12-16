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

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 科技风险跑批结果（证联网 → 互联网），按批次整组推送。
 *
 * <p>只在证联网跑批（互联网的科技风险服务配 {@code techrisk.run.enabled=false}）。批次跑完（状态到终态）后
 * 不再变化、不删除，所以不逐行合并，整组复制：比较两边批次行的摘要，互联网没有或不一样的批次，先在一个事务里
 * 清掉互联网上这个批次的全部结果，再按外键顺序插入：批次行先以“运行中”插入（明细的外键要它），
 * 明细按表、按主键分页推送，最后把批次行改成证联网的样子。中途失败时互联网的批次行停在“运行中”，
 * 摘要和证联网不同，下一轮整组重推。推送期间互联网页面上这个批次显示为运行中，和证联网跑批时一样。</p>
 *
 * <p>证联网还没跑完的批次不推。互联网有、证联网没有的批次（例如互联网关跑批开关之前自己跑的）整组删除。
 * 新的批次先推，上线首次补推历史批次时最新结果最先出现。</p>
 */
public class RunBatchSyncService {

    private static final Logger log = LoggerFactory.getLogger(RunBatchSyncService.class);

    static final String STATUS_COLUMN = "BATCH_STATUS";
    static final String STAT_STATUS_COLUMN = "STAT_STATUS";
    static final String CREATED_COLUMN = "GMT_CREATED";
    /** 批次终态：跑完了，不会再变。 */
    static final Set<String> FINISHED = Set.of("SUCCESS", "PARTIAL_SUCCESS", "FAILED", "TERMINATED");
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
        List<Map<String, String>> batches = local.loadAll(header);
        Map<String, String> remote = client.call(SyncApi.BATCH_LIST, new SyncApi.BatchListRequest(),
            SyncApi.BatchListResponse.class).digests();

        Set<String> localKeys = new HashSet<>();
        List<Map<String, String>> pending = new ArrayList<>();
        for (Map<String, String> batch : batches) {
            String key = PkKey.of(header, batch);
            localKeys.add(key);
            String digest = Digests.rowDigest(batch);
            if (finished(batch) && !digest.equals(remote.get(key)) && !digest.equals(unstable.get(key))) {
                pending.add(batch);
            }
        }
        for (String key : remote.keySet()) {
            if (!localKeys.contains(key)) {
                clear(PkKey.parse(key).get(0), "证联网没有这个批次");
            }
        }
        // 新的批次先推
        pending.sort(Comparator.comparing((Map<String, String> b) -> Objects.toString(b.get(CREATED_COLUMN), ""))
            .thenComparing(b -> Objects.toString(b.get(header.pk().get(0)), "")).reversed());
        int limit = Math.max(1, config.getMaxBatchesPerRun());
        for (int i = 0; i < pending.size() && i < limit; i++) {
            Map<String, String> batch = pending.get(i);
            try {
                push(tables, batch);
            } catch (RuntimeException e) {
                log.error("[sync] 推送科技风险批次 {} 失败", batch.get(header.pk().get(0)), e);
                SyncAlert.raise("RUNBATCH", "推送科技风险批次 {} 失败，下一轮整组重推：{}",
                    batch.get(header.pk().get(0)), e.getMessage());
            }
        }
        if (pending.size() > limit) {
            log.info("[sync] 还有 {} 个科技风险批次待推送", pending.size() - limit);
        }
    }

    static boolean finished(Map<String, String> batch) {
        return FINISHED.contains(batch.get(STATUS_COLUMN)) && !"RUNNING".equals(batch.get(STAT_STATUS_COLUMN));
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
