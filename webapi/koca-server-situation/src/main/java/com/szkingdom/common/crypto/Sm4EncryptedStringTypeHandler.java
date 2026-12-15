package com.szkingdom.common.crypto;

import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 落库加密字段用的 MyBatis TypeHandler：写入时加密，读出时解密。
 *
 * <p>没有加 {@code @MappedTypes}，不会作用到所有 String 字段，必须在 Mapper 里显式指定，例如：</p>
 * <pre>
 * #{orgInfo,typeHandler=com.szkingdom.common.crypto.Sm4EncryptedStringTypeHandler}
 * &lt;result column="ORG_INFO" property="orgInfo" typeHandler="com.szkingdom.common.crypto.Sm4EncryptedStringTypeHandler"/&gt;
 * </pre>
 *
 * <p>列名在运行时才确定的查询（如 {@code select ${filedName} ...}）挂不上它，
 * 要改成固定别名的结果映射，或在 Service 里调用 {@code StorageCrypto.get().decrypt(...)}。</p>
 */
public class Sm4EncryptedStringTypeHandler extends BaseTypeHandler<String> {

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, String parameter, JdbcType jdbcType) throws SQLException {
        ps.setString(i, StorageCrypto.get().encrypt(parameter));
    }

    @Override
    public String getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return StorageCrypto.get().decrypt(rs.getString(columnName));
    }

    @Override
    public String getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return StorageCrypto.get().decrypt(rs.getString(columnIndex));
    }

    @Override
    public String getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return StorageCrypto.get().decrypt(cs.getString(columnIndex));
    }
}
