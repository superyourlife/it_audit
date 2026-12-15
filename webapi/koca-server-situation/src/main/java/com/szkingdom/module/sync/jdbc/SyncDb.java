package com.szkingdom.module.sync.jdbc;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import javax.sql.DataSource;

/**
 * 同步自己的数据库访问入口。事务管理器不注册成 Bean，避免和业务的事务管理器冲突；
 * 用的是同一个数据源，所以和业务数据在同一个库、同一套连接池里。
 */
public class SyncDb {

    private final JdbcTemplate jdbc;
    private final TransactionTemplate tx;

    public SyncDb(DataSource dataSource) {
        this.jdbc = new JdbcTemplate(dataSource);
        this.tx = new TransactionTemplate(new DataSourceTransactionManager(dataSource));
    }

    public JdbcTemplate jdbc() {
        return jdbc;
    }

    public TransactionTemplate tx() {
        return tx;
    }

    /** 在一个事务里执行。 */
    public <T> T inTx(java.util.function.Supplier<T> work) {
        return tx.execute(status -> work.get());
    }

    public void inTx(Runnable work) {
        tx.executeWithoutResult(status -> work.run());
    }
}
