package com.szkingdom.common.crypto;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 存量明文一次性加密。只在 {@code crypto.storage.enabled=true} 且 {@code crypto.storage.migrate-existing=true}
 * 时随应用启动执行一次，完成后把 migrate-existing 改回 false。
 *
 * <p>按主键分批处理，已经是密文的值跳过，所以中断后重启可以接着跑，多节点同时跑也不会重复加密。
 * 更新时把更新时间写回原值，避免全部记录被当成“有变化”。</p>
 */
@Component
@ConditionalOnExpression("${crypto.storage.enabled:false} and ${crypto.storage.migrate-existing:false}")
public class StorageCryptoMigrationRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(StorageCryptoMigrationRunner.class);

    private final JdbcTemplate jdbc;
    private final StorageCrypto crypto;
    private final int batchSize;

    public StorageCryptoMigrationRunner(DataSource dataSource, StorageCrypto crypto, StorageCryptoProperties properties) {
        this.jdbc = new JdbcTemplate(dataSource);
        this.crypto = crypto;
        this.batchSize = Math.max(10, properties.getMigrateBatchSize());
    }

    @Override
    public void run(ApplicationArguments args) {
        for (Map.Entry<String, List<String>> entry : StorageCryptoColumns.all().entrySet()) {
            long count = migrateTable(entry.getKey(), entry.getValue());
            log.info("[crypto] 存量加密完成：table={}, 加密行数={}", entry.getKey(), count);
        }
    }

    /** 三张表的主键都是自增 ID，按 ID 分批。 */
    long migrateTable(String table, List<String> columns) {
        String cols = String.join(", ", columns);
        String select = "SELECT ID, " + cols + " FROM " + table + " WHERE ID > ? ORDER BY ID LIMIT " + batchSize;
        long lastId = 0;
        long changed = 0;
        while (true) {
            List<Map<String, Object>> rows = jdbc.queryForList(select, lastId);
            if (rows.isEmpty()) {
                return changed;
            }
            for (Map<String, Object> row : rows) {
                lastId = ((Number) value(row, "ID")).longValue();
                List<String> sets = new ArrayList<>();
                List<Object> params = new ArrayList<>();
                for (String col : columns) {
                    Object raw = value(row, col);
                    if (raw == null) {
                        continue;
                    }
                    String text = raw.toString();
                    if (text.isEmpty() || crypto.isCiphertext(text)) {
                        continue;
                    }
                    sets.add(col + " = ?");
                    params.add(crypto.encrypt(text));
                }
                if (sets.isEmpty()) {
                    continue;
                }
                // UPDATED_AT 写回原值：库上设置了 ON UPDATE CURRENT_TIMESTAMP，显式赋值才不会被刷新
                String sql = "UPDATE " + table + " SET " + String.join(", ", sets) + ", UPDATED_AT = UPDATED_AT WHERE ID = ?";
                params.add(lastId);
                jdbc.update(sql, params.toArray());
                changed++;
            }
        }
    }

    /** 不同数据库返回的列名大小写不同，这里忽略大小写取值。 */
    private static Object value(Map<String, Object> row, String column) {
        Object v = row.get(column);
        if (v != null || row.containsKey(column)) {
            return v;
        }
        for (Map.Entry<String, Object> e : row.entrySet()) {
            if (e.getKey().equalsIgnoreCase(column)) {
                return e.getValue();
            }
        }
        return null;
    }
}
