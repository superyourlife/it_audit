package com.szkingdom.module.sync.zlw;

import com.szkingdom.module.sync.core.ApplyResult;
import com.szkingdom.module.sync.core.BaseState;
import com.szkingdom.module.sync.core.IdRangeGuard;
import com.szkingdom.module.sync.core.MergeEngine;
import com.szkingdom.module.sync.core.MergeEngine.Outcome;
import com.szkingdom.module.sync.core.PkKey;
import com.szkingdom.module.sync.core.RowApplier;
import com.szkingdom.module.sync.core.RowOp;
import com.szkingdom.module.sync.file.ZlwFileSync;
import com.szkingdom.module.sync.jdbc.SyncDb;
import com.szkingdom.module.sync.meta.SyncTable;
import com.szkingdom.module.sync.remote.InternetSyncClient;
import com.szkingdom.module.sync.remote.SyncApi;
import com.szkingdom.module.sync.state.SyncStateStore;
import com.szkingdom.module.sync.support.SyncAlert;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 对一批主键执行“读两边 → 合并 → 写两边 → 记基准”。增量、用户比对、失败重试共用。
 *
 * <p>顺序：先处理附件，再写互联网（/apply），再写证联网本地，最后在一个事务里更新基准。
 * 两边都写成功的行才更新基准，任一边失败的行记入失败表，下一轮按当时两边的数据重新合并，结果会收敛。</p>
 */
public class MergeRunner {

    private static final int APPLY_CHUNK = 500;

    /** 一批的统计。 */
    public record Stats(int toZlw, int toInternet, int failed) {
        public static final Stats EMPTY = new Stats(0, 0, 0);

        public Stats plus(Stats o) {
            return new Stats(toZlw + o.toZlw, toInternet + o.toInternet, failed + o.failed);
        }
    }

    private final SyncDb db;
    private final RowApplier localApplier;
    private final SyncStateStore state;
    private final InternetSyncClient client;
    private final ZlwFileSync fileSync;

    public MergeRunner(SyncDb db, RowApplier localApplier, SyncStateStore state, InternetSyncClient client,
                       ZlwFileSync fileSync) {
        this.db = db;
        this.localApplier = localApplier;
        this.state = state;
        this.client = client;
        this.fileSync = fileSync;
    }

    /**
     * @param local  证联网的行（主键文本 → 行），不存在的不放
     * @param remote 互联网的行
     */
    public Stats sync(SyncTable t, Collection<String> keys, Map<String, Map<String, String>> local,
                      Map<String, Map<String, String>> remote) {
        if (keys.isEmpty()) {
            return Stats.EMPTY;
        }
        Set<String> keySet = new LinkedHashSet<>(keys);
        Map<String, BaseState> bases = state.loadBase(t.name(), keySet);
        List<Outcome> outcomes = new ArrayList<>(keySet.size());
        List<String> collisions = new ArrayList<>();
        List<String> internetInZlwRange = new ArrayList<>();
        for (String key : keySet) {
            Map<String, String> l = local.get(key);
            Map<String, String> r = remote.get(key);
            BaseState b = bases.get(key);
            switch (IdRangeGuard.check(t, key, l, r, b)) {
                case COLLISION -> {
                    collisions.add(key);
                    continue;
                }
                case INTERNET_ID_IN_ZLW_RANGE -> internetInZlwRange.add(key);
                default -> {
                }
            }
            outcomes.add(MergeEngine.merge(t, key, l, r, b));
        }
        if (!internetInZlwRange.isEmpty()) {
            SyncAlert.raise("IDRANGE", "{}：互联网新建的 {} 条记录 ID 落在证联网号段（≥{}），说明证联网新建过填报记录、"
                + "互联网自增值已被推高，两边可能撞号，请查清证联网记录的来源（见部署说明第 8 节）。主键：{}", t.name(), internetInZlwRange.size(),
                t.zlwIdFloor(), abbreviate(internetInZlwRange));
        }
        if (!collisions.isEmpty()) {
            recordCollisions(t, collisions);
        }
        Map<String, String> failures = new HashMap<>();

        // 附件：要写到互联网的先上传，失败的行本次不写互联网；写到证联网的建下载任务
        if (t.fileRefColumn() != null) {
            handleFiles(t, outcomes, failures);
        }

        Map<String, ApplyResult> internetResults = applyRemote(t, outcomes, failures);
        Map<String, ApplyResult> zlwResults = applyLocal(t, outcomes);

        List<String> okKeys = new ArrayList<>();
        int toZlw = 0;
        int toInternet = 0;
        int failed = 0;
        for (Outcome o : outcomes) {
            ApplyResult ir = internetResults.get(o.key());
            ApplyResult zr = zlwResults.get(o.key());
            if (ir != null && ir.status() == ApplyResult.Status.OK) {
                toInternet++;
            }
            if (zr != null && zr.status() == ApplyResult.Status.OK) {
                toZlw++;
            }
            String fail = failures.get(o.key());
            if (fail == null && ir != null && !ir.success()) {
                fail = "互联网 " + ir.status() + "：" + ir.message();
            }
            if (fail == null && zr != null && !zr.success()) {
                fail = "证联网 " + zr.status() + "：" + zr.message();
            }
            if (fail != null) {
                failures.put(o.key(), fail);
                failed++;
            } else {
                okKeys.add(o.key());
            }
        }

        db.inTx(() -> {
            for (Outcome o : outcomes) {
                String fail = failures.get(o.key());
                if (fail != null) {
                    state.recordError(t.name(), o.key(), fail);
                    continue;
                }
                switch (o.baseAction()) {
                    case SET -> state.saveBase(t.name(), o.key(), o.newBase(), o.rowDigest());
                    case REMOVE -> state.removeBase(t.name(), o.key());
                    default -> {
                    }
                }
            }
        });
        state.clearErrors(t.name(), okKeys);
        return new Stats(toZlw, toInternet, failed + collisions.size());
    }

    /** 撞号的行不合并，记失败表；第一次发现时告警，之后由失败重试按次数告警。 */
    private void recordCollisions(SyncTable t, List<String> keys) {
        List<String> firstSeen = new ArrayList<>();
        db.inTx(() -> {
            for (String key : keys) {
                int attempts = state.recordError(t.name(), key,
                    "ID 撞号：两边各自新建了同一 ID 的不同记录，已停止合并，需人工处理（其中一边改用新 ID 后会自动恢复）");
                if (attempts == 1) {
                    firstSeen.add(key);
                }
            }
        });
        if (!firstSeen.isEmpty()) {
            SyncAlert.raise("IDRANGE", "{}：{} 条记录两边各自新建了同一 ID，已停止合并，需人工处理。主键：{}",
                t.name(), firstSeen.size(), abbreviate(firstSeen));
        }
    }

    private static String abbreviate(List<String> keys) {
        return keys.size() <= 10 ? String.join(" ", keys) : String.join(" ", keys.subList(0, 10)) + " 等";
    }

    private void handleFiles(SyncTable t, List<Outcome> outcomes, Map<String, String> failures) {
        String col = t.fileRefColumn();
        List<String> toLocal = new ArrayList<>();
        Map<String, List<String>> remoteKeysByCode = new HashMap<>();
        for (Outcome o : outcomes) {
            if (o.zlwOp() != null && o.zlwOp().type() != RowOp.OpType.DELETE) {
                String code = o.zlwOp().values().get(col);
                if (code != null) {
                    toLocal.add(code);
                }
            }
            if (o.internetOp() != null && o.internetOp().type() != RowOp.OpType.DELETE) {
                String code = o.internetOp().values().get(col);
                if (code != null) {
                    remoteKeysByCode.computeIfAbsent(code, c -> new ArrayList<>()).add(o.key());
                }
            }
        }
        fileSync.ensureLocal(toLocal);
        if (!remoteKeysByCode.isEmpty()) {
            fileSync.ensureRemote(remoteKeysByCode.keySet()).forEach((code, msg) ->
                remoteKeysByCode.get(code).forEach(key -> failures.put(key, msg)));
        }
    }

    private Map<String, ApplyResult> applyRemote(SyncTable t, List<Outcome> outcomes, Map<String, String> failures) {
        List<Outcome> list = outcomes.stream()
            .filter(o -> o.internetOp() != null && !failures.containsKey(o.key()))
            .toList();
        Map<String, ApplyResult> results = new HashMap<>();
        for (int from = 0; from < list.size(); from += APPLY_CHUNK) {
            List<Outcome> chunk = list.subList(from, Math.min(list.size(), from + APPLY_CHUNK));
            List<RowOp> ops = chunk.stream().map(Outcome::internetOp).toList();
            try {
                SyncApi.ApplyResponse resp = client.call(SyncApi.APPLY, new SyncApi.ApplyRequest(t.name(), ops),
                    SyncApi.ApplyResponse.class);
                if (resp.results() == null || resp.results().size() != ops.size()) {
                    throw new IllegalStateException("互联网返回的结果条数不对");
                }
                for (int i = 0; i < chunk.size(); i++) {
                    results.put(chunk.get(i).key(), resp.results().get(i));
                }
            } catch (RuntimeException e) {
                ApplyResult err = ApplyResult.error(RowApplier.shortMessage(e));
                chunk.forEach(o -> results.put(o.key(), err));
            }
        }
        return results;
    }

    private Map<String, ApplyResult> applyLocal(SyncTable t, List<Outcome> outcomes) {
        List<Outcome> list = outcomes.stream().filter(o -> o.zlwOp() != null).toList();
        Map<String, ApplyResult> results = new HashMap<>();
        for (int from = 0; from < list.size(); from += APPLY_CHUNK) {
            List<Outcome> chunk = list.subList(from, Math.min(list.size(), from + APPLY_CHUNK));
            List<ApplyResult> rs = localApplier.applyBatch(t, chunk.stream().map(Outcome::zlwOp).toList());
            for (int i = 0; i < chunk.size(); i++) {
                results.put(chunk.get(i).key(), rs.get(i));
            }
        }
        return results;
    }

    /** 按主键从互联网取行（分批）。 */
    public Map<String, Map<String, String>> fetchRemote(SyncTable t, Collection<String> keys) {
        Map<String, Map<String, String>> result = new HashMap<>();
        List<String> list = new ArrayList<>(keys);
        for (int from = 0; from < list.size(); from += APPLY_CHUNK) {
            List<String> chunk = list.subList(from, Math.min(list.size(), from + APPLY_CHUNK));
            SyncApi.RowsResponse resp = client.call(SyncApi.ROWS, new SyncApi.RowsRequest(t.name(), chunk),
                SyncApi.RowsResponse.class);
            for (Map<String, String> row : resp.rows()) {
                result.put(PkKey.of(t, row), row);
            }
        }
        return result;
    }
}
