package com.szkingdom.module.sync.core;

import com.szkingdom.module.sync.jdbc.RowStore;
import com.szkingdom.module.sync.jdbc.SyncDb;
import com.szkingdom.module.sync.meta.SyncTable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * 执行写操作，两边共用：证联网写本地，互联网在 /apply 里写。
 *
 * <p>先 {@code SELECT ... FOR UPDATE} 锁住这一行，核对整行摘要和读取时一致再写，防止覆盖掉读取之后业务刚做的修改。
 * 一批操作先放在一个事务里执行；有操作报错时整批回滚，再逐条各自一个事务重做，把出错的那条单独标出来。</p>
 */
public class RowApplier {

    private static final Logger log = LoggerFactory.getLogger(RowApplier.class);

    private final SyncDb db;
    private final RowStore store;
    /** 通知是否已被互联网清理（互联网侧有效；证联网传入恒 false）。 */
    private final Predicate<String> cleanedNotice;

    public RowApplier(SyncDb db, RowStore store, Predicate<String> cleanedNotice) {
        this.db = db;
        this.store = store;
        this.cleanedNotice = cleanedNotice;
    }

    public List<ApplyResult> applyBatch(SyncTable t, List<RowOp> ops) {
        if (ops.isEmpty()) {
            return List.of();
        }
        try {
            return db.inTx(() -> {
                List<ApplyResult> results = new ArrayList<>(ops.size());
                for (RowOp op : ops) {
                    results.add(apply(t, op));
                }
                return results;
            });
        } catch (RuntimeException batchError) {
            log.warn("[sync] {} 批量写入失败，改为逐条写入：{}", t.name(), batchError.getMessage());
            List<ApplyResult> results = new ArrayList<>(ops.size());
            for (RowOp op : ops) {
                try {
                    results.add(db.inTx(() -> apply(t, op)));
                } catch (RuntimeException e) {
                    results.add(ApplyResult.error(shortMessage(e)));
                }
            }
            return results;
        }
    }

    /** 在调用方的事务里执行一个操作。 */
    public ApplyResult apply(SyncTable t, RowOp op) {
        Map<String, String> current = store.lockRow(t, op.pk());
        switch (op.type()) {
            case INSERT -> {
                if (t.noticeIdColumn() != null) {
                    String noticeId = op.values().get(t.noticeIdColumn());
                    if (noticeId != null && cleanedNotice.test(noticeId)) {
                        return ApplyResult.skipped("所属任务通知已在互联网清理");
                    }
                }
                if (current != null) {
                    return Digests.rowDigest(current).equals(Digests.rowDigest(op.values()))
                        ? ApplyResult.OK : ApplyResult.conflict("目标已存在且内容不同");
                }
                store.insert(t, op.values());
                return ApplyResult.OK;
            }
            case UPDATE -> {
                if (current == null) {
                    return ApplyResult.conflict("目标行不存在");
                }
                if (op.expectDigest() != null && !op.expectDigest().equals(Digests.rowDigest(current))) {
                    return ApplyResult.conflict("读取后又被修改");
                }
                store.update(t, op.pk(), op.values());
                return ApplyResult.OK;
            }
            case DELETE -> {
                if (current == null) {
                    return ApplyResult.skipped("目标已不存在");
                }
                if (op.expectDigest() != null && !op.expectDigest().equals(Digests.rowDigest(current))) {
                    return ApplyResult.conflict("读取后又被修改");
                }
                store.delete(t, op.pk());
                return ApplyResult.OK;
            }
            default -> throw new IllegalArgumentException("未知操作：" + op.type());
        }
    }

    public static String shortMessage(Throwable e) {
        Throwable root = e;
        while (root.getCause() != null && root.getCause() != root) {
            root = root.getCause();
        }
        String msg = root.getClass().getSimpleName() + ": " + root.getMessage();
        return msg.length() > 900 ? msg.substring(0, 900) : msg;
    }
}
