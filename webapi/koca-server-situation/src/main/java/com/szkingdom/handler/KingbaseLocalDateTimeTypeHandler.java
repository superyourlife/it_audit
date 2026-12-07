package com.szkingdom.handler;

import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedTypes;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

@MappedTypes(LocalDateTime.class)
public class KingbaseLocalDateTimeTypeHandler extends BaseTypeHandler<LocalDateTime> {

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, LocalDateTime parameter, JdbcType jdbcType) throws SQLException {
        ps.setTimestamp(i, java.sql.Timestamp.valueOf(parameter));
    }

    @Override
    public LocalDateTime getNullableResult(ResultSet rs, String columnName) throws SQLException {
        try {
            Timestamp ts = rs.getTimestamp(columnName);
            if (ts != null) {
                return ts.toLocalDateTime();
            }
            return null;
        } catch (SQLException e) {
            // getTimestamp 失败，兜底用 getObject
            return fallback(rs.getObject(columnName), columnName, e);
        }
    }

    @Override
    public LocalDateTime getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        try {
            Timestamp ts = rs.getTimestamp(columnIndex);
            return ts != null ? ts.toLocalDateTime() : null;
        } catch (SQLException e) {
            return fallback(rs.getObject(columnIndex), "index#" + columnIndex, e);
        }
    }

    @Override
    public LocalDateTime getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        try {
            Timestamp ts = cs.getTimestamp(columnIndex);
            return ts != null ? ts.toLocalDateTime() : null;
        } catch (SQLException e) {
            return fallback(cs.getObject(columnIndex), "index#" + columnIndex, e);
        }
    }

    private LocalDateTime fallback(Object obj, String colDesc, SQLException originalEx) throws SQLException {
        if (obj == null) {
            return null;
        }
        if (obj instanceof LocalDateTime) {
            return (LocalDateTime) obj;
        }
        if (obj instanceof Date) {
            return ((Date) obj).toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
        }
        if (obj instanceof String) {
            return LocalDateTime.parse((String) obj);
        }
        throw new SQLException("无法将 Kingbase datetime 类型转换为 LocalDateTime，列=" + colDesc 
                + "，实际类型=" + obj.getClass().getName(), originalEx);
    }
}