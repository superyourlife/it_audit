package com.szkingdom.module.sync.jdbc;

import com.szkingdom.module.sync.support.SyncTimes;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Clob;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.Base64;

/**
 * 数据库值和同步报文里的文本互转。两边数据库、驱动返回的 Java 类型可能不同（MySQL 的 DATETIME 返回
 * LocalDateTime，金仓返回 Timestamp），这里统一成一种文本，比对、摘要和传输都用它：
 * <ul>
 *   <li>时间：{@code yyyy-MM-dd HH:mm:ss[.小数]}；日期：{@code yyyy-MM-dd}；时刻：{@code HH:mm:ss}</li>
 *   <li>数值：去掉末尾 0 的普通写法（不用科学计数法）；布尔：1 / 0</li>
 *   <li>二进制：Base64</li>
 * </ul>
 * 写库时按目标列的 JDBC 类型转回去。
 */
public final class ValueCodec {

    private ValueCodec() {
    }

    /** 按列类型读取一个值并转成统一文本。 */
    public static String read(ResultSet rs, int index, int sqlType) throws SQLException {
        return switch (sqlType) {
            case Types.TIMESTAMP, Types.TIMESTAMP_WITH_TIMEZONE -> toText(rs.getTimestamp(index));
            case Types.DATE -> toText(rs.getDate(index));
            case Types.TIME, Types.TIME_WITH_TIMEZONE -> toText(rs.getTime(index));
            case Types.CLOB, Types.NCLOB, Types.LONGVARCHAR, Types.LONGNVARCHAR -> rs.getString(index);
            case Types.BINARY, Types.VARBINARY, Types.LONGVARBINARY, Types.BLOB -> toText(rs.getBytes(index));
            default -> toText(rs.getObject(index));
        };
    }

    /** 任意 JDBC 返回值转统一文本。 */
    public static String toText(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof String s) {
            return s;
        }
        if (value instanceof Timestamp ts) {
            return SyncTimes.format(ts.toLocalDateTime());
        }
        if (value instanceof LocalDateTime ldt) {
            return SyncTimes.format(ldt);
        }
        if (value instanceof OffsetDateTime odt) {
            return SyncTimes.format(odt.toLocalDateTime());
        }
        if (value instanceof Date d) {
            return d.toLocalDate().toString();
        }
        if (value instanceof LocalDate ld) {
            return ld.toString();
        }
        if (value instanceof Time t) {
            return t.toLocalTime().toString();
        }
        if (value instanceof LocalTime lt) {
            return lt.toString();
        }
        if (value instanceof java.util.Date d) {
            return SyncTimes.format(new Timestamp(d.getTime()).toLocalDateTime());
        }
        if (value instanceof BigDecimal bd) {
            return plain(bd);
        }
        if (value instanceof Double || value instanceof Float) {
            return plain(new BigDecimal(value.toString()));
        }
        if (value instanceof Number n) {
            return n.toString();
        }
        if (value instanceof Boolean b) {
            return b ? "1" : "0";
        }
        if (value instanceof byte[] bytes) {
            return Base64.getEncoder().encodeToString(bytes);
        }
        if (value instanceof Clob clob) {
            try {
                return clob.getSubString(1, (int) clob.length());
            } catch (SQLException e) {
                throw new IllegalStateException("读取 CLOB 失败", e);
            }
        }
        return value.toString();
    }

    private static String plain(BigDecimal value) {
        if (value.signum() == 0) {
            return "0";
        }
        return value.stripTrailingZeros().toPlainString();
    }

    /** 统一文本按目标列类型绑定到语句参数。 */
    public static void bind(PreparedStatement ps, int index, String text, int sqlType) throws SQLException {
        if (text == null) {
            ps.setNull(index, nullType(sqlType));
            return;
        }
        ps.setObject(index, toJdbc(text, sqlType));
    }

    /** 统一文本转成适合目标列类型的 Java 值。 */
    public static Object toJdbc(String text, int sqlType) {
        if (text == null) {
            return null;
        }
        return switch (sqlType) {
            case Types.TINYINT, Types.SMALLINT, Types.INTEGER -> isBoolText(text) ? boolInt(text) : new BigDecimal(text.trim()).intValueExact();
            case Types.BIGINT -> new BigDecimal(text.trim()).toBigIntegerExact().longValueExact();
            case Types.DECIMAL, Types.NUMERIC -> new BigDecimal(text.trim());
            case Types.REAL, Types.FLOAT, Types.DOUBLE -> Double.valueOf(text.trim());
            case Types.BIT, Types.BOOLEAN -> "1".equals(text.trim()) || "true".equalsIgnoreCase(text.trim());
            case Types.DATE -> Date.valueOf(LocalDate.parse(text.trim().substring(0, 10)));
            case Types.TIME, Types.TIME_WITH_TIMEZONE -> Time.valueOf(LocalTime.parse(text.trim()));
            case Types.TIMESTAMP, Types.TIMESTAMP_WITH_TIMEZONE -> Timestamp.valueOf(SyncTimes.parse(text));
            case Types.BINARY, Types.VARBINARY, Types.LONGVARBINARY, Types.BLOB -> Base64.getDecoder().decode(text);
            default -> text;
        };
    }

    private static boolean isBoolText(String text) {
        return "true".equalsIgnoreCase(text) || "false".equalsIgnoreCase(text);
    }

    private static int boolInt(String text) {
        return "true".equalsIgnoreCase(text) ? 1 : 0;
    }

    private static int nullType(int sqlType) {
        return switch (sqlType) {
            case Types.CLOB, Types.NCLOB, Types.LONGVARCHAR, Types.LONGNVARCHAR, Types.OTHER -> Types.VARCHAR;
            case Types.BLOB, Types.LONGVARBINARY -> Types.VARBINARY;
            default -> sqlType;
        };
    }

    /** 主键比较（判断是否越过游标），数值主键按数值比，其他按字符串比，和数据库 ORDER BY 的结果一致。 */
    public static int comparePk(String a, String b) {
        if (a == null || b == null) {
            return a == null ? (b == null ? 0 : -1) : 1;
        }
        try {
            return new BigInteger(a).compareTo(new BigInteger(b));
        } catch (NumberFormatException e) {
            return a.compareTo(b);
        }
    }
}
