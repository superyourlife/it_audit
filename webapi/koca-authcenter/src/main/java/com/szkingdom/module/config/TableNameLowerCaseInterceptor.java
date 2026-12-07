package com.szkingdom.module.config;

import org.apache.ibatis.executor.statement.StatementHandler;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Signature;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.reflection.SystemMetaObject;
import org.springframework.stereotype.Component;
import java.sql.Connection;
import java.util.regex.Pattern;

/**
 * SQL 拦截器：将大写表名 KOCA_EVENT_LOG 自动替换为小写 koca_event_log
 */
@Component
@Intercepts({
        // 拦截 SQL 预处理（执行前）
        @Signature(type = StatementHandler.class, method = "prepare", args = {Connection.class, Integer.class})
})
public class TableNameLowerCaseInterceptor implements Interceptor {

    // 要替换的大写表名
    private static final String UPPER_TABLE_NAME = "KOCA_EVENT_LOG";
    // 替换后的小写表名
    private static final String LOWER_TABLE_NAME = "koca_event_log";
    
    // 正则匹配表名（支持空格、换行、反引号等场景）
    private static final Pattern TABLE_PATTERN = Pattern.compile(
            "\\b" + UPPER_TABLE_NAME + "\\b",
            Pattern.CASE_INSENSITIVE | Pattern.MULTILINE
    );

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        // 1. 获取 StatementHandler
        StatementHandler statementHandler = (StatementHandler) invocation.getTarget();
        MetaObject metaObject = SystemMetaObject.forObject(statementHandler);

        // 2. 获取原始 SQL
        String originalSql = (String) metaObject.getValue("delegate.boundSql.sql");
        if (originalSql == null || !originalSql.contains(UPPER_TABLE_NAME)) {
            // 无目标表名，直接放行
            return invocation.proceed();
        }

        // 3. 替换表名：大写 → 小写
        String newSql = TABLE_PATTERN.matcher(originalSql).replaceAll(LOWER_TABLE_NAME);

        // 4. 将修改后的 SQL 重新设置到 MyBatis 中
        metaObject.setValue("delegate.boundSql.sql", newSql);

        // 5. 继续执行后续流程
        return invocation.proceed();
    }
}