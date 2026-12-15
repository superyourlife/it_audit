package com.szkingdom.module.sync.jdbc;

import com.szkingdom.module.sync.core.Digests;
import com.szkingdom.module.sync.meta.SyncTable;
import org.springframework.jdbc.core.JdbcTemplate;

import java.sql.ResultSetMetaData;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 表结构缓存：列名（大写）和 JDBC 类型，取自 {@code SELECT * FROM 表 WHERE 1 = 0} 的元数据，
 * 不依赖数据库的字典视图，MySQL 和金仓一样用。
 */
public class TableMetaCache {

    /** 一张表的结构。 */
    public record TableMeta(String table, List<String> columns, Map<String, Integer> types) {

        public boolean has(String column) {
            return types.containsKey(column);
        }

        public int type(String column) {
            Integer t = types.get(column);
            if (t == null) {
                throw new IllegalArgumentException(table + " 没有列 " + column);
            }
            return t;
        }
    }

    private final JdbcTemplate jdbc;
    private final Map<String, TableMeta> cache = new ConcurrentHashMap<>();

    public TableMetaCache(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public TableMeta get(String table) {
        return cache.computeIfAbsent(table.toUpperCase(Locale.ROOT), this::load);
    }

    /**
     * 同步表的结构，并检查登记的主键、时间列都存在（迁移脚本没执行时这里会报错，调用方跳过这张表并告警）。
     */
    public TableMeta get(SyncTable t) {
        TableMeta meta = get(t.name());
        for (String pk : t.pk()) {
            requireColumn(meta, pk);
        }
        if (t.timeColumn() != null) {
            requireColumn(meta, t.timeColumn());
        }
        return meta;
    }

    /** 参与同步的列：表的全部列去掉各环境自己维护的列，按表定义顺序。 */
    public List<String> syncColumns(SyncTable t) {
        TableMeta meta = get(t);
        List<String> cols = new ArrayList<>();
        for (String c : meta.columns()) {
            if (!t.excludedColumns().contains(c)) {
                cols.add(c);
            }
        }
        return cols;
    }

    /** 参与同步的列名签名，两边不一致说明表结构不同，这张表暂停同步。 */
    public String columnSignature(SyncTable t) {
        List<String> cols = new ArrayList<>(syncColumns(t));
        Collections.sort(cols);
        return Digests.sm3Hex(String.join(",", cols)).substring(0, 16);
    }

    /** 表结构变了（例如执行了迁移脚本）时清掉缓存。 */
    public void clear() {
        cache.clear();
    }

    private static void requireColumn(TableMeta meta, String column) {
        if (!meta.has(column)) {
            throw new IllegalStateException(meta.table() + " 缺少列 " + column + "，请先执行同步的迁移脚本");
        }
    }

    private TableMeta load(String table) {
        return jdbc.query("SELECT * FROM " + table + " WHERE 1 = 0", rs -> {
            ResultSetMetaData md = rs.getMetaData();
            List<String> columns = new ArrayList<>();
            Map<String, Integer> types = new LinkedHashMap<>();
            for (int i = 1; i <= md.getColumnCount(); i++) {
                String name = md.getColumnLabel(i).toUpperCase(Locale.ROOT);
                columns.add(name);
                types.put(name, md.getColumnType(i));
            }
            return new TableMeta(table, List.copyOf(columns), Collections.unmodifiableMap(types));
        });
    }
}
