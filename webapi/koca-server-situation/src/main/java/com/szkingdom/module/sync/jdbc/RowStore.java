package com.szkingdom.module.sync.jdbc;

import com.szkingdom.common.crypto.StorageCrypto;
import com.szkingdom.module.sync.core.Digests;
import com.szkingdom.module.sync.core.PkKey;
import com.szkingdom.module.sync.meta.SyncTable;
import com.szkingdom.module.sync.jdbc.TableMetaCache.TableMeta;
import org.springframework.jdbc.core.JdbcTemplate;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 按登记信息读写同步表的通用 SQL。表名、列名都来自同步清单或表结构元数据，不拼接外部输入。
 *
 * <p>读出的行是“列名（大写）→ 统一文本”，加密列已解密（明文、未加密的值原样返回）；
 * 写入时加密列按本环境 {@link StorageCrypto} 的开关加密（证联网关闭，写明文；互联网打开，写密文）。</p>
 *
 * <p>SQL 只用两边都支持的写法：不加引号的标识符、LIMIT、FOR UPDATE，不用 ON DUPLICATE KEY。</p>
 */
public class RowStore {

    private static final int IN_CHUNK = 200;
    private static final int INSERT_BATCH = 500;

    private final JdbcTemplate jdbc;
    private final TableMetaCache metaCache;
    private final StorageCrypto crypto;

    /**
     * @param crypto 本环境的落库加密组件：证联网是关闭的实例（只写明文），互联网是打开的实例
     */
    public RowStore(JdbcTemplate jdbc, TableMetaCache metaCache, StorageCrypto crypto) {
        this.jdbc = jdbc;
        this.metaCache = metaCache;
        this.crypto = crypto;
    }

    public TableMetaCache metaCache() {
        return metaCache;
    }

    /** 一页数据。 */
    public record Page(List<Map<String, String>> rows, boolean more) {
    }

    /**
     * 按（更新时间, 主键）顺序取一页。afterPk 为空时取 {@code 时间 >= afterTime}（回看用），
     * 否则取严格在（afterTime, afterPk）之后的行；afterTime 为空时从头取。
     */
    public Page pageByTime(SyncTable t, String afterTime, String afterPk, int limit, long maxBytes) {
        TableMeta meta = metaCache.get(t);
        List<String> cols = metaCache.syncColumns(t);
        String time = t.timeColumn();
        String pk = t.pk().get(0);
        StringBuilder sql = new StringBuilder("SELECT ").append(String.join(", ", cols))
            .append(" FROM ").append(t.name()).append(" WHERE ").append(time).append(" IS NOT NULL");
        List<Object[]> params = new ArrayList<>();
        if (afterTime != null) {
            if (afterPk == null) {
                sql.append(" AND ").append(time).append(" >= ?");
                params.add(new Object[]{afterTime, meta.type(time)});
            } else {
                sql.append(" AND (").append(time).append(" > ? OR (").append(time).append(" = ? AND ")
                    .append(pk).append(" > ?))");
                params.add(new Object[]{afterTime, meta.type(time)});
                params.add(new Object[]{afterTime, meta.type(time)});
                params.add(new Object[]{afterPk, meta.type(pk)});
            }
        }
        sql.append(" ORDER BY ").append(time).append(", ").append(pk).append(" LIMIT ").append(limit + 1);
        return toPage(query(t, meta, cols, sql.toString(), params), limit, maxBytes);
    }

    /** 批次表：按登记的批次条件取一个批次的一页，按主键排序；afterPk 为空时从头取。 */
    public Page pageByBatch(SyncTable t, String batchId, String afterPk, int limit, long maxBytes) {
        TableMeta meta = metaCache.get(t);
        List<String> cols = metaCache.syncColumns(t);
        String pk = t.pk().get(0);
        StringBuilder sql = new StringBuilder("SELECT ").append(String.join(", ", cols))
            .append(" FROM ").append(t.name()).append(" WHERE (").append(requireBatchFilter(t)).append(')');
        List<Object[]> params = new ArrayList<>();
        params.add(new Object[]{batchId, Types.VARCHAR});
        if (afterPk != null) {
            sql.append(" AND ").append(pk).append(" > ?");
            params.add(new Object[]{afterPk, meta.type(pk)});
        }
        sql.append(" ORDER BY ").append(pk).append(" LIMIT ").append(limit + 1);
        return toPage(query(t, meta, cols, sql.toString(), params), limit, maxBytes);
    }

    /** 批次表：删除一个批次的全部行，返回行数。 */
    public int deleteByBatch(SyncTable t, String batchId) {
        metaCache.get(t);
        return jdbc.update("DELETE FROM " + t.name() + " WHERE " + requireBatchFilter(t),
            ps -> ValueCodec.bind(ps, 1, batchId, Types.VARCHAR));
    }

    /**
     * 批量插入整行（JDBC batch），返回行数。列取本表参与同步的列；有主键冲突等错误时抛异常，调用方的事务整体回滚。
     */
    public int insertRows(SyncTable t, List<Map<String, String>> rows) {
        if (rows.isEmpty()) {
            return 0;
        }
        TableMeta meta = metaCache.get(t);
        List<String> cols = metaCache.syncColumns(t);
        String sql = "INSERT INTO " + t.name() + " (" + String.join(", ", cols) + ") VALUES ("
            + String.join(", ", java.util.Collections.nCopies(cols.size(), "?")) + ")";
        jdbc.batchUpdate(sql, rows, INSERT_BATCH, (ps, row) -> {
            int i = 1;
            for (String c : cols) {
                ValueCodec.bind(ps, i++, encryptIfNeeded(t, c, row.get(c)), meta.type(c));
            }
        });
        return rows.size();
    }

    /** 按主键取行，返回 主键文本 → 行，不存在的不返回。 */
    public Map<String, Map<String, String>> fetch(SyncTable t, Collection<String> keys) {
        Map<String, Map<String, String>> result = new LinkedHashMap<>();
        if (keys.isEmpty()) {
            return result;
        }
        TableMeta meta = metaCache.get(t);
        List<String> cols = metaCache.syncColumns(t);
        List<String> list = new ArrayList<>(new HashSet<>(keys));
        for (int from = 0; from < list.size(); from += IN_CHUNK) {
            List<String> chunk = list.subList(from, Math.min(list.size(), from + IN_CHUNK));
            List<Object[]> params = new ArrayList<>();
            String where = pkCondition(t, meta, chunk, params);
            String sql = "SELECT " + String.join(", ", cols) + " FROM " + t.name() + " WHERE " + where;
            for (Map<String, String> row : query(t, meta, cols, sql, params)) {
                result.put(PkKey.of(t, row), row);
            }
        }
        return result;
    }

    /** 判断哪些主键当前存在。 */
    public Set<String> existing(SyncTable t, Collection<String> keys) {
        Set<String> found = new HashSet<>();
        if (keys.isEmpty()) {
            return found;
        }
        TableMeta meta = metaCache.get(t);
        List<String> list = new ArrayList<>(new HashSet<>(keys));
        for (int from = 0; from < list.size(); from += IN_CHUNK) {
            List<String> chunk = list.subList(from, Math.min(list.size(), from + IN_CHUNK));
            List<Object[]> params = new ArrayList<>();
            String sql = "SELECT " + String.join(", ", t.pk()) + " FROM " + t.name() + " WHERE "
                + pkCondition(t, meta, chunk, params);
            for (Map<String, String> row : query(t, meta, t.pk(), sql, params)) {
                found.add(PkKey.of(t, row));
            }
        }
        return found;
    }

    /** 整表读取（用户表、镜像表，数据量小），按主键排序。 */
    public List<Map<String, String>> loadAll(SyncTable t) {
        TableMeta meta = metaCache.get(t);
        List<String> cols = metaCache.syncColumns(t);
        String sql = "SELECT " + String.join(", ", cols) + " FROM " + t.name() + " ORDER BY " + String.join(", ", t.pk());
        return query(t, meta, cols, sql, List.of());
    }

    /** 一张表每行的整行摘要：主键文本 → 摘要（用户表、镜像表比对）。 */
    public Map<String, String> rowDigests(SyncTable t) {
        Map<String, String> result = new java.util.HashMap<>();
        for (Map<String, String> row : loadAll(t)) {
            result.put(PkKey.of(t, row), Digests.rowDigest(row));
        }
        return result;
    }

    /** 在当前事务里锁住并读取一行，不存在返回 null。 */
    public Map<String, String> lockRow(SyncTable t, List<String> pk) {
        TableMeta meta = metaCache.get(t);
        List<String> cols = metaCache.syncColumns(t);
        List<Object[]> params = new ArrayList<>();
        String sql = "SELECT " + String.join(", ", cols) + " FROM " + t.name() + " WHERE "
            + pkEquals(t, meta, pk, params) + " FOR UPDATE";
        List<Map<String, String>> rows = query(t, meta, cols, sql, params);
        return rows.isEmpty() ? null : rows.get(0);
    }

    /** 表里最大的更新时间，没有数据为 null。 */
    public String maxTime(SyncTable t) {
        TableMeta meta = metaCache.get(t);
        String col = t.timeColumn();
        return jdbc.query("SELECT MAX(" + col + ") FROM " + t.name(),
            rs -> rs.next() ? ValueCodec.read(rs, 1, meta.type(col)) : null);
    }

    /**
     * 更新时间为空的行补成当前时间。业务插入时显式写 NULL 的话，数据库默认值不起作用，
     * 这些行不补时间就永远进不了增量。
     */
    public int fixNullTimes(SyncTable t) {
        metaCache.get(t);
        String col = t.timeColumn();
        return jdbc.update("UPDATE " + t.name() + " SET " + col + " = LOCALTIMESTAMP WHERE " + col + " IS NULL");
    }

    /** 数据库当前时间（统一文本）。 */
    public String dbNow() {
        return jdbc.query("SELECT LOCALTIMESTAMP", rs -> rs.next() ? ValueCodec.toText(rs.getTimestamp(1)) : null);
    }

    /** 插入整行；行里有、表里没有的列忽略。 */
    public void insert(SyncTable t, Map<String, String> row) {
        TableMeta meta = metaCache.get(t);
        List<String> cols = new ArrayList<>();
        for (String c : row.keySet()) {
            if (meta.has(c) && !t.excludedColumns().contains(c)) {
                cols.add(c);
            }
        }
        String sql = "INSERT INTO " + t.name() + " (" + String.join(", ", cols) + ") VALUES ("
            + String.join(", ", java.util.Collections.nCopies(cols.size(), "?")) + ")";
        jdbc.update(sql, ps -> {
            int i = 1;
            for (String c : cols) {
                ValueCodec.bind(ps, i++, encryptIfNeeded(t, c, row.get(c)), meta.type(c));
            }
        });
    }

    /** 按主键更新指定列，返回影响行数。 */
    public int update(SyncTable t, List<String> pk, Map<String, String> values) {
        TableMeta meta = metaCache.get(t);
        List<String> cols = new ArrayList<>();
        for (String c : values.keySet()) {
            if (meta.has(c) && !t.pk().contains(c) && !t.excludedColumns().contains(c)) {
                cols.add(c);
            }
        }
        if (cols.isEmpty()) {
            return 0;
        }
        List<Object[]> params = new ArrayList<>();
        StringBuilder sql = new StringBuilder("UPDATE ").append(t.name()).append(" SET ");
        for (int i = 0; i < cols.size(); i++) {
            String c = cols.get(i);
            sql.append(i == 0 ? "" : ", ").append(c).append(" = ?");
            params.add(new Object[]{encryptIfNeeded(t, c, values.get(c)), meta.type(c)});
        }
        sql.append(" WHERE ").append(pkEquals(t, meta, pk, params));
        return jdbc.update(sql.toString(), ps -> bindAll(ps, params));
    }

    /** 按主键删除，返回影响行数。 */
    public int delete(SyncTable t, List<String> pk) {
        TableMeta meta = metaCache.get(t);
        List<Object[]> params = new ArrayList<>();
        String sql = "DELETE FROM " + t.name() + " WHERE " + pkEquals(t, meta, pk, params);
        return jdbc.update(sql, ps -> bindAll(ps, params));
    }

    // ---------------------------------------------------------------- 内部

    private List<Map<String, String>> query(SyncTable t, TableMeta meta, List<String> cols, String sql,
                                            List<Object[]> params) {
        List<String> encrypted = t.encryptedColumns();
        return jdbc.query(con -> {
            PreparedStatement ps = con.prepareStatement(sql);
            bindAll(ps, params);
            return ps;
        }, (ResultSet rs, int rowNum) -> {
            Map<String, String> row = new LinkedHashMap<>();
            for (int i = 0; i < cols.size(); i++) {
                String c = cols.get(i);
                String v = ValueCodec.read(rs, i + 1, meta.type(c));
                if (v != null && encrypted.contains(c)) {
                    v = crypto.decrypt(v);
                }
                row.put(c, v);
            }
            return row;
        });
    }

    /** 多取一行判断是否还有下一页，再按估算大小截断（至少保留一行）。 */
    private static Page toPage(List<Map<String, String>> rows, int limit, long maxBytes) {
        boolean more = rows.size() > limit;
        if (more) {
            rows = new ArrayList<>(rows.subList(0, limit));
        }
        long size = 0;
        for (int i = 0; i < rows.size(); i++) {
            size += estimateSize(rows.get(i));
            if (size > maxBytes && i > 0) {
                rows = new ArrayList<>(rows.subList(0, i));
                more = true;
                break;
            }
        }
        return new Page(rows, more);
    }

    private static String requireBatchFilter(SyncTable t) {
        if (t.batchFilter() == null) {
            throw new IllegalArgumentException(t.name() + " 不是批次表");
        }
        return t.batchFilter();
    }

    private static void bindAll(PreparedStatement ps, List<Object[]> params) throws SQLException {
        int i = 1;
        for (Object[] p : params) {
            ValueCodec.bind(ps, i++, (String) p[0], (Integer) p[1]);
        }
    }

    private static String pkEquals(SyncTable t, TableMeta meta, List<String> pk, List<Object[]> params) {
        if (pk.size() != t.pk().size()) {
            throw new IllegalArgumentException(t.name() + " 主键个数不对：" + pk);
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < pk.size(); i++) {
            String col = t.pk().get(i);
            sb.append(i == 0 ? "" : " AND ").append(col).append(" = ?");
            params.add(new Object[]{pk.get(i), meta.type(col)});
        }
        return sb.toString();
    }

    private static String pkCondition(SyncTable t, TableMeta meta, List<String> keys, List<Object[]> params) {
        if (t.singlePk()) {
            String col = t.pk().get(0);
            StringBuilder sb = new StringBuilder(col).append(" IN (");
            for (int i = 0; i < keys.size(); i++) {
                sb.append(i == 0 ? "?" : ", ?");
                params.add(new Object[]{PkKey.parse(keys.get(i)).get(0), meta.type(col)});
            }
            return sb.append(')').toString();
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < keys.size(); i++) {
            sb.append(i == 0 ? "(" : " OR (").append(pkEquals(t, meta, PkKey.parse(keys.get(i)), params)).append(')');
        }
        return sb.toString();
    }

    private String encryptIfNeeded(SyncTable t, String column, String value) {
        if (value == null || !t.encryptedColumns().contains(column)) {
            return value;
        }
        return crypto.encrypt(value);
    }

    /** 估算一行在报文里的大小（UTF-8 中文按 3 字节算）。 */
    public static long estimateSize(Map<String, String> row) {
        long size = 2;
        for (Map.Entry<String, String> e : row.entrySet()) {
            size += e.getKey().length() + 6L;
            if (e.getValue() != null) {
                size += e.getValue().length() * 3L;
            }
        }
        return size;
    }
}
