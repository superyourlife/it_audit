package com.szkingdom.module.sync.jdbc;

import com.szkingdom.module.sync.meta.SyncRegistry;
import com.szkingdom.module.sync.meta.SyncTable;
import com.szkingdom.module.sync.support.SyncTimes;
import org.springframework.jdbc.core.JdbcTemplate;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * 对账查询，两边用同一条 SQL：按创建日期统计行数。
 *
 * <p>互联网会清理满 3 个月的任务通知，所以带通知 ID 的表不计“早于截止时间创建的任务通知”及其下的数据，
 * 两边口径一致，清理不会造成误报。</p>
 */
public final class ReconQueries {

    private ReconQueries() {
    }

    public static Map<String, Long> countByDay(JdbcTemplate jdbc, SyncTable t, String fromDate, String noticeCutoff) {
        String col = t.createdColumn();
        if (col == null) {
            throw new IllegalArgumentException(t.name() + " 没有创建时间列，不对账");
        }
        StringBuilder sql = new StringBuilder("SELECT CAST(").append(col).append(" AS DATE) AS D, COUNT(*) AS N FROM ")
            .append(t.name()).append(" WHERE ").append(col).append(" >= ?");
        List<Object> params = new ArrayList<>();
        params.add(Timestamp.valueOf(SyncTimes.parse(fromDate)));
        if (noticeCutoff != null && t.noticeIdColumn() != null) {
            Timestamp cutoff = Timestamp.valueOf(SyncTimes.parse(noticeCutoff));
            if (SyncRegistry.NOTICE_TABLE.equals(t.name())) {
                sql.append(" AND (").append(SyncRegistry.NOTICE_TYPE_COLUMN).append(" IS NULL OR ")
                    .append(SyncRegistry.NOTICE_TYPE_COLUMN).append(" <> ? OR ")
                    .append(SyncRegistry.NOTICE_CREATED_COLUMN).append(" IS NULL OR ")
                    .append(SyncRegistry.NOTICE_CREATED_COLUMN).append(" >= ?)");
            } else {
                sql.append(" AND (").append(t.noticeIdColumn()).append(" IS NULL OR ").append(t.noticeIdColumn())
                    .append(" NOT IN (SELECT ").append(SyncRegistry.NOTICE_ID_COLUMN).append(" FROM ")
                    .append(SyncRegistry.NOTICE_TABLE).append(" WHERE ").append(SyncRegistry.NOTICE_TYPE_COLUMN)
                    .append(" = ? AND ").append(SyncRegistry.NOTICE_CREATED_COLUMN).append(" < ?))");
            }
            params.add(SyncRegistry.TASK_NOTICE_TYPE);
            params.add(cutoff);
        }
        sql.append(" GROUP BY CAST(").append(col).append(" AS DATE)");
        Map<String, Long> counts = new TreeMap<>();
        jdbc.query(sql.toString(), rs -> {
            String day = ValueCodec.toText(rs.getObject(1));
            if (day != null) {
                counts.merge(day.substring(0, Math.min(10, day.length())), rs.getLong(2), Long::sum);
            }
        }, params.toArray());
        return counts;
    }
}
