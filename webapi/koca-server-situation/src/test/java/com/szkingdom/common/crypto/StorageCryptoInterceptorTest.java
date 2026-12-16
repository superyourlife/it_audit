package com.szkingdom.common.crypto;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 填报数据落库加密拦截器：业务 Mapper 不改，写入按开关加密，读取自动解密。
 */
class StorageCryptoInterceptorTest {

    private static final String KEY = "0123456789abcdef0123456789abcdef";
    private static final String ANNUAL = "TSGZ_ANNUAL_INDICATOR_REPORT_RECORD";

    /** 模拟填报模块的 Mapper 写法（只用普通 #{...}，没有挂 TypeHandler）。 */
    public interface FillMapper {
        @Insert("INSERT INTO TSGZ_ANNUAL_INDICATOR_REPORT_RECORD (ORG_CODE, REPORT_VERSION, ORG_INFO, STAFF_INPUT, AUDIT_STATUS, AUDIT_OPTION) "
            + "VALUES (#{orgCode}, #{version}, #{orgInfo}, #{staffInput}, 'NON_SUBMITTED', NULL)")
        void saveAnnual(@Param("orgCode") String orgCode, @Param("version") String version,
                        @Param("orgInfo") String orgInfo, @Param("staffInput") String staffInput);

        @Insert("insert into TSGZ_ANNUAL_INDICATOR_REPORT_RECORD (ORG_CODE, REPORT_VERSION, ORG_INFO, STAFF_INPUT, AUDIT_STATUS, AUDIT_OPTION) "
            + "select ORG_CODE, #{newVersion}, ORG_INFO, STAFF_INPUT, 'SUBMITTED', NULL from TSGZ_ANNUAL_INDICATOR_REPORT_RECORD "
            + "where ORG_CODE = #{orgCode} and REPORT_VERSION = #{version}")
        void saveSnapshot(@Param("orgCode") String orgCode, @Param("version") String version, @Param("newVersion") String newVersion);

        @Insert("<script>INSERT INTO TSGZ_INDICATOR_DATA (INDICATOR_CODE, INDICATOR_VALUE, REMARK) VALUES "
            + "<foreach collection='rows' item='r' separator=','>(#{r.code,jdbcType=VARCHAR}, #{r.value,jdbcType=VARCHAR}, #{r.remark,jdbcType=VARCHAR})</foreach>"
            + "</script>")
        void saveBatch(@Param("rows") List<Map<String, String>> rows);

        @Update("update ${tableName} r set r.AUDIT_STATUS = #{status}, r.ORG_INFO = #{orgInfo} where r.REPORT_VERSION = #{version}")
        void update(@Param("tableName") String tableName, @Param("status") String status,
                    @Param("orgInfo") String orgInfo, @Param("version") String version);

        @Update("update TSGZ_ANNUAL_INDICATOR_REPORT_RECORD set OTHER = CONCAT(#{v}, '!') where REPORT_VERSION = #{version}")
        void unsupported(@Param("v") String v, @Param("version") String version);

        @Select("select ORG_CODE as orgCode, ORG_INFO as orgInfo, STAFF_INPUT as staffInput, AUDIT_STATUS as auditStatus "
            + "from TSGZ_ANNUAL_INDICATOR_REPORT_RECORD where REPORT_VERSION = #{version}")
        Map<String, Object> findMap(@Param("version") String version);

        @Select("select ${filedName} as indicatorValue from ${tableName} where REPORT_VERSION = #{version} and ${filedName} is not null")
        String findField(@Param("tableName") String tableName, @Param("filedName") String filedName, @Param("version") String version);

        @Select("select indicatorValue from ((select 0 as sortNo, ORG_INFO as indicatorValue from TSGZ_ANNUAL_INDICATOR_REPORT_RECORD "
            + "where REPORT_VERSION = #{version}) union all (select 1, STAFF_INPUT from TSGZ_ANNUAL_INDICATOR_REPORT_RECORD "
            + "where REPORT_VERSION = #{version})) t order by sortNo")
        List<String> findUnion(@Param("version") String version);

        @Select("select INDICATOR_VALUE from TSGZ_INDICATOR_DATA order by INDICATOR_CODE")
        List<String> findValues();

        @Select("select NAME from PLAIN_TABLE")
        String findPlain();
    }

    private JdbcTemplate jdbc;
    private DriverManagerDataSource ds;

    @BeforeEach
    void setUp() {
        String db = "crypto_" + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        String mysql = System.getProperty("sync.it.mysql");   // 与同步端到端测试相同：指定时用真实 MySQL 8
        if (mysql == null || mysql.isBlank()) {
            ds = new DriverManagerDataSource("jdbc:h2:mem:" + db + ";MODE=MySQL;DB_CLOSE_DELAY=-1", "sa", "");
        } else {
            String user = System.getProperty("sync.it.user", "sync");
            String password = System.getProperty("sync.it.password", "sync");
            new JdbcTemplate(new DriverManagerDataSource(mysql, user, password)).execute("CREATE DATABASE " + db
                + " DEFAULT CHARACTER SET utf8mb4");
            ds = new DriverManagerDataSource(mysql + db + "?characterEncoding=UTF-8", user, password);
        }
        jdbc = new JdbcTemplate(ds);
        jdbc.execute("CREATE TABLE " + ANNUAL + " (ID BIGINT AUTO_INCREMENT PRIMARY KEY, ORG_CODE VARCHAR(32), REPORT_VERSION VARCHAR(32), "
            + "ORG_INFO MEDIUMTEXT, STAFF_INPUT MEDIUMTEXT, OTHER MEDIUMTEXT, AUDIT_STATUS VARCHAR(32), AUDIT_OPTION VARCHAR(500))");
        jdbc.execute("CREATE TABLE TSGZ_INDICATOR_DATA (ID BIGINT AUTO_INCREMENT PRIMARY KEY, INDICATOR_CODE VARCHAR(32), "
            + "INDICATOR_VALUE VARCHAR(2200), REMARK VARCHAR(1100))");
        jdbc.execute("CREATE TABLE PLAIN_TABLE (NAME VARCHAR(200))");
    }

    private SqlSessionFactory factory(StorageCrypto crypto) {
        Configuration configuration = new Configuration(new Environment("test", new JdbcTransactionFactory(), ds));
        new StorageCryptoConfiguration().storageCryptoMybatisCustomizer(crypto).customize(configuration);
        configuration.addMapper(FillMapper.class);
        return new SqlSessionFactoryBuilder().build(configuration);
    }

    private String raw(String column, String version) {
        return jdbc.queryForObject("SELECT " + column + " FROM " + ANNUAL + " WHERE REPORT_VERSION = ?", String.class, version);
    }

    @Test
    void enabledEncryptsWritesAndDecryptsReadsWithoutMapperChanges() {
        StorageCrypto crypto = new StorageCrypto(true, "v1", Map.of("v1", KEY));
        try (SqlSession session = factory(crypto).openSession(true)) {
            FillMapper m = session.getMapper(FillMapper.class);
            m.saveAnnual("A", "V1", "{\"name\":\"机构信息\"}", "人员");
            assertTrue(crypto.isCiphertext(raw("ORG_INFO", "V1")), "加密列落库是密文");
            assertTrue(crypto.isCiphertext(raw("STAFF_INPUT", "V1")));
            assertEquals("A", raw("ORG_CODE", "V1"), "非加密列不动");
            assertEquals("NON_SUBMITTED", raw("AUDIT_STATUS", "V1"));

            Map<String, Object> row = m.findMap("V1");
            Map<String, Object> byName = new java.util.TreeMap<>(String.CASE_INSENSITIVE_ORDER);
            byName.putAll(row);   // 别名大小写随数据库
            assertEquals("{\"name\":\"机构信息\"}", byName.get("orgInfo"), "Map 结果解密");
            assertEquals("A", byName.get("orgCode"));
            assertEquals("人员", m.findField(ANNUAL, "STAFF_INPUT", "V1"), "${filedName} 动态列解密");
            assertEquals(List.of("{\"name\":\"机构信息\"}", "人员"), m.findUnion("V1"), "UNION + 别名解密");

            // INSERT ... SELECT 复制密文，参数只是版本号
            m.saveSnapshot("A", "V1", "V2");
            assertEquals("V2", jdbc.queryForObject("SELECT REPORT_VERSION FROM " + ANNUAL + " WHERE REPORT_VERSION = 'V2'", String.class));
            assertEquals(raw("ORG_INFO", "V1"), raw("ORG_INFO", "V2"), "快照原样复制密文，不重复加密");
            assertEquals("人员", m.findField(ANNUAL, "STAFF_INPUT", "V2"));

            // ${tableName} + 别名 UPDATE
            m.update(ANNUAL, "PASS", "新信息", "V2");
            assertEquals("PASS", raw("AUDIT_STATUS", "V2"));
            assertTrue(crypto.isCiphertext(raw("ORG_INFO", "V2")));
            assertEquals("新信息", m.findField(ANNUAL, "ORG_INFO", "V2"));

            // 多行插入指标明细
            m.saveBatch(List.of(Map.of("code", "1", "value", "主机房", "remark", "备注一"),
                Map.of("code", "2", "value", "100", "remark", "")));
            List<String> rawValues = jdbc.queryForList("SELECT INDICATOR_VALUE FROM TSGZ_INDICATOR_DATA ORDER BY INDICATOR_CODE", String.class);
            assertTrue(rawValues.stream().allMatch(crypto::isCiphertext), "多行插入每行都加密");
            assertEquals("", jdbc.queryForObject("SELECT REMARK FROM TSGZ_INDICATOR_DATA WHERE INDICATOR_CODE = '2'", String.class),
                "空字符串不加密");
            assertEquals(List.of("主机房", "100"), m.findValues());

            // 不在清单里的表不受影响
            jdbc.update("INSERT INTO PLAIN_TABLE VALUES ('明文')");
            assertEquals("明文", m.findPlain());
        }
    }

    @Test
    void valueWrittenAsExpressionIsReportedAndLeftPlain() {
        StorageCrypto crypto = new StorageCrypto(true, "v1", Map.of("v1", KEY));
        try (SqlSession session = factory(crypto).openSession(true)) {
            FillMapper m = session.getMapper(FillMapper.class);
            m.saveAnnual("A", "V1", "x", "y");
            m.unsupported("其他", "V1");
            assertEquals("其他!", raw("OTHER", "V1"), "表达式里的参数无法加密，按明文写入并记错误日志");
        }
    }

    @Test
    void disabledWritesPlainButStillReadsExistingCiphertext() {
        StorageCrypto on = new StorageCrypto(true, "v1", Map.of("v1", KEY));
        try (SqlSession session = factory(on).openSession(true)) {
            session.getMapper(FillMapper.class).saveAnnual("A", "V1", "旧密文", null);
        }
        StorageCrypto off = new StorageCrypto(false, "v1", Map.of("v1", KEY));
        try (SqlSession session = factory(off).openSession(true)) {
            FillMapper m = session.getMapper(FillMapper.class);
            m.saveAnnual("B", "V2", "新明文", null);
            assertEquals("新明文", raw("ORG_INFO", "V2"), "开关关闭不加密");
            assertNull(raw("STAFF_INPUT", "V2"));
            assertEquals("旧密文", m.findField(ANNUAL, "ORG_INFO", "V1"), "已加密的数据照样能读");
            assertEquals("新明文", m.findField(ANNUAL, "ORG_INFO", "V2"));
        }
    }

    @Test
    void noKeysMeansInterceptorNotRegistered() {
        Configuration configuration = new Configuration();
        new StorageCryptoConfiguration().storageCryptoMybatisCustomizer(new StorageCrypto(false, "v1", Map.of()))
            .customize(configuration);
        assertTrue(configuration.getInterceptors().isEmpty(), "开发环境不配密钥，不注册拦截器");
        try (SqlSession session = factory(new StorageCrypto(false, "v1", Map.of())).openSession(true)) {
            session.getMapper(FillMapper.class).saveAnnual("A", "V1", "明文", null);
        }
        assertEquals("明文", raw("ORG_INFO", "V1"));
    }

    @Test
    void parserMapsPlaceholdersToEncryptedColumns() {
        var r = StorageCryptoSqlParser.parse("INSERT INTO `koca`.`TSGZ_ANNUAL_INDICATOR_REPORT_RECORD` (ORG_CODE, ORG_INFO, AUDIT_STATUS, OTHER) "
            + "VALUES (?, ?, 'a,b(?)', ?), (?, ?, ?, NULL)");
        assertEquals(List.of(2, 3, 5), List.copyOf(r.encryptedParams()));
        assertTrue(r.unsupported().isEmpty());

        r = StorageCryptoSqlParser.parse("UPDATE TSGZ_REALTIME_INDICATOR_REPORT_RECORD t SET t.AUDIT_STATUS = ?, IT_EXECUTIVE = ?, "
            + "UPDATED_AT = NOW() WHERE t.ORG_CODE = ? AND t.IT_EXECUTIVE IS NOT NULL");
        assertEquals(List.of(2), List.copyOf(r.encryptedParams()));

        r = StorageCryptoSqlParser.parse("INSERT INTO TSGZ_INDICATOR_DATA (INDICATOR_CODE, INDICATOR_VALUE) VALUES (?, ?) "
            + "ON DUPLICATE KEY UPDATE INDICATOR_VALUE = ?, REMARK = CONCAT(?, 'x')");
        assertEquals(List.of(2, 3), List.copyOf(r.encryptedParams()));
        assertEquals(1, r.unsupported().size());

        assertTrue(StorageCryptoSqlParser.parse("UPDATE TSGZ_NOTICE_INFO SET TITLE = ? WHERE NOTICE_ID = ?").isEmpty());
        assertTrue(StorageCryptoSqlParser.parse("DELETE FROM TSGZ_ANNUAL_INDICATOR_REPORT_RECORD WHERE ID IN (?, ?)").isEmpty());
        assertFalse(StorageCryptoSqlParser.parse("INSERT INTO TSGZ_ANNUAL_INDICATOR_REPORT_RECORD (ORG_INFO) VALUES (?, ?)").isEmpty(),
            "值和列对不上时报告");
    }
}
