package com.szkingdom.module.sync.core;

import com.szkingdom.module.sync.meta.SyncMode;
import com.szkingdom.module.sync.meta.SyncTable;
import com.szkingdom.module.sync.support.SyncTimes;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * 一行数据的双向合并（增量表、用户表）。纯计算，不访问数据库，便于单测。
 *
 * <p>输入证联网的行 L、互联网的行 R、上次两边一致时记下的列摘要 B（基准），按列决定结果：</p>
 * <ul>
 *   <li>两边相同：不动</li>
 *   <li>只有一边相对基准变了：取变了的那边</li>
 *   <li>两边都变了，或没有基准：取更新时间较新的一边；时间相同取证联网</li>
 * </ul>
 * <p>合并后两边只写有差异的列，更新时间显式写成两边较大的值（避免 ON UPDATE 刷成当前时间）。</p>
 *
 * <p>一边有一边没有时：没有基准说明是新数据，插入到另一边；有基准说明另一边删掉了——用户表（SCAN）
 * 跟着删；业务表（STREAM）的删除只认删除日志，这里不动（互联网清理掉的任务通知也走这个分支，不会被重建）。</p>
 */
public final class MergeEngine {

    /** 合并后对基准的处理。 */
    public enum BaseAction { KEEP, SET, REMOVE }

    /**
     * 合并结果。
     *
     * @param zlwOp      要在证联网执行的写操作，没有为 null
     * @param internetOp 要在互联网执行的写操作，没有为 null
     * @param newBase    baseAction 为 SET 时的新基准列摘要
     * @param rowDigest  baseAction 为 SET 时合并后的整行摘要（用户表比对时判断基准是否过期）
     */
    public record Outcome(String key, RowOp zlwOp, RowOp internetOp, BaseAction baseAction,
                          Map<String, String> newBase, String rowDigest) {

        public boolean hasWrites() {
            return zlwOp != null || internetOp != null;
        }
    }

    private MergeEngine() {
    }

    /**
     * @param local  证联网当前行（明文），不存在为 null
     * @param remote 互联网当前行（明文），不存在为 null
     * @param baseState 基准，没有为 null
     */
    public static Outcome merge(SyncTable t, String key, Map<String, String> local, Map<String, String> remote,
                                BaseState baseState) {
        if (t.mode() == SyncMode.MIRROR) {
            throw new IllegalArgumentException("镜像表不走合并：" + t.name());
        }
        List<String> pk = PkKey.parse(key);
        if (local == null && remote == null) {
            return new Outcome(key, null, null, baseState == null ? BaseAction.KEEP : BaseAction.REMOVE, null, null);
        }
        if (remote == null) {
            if (baseState == null) {
                return new Outcome(key, null, RowOp.insert(pk, local), BaseAction.SET, hashes(t, local),
                    Digests.rowDigest(local));
            }
            if (t.mode() == SyncMode.SCAN) {
                return new Outcome(key, RowOp.delete(pk, Digests.rowDigest(local)), null, BaseAction.REMOVE, null, null);
            }
            return new Outcome(key, null, null, BaseAction.KEEP, null, null);
        }
        if (local == null) {
            if (baseState == null) {
                return new Outcome(key, RowOp.insert(pk, remote), null, BaseAction.SET, hashes(t, remote),
                    Digests.rowDigest(remote));
            }
            if (t.mode() == SyncMode.SCAN) {
                return new Outcome(key, null, RowOp.delete(pk, Digests.rowDigest(remote)), BaseAction.REMOVE, null, null);
            }
            return new Outcome(key, null, null, BaseAction.KEEP, null, null);
        }
        return mergeBoth(t, key, pk, local, remote, baseState);
    }

    private static Outcome mergeBoth(SyncTable t, String key, List<String> pk, Map<String, String> local,
                                     Map<String, String> remote, BaseState baseState) {
        Map<String, String> base = baseState == null ? null : baseState.columnHashes();
        String timeCol = t.timeColumn();
        String localTime = timeCol == null ? null : local.get(timeCol);
        String remoteTime = timeCol == null ? null : remote.get(timeCol);
        boolean remoteNewer = SyncTimes.compare(remoteTime, localTime) > 0;

        Map<String, String> merged = new LinkedHashMap<>();
        Map<String, String> toLocal = new LinkedHashMap<>();
        Map<String, String> toRemote = new LinkedHashMap<>();
        for (String col : mergeColumns(t, local, remote)) {
            String lv = local.get(col);
            String rv = remote.get(col);
            String mv;
            if (Objects.equals(lv, rv)) {
                mv = lv;
            } else {
                String bh = base == null ? null : base.get(col);
                boolean localChanged = bh == null || !bh.equals(Digests.columnHash(lv));
                boolean remoteChanged = bh == null || !bh.equals(Digests.columnHash(rv));
                if (localChanged && !remoteChanged) {
                    mv = lv;
                } else if (remoteChanged && !localChanged) {
                    mv = rv;
                } else {
                    mv = remoteNewer ? rv : lv;
                }
            }
            merged.put(col, mv);
            if (!Objects.equals(mv, lv)) {
                toLocal.put(col, mv);
            }
            if (!Objects.equals(mv, rv)) {
                toRemote.put(col, mv);
            }
        }

        String maxTime = SyncTimes.max(localTime, remoteTime);
        if (timeCol != null && maxTime != null) {
            // 有内容要改的一边显式写入较大的更新时间（显式赋值才不会被 ON UPDATE 刷成当前时间）；
            // 时间落后的一边也对齐，否则内容一致、只差时间的行每轮都会被比出差异
            if (!toLocal.isEmpty() || !Objects.equals(localTime, maxTime)) {
                toLocal.put(timeCol, maxTime);
            }
            if (!toRemote.isEmpty() || !Objects.equals(remoteTime, maxTime)) {
                toRemote.put(timeCol, maxTime);
            }
        }
        RowOp zlwOp = toLocal.isEmpty() ? null : RowOp.update(pk, toLocal, Digests.rowDigest(local));
        RowOp internetOp = toRemote.isEmpty() ? null : RowOp.update(pk, toRemote, Digests.rowDigest(remote));

        Map<String, String> finalRow = new LinkedHashMap<>(local);
        finalRow.putAll(toLocal);
        String rowDigest = Digests.rowDigest(finalRow);
        Map<String, String> newBase = Digests.columnHashes(merged, merged.keySet());
        boolean same = baseState != null && newBase.equals(base) && rowDigest.equals(baseState.rowDigest());
        return same
            ? new Outcome(key, zlwOp, internetOp, BaseAction.KEEP, null, null)
            : new Outcome(key, zlwOp, internetOp, BaseAction.SET, newBase, rowDigest);
    }

    /** 参与按列合并的列：两边行里的列并集，去掉主键和更新时间。 */
    static List<String> mergeColumns(SyncTable t, Map<String, String> local, Map<String, String> remote) {
        Set<String> cols = new LinkedHashSet<>(local.keySet());
        cols.addAll(remote.keySet());
        t.pk().forEach(cols::remove);
        if (t.timeColumn() != null) {
            cols.remove(t.timeColumn());
        }
        return new ArrayList<>(cols);
    }

    /** 一行的基准列摘要。 */
    public static Map<String, String> hashes(SyncTable t, Map<String, String> row) {
        Set<String> cols = new LinkedHashSet<>(row.keySet());
        t.pk().forEach(cols::remove);
        if (t.timeColumn() != null) {
            cols.remove(t.timeColumn());
        }
        return Digests.columnHashes(row, cols);
    }
}
