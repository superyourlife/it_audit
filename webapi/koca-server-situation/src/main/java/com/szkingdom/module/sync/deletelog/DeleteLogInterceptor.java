package com.szkingdom.module.sync.deletelog;

import com.szkingdom.module.sync.core.PkKey;
import com.szkingdom.module.sync.jdbc.ValueCodec;
import com.szkingdom.module.sync.meta.SyncMode;
import com.szkingdom.module.sync.meta.SyncRegistry;
import com.szkingdom.module.sync.meta.SyncTable;
import com.szkingdom.module.sync.support.SyncAlert;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlCommandType;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Signature;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Savepoint;
import java.util.ArrayList;
import java.util.List;

/**
 * 删除日志拦截器：业务通过 MyBatis 删除增量同步表的数据时，在同一个事务里把被删行的主键记入 SYNC_DELETE_LOG，
 * 对方据此删除。业务代码不用改。
 *
 * <p>做法：删除前把 {@code DELETE FROM 表 WHERE 条件} 改写成 {@code SELECT 主键 FROM 表 WHERE 条件}，
 * 用同一组参数在同一个连接上查出要删的主键；删除成功后写日志。</p>
 *
 * <p>查主键或写日志出错时用保存点回滚这一步，只告警、不影响业务删除（金仓出错后整个事务不可用，必须用保存点）。
 * 同步服务自己的写入不走 MyBatis，不会被记录，所以不会回传。</p>
 */
@Intercepts({@Signature(type = Executor.class, method = "update", args = {MappedStatement.class, Object.class})})
public class DeleteLogInterceptor implements Interceptor {

    private static final String INSERT_LOG = "INSERT INTO SYNC_DELETE_LOG (TABLE_NAME, PK_KEY) VALUES (?, ?)";

    @FunctionalInterface
    private interface SqlWork<T> {
        T run() throws Exception;
    }

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        MappedStatement ms = (MappedStatement) invocation.getArgs()[0];
        if (ms.getSqlCommandType() != SqlCommandType.DELETE) {
            return invocation.proceed();
        }
        Object param = invocation.getArgs()[1];
        BoundSql boundSql = ms.getBoundSql(param);
        String sql = boundSql.getSql();
        DeleteSqlParser.Parsed parsed = DeleteSqlParser.parse(sql);
        if (parsed == null) {
            warnIfSyncTable(ms, sql);
            return invocation.proceed();
        }
        SyncTable t = SyncRegistry.find(parsed.table());
        if (t == null || t.mode() != SyncMode.STREAM) {
            return invocation.proceed();
        }
        Executor executor = (Executor) invocation.getTarget();
        Connection conn = executor.getTransaction().getConnection();
        List<String> keys = guarded(conn, ms, () -> selectKeys(conn, ms, param, boundSql, parsed, t));
        Object result = invocation.proceed();
        if (keys != null && !keys.isEmpty()) {
            guarded(conn, ms, () -> {
                writeLogs(conn, t, keys);
                return null;
            });
        }
        return result;
    }

    private static List<String> selectKeys(Connection conn, MappedStatement ms, Object param, BoundSql boundSql,
                                           DeleteSqlParser.Parsed parsed, SyncTable t) throws Exception {
        List<String> keys = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(DeleteSqlParser.selectPk(parsed, t.pk().get(0)))) {
            ms.getConfiguration().newParameterHandler(ms, param, boundSql).setParameters(ps);
            try (ResultSet rs = ps.executeQuery()) {
                int type = rs.getMetaData().getColumnType(1);
                while (rs.next()) {
                    String v = ValueCodec.read(rs, 1, type);
                    if (v != null) {
                        keys.add(PkKey.of(List.of(v)));
                    }
                }
            }
        }
        return keys;
    }

    private static void writeLogs(Connection conn, SyncTable t, List<String> keys) throws Exception {
        try (PreparedStatement ps = conn.prepareStatement(INSERT_LOG)) {
            for (String key : keys) {
                ps.setString(1, t.name());
                ps.setString(2, key);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    /** 在保存点内执行，出错回滚到保存点并告警，返回 null。 */
    private static <T> T guarded(Connection conn, MappedStatement ms, SqlWork<T> work) {
        Savepoint sp = null;
        try {
            if (!conn.getAutoCommit()) {
                sp = conn.setSavepoint();
            }
            T result = work.run();
            if (sp != null) {
                try {
                    conn.releaseSavepoint(sp);
                } catch (Exception ignored) {
                    // 部分驱动不支持释放保存点，不影响
                }
            }
            return result;
        } catch (Exception e) {
            if (sp != null) {
                try {
                    conn.rollback(sp);
                } catch (Exception ignored) {
                    // 回滚保存点失败时业务语句会报错，由业务事务处理
                }
            }
            SyncAlert.raise("DELETE_LOG", "{} 删除日志记录失败，这次删除不会同步到对方：{}", ms.getId(), e.getMessage());
            return null;
        }
    }

    private static void warnIfSyncTable(MappedStatement ms, String sql) {
        for (SyncTable t : SyncRegistry.streamTables()) {
            if (DeleteSqlParser.mentions(sql, t.name())) {
                SyncAlert.raise("DELETE_LOG", "{} 的删除语句无法解析，删除不会同步到对方（请改成单表 DELETE FROM ... WHERE ...）",
                    ms.getId());
                return;
            }
        }
    }
}
