package com.szkingdom.common.crypto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 找出写语句里哪些参数占位符（?）是写给加密列的，供 {@link StorageCryptoInterceptor} 在绑定参数时加密。
 *
 * <p>支持的写法：</p>
 * <ul>
 *   <li>{@code INSERT INTO 表 (列...) VALUES (...), (...)}：按位置对应，多行插入逐行对应</li>
 *   <li>{@code INSERT INTO 表 (列...) SELECT 项... FROM ...}：选择列表按位置对应</li>
 *   <li>{@code UPDATE 表 [别名] SET 列 = ?, ...}，以及 INSERT 后面的 {@code ON DUPLICATE KEY UPDATE 列 = ?}</li>
 * </ul>
 * <p>加密列对应的值必须正好是一个占位符；写成表达式（如 {@code CONCAT(?, ...)}）无法加密，记入
 * {@link Result#unsupported()}，由拦截器告警。只处理 {@link StorageCryptoColumns} 里的表，其他语句直接返回空结果。</p>
 */
public final class StorageCryptoSqlParser {

    /** 解析结果。 */
    public record Result(String table, Set<Integer> encryptedParams, List<String> unsupported) {
        static final Result NONE = new Result(null, Collections.emptySet(), Collections.emptyList());

        public boolean isEmpty() {
            return encryptedParams.isEmpty() && unsupported.isEmpty();
        }
    }

    private static final Pattern INSERT = Pattern.compile(
        "^\\s*(?:INSERT|REPLACE)\\s+(?:IGNORE\\s+)?INTO\\s+([`\"\\w.]+)\\s*\\(", Pattern.CASE_INSENSITIVE);
    private static final Pattern UPDATE = Pattern.compile(
        "^\\s*UPDATE\\s+([`\"\\w.]+)(?:\\s+(?:AS\\s+)?(?!SET\\b)[A-Za-z_]\\w*)?\\s+SET\\s", Pattern.CASE_INSENSITIVE);
    private static final Pattern ON_DUPLICATE = Pattern.compile("\\bON\\s+DUPLICATE\\s+KEY\\s+UPDATE\\b", Pattern.CASE_INSENSITIVE);

    private StorageCryptoSqlParser() {
    }

    public static Result parse(String sql) {
        if (sql == null) {
            return Result.NONE;
        }
        Matcher ins = INSERT.matcher(sql);
        if (ins.find()) {
            String table = tableName(ins.group(1));
            List<String> cols = StorageCryptoColumns.of(table);
            return cols.isEmpty() ? Result.NONE : parseInsert(sql, table, ins.end() - 1, Set.copyOf(cols));
        }
        Matcher upd = UPDATE.matcher(sql);
        if (upd.find()) {
            String table = tableName(upd.group(1));
            List<String> cols = StorageCryptoColumns.of(table);
            if (cols.isEmpty()) {
                return Result.NONE;
            }
            Collector c = new Collector(sql, table, Set.copyOf(cols));
            c.assignments(upd.end(), topLevelKeyword(sql, upd.end(), "WHERE"));
            return c.result();
        }
        return Result.NONE;
    }

    private static Result parseInsert(String sql, String table, int openParen, Set<String> encrypted) {
        Collector c = new Collector(sql, table, encrypted);
        int closeParen = matchingParen(sql, openParen);
        if (closeParen < 0) {
            return c.unsupported("列清单括号不完整");
        }
        List<String> columns = new ArrayList<>();
        for (int[] item : splitTopLevel(sql, openParen + 1, closeParen)) {
            columns.add(columnName(sql.substring(item[0], item[1])));
        }
        int end = sql.length();
        Matcher dup = ON_DUPLICATE.matcher(sql);
        if (dup.find(closeParen)) {
            end = dup.start();
            c.assignments(dup.end(), sql.length());
        }
        int pos = skipSpace(sql, closeParen + 1);
        if (startsWithWord(sql, pos, "VALUES") || startsWithWord(sql, pos, "VALUE")) {
            pos = skipWord(sql, pos);
            while (pos < end) {
                pos = skipSpace(sql, pos);
                if (pos >= end || sql.charAt(pos) != '(') {
                    break;
                }
                int close = matchingParen(sql, pos);
                if (close < 0) {
                    return c.unsupported("VALUES 括号不完整");
                }
                c.positional(columns, splitTopLevel(sql, pos + 1, close));
                pos = skipSpace(sql, close + 1);
                if (pos < end && sql.charAt(pos) == ',') {
                    pos++;
                }
            }
        } else if (startsWithWord(sql, pos, "SELECT")) {
            int listStart = skipWord(sql, pos);
            int from = topLevelKeyword(sql, listStart, "FROM");
            c.positional(columns, splitTopLevel(sql, listStart, Math.min(from, end)));
        } else {
            c.unsupported("无法识别的插入写法");
        }
        return c.result();
    }

    /** 收集一个语句里写给加密列的占位符序号。 */
    private static final class Collector {
        private final String sql;
        private final String table;
        private final Set<String> encrypted;
        private final Set<Integer> params = new TreeSet<>();
        private final List<String> unsupported = new ArrayList<>();
        private int[] questionMarks;

        Collector(String sql, String table, Set<String> encrypted) {
            this.sql = sql;
            this.table = table;
            this.encrypted = encrypted;
        }

        void positional(List<String> columns, List<int[]> items) {
            if (items.size() != columns.size()) {
                unsupported.add("值的个数（" + items.size() + "）和列数（" + columns.size() + "）不一致");
                return;
            }
            for (int i = 0; i < items.size(); i++) {
                value(columns.get(i), items.get(i)[0], items.get(i)[1]);
            }
        }

        /** {@code 列 = 值, ...}，从 from 到 to。 */
        void assignments(int from, int to) {
            for (int[] item : splitTopLevel(sql, from, to)) {
                int eq = topLevelChar(sql, item[0], item[1], '=');
                if (eq < 0) {
                    continue;
                }
                value(columnName(sql.substring(item[0], eq)), eq + 1, item[1]);
            }
        }

        private void value(String column, int from, int to) {
            if (!encrypted.contains(column)) {
                return;
            }
            String expr = sql.substring(from, to).trim();
            List<Integer> marks = questionMarksIn(from, to);
            if (expr.equals("?") && marks.size() == 1) {
                params.add(marks.get(0));
            } else if (!marks.isEmpty()) {
                unsupported.add(column + " = " + expr);
            }
        }

        private List<Integer> questionMarksIn(int from, int to) {
            if (questionMarks == null) {
                questionMarks = questionMarkPositions(sql);
            }
            List<Integer> found = new ArrayList<>();
            for (int i = 0; i < questionMarks.length; i++) {
                if (questionMarks[i] >= from && questionMarks[i] < to) {
                    found.add(i + 1);
                }
            }
            return found;
        }

        Result unsupported(String reason) {
            unsupported.add(reason);
            return result();
        }

        Result result() {
            return new Result(table, Collections.unmodifiableSet(params), Collections.unmodifiableList(unsupported));
        }
    }

    // ------------------------------------------------------------------ 词法小工具（跳过引号内容）

    /** 语句里每个参数占位符的位置，按出现顺序（即 JDBC 参数序号 - 1）。 */
    static int[] questionMarkPositions(String sql) {
        List<Integer> list = new ArrayList<>();
        for (int i = 0; i < sql.length(); i++) {
            char ch = sql.charAt(i);
            if (ch == '\'' || ch == '"' || ch == '`') {
                i = skipQuoted(sql, i);
            } else if (ch == '?') {
                list.add(i);
            }
        }
        return list.stream().mapToInt(Integer::intValue).toArray();
    }

    /** 按顶层逗号切分 [from, to)，返回每段的起止位置。 */
    static List<int[]> splitTopLevel(String sql, int from, int to) {
        List<int[]> items = new ArrayList<>();
        int depth = 0;
        int start = from;
        for (int i = from; i < to; i++) {
            char ch = sql.charAt(i);
            if (ch == '\'' || ch == '"' || ch == '`') {
                i = skipQuoted(sql, i);
            } else if (ch == '(') {
                depth++;
            } else if (ch == ')') {
                depth--;
            } else if (ch == ',' && depth == 0) {
                items.add(new int[]{start, i});
                start = i + 1;
            }
        }
        if (sql.substring(start, to).trim().length() > 0 || !items.isEmpty()) {
            items.add(new int[]{start, to});
        }
        return items;
    }

    private static int matchingParen(String sql, int open) {
        int depth = 0;
        for (int i = open; i < sql.length(); i++) {
            char ch = sql.charAt(i);
            if (ch == '\'' || ch == '"' || ch == '`') {
                i = skipQuoted(sql, i);
            } else if (ch == '(') {
                depth++;
            } else if (ch == ')' && --depth == 0) {
                return i;
            }
        }
        return -1;
    }

    /** 顶层（不在括号、引号里）第一次出现某个关键字的位置，没有返回语句长度。 */
    private static int topLevelKeyword(String sql, int from, String keyword) {
        int depth = 0;
        for (int i = from; i < sql.length(); i++) {
            char ch = sql.charAt(i);
            if (ch == '\'' || ch == '"' || ch == '`') {
                i = skipQuoted(sql, i);
            } else if (ch == '(') {
                depth++;
            } else if (ch == ')') {
                depth--;
            } else if (depth == 0 && startsWithWord(sql, i, keyword)
                && (i == 0 || !Character.isLetterOrDigit(sql.charAt(i - 1)) && sql.charAt(i - 1) != '_')) {
                return i;
            }
        }
        return sql.length();
    }

    private static int topLevelChar(String sql, int from, int to, char target) {
        int depth = 0;
        for (int i = from; i < to; i++) {
            char ch = sql.charAt(i);
            if (ch == '\'' || ch == '"' || ch == '`') {
                i = skipQuoted(sql, i);
            } else if (ch == '(') {
                depth++;
            } else if (ch == ')') {
                depth--;
            } else if (ch == target && depth == 0) {
                return i;
            }
        }
        return -1;
    }

    private static int skipQuoted(String sql, int start) {
        char quote = sql.charAt(start);
        for (int i = start + 1; i < sql.length(); i++) {
            char ch = sql.charAt(i);
            if (ch == '\\' && quote == '\'') {
                i++;
            } else if (ch == quote) {
                if (i + 1 < sql.length() && sql.charAt(i + 1) == quote) {
                    i++;
                } else {
                    return i;
                }
            }
        }
        return sql.length() - 1;
    }

    private static boolean startsWithWord(String sql, int pos, String word) {
        int end = pos + word.length();
        return end <= sql.length() && sql.regionMatches(true, pos, word, 0, word.length())
            && (end == sql.length() || !Character.isLetterOrDigit(sql.charAt(end)) && sql.charAt(end) != '_');
    }

    private static int skipWord(String sql, int pos) {
        while (pos < sql.length() && (Character.isLetterOrDigit(sql.charAt(pos)) || sql.charAt(pos) == '_')) {
            pos++;
        }
        return pos;
    }

    private static int skipSpace(String sql, int pos) {
        while (pos < sql.length() && Character.isWhitespace(sql.charAt(pos))) {
            pos++;
        }
        return pos;
    }

    /** 去掉库名、别名前缀和引号，转大写。 */
    static String tableName(String token) {
        return columnName(token);
    }

    private static String columnName(String token) {
        String name = token.trim();
        int dot = name.lastIndexOf('.');
        if (dot >= 0) {
            name = name.substring(dot + 1);
        }
        return name.replace("`", "").replace("\"", "").trim().toUpperCase(Locale.ROOT);
    }
}
