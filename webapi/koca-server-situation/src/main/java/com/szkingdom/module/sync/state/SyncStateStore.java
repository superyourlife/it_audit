package com.szkingdom.module.sync.state;

import com.fasterxml.jackson.core.type.TypeReference;
import com.szkingdom.module.sync.core.BaseState;
import com.szkingdom.module.sync.jdbc.SyncDb;
import com.szkingdom.module.sync.jdbc.ValueCodec;
import com.szkingdom.module.sync.support.SyncJson;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

import java.sql.Timestamp;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 同步状态表的读写（SYNC_* 表，建表见迁移脚本）。两边都有这些表，用到的部分不同：
 * <ul>
 *   <li>SYNC_CURSOR：游标。证联网记拉取/推送进度；互联网记证联网最近一次来拉取的时间和它的拉取进度（清理前核对用）</li>
 *   <li>SYNC_ROW_STATE：合并基准（证联网）</li>
 *   <li>SYNC_DELETE_LOG：业务物理删除的主键（两边）</li>
 *   <li>SYNC_ERROR：写入失败待重试的行（证联网）</li>
 *   <li>SYNC_LOCK：多节点互斥（两边）</li>
 *   <li>SYNC_FILE_TASK：附件下载任务（证联网）</li>
 *   <li>SYNC_CLEANED_NOTICE：互联网已清理的任务通知（互联网）</li>
 * </ul>
 */
public class SyncStateStore {

    private static final TypeReference<LinkedHashMap<String, String>> HASHES = new TypeReference<>() {
    };
    private static final int IN_CHUNK = 200;

    /** 游标：时间 + 主键。 */
    public record Cursor(String time, String pk) {
    }

    /** 删除日志一条。 */
    public record DeleteLogEntry(long id, String time, String table, String key) {
    }

    /** 待重试的行。 */
    public record ErrorEntry(String table, String key, int attempts, String message) {
    }

    /** 附件下载任务。 */
    public record FileTask(String fileCode, String status, int attempts) {
    }

    private final JdbcTemplate jdbc;

    public SyncStateStore(SyncDb db) {
        this.jdbc = db.jdbc();
    }

    // ------------------------------------------------------------------ 游标

    public Cursor getCursor(String key) {
        List<Cursor> list = jdbc.query("SELECT CURSOR_TIME, CURSOR_PK FROM SYNC_CURSOR WHERE CURSOR_KEY = ?",
            (rs, n) -> new Cursor(rs.getString(1), rs.getString(2)), key);
        return list.isEmpty() ? null : list.get(0);
    }

    public void putCursor(String key, String time, String pk) {
        Timestamp now = Timestamp.valueOf(nowSeconds());
        int n = jdbc.update("UPDATE SYNC_CURSOR SET CURSOR_TIME = ?, CURSOR_PK = ?, UPDATED_AT = ? WHERE CURSOR_KEY = ?",
            time, pk, now, key);
        if (n == 0) {
            try {
                jdbc.update("INSERT INTO SYNC_CURSOR (CURSOR_KEY, CURSOR_TIME, CURSOR_PK, UPDATED_AT) VALUES (?, ?, ?, ?)",
                    key, time, pk, now);
            } catch (DataIntegrityViolationException e) {
                jdbc.update("UPDATE SYNC_CURSOR SET CURSOR_TIME = ?, CURSOR_PK = ?, UPDATED_AT = ? WHERE CURSOR_KEY = ?",
                    time, pk, now, key);
            }
        }
    }

    // ------------------------------------------------------------------ 合并基准

    public Map<String, BaseState> loadBase(String table, Collection<String> keys) {
        Map<String, BaseState> result = new HashMap<>();
        List<String> list = new ArrayList<>(keys);
        for (int from = 0; from < list.size(); from += IN_CHUNK) {
            List<String> chunk = list.subList(from, Math.min(list.size(), from + IN_CHUNK));
            String in = String.join(", ", java.util.Collections.nCopies(chunk.size(), "?"));
            List<Object> params = new ArrayList<>();
            params.add(table);
            params.addAll(chunk);
            jdbc.query("SELECT PK_KEY, COL_HASHES, ROW_DIGEST FROM SYNC_ROW_STATE WHERE TABLE_NAME = ? AND PK_KEY IN (" + in + ")",
                rs -> {
                    result.put(rs.getString(1), new BaseState(SyncJson.read(rs.getString(2), HASHES), rs.getString(3)));
                }, params.toArray());
        }
        return result;
    }

    /** 一张表全部基准的整行摘要（用户表比对用）。 */
    public Map<String, String> loadBaseDigests(String table) {
        Map<String, String> result = new HashMap<>();
        jdbc.query("SELECT PK_KEY, ROW_DIGEST FROM SYNC_ROW_STATE WHERE TABLE_NAME = ?",
            rs -> {
                result.put(rs.getString(1), rs.getString(2));
            }, table);
        return result;
    }

    public void saveBase(String table, String key, Map<String, String> columnHashes, String rowDigest) {
        String json = SyncJson.writeString(columnHashes);
        Timestamp now = Timestamp.valueOf(nowSeconds());
        int n = jdbc.update("UPDATE SYNC_ROW_STATE SET COL_HASHES = ?, ROW_DIGEST = ?, UPDATED_AT = ? WHERE TABLE_NAME = ? AND PK_KEY = ?",
            json, rowDigest, now, table, key);
        if (n == 0) {
            jdbc.update("INSERT INTO SYNC_ROW_STATE (TABLE_NAME, PK_KEY, COL_HASHES, ROW_DIGEST, UPDATED_AT) VALUES (?, ?, ?, ?, ?)",
                table, key, json, rowDigest, now);
        }
    }

    public void removeBase(String table, String key) {
        jdbc.update("DELETE FROM SYNC_ROW_STATE WHERE TABLE_NAME = ? AND PK_KEY = ?", table, key);
    }

    // ------------------------------------------------------------------ 删除日志

    /** 记一条删除日志（同步服务自己用；业务删除由拦截器在业务事务里写）。 */
    public void addDeleteLog(String table, String key) {
        jdbc.update("INSERT INTO SYNC_DELETE_LOG (TABLE_NAME, PK_KEY) VALUES (?, ?)", table, key);
    }

    /**
     * 按（时间, ID）顺序取删除日志。afterId 为空时取 {@code 时间 >= afterTime}（回看用）。
     */
    public List<DeleteLogEntry> deleteLogs(String afterTime, Long afterId, int limit) {
        StringBuilder sql = new StringBuilder("SELECT LOG_ID, CREATED_AT, TABLE_NAME, PK_KEY FROM SYNC_DELETE_LOG");
        List<Object> params = new ArrayList<>();
        if (afterTime != null) {
            Timestamp ts = Timestamp.valueOf(com.szkingdom.module.sync.support.SyncTimes.parse(afterTime));
            if (afterId == null) {
                sql.append(" WHERE CREATED_AT >= ?");
                params.add(ts);
            } else {
                sql.append(" WHERE (CREATED_AT > ? OR (CREATED_AT = ? AND LOG_ID > ?))");
                params.add(ts);
                params.add(ts);
                params.add(afterId);
            }
        }
        sql.append(" ORDER BY CREATED_AT, LOG_ID LIMIT ").append(limit);
        return jdbc.query(sql.toString(), (rs, n) -> new DeleteLogEntry(rs.getLong(1),
            ValueCodec.toText(rs.getTimestamp(2)), rs.getString(3), rs.getString(4)), params.toArray());
    }

    public int purgeDeleteLogs(LocalDateTime before) {
        return jdbc.update("DELETE FROM SYNC_DELETE_LOG WHERE CREATED_AT < ?", Timestamp.valueOf(before));
    }

    // ------------------------------------------------------------------ 失败重试

    /**
     * 记一次失败。
     *
     * @return 这一行累计失败次数（第一次为 1）
     */
    public int recordError(String table, String key, String message) {
        String msg = message == null ? "" : (message.length() > 900 ? message.substring(0, 900) : message);
        Timestamp now = Timestamp.valueOf(nowSeconds());
        int n = jdbc.update("UPDATE SYNC_ERROR SET ERROR_MSG = ?, ATTEMPTS = ATTEMPTS + 1, UPDATED_AT = ? WHERE TABLE_NAME = ? AND PK_KEY = ?",
            msg, now, table, key);
        if (n == 0) {
            jdbc.update("INSERT INTO SYNC_ERROR (TABLE_NAME, PK_KEY, ERROR_MSG, ATTEMPTS, CREATED_AT, UPDATED_AT) VALUES (?, ?, ?, 1, ?, ?)",
                table, key, msg, now, now);
            return 1;
        }
        Integer attempts = jdbc.queryForObject("SELECT ATTEMPTS FROM SYNC_ERROR WHERE TABLE_NAME = ? AND PK_KEY = ?",
            Integer.class, table, key);
        return attempts == null ? 1 : attempts;
    }

    public void clearErrors(String table, Collection<String> keys) {
        List<String> list = new ArrayList<>(keys);
        for (int from = 0; from < list.size(); from += IN_CHUNK) {
            List<String> chunk = list.subList(from, Math.min(list.size(), from + IN_CHUNK));
            String in = String.join(", ", java.util.Collections.nCopies(chunk.size(), "?"));
            List<Object> params = new ArrayList<>();
            params.add(table);
            params.addAll(chunk);
            jdbc.update("DELETE FROM SYNC_ERROR WHERE TABLE_NAME = ? AND PK_KEY IN (" + in + ")", params.toArray());
        }
    }

    public List<ErrorEntry> pendingErrors(int limit) {
        return jdbc.query("SELECT TABLE_NAME, PK_KEY, ATTEMPTS, ERROR_MSG FROM SYNC_ERROR ORDER BY UPDATED_AT LIMIT " + limit,
            (rs, n) -> new ErrorEntry(rs.getString(1), rs.getString(2), rs.getInt(3), rs.getString(4)));
    }

    public int errorCount() {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM SYNC_ERROR", Integer.class);
        return n == null ? 0 : n;
    }

    // ------------------------------------------------------------------ 互斥锁

    /** 抢锁（租约）：锁不存在、已过期或本来就是自己持有时成功。 */
    public boolean tryLock(String name, String owner, Duration lease) {
        LocalDateTime now = nowSeconds();
        Timestamp expires = Timestamp.valueOf(now.plus(lease));
        int n = jdbc.update("UPDATE SYNC_LOCK SET LOCK_OWNER = ?, EXPIRES_AT = ? WHERE LOCK_NAME = ? AND (EXPIRES_AT < ? OR LOCK_OWNER = ?)",
            owner, expires, name, Timestamp.valueOf(now), owner);
        if (n > 0) {
            return true;
        }
        try {
            jdbc.update("INSERT INTO SYNC_LOCK (LOCK_NAME, LOCK_OWNER, EXPIRES_AT) VALUES (?, ?, ?)", name, owner, expires);
            return true;
        } catch (DataIntegrityViolationException e) {
            return false;
        }
    }

    public void unlock(String name, String owner) {
        jdbc.update("UPDATE SYNC_LOCK SET EXPIRES_AT = ? WHERE LOCK_NAME = ? AND LOCK_OWNER = ?",
            Timestamp.valueOf(nowSeconds().minusSeconds(1)), name, owner);
    }

    // ------------------------------------------------------------------ 互联网已清理的任务通知

    public void markNoticeCleaned(String noticeId) {
        if (!isNoticeCleaned(noticeId)) {
            jdbc.update("INSERT INTO SYNC_CLEANED_NOTICE (NOTICE_ID, CREATED_AT) VALUES (?, ?)",
                noticeId, Timestamp.valueOf(nowSeconds()));
        }
    }

    public boolean isNoticeCleaned(String noticeId) {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM SYNC_CLEANED_NOTICE WHERE NOTICE_ID = ?", Integer.class, noticeId);
        return n != null && n > 0;
    }

    // ------------------------------------------------------------------ 附件下载任务

    public void addFileTask(String fileCode) {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM SYNC_FILE_TASK WHERE FILE_CODE = ?", Integer.class, fileCode);
        if (n != null && n > 0) {
            return;
        }
        Timestamp now = Timestamp.valueOf(nowSeconds());
        try {
            jdbc.update("INSERT INTO SYNC_FILE_TASK (FILE_CODE, STATUS, ATTEMPTS, NEXT_TRY_AT, CREATED_AT, UPDATED_AT) VALUES (?, 'PENDING', 0, ?, ?, ?)",
                fileCode, now, now, now);
        } catch (DataIntegrityViolationException ignored) {
            // 并发重复，已有任务即可
        }
    }

    public List<FileTask> dueFileTasks(int limit) {
        return jdbc.query("SELECT FILE_CODE, STATUS, ATTEMPTS FROM SYNC_FILE_TASK WHERE STATUS = 'PENDING' AND NEXT_TRY_AT <= ? ORDER BY NEXT_TRY_AT LIMIT " + limit,
            (rs, n) -> new FileTask(rs.getString(1), rs.getString(2), rs.getInt(3)), Timestamp.valueOf(nowSeconds()));
    }

    public void finishFileTask(String fileCode) {
        jdbc.update("UPDATE SYNC_FILE_TASK SET STATUS = 'DONE', LAST_ERROR = NULL, UPDATED_AT = ? WHERE FILE_CODE = ?",
            Timestamp.valueOf(nowSeconds()), fileCode);
    }

    /** 记一次失败；超过次数上限置为 FAILED，等人工处理。 */
    public void failFileTask(String fileCode, String message, int attempts, int maxAttempts, LocalDateTime nextTry) {
        String msg = message == null ? "" : (message.length() > 900 ? message.substring(0, 900) : message);
        String status = attempts >= maxAttempts ? "FAILED" : "PENDING";
        jdbc.update("UPDATE SYNC_FILE_TASK SET STATUS = ?, ATTEMPTS = ?, LAST_ERROR = ?, NEXT_TRY_AT = ?, UPDATED_AT = ? WHERE FILE_CODE = ?",
            status, attempts, msg, Timestamp.valueOf(nextTry), Timestamp.valueOf(nowSeconds()), fileCode);
    }

    public int purgeDoneFileTasks(LocalDateTime before) {
        return jdbc.update("DELETE FROM SYNC_FILE_TASK WHERE STATUS = 'DONE' AND UPDATED_AT < ?", Timestamp.valueOf(before));
    }

    /**
     * 当前时间截到秒。状态表的时间列是 DATETIME（秒），带毫秒写入时 MySQL、金仓会四舍五入，
     * 可能比当前时间还晚，刚建的附件任务就查不到“已到期”。
     */
    private static LocalDateTime nowSeconds() {
        return LocalDateTime.now().truncatedTo(java.time.temporal.ChronoUnit.SECONDS);
    }
}
