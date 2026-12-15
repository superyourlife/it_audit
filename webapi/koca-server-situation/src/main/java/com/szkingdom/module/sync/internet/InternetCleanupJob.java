package com.szkingdom.module.sync.internet;

import com.szkingdom.module.sync.config.SyncProperties;
import com.szkingdom.module.sync.jdbc.SyncDb;
import com.szkingdom.module.sync.jdbc.ValueCodec;
import com.szkingdom.module.sync.meta.SyncRegistry;
import com.szkingdom.module.sync.meta.SyncTable;
import com.szkingdom.module.sync.state.SyncStateStore;
import com.szkingdom.module.sync.state.SyncStateStore.Cursor;
import com.szkingdom.module.sync.support.SyncAlert;
import com.szkingdom.module.sync.support.SyncTimes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 互联网任务通知数据清理（12-15 确认的口径）：
 * <ul>
 *   <li>只清“任务通知”（TSGZ_NOTICE_INFO.NOTICE_TYPE = 'BS_NOTICE'），主动报送不清</li>
 *   <li>通知创建满 sync.cleanup.retention-months（默认 3）个月，连同下发机构（TSGZ_NOTICE_ORG_INFO）
 *       和填报记录（年度、实时）整组删除；附件等关联数据不清</li>
 *   <li>删除不写删除日志，证联网不会跟着删；清掉的通知 ID 记入 SYNC_CLEANED_NOTICE，同步不会再把它建回来</li>
 * </ul>
 * 安全条件：证联网最近 sync.cleanup.max-pull-gap-hours 小时内来拉取过，且这组数据都已被证联网拉走
 * （更新时间不晚于证联网的拉取进度减回看时间），否则跳过，下次再清。
 */
public class InternetCleanupJob {

    private static final Logger log = LoggerFactory.getLogger(InternetCleanupJob.class);
    private static final int BATCH = 200;

    private final SyncProperties props;
    private final SyncDb db;
    private final SyncStateStore state;

    public InternetCleanupJob(SyncProperties props, SyncDb db, SyncStateStore state) {
        this.props = props;
        this.db = db;
        this.state = state;
    }

    public void runOnce() {
        if (!props.getCleanup().isEnabled()) {
            return;
        }
        Cursor lastRequest = state.getCursor(InternetSyncService.CURSOR_ZLW_REQUEST);
        LocalDateTime now = LocalDateTime.now();
        if (lastRequest == null || lastRequest.time() == null
            || SyncTimes.parse(lastRequest.time()).isBefore(now.minusHours(props.getCleanup().getMaxPullGapHours()))) {
            SyncAlert.raise("CLEANUP", "证联网超过 {} 小时没有来拉取数据（最近一次 {}），暂停清理",
                props.getCleanup().getMaxPullGapHours(), lastRequest == null ? "无" : lastRequest.time());
            return;
        }
        List<SyncTable> scope = SyncRegistry.streamTables().stream().filter(t -> t.noticeIdColumn() != null).toList();
        Timestamp cutoff = Timestamp.valueOf(now.minusMonths(props.getCleanup().getRetentionMonths()));
        String lastId = "";
        int cleaned = 0;
        int skipped = 0;
        while (true) {
            List<String> notices = db.jdbc().queryForList(
                "SELECT " + SyncRegistry.NOTICE_ID_COLUMN + " FROM " + SyncRegistry.NOTICE_TABLE
                    + " WHERE " + SyncRegistry.NOTICE_TYPE_COLUMN + " = ? AND " + SyncRegistry.NOTICE_CREATED_COLUMN + " < ?"
                    + " AND " + SyncRegistry.NOTICE_ID_COLUMN + " > ? ORDER BY " + SyncRegistry.NOTICE_ID_COLUMN + " LIMIT " + BATCH,
                String.class, SyncRegistry.TASK_NOTICE_TYPE, cutoff, lastId);
            if (notices.isEmpty()) {
                break;
            }
            for (String noticeId : notices) {
                lastId = noticeId;
                if (pulledByZlw(scope, noticeId)) {
                    clean(scope, noticeId);
                    cleaned++;
                } else {
                    skipped++;
                }
            }
        }
        log.info("[sync] 互联网任务通知清理完成：清理 {} 个通知，{} 个尚未被证联网拉取完、下次再清", cleaned, skipped);
    }

    /** 这组数据的每张表，最大更新时间都不晚于证联网拉取进度减回看时间。 */
    private boolean pulledByZlw(List<SyncTable> scope, String noticeId) {
        for (SyncTable t : scope) {
            String max = db.jdbc().query("SELECT MAX(" + t.timeColumn() + ") FROM " + t.name() + " WHERE "
                    + t.noticeIdColumn() + " = ?",
                rs -> rs.next() ? ValueCodec.toText(rs.getTimestamp(1)) : null, noticeId);
            if (max == null) {
                continue;
            }
            Cursor c = state.getCursor(InternetSyncService.CURSOR_ZLW_PULL_PREFIX + t.name());
            if (c == null || c.time() == null) {
                return false;
            }
            if (SyncTimes.compare(max, SyncTimes.minusSeconds(c.time(), props.getLookbackSeconds())) > 0) {
                return false;
            }
        }
        return true;
    }

    private void clean(List<SyncTable> scope, String noticeId) {
        List<SyncTable> ordered = new ArrayList<>(scope);
        // 通知主表最后删
        ordered.sort((a, b) -> Boolean.compare(SyncRegistry.NOTICE_TABLE.equals(a.name()), SyncRegistry.NOTICE_TABLE.equals(b.name())));
        db.inTx(() -> {
            state.markNoticeCleaned(noticeId);
            for (SyncTable t : ordered) {
                db.jdbc().update("DELETE FROM " + t.name() + " WHERE " + t.noticeIdColumn() + " = ?", noticeId);
            }
        });
    }
}
