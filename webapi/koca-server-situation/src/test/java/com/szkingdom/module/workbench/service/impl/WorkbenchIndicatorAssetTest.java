package com.szkingdom.module.workbench.service.impl;

import com.szkingdom.common.crypto.StorageCrypto;
import com.szkingdom.common.crypto.StorageCryptoInterceptor;
import com.szkingdom.module.workbench.dao.WorkbenchDao;
import com.szkingdom.module.workbench.dao.WorkbenchDao.IndicatorValueRow;
import com.szkingdom.module.workbench.vo.response.WorkbenchTechnologyAssetSummaryVo;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.datasource.unpooled.UnpooledDataSource;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 工作台“科技资产底数”卡片：证联网（明文）和互联网（密文，经加密拦截器解密）得到同样的结果。
 * 默认 H2 的 MySQL 模式，可用 -Dsync.it.mysql=jdbc:mysql://localhost:3306/ 换成真实 MySQL 8。
 */
class WorkbenchIndicatorAssetTest {

    private static final String KEY = "0123456789abcdef0123456789abcdef";

    @Test
    void sameResultOnPlainAndEncryptedIndicatorData() throws Exception {
        for (boolean internet : List.of(false, true)) {
            StorageCrypto crypto = internet
                ? new StorageCrypto(true, "v1", Map.of("v1", KEY)) : new StorageCrypto(false, "v1", Map.of());
            DataSource ds = dataSource();
            Configuration config = new Configuration(new Environment("test", new JdbcTransactionFactory(), ds));
            if (internet) {
                config.addInterceptor(new StorageCryptoInterceptor(() -> crypto));
            }
            String resource = "mybatis/workbench/WorkbenchDao.xml";
            try (InputStream in = Resources.getResourceAsStream(resource)) {
                new XMLMapperBuilder(in, config, resource, config.getSqlFragments()).parse();
            }
            try (SqlSession session = new SqlSessionFactoryBuilder().build(config).openSession(true)) {
                prepare(session.getConnection(), crypto);
                WorkbenchDao dao = session.getMapper(WorkbenchDao.class);
                String label = internet ? "互联网" : "证联网";

                WorkbenchIndicatorSums all = WorkbenchIndicatorSums.of(dao.selectIndicatorAssetValues(null));
                // A：人员取最新版本 V2 的 12.5（四舍五入为 13），投入 100.005（两位小数 100.01）；B：人员 7、投入 " 20 "；
                // 2025 年的旧年报不计；C 的值不是数字，不计
                assertEquals(20L, all.itPersonnelCount(), label);
                assertEquals(new BigDecimal("120.01"), all.annualItInvestmentAmount(), label);

                WorkbenchTechnologyAssetSummaryVo counts = dao.selectIndicatorAssetSummary(null);
                assertEquals(3L, counts.getImportantSystemCount(), label + "：A 两个系统、B 一个系统");
                assertEquals(1L, counts.getDataCenterCount(), label);
                assertEquals(0L, counts.getAiModelCount(), label);

                WorkbenchIndicatorSums shanghai = WorkbenchIndicatorSums.of(dao.selectIndicatorAssetValues("上海"));
                assertEquals(13L, shanghai.itPersonnelCount(), label + "：按辖区");
                assertEquals(new BigDecimal("100.01"), shanghai.annualItInvestmentAmount(), label);
                assertEquals(2L, dao.selectIndicatorAssetSummary("上海").getImportantSystemCount(), label);

                List<IndicatorValueRow> rows = dao.selectIndicatorAssetValues("北京");
                assertEquals(2, rows.size(), label);
                rows.forEach(r -> assertEquals(false, crypto.isCiphertext(r.getIndicatorValue()), "查出来已经是明文"));
            }
        }
    }

    @Test
    void emptyTableGivesZero() {
        WorkbenchIndicatorSums sums = WorkbenchIndicatorSums.of(List.of());
        assertEquals(0L, sums.itPersonnelCount());
        assertEquals(new BigDecimal("0.00"), sums.annualItInvestmentAmount());
        assertEquals(0L, WorkbenchIndicatorSums.of(null).itPersonnelCount());
    }

    private static void prepare(Connection conn, StorageCrypto crypto) throws Exception {
        try (Statement st = conn.createStatement()) {
            st.execute("CREATE TABLE koca_org_info_base (org_code VARCHAR(32), csrc_region_name VARCHAR(50))");
            st.execute("INSERT INTO koca_org_info_base VALUES ('A', '上海'), ('B', '北京')");
            st.execute("CREATE TABLE TSGZ_INDICATOR_DATA (ID BIGINT AUTO_INCREMENT PRIMARY KEY, ORG_CODE VARCHAR(32), "
                + "REPORT_YEAR VARCHAR(16), REPORT_PERIOD VARCHAR(16), PARENT_ID VARCHAR(32), INDICATOR_CODE VARCHAR(32), "
                + "INDICATOR_VALUE VARCHAR(2200), REMARK VARCHAR(1100), REPORT_VERSION VARCHAR(32), CREATED_AT DATETIME, UPDATED_AT DATETIME)");
        }
        Object[][] rows = {
            // 机构, 年度, 版本, 父 ID, 指标, 值
            {"A", "2025", "V0", null, "1020102", "999"},
            {"A", "2026", "V1", null, "1020102", "11"},
            {"A", "2026", "V2", null, "1020102", "12.5"},
            {"A", "2026", "V2", null, "1030101", "100.005"},
            {"A", "2026", "V2", "901", "1060101", "系统一"},
            {"A", "2026", "V2", "902", "1060101", "系统二"},
            {"A", "2026", "V2", "903", "1120101", "主机房"},
            {"B", "2026", "V3", null, "1020102", "7"},
            {"B", "2026", "V3", null, "1030101", " 20 "},
            {"B", "2026", "V3", "909", "1060101", "系统九"},
            {"C", "2026", "V4", null, "1020102", "不计"},
        };
        try (PreparedStatement ps = conn.prepareStatement("INSERT INTO TSGZ_INDICATOR_DATA (ORG_CODE, REPORT_YEAR, "
            + "REPORT_PERIOD, REPORT_VERSION, PARENT_ID, INDICATOR_CODE, INDICATOR_VALUE) VALUES (?, ?, '年报', ?, ?, ?, ?)")) {
            for (Object[] r : rows) {
                ps.setString(1, (String) r[0]);
                ps.setString(2, (String) r[1]);
                ps.setString(3, (String) r[2]);
                ps.setString(4, (String) r[3]);
                ps.setString(5, (String) r[4]);
                ps.setString(6, crypto.encrypt((String) r[5]));
                ps.executeUpdate();
            }
        }
    }

    private static DataSource dataSource() {
        String mysql = System.getProperty("sync.it.mysql");
        String db = "workbench_" + UUID.randomUUID().toString().substring(0, 8);
        if (mysql == null || mysql.isBlank()) {
            return new UnpooledDataSource("org.h2.Driver", "jdbc:h2:mem:" + db + ";MODE=MySQL;DB_CLOSE_DELAY=-1", "sa", "");
        }
        String user = System.getProperty("sync.it.user", "sync");
        String password = System.getProperty("sync.it.password", "sync");
        String options = "?useUnicode=true&characterEncoding=utf8&allowPublicKeyRetrieval=true&useSSL=false";
        try (Connection c = new UnpooledDataSource("com.mysql.cj.jdbc.Driver", mysql + options, user, password).getConnection();
             Statement st = c.createStatement()) {
            st.execute("CREATE DATABASE " + db + " DEFAULT CHARSET utf8mb4");
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
        return new UnpooledDataSource("com.mysql.cj.jdbc.Driver", mysql + db + options, user, password);
    }
}
