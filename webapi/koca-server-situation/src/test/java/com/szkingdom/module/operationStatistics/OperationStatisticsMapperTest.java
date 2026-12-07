package com.szkingdom.module.operationStatistics;

import com.szkingdom.module.operationStatistics.dao.OperationStatisticsDao;
import com.szkingdom.module.operationStatistics.model.StatisticsPeriod;
import com.szkingdom.module.operationStatistics.model.StatisticsScope;
import com.szkingdom.module.operationStatistics.service.VisitDurationAccumulator;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.datasource.unpooled.UnpooledDataSource;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.*;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.junit.jupiter.api.*;
import java.math.BigDecimal;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

/** 真实MyBatis映射与H2执行，覆盖多用户绑定、时间边界、辖区和跨月会话。 */
class OperationStatisticsMapperTest {
    private SqlSession session;
    private OperationStatisticsDao dao;
    private final StatisticsPeriod november = StatisticsPeriod.of("2026-11", "2026-11");
    private final StatisticsScope all = new StatisticsScope(false, null, null);
    private final StatisticsScope institution = new StatisticsScope(false, "A", null);
    private int serial;

    @BeforeEach
    void setUp() throws Exception {
        var source = new UnpooledDataSource("org.h2.Driver", "jdbc:h2:mem:usage_" + UUID.randomUUID()
            + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE", "sa", "");
        var configuration = new Configuration(new Environment("test", new JdbcTransactionFactory(), source));
        String resource = "mybatis/operationStatistics/OperationStatisticsDao.xml";
        try (var input = Resources.getResourceAsStream(resource)) {
            new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
        }
        session = new SqlSessionFactoryBuilder().build(configuration).openSession(true);
        dao = session.getMapper(OperationStatisticsDao.class);
        execute("create table koca_org_info_base (org_code varchar(32), csrc_region_name varchar(100))");
        execute("create table koca_user_org_info (user_no varchar(32), org_code varchar(32))");
        execute("create table koca_user_info_base (user_no varchar(32), create_date varchar(32), user_status varchar(8))");
        execute("create table koca_biz_log (log_serial_no varchar(32), api_code varchar(100), "
            + "operate_user_code varchar(32), operate_date timestamp, operate_result varchar(1))");
        execute("create table koca_file_download_info (operator varchar(32), operate_time varchar(32))");
        execute("create table TSGZ_WARN_NOTICE (notice_id varchar(32), notice_type varchar(32), "
            + "publish_time timestamp, notice_status varchar(32))");
        execute("create table TSGZ_WARN_RECEIPT (notice_id varchar(32), org_code varchar(32))");
        execute("insert into koca_org_info_base values ('A','上海证监局'),('B','北京证监局'),('C','上海证监局')");
        execute("insert into koca_user_org_info values ('a1','A'),('a2','A'),('a1','A'),('b1','B'),('c1','C')");
        execute("insert into koca_user_info_base values ('a1','20251001','1'),('a2','20261101','2'),"
            + "('b1','20261112','0'),('c1','2026-11-30','0'),('admin','20261101','0')");
    }

    @AfterEach
    void close() {
        if (session != null) session.close();
    }

    @Test
    void auditCountsIncludeFailuresAndAllInstitutionUsersWithoutDuplicateBindingInflation() throws Exception {
        audit("a1", "/auth/login", "2026-11-01 00:00:00", "0");
        audit("a1", "/some/operation", "2026-11-05 12:00:00", "1");
        audit("a2", "/auth/login", "2026-11-30 23:59:59.999", "1");
        audit("a2", "/auth/login", "2026-12-01 00:00:00", "1");
        audit("b1", "/auth/login", "2026-11-11 00:00:00", "1");
        audit("c1", "/operation", "2026-11-11 00:00:00", "0");
        audit("admin", "/auth/login", "2026-11-11 00:00:00", "1");
        audit(null, "/auth/login", "2026-11-11 00:00:00", "0");
        var row = dao.selectAuditCounts(institution, november);
        assertEquals(2, row.getLoginCount());
        assertEquals(2, row.getVisitorCount());
        row = dao.selectAuditCounts(all, november);
        assertEquals(3, row.getLoginCount());
        assertEquals(4, row.getVisitorCount());
        row = dao.selectAuditCounts(new StatisticsScope(false, null, "上海证监局"), november);
        assertEquals(2, row.getLoginCount());
        assertEquals(3, row.getVisitorCount());
    }

    @Test
    void accountCountsIncludeDisabledUsersAndUseCurrentBindingsAndBothDateFormats() throws Exception {
        var row = dao.selectAccountCounts(institution, november);
        assertEquals(2, row.getAccountCount());
        assertEquals(1, row.getNewAccountCount());
        row = dao.selectAccountCounts(all, november);
        assertEquals(4, row.getAccountCount());
        assertEquals(3, row.getNewAccountCount());
        execute("insert into koca_user_org_info values ('c1','B')");
        assertEquals(4, dao.selectAccountCounts(all, november).getAccountCount());
        assertEquals(2, dao.selectAccountCounts(new StatisticsScope(false, null, "北京证监局"), november)
            .getAccountCount());
        assertEquals(2, dao.selectAccountCounts(institution, StatisticsPeriod.of("2027-01", "2027-01"))
            .getAccountCount());
        assertEquals(0, dao.selectAccountCounts(institution, StatisticsPeriod.of("2027-01", "2027-01"))
            .getNewAccountCount());
    }

    @Test
    void downloadsCountRepeatedRecordsAndNormalizeFrameworkAndIsoTimes() throws Exception {
        execute("insert into koca_file_download_info values ('a1','20261101 000000'),('a1','20261101 000000'),"
            + "('a2','2026-11-30 23:59:59'),('b1','20261102 090000'),('a1','20261201 000000'),"
            + "('a1','20261031 235959'),('admin','20261102 090000')");
        assertEquals(3, dao.selectFileCount(institution, november));
        assertEquals(4, dao.selectFileCount(all, november));
        assertEquals(3, dao.selectFileCount(new StatisticsScope(false, null, "上海证监局"), november));
    }

    @Test
    void receivedNoticesAreDeduplicatedAcrossInstitutionsAndIncludeCompletedTasks() throws Exception {
        execute("insert into TSGZ_WARN_NOTICE values ('N1','NETWORK_RISK','2026-11-01 00:00:00','PUBLISHED'),"
            + "('N2','NETWORK_RISK','2026-11-05 00:00:00','COMPLETED'),"
            + "('N3','OTHER','2026-11-06 00:00:00','PUBLISHED'),"
            + "('N4','OTHER','2026-12-01 00:00:00','PUBLISHED'),"
            + "('N5','OTHER','2026-11-06 00:00:00','DRAFT'),"
            + "('N6','OTHER','2026-11-06 00:00:00','PUBLISHED')");
        execute("insert into TSGZ_WARN_RECEIPT values ('N1','A'),('N1','A'),('N1','B'),('N1','C'),"
            + "('N2','A'),('N3','B'),('N4','A'),('N5','A')");
        var rows = dao.selectNoticeCounts(institution, november);
        assertEquals(1, rows.size());
        assertEquals(2, rows.get(0).getCount());
        assertEquals("NETWORK_RISK", rows.get(0).getNoticeType());
        assertEquals(3, dao.selectNoticeCounts(all, november).stream().mapToLong(r -> r.getCount()).sum());
        assertEquals(2, dao.selectNoticeCounts(new StatisticsScope(false, null, "上海证监局"), november)
            .stream().mapToLong(r -> r.getCount()).sum());
    }

    @Test
    void durationPairsNearestUnmatchedLoginAndCountsFullCrossMonthSessionAtLogout() throws Exception {
        // 期前已退出的会话不能被期内无配对登出复用。
        audit("a1", "/auth/login", "2026-10-01 10:00:00", "1");
        audit("a1", "/auth/logout", "2026-10-01 10:10:00", "1");
        audit("a1", "/auth/logout", "2026-11-02 00:00:00", "1");
        audit("a1", "/auth/login", "2026-10-31 23:50:00", "1");
        audit("a1", "/auth/logout", "2026-11-01 00:20:00", "1");
        audit("a1", "/auth/login", "2026-11-03 10:00:00", "1");
        audit("a1", "/auth/login", "2026-11-03 10:10:00", "1");
        audit("a1", "/auth/logout", "2026-11-03 10:30:00", "1");
        audit("a1", "/auth/logout", "2026-11-03 10:40:00", "1");
        audit("a1", "/auth/login", "2026-11-04 10:00:00", "0");
        audit("a1", "/auth/logout", "2026-11-04 10:10:00", "1");
        audit("a2", "/auth/login", "2026-11-05 10:00:00", "1");
        audit("a2", "/auth/logout", "2026-11-05 10:10:00", "0");
        audit("a2", "/auth/logout", "2026-11-05 10:20:00", "1");
        audit("a2", "/auth/login", "2026-11-30 23:50:00", "1");
        audit("a2", "/auth/logout", "2026-12-01 00:20:00", "1");
        audit("b1", "/auth/login", "2026-11-05 10:00:00", "1");
        audit("b1", "/auth/logout", "2026-11-05 11:00:00", "1");
        VisitDurationAccumulator accumulator = new VisitDurationAccumulator(november);
        dao.scanSuccessfulAuthEvents(institution, november, c -> accumulator.accept(c.getResultObject()));
        assertEquals(new BigDecimal("27.50"), accumulator.averageMinutes());
        var decemberAccumulator = new VisitDurationAccumulator(StatisticsPeriod.of("2026-12", "2026-12"));
        dao.scanSuccessfulAuthEvents(institution, StatisticsPeriod.of("2026-12", "2026-12"),
            c -> decemberAccumulator.accept(c.getResultObject()));
        assertEquals(new BigDecimal("30.00"), decemberAccumulator.averageMinutes());
    }

    @Test
    void nonexistentAndEmptyScopesNeverFallBackToAll() {
        for (var scope : new StatisticsScope[]{new StatisticsScope(false, "MISSING", null),
            new StatisticsScope(true, null, null)}) {
            assertEquals(0, dao.selectAccountCounts(scope, november).getAccountCount());
            assertEquals(0, dao.selectAuditCounts(scope, november).getVisitorCount());
            assertEquals(0, dao.selectFileCount(scope, november));
            assertTrue(dao.selectNoticeCounts(scope, november).isEmpty());
        }
    }

    private void audit(String user, String path, String time, String result) throws Exception {
        try (var statement = session.getConnection().prepareStatement("insert into koca_biz_log values (?,?,?,?,?)")) {
            statement.setString(1, String.format("%06d", ++serial));
            statement.setString(2, path);
            statement.setString(3, user);
            statement.setTimestamp(4, java.sql.Timestamp.valueOf(time));
            statement.setString(5, result);
            statement.executeUpdate();
        }
    }

    private void execute(String sql) throws Exception {
        try (var statement = session.getConnection().createStatement()) {
            statement.execute(sql);
        }
    }
}
