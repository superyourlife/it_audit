package com.szkingdom.module.sync.deletelog;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 解析单表删除语句 {@code DELETE FROM 表 [别名] [WHERE ...]}，并改写成查主键的 SELECT，条件原样保留，
 * 所以参数占位符的个数和顺序不变，可以用原语句的参数直接执行。
 * 多表删除等其他写法返回 null（拦截器会告警）。
 */
public final class DeleteSqlParser {

    private static final Pattern DELETE = Pattern.compile(
        "^\\s*DELETE\\s+FROM\\s+([`\"\\w.]+)(?:\\s+(?:AS\\s+)?(?!WHERE\\b)([A-Za-z_]\\w*))?(?:\\s+(WHERE\\s.*?))?\\s*;?\\s*$",
        Pattern.CASE_INSENSITIVE | Pattern.DOTALL);

    /**
     * @param table      表名（大写，去掉库名和引号）
     * @param tableToken 语句里原样的表名写法
     * @param alias      别名，可能为空
     * @param where      WHERE 子句（含 WHERE），可能为空
     */
    public record Parsed(String table, String tableToken, String alias, String where) {
    }

    private DeleteSqlParser() {
    }

    public static Parsed parse(String sql) {
        if (sql == null) {
            return null;
        }
        Matcher m = DELETE.matcher(sql);
        if (!m.matches()) {
            return null;
        }
        String token = m.group(1);
        String name = token;
        int dot = name.lastIndexOf('.');
        if (dot >= 0) {
            name = name.substring(dot + 1);
        }
        name = name.replace("`", "").replace("\"", "").toUpperCase(Locale.ROOT);
        return new Parsed(name, token, m.group(2), m.group(3));
    }

    /** 改写成查主键的 SELECT。 */
    public static String selectPk(Parsed p, String pkColumn) {
        String col = p.alias() == null ? pkColumn : p.alias() + "." + pkColumn;
        StringBuilder sb = new StringBuilder("SELECT ").append(col).append(" FROM ").append(p.tableToken());
        if (p.alias() != null) {
            sb.append(' ').append(p.alias());
        }
        if (p.where() != null) {
            sb.append(' ').append(p.where());
        }
        return sb.toString();
    }

    /** 语句里是否出现某个表名（解析不了时判断要不要告警）。 */
    public static boolean mentions(String sql, String table) {
        return Pattern.compile("(?<![\\w])" + Pattern.quote(table) + "(?![\\w])", Pattern.CASE_INSENSITIVE)
            .matcher(sql).find();
    }
}
