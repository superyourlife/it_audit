package com.szkingdom.module.workbench;

import com.szkingdom.koca.auth.bean.AuthRole;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.context.AuthContextHolder;
import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.module.operationStatistics.dao.OperationStatisticsDao;
import com.szkingdom.module.workbench.dao.WorkbenchOverviewDao;
import com.szkingdom.module.workbench.service.WorkbenchOverviewService;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.datasource.unpooled.UnpooledDataSource;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.*;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.junit.jupiter.api.*;
import org.mockito.MockedStatic;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** 实际Mapper和Service联跑：全系统范围、转发机构、去重人数与跨期会话。 */
class WorkbenchOverviewTest {
    private SqlSession session;
    private WorkbenchOverviewService service;
    private MockedStatic<AuthContextHolder> auth;
    private int serial;

    @BeforeEach
    void setUp() throws Exception {
        var source = new UnpooledDataSource("org.h2.Driver", "jdbc:h2:mem:overview_" + UUID.randomUUID()
            + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE", "sa", "");
        var config = new Configuration(new Environment("test", new JdbcTransactionFactory(), source));
        for (String resource : List.of("mybatis/operationStatistics/OperationStatisticsDao.xml",
            "mybatis/workbench/WorkbenchOverviewDao.xml")) {
            try (var input = Resources.getResourceAsStream(resource)) {
                new XMLMapperBuilder(input, config, resource, config.getSqlFragments()).parse();
            }
        }
        session = new SqlSessionFactoryBuilder().build(config).openSession(true);
        service = new WorkbenchOverviewService(session.getMapper(WorkbenchOverviewDao.class),
            session.getMapper(OperationStatisticsDao.class),
            Clock.fixed(Instant.parse("2026-11-19T04:00:00Z"), ZoneId.of("Asia/Shanghai")));
        execute("create table koca_org_info_base (org_code varchar(32), csrc_region_name varchar(50))");
        execute("create table koca_user_org_info (user_no varchar(32), org_code varchar(32))");
        execute("create table koca_biz_log (log_serial_no varchar(32), api_code varchar(100),"
            + "operate_user_code varchar(32), operate_date timestamp, operate_result varchar(1))");
        execute("create table TSGZ_WARN_NOTICE (notice_id varchar(32), title varchar(200), notice_type varchar(32),"
            + "notice_status varchar(32), deadline_time timestamp, publish_time timestamp, updated_at timestamp, created_at timestamp,"
            + "feedback_required varchar(16) default 'REQUIRED', long_term_flag varchar(1) default '0')");
        execute("create table TSGZ_WARN_RECEIPT (notice_id varchar(32), org_code varchar(32), read_time timestamp,"
            + "feedback_status varchar(32), submit_time timestamp)");
        execute("create table TSGZ_NOTICE_INFO (notice_id varchar(32), title varchar(200), start_time timestamp,"
            + "deadline_time timestamp, notice_status varchar(32), notice_type varchar(32), created_at timestamp)");
        execute("insert into koca_org_info_base values ('A','上海证监局'),('B','北京证监局')");
        execute("insert into koca_user_org_info values ('a1','A'),('a1','A'),('a2','A'),('b1','B')");
        var principal = mock(TrustedPrincipal.class);
        var role = mock(AuthRole.class);
        when(role.getRoleName()).thenReturn("中证技术");
        when(principal.getAuthRoles()).thenReturn(Set.of(role));
        auth = mockStatic(AuthContextHolder.class);
        auth.when(AuthContextHolder::getPrincipal).thenReturn(principal);
    }

    @AfterEach
    void close() {
        if (auth != null) auth.close();
        if (session != null) session.close();
    }

    @Test
    void categoriesCountNoticesOnceAndProgressIncludesForwardedOrganizationsButOnlySubmittedFeedback() throws Exception {
        for (int i = 1; i <= 6; i++) {
            String status = switch (i) { case 1 -> "PENDING_AUDIT"; case 2 -> "AUDIT_REJECTED";
                case 3 -> "COMPLETED"; default -> "PUBLISHED"; };
            execute("insert into TSGZ_WARN_NOTICE(notice_id,title,notice_type,notice_status,deadline_time,publish_time,updated_at,created_at) values ('N" + i + "','标题" + i + "','"
                + (i == 6 ? "OTHER" : "NETWORK_RISK") + "','" + status
                + "','2026-11-02 00:00:00',null,'2026-11-0" + i + " 10:00:00','2026-11-01 00:00:00')");
        }
        execute("insert into TSGZ_WARN_RECEIPT values ('N6','A',now(),'DONE',now()),"
            + "('N6','B',now(),'REVIEW',now()),('N6','B',now(),'REVIEW',now()),"
            + "('N6','C',null,'PENDING',null),('N6','D',now(),'PENDING',null)");
        var result = service.warnings();
        assertEquals(9, result.getCategories().size());
        assertTrue(result.getCategories().stream().allMatch(c -> c.getTotal() == 3));
        assertEquals(2, result.getCategories().stream().filter(c -> "NETWORK_RISK".equals(c.getNoticeType()))
            .findFirst().orElseThrow().getCount());
        assertEquals(4, result.getNotices().size());
        var latest = result.getNotices().get(0);
        assertEquals("N6", latest.getNoticeId());
        assertEquals(4, latest.getTargetOrgCount());
        assertEquals(3, latest.getReadCount());
        assertEquals(2, latest.getFeedbackCount());
        assertEquals(2, latest.getOverdueCount());
        // 分类统计不依赖回执展开；同通知重复/转发回执不增加通知数量。
        assertEquals(1, result.getCategories().stream().filter(c -> "OTHER".equals(c.getNoticeType()))
            .findFirst().orElseThrow().getCount());
    }

    @Test
    void pendingRejectedAndDataQualityAreExcludedFromCards() throws Exception {
        execute("insert into TSGZ_WARN_NOTICE(notice_id,title,notice_type,notice_status,deadline_time,publish_time,updated_at,created_at) values ('N1','待审核','MINISTRY_NOTICE','PENDING_AUDIT',null,null,null,now()),"
            + "('N2','被驳回','MINISTRY_NOTICE','AUDIT_REJECTED',null,null,null,now()),"
            + "('N3','数据质量','DATA_QUALITY','PUBLISHED',null,null,null,now())");
        var result = service.warnings();
        assertEquals(3, result.getNotices().size());
        assertEquals(0, result.getCategories().stream().filter(c -> "MINISTRY_NOTICE".equals(c.getNoticeType()))
            .findFirst().orElseThrow().getCount());
        assertTrue(result.getCategories().stream().allMatch(c -> c.getTotal() == 0));
        assertEquals(List.of("PUBLISHED"), result.getCategoryStatuses());

        var role = AuthContextHolder.getPrincipal().getAuthRoles().iterator().next();
        when(role.getRoleName()).thenReturn("科技司");
        execute("insert into TSGZ_WARN_NOTICE(notice_id,title,notice_type,notice_status,deadline_time,publish_time,updated_at,created_at) values ('N4','已发布','MINISTRY_NOTICE','PUBLISHED',null,null,null,now()),"
            + "('N5','已完成','MINISTRY_NOTICE','COMPLETED',null,null,null,now()),"
            + "('N6','数据质量待审核','DATA_QUALITY','PENDING_AUDIT',null,null,null,now())");
        var tech = service.warnings();
        assertEquals(List.of("PUBLISHED", "PENDING_AUDIT"), tech.getCategoryStatuses());
        assertEquals(2, tech.getCategories().stream().filter(c -> "MINISTRY_NOTICE".equals(c.getNoticeType()))
            .findFirst().orElseThrow().getCount());
        assertTrue(tech.getCategories().stream().allMatch(c -> c.getTotal() == 2));
    }

    @Test
    void fillUsesActualTaskDatesAndCreationOrderWithSixRowLimit() throws Exception {
        for (int i = 1; i <= 8; i++) {
            execute("insert into TSGZ_NOTICE_INFO values ('F" + i + "','填报" + i
                + "','2026-11-01 09:00:00','2026-12-01 18:00:00','"
                + (i == 8 ? "YFB" : i == 7 ? "YJZ" : "YXF") + "','BS_NOTICE','2026-11-0" + i + " 12:00:00')");
        }
        execute("insert into TSGZ_NOTICE_INFO values ('OTHER','非填报通知',null,null,'YXF','OTHER',now())");
        var rows = service.fillNotices();
        assertEquals(6, rows.size());
        assertEquals("F8", rows.get(0).getNoticeId());
        assertEquals("YFB", rows.get(0).getNoticeStatus());
        assertEquals(LocalDateTime.parse("2026-11-01T09:00:00"), rows.get(0).getStartTime());
        assertEquals("F3", rows.get(5).getNoticeId());
    }

    @Test
    void analyticsCountsAllBoundUsersAndFailuresButAveragesOnlySuccessfulPairedSessions() throws Exception {
        audit("a1", "/auth/login", "2026-09-20 23:30:00", "1");
        audit("a1", "/auth/logout", "2026-09-21 00:30:00", "1");
        audit("a1", "/auth/login", "2026-10-20 23:50:00", "1");
        audit("a1", "/auth/logout", "2026-10-21 00:10:00", "1");
        audit("a1", "/auth/login", "2026-11-19 09:00:00", "1");
        audit("a1", "/auth/logout", "2026-11-19 09:01:00", "1");
        audit("a1", "/auth/login", "2026-11-19 09:02:00", "1");
        audit("a1", "/auth/logout", "2026-11-19 09:05:00", "1");
        audit("a2", "/auth/login", "2026-11-19 09:00:00", "0");
        audit("a2", "/auth/logout", "2026-11-19 09:01:00", "1");
        audit("b1", "/auth/login", "2026-11-18 10:00:00", "1");
        audit("b1", "/auth/logout", "2026-11-18 10:10:00", "1");
        audit("admin", "/auth/login", "2026-11-18 10:00:00", "1");
        audit("a1", "/auth/login", "2026-11-19 12:00:00", "1");
        var result = service.analytics();
        assertEquals(LocalDate.parse("2026-10-21"), result.getStartDate());
        assertEquals(LocalDateTime.parse("2026-11-19T12:00:00"), result.getGeneratedAt());
        assertEquals(30, result.getDaily().size());
        assertEquals(4, result.getCurrent().getLoginCount());
        assertEquals(3, result.getCurrent().getVisitorCount());
        assertEquals(4, result.getDaily().stream().mapToLong(day -> day.getVisitorCount()).sum());
        assertEquals(new BigDecimal("8.50"), result.getCurrent().getAverageVisitMinutes());
        assertEquals(new BigDecimal("0.13"), result.getCurrent().getVisitFrequency());
        assertEquals(new BigDecimal("60.00"), result.getPrevious().getAverageVisitMinutes());
        assertEquals(1, result.getPrevious().getLoginCount());
        assertEquals(3, result.getToday().getLoginCount());
        assertEquals(2, result.getToday().getVisitorCount());
        assertEquals(new BigDecimal("2.00"), result.getToday().getAverageVisitMinutes());
        assertEquals(new BigDecimal("3.00"), result.getToday().getVisitFrequency());
        assertEquals(new BigDecimal("20.00"), result.getDaily().get(0).getAverageVisitMinutes());
    }

    @Test
    void noDataProducesZeroMetricsAndThirtyZeroDays() {
        var analytics = service.analytics();
        assertEquals(0, analytics.getCurrent().getLoginCount());
        assertEquals(new BigDecimal("0.00"), analytics.getToday().getAverageVisitMinutes());
        assertEquals(30, analytics.getDaily().size());
        assertTrue(analytics.getDaily().stream().allMatch(day -> day.getLoginCount() == 0));
        assertTrue(service.fillNotices().isEmpty());
    }

    @Test
    void unsupportedRolesAndMissingPrincipalCannotUseNationalWorkbenchEndpoints() {
        auth.when(AuthContextHolder::getPrincipal).thenReturn(null);
        assertThrows(BizException.class, service::warnings);
        assertThrows(BizException.class, service::fillNotices);
        assertThrows(BizException.class, service::analytics);
    }

    private void execute(String sql) throws Exception {
        try (var statement = session.getConnection().createStatement()) { statement.execute(sql); }
    }

    private void audit(String user, String api, String date, String result) throws Exception {
        try (var statement = session.getConnection().prepareStatement("insert into koca_biz_log values (?,?,?,?,?)")) {
            statement.setString(1, String.format("%06d", ++serial));
            statement.setString(2, api);
            statement.setString(3, user);
            statement.setTimestamp(4, java.sql.Timestamp.valueOf(date));
            statement.setString(5, result);
            statement.executeUpdate();
        }
    }
}
