package com.szkingdom.common.crypto;

import org.apache.ibatis.executor.resultset.ResultSetHandler;
import org.apache.ibatis.executor.statement.StatementHandler;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Signature;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.reflection.SystemMetaObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * 填报数据落库加密的 MyBatis 拦截器，业务 Mapper 不用改。
 *
 * <ul>
 *   <li>写：绑定参数时，把写给加密列（{@link StorageCryptoColumns}）的字符串参数加密。只有
 *       {@code crypto.storage.enabled=true} 才加密，关闭时原样写入。哪些参数写给加密列由
 *       {@link StorageCryptoSqlParser} 按语句判断</li>
 *   <li>读：查询涉及加密表时，结果集里带密文格式的字符串一律解密后再交给 MyBatis 映射，
 *       所以别名、UNION、{@code ${filedName}} 动态列、Map 结果都不用特别处理</li>
 * </ul>
 * <p>只在配置了密钥时注册（见 {@link StorageCryptoConfiguration}）：开发环境不配密钥就完全不经过这里。
 * 开关关闭但配置了密钥时仍会注册，用来读取已经加密的数据。</p>
 *
 * <p>加密列只能按“是否为空”判断，不能在 SQL 里比较、模糊查询或用 JSON 函数处理，因为同一内容每次加密结果都不同。</p>
 */
@Intercepts({
    @Signature(type = StatementHandler.class, method = "parameterize", args = {Statement.class}),
    @Signature(type = ResultSetHandler.class, method = "handleResultSets", args = {Statement.class}),
    @Signature(type = ResultSetHandler.class, method = "handleCursorResultSets", args = {Statement.class})
})
public class StorageCryptoInterceptor implements Interceptor {

    private static final Logger log = LoggerFactory.getLogger(StorageCryptoInterceptor.class);
    private static final int CACHE_LIMIT = 2000;

    private final Supplier<StorageCrypto> crypto;
    private final Map<String, StorageCryptoSqlParser.Result> parsed = new ConcurrentHashMap<>();
    private final Set<String> warned = ConcurrentHashMap.newKeySet();
    private final List<String> tables = List.copyOf(StorageCryptoColumns.all().keySet());

    /** 用 {@link StorageCrypto#get()}，跟随 Spring 配置。 */
    public StorageCryptoInterceptor() {
        this(StorageCrypto::get);
    }

    public StorageCryptoInterceptor(Supplier<StorageCrypto> crypto) {
        this.crypto = crypto;
    }

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        Object target = invocation.getTarget();
        Statement statement = (Statement) invocation.getArgs()[0];
        if (target instanceof StatementHandler handler) {
            return parameterize(invocation, handler, statement);
        }
        if (target instanceof ResultSetHandler && mentionsEncryptedTable(sqlOf(target))) {
            invocation.getArgs()[0] = decryptingStatement(statement);
        }
        return invocation.proceed();
    }

    private Object parameterize(Invocation invocation, StatementHandler handler, Statement statement) throws Throwable {
        if (!crypto.get().isEnabled() || !(statement instanceof PreparedStatement) || statement instanceof CallableStatement) {
            return invocation.proceed();
        }
        BoundSql boundSql = handler.getBoundSql();
        StorageCryptoSqlParser.Result result = parse(boundSql.getSql());
        if (!result.unsupported().isEmpty() && warned.add(boundSql.getSql())) {
            log.error("[crypto] 写 {} 的语句里有加密列的值不是单个参数，无法加密，这些值会以明文落库：{}",
                result.table(), result.unsupported());
        }
        if (result.encryptedParams().isEmpty()) {
            return invocation.proceed();
        }
        invocation.getArgs()[0] = encryptingStatement((PreparedStatement) statement, result.encryptedParams());
        return invocation.proceed();
    }

    private StorageCryptoSqlParser.Result parse(String sql) {
        StorageCryptoSqlParser.Result cached = parsed.get(sql);
        if (cached != null) {
            return cached;
        }
        StorageCryptoSqlParser.Result result = StorageCryptoSqlParser.parse(sql);
        if (parsed.size() >= CACHE_LIMIT) {
            parsed.clear();
        }
        parsed.put(sql, result);
        return result;
    }

    private boolean mentionsEncryptedTable(String sql) {
        if (sql == null) {
            return true;   // 拿不到语句时保守处理：照样检查结果里的密文
        }
        String upper = sql.toUpperCase(Locale.ROOT);
        for (String table : tables) {
            if (upper.contains(table)) {
                return true;
            }
        }
        return false;
    }

    /** 结果处理器正在处理的 SQL（MyBatis 内部字段，取不到返回 null）。 */
    private static String sqlOf(Object resultSetHandler) {
        try {
            MetaObject meta = SystemMetaObject.forObject(resultSetHandler);
            if (meta.hasGetter("boundSql")) {
                Object boundSql = meta.getValue("boundSql");
                if (boundSql instanceof BoundSql b) {
                    return b.getSql();
                }
            }
        } catch (RuntimeException e) {
            log.debug("[crypto] 取不到查询语句：{}", e.getMessage());
        }
        return null;
    }

    // ------------------------------------------------------------------ 写：给加密列的参数加密

    private PreparedStatement encryptingStatement(PreparedStatement real, Set<Integer> encryptedParams) {
        InvocationHandler h = (proxy, method, args) -> {
            if (args != null && args.length >= 2 && method.getName().startsWith("set")
                && args[0] instanceof Integer index && encryptedParams.contains(index)) {
                if (args[1] instanceof String s) {
                    Object[] copy = args.clone();
                    copy[1] = crypto.get().encrypt(s);
                    return invoke(method, real, copy);
                }
                if (!method.getName().equals("setNull") && args[1] != null && warned.add(method.getName())) {
                    log.error("[crypto] 加密列参数用 {} 绑定，不是字符串，无法加密，会以明文落库", method.getName());
                }
            }
            return invoke(method, real, args);
        };
        return (PreparedStatement) Proxy.newProxyInstance(StorageCryptoInterceptor.class.getClassLoader(),
            interfacesOf(real, PreparedStatement.class), h);
    }

    // ------------------------------------------------------------------ 读：结果集里的密文解密

    private Statement decryptingStatement(Statement real) {
        InvocationHandler h = (proxy, method, args) -> {
            Object value = invoke(method, real, args);
            if (value instanceof ResultSet rs && (method.getName().equals("getResultSet") || method.getName().equals("executeQuery"))) {
                return decryptingResultSet(rs);
            }
            return value;
        };
        return (Statement) Proxy.newProxyInstance(StorageCryptoInterceptor.class.getClassLoader(),
            interfacesOf(real, Statement.class), h);
    }

    private ResultSet decryptingResultSet(ResultSet real) {
        InvocationHandler h = (proxy, method, args) -> {
            Object value = invoke(method, real, args);
            if (value instanceof String s && isStringGetter(method.getName())) {
                return crypto.get().decrypt(s);
            }
            return value;
        };
        return (ResultSet) Proxy.newProxyInstance(StorageCryptoInterceptor.class.getClassLoader(),
            interfacesOf(real, ResultSet.class), h);
    }

    private static boolean isStringGetter(String name) {
        return name.equals("getString") || name.equals("getNString") || name.equals("getObject");
    }

    private static Object invoke(Method method, Object target, Object[] args) throws Throwable {
        try {
            return method.invoke(target, args);
        } catch (InvocationTargetException e) {
            throw e.getTargetException();
        }
    }

    /**
     * 代理实现原对象实现的全部 java.sql 接口（例如 PreparedStatement），MyBatis 内部的类型转换才不会失败。
     * 只取 java.sql 的接口，避免连接池、驱动的扩展接口在当前类加载器里不可见。
     */
    private static Class<?>[] interfacesOf(Object target, Class<?> required) {
        Set<Class<?>> all = new LinkedHashSet<>();
        all.add(required);
        for (Class<?> c = target.getClass(); c != null; c = c.getSuperclass()) {
            for (Class<?> i : c.getInterfaces()) {
                collectSqlInterfaces(i, all);
            }
        }
        return all.toArray(new Class<?>[0]);
    }

    private static void collectSqlInterfaces(Class<?> i, Set<Class<?>> out) {
        if (i.getName().startsWith("java.sql.")) {
            out.add(i);
        }
        for (Class<?> parent : i.getInterfaces()) {
            collectSqlInterfaces(parent, out);
        }
    }
}
