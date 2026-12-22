package com.szkingdom.module.workNotice.dao;

import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.datasource.unpooled.UnpooledDataSource;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class WorkNoticeYearMapperTest {
    private SqlSession session;
    private WorkNoticeDao dao;

    @BeforeEach
    void setUp() throws Exception {
        var source = new UnpooledDataSource("org.h2.Driver", "jdbc:h2:mem:notice_" + UUID.randomUUID()
                + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE", "sa", "");
        var configuration = new Configuration(new Environment("test", new JdbcTransactionFactory(), source));
        String resource = "mybatis/WorkNoticeDao.xml";
        try (var stream = Resources.getResourceAsStream(resource)) {
            new XMLMapperBuilder(stream, configuration, resource, configuration.getSqlFragments()).parse();
        }
        session = new SqlSessionFactoryBuilder().build(configuration).openSession(true);
        dao = session.getMapper(WorkNoticeDao.class);
        sql("CREATE TABLE TSGZ_NOTICE_INFO (notice_id VARCHAR(32), report_year VARCHAR(4), "
                + "selected_form VARCHAR(200), notice_status VARCHAR(16), notice_type VARCHAR(16))");
        sql("CREATE TABLE TSGZ_NOTICE_ORG_INFO (notice_id VARCHAR(32), audit_status VARCHAR(16), org_code VARCHAR(32))");
        sql("INSERT INTO TSGZ_NOTICE_INFO VALUES ('N1', '2026', '1030000', 'YXF', 'BS_NOTICE')");
        sql("INSERT INTO TSGZ_NOTICE_ORG_INFO VALUES ('N1', 'WAIT', 'ORG1')");
    }

    @AfterEach
    void close() {
        if (session != null) session.close();
    }

    @Test
    void pendingNoticeOccupiesOnlyItsOwnYearAndCanExcludeItself() {
        assertEquals("1030000", dao.selectNoticeInfoByForm("2026", null, java.util.List.of("ORG1")).get(0).getSelectedForm());
        assertTrue(dao.selectNoticeInfoByForm("2025", null, java.util.List.of("ORG1")).isEmpty());
        assertTrue(dao.selectNoticeInfoByForm("2026", "N1", java.util.List.of("ORG1")).isEmpty());
    }

    @Test
    void passedAndSealedOrganizationsDoNotOccupyForms() {
        sql("UPDATE TSGZ_NOTICE_ORG_INFO SET audit_status = 'PASS'");
        assertTrue(dao.selectNoticeInfoByForm("2026", null, java.util.List.of("ORG1")).isEmpty());
        sql("INSERT INTO TSGZ_NOTICE_ORG_INFO VALUES ('N1', 'REJECT', 'ORG1')");
        assertFalse(dao.selectNoticeInfoByForm("2026", null, java.util.List.of("ORG1")).isEmpty());
        sql("UPDATE TSGZ_NOTICE_ORG_INFO SET audit_status = 'SEALED'");
        assertTrue(dao.selectNoticeInfoByForm("2026", null, java.util.List.of("ORG1")).isEmpty());
    }

    @Test
    void differentRecipientsAndEmptyRecipientSetDoNotConflict() {
        assertTrue(dao.selectNoticeInfoByForm("2026", null, java.util.List.of("ORG2")).isEmpty());
        assertTrue(dao.selectNoticeInfoByForm("2026", null, java.util.List.of()).isEmpty());
        assertTrue(dao.selectNoticeInfoByForm("2026", null, null).isEmpty());
        assertEquals("ORG1", dao.selectNoticeInfoByForm("2026", null, java.util.List.of("ORG1", "ORG2")).get(0).getOrgCode());
    }

    @Test
    void deadlineDoesNotReleaseOccupancyButNoticeSealingDoes() {
        sql("UPDATE TSGZ_NOTICE_INFO SET notice_status = 'YJZ'");
        assertFalse(dao.selectNoticeInfoByForm("2026", null, java.util.List.of("ORG1")).isEmpty());
        sql("UPDATE TSGZ_NOTICE_INFO SET notice_status = 'YFB'");
        assertTrue(dao.selectNoticeInfoByForm("2026", null, java.util.List.of("ORG1")).isEmpty());
    }

    @Test
    void unresolvedInstitutionStatusesOccupyAndCompletedInstitutionsDoNot() {
        for (String status : java.util.List.of("NON_SUBMITTED", "OVERDUE", "REJECT", "SUBMITTED")) {
            sql("UPDATE TSGZ_NOTICE_ORG_INFO SET audit_status = '" + status + "'");
            assertFalse(dao.selectNoticeInfoByForm("2026", null, java.util.List.of("ORG1")).isEmpty(), status);
        }
        sql("UPDATE TSGZ_NOTICE_ORG_INFO SET audit_status = 'PASS'");
        sql("INSERT INTO TSGZ_NOTICE_ORG_INFO VALUES ('N1', 'SUBMITTED', 'ORG2')");
        assertTrue(dao.selectNoticeInfoByForm("2026", null, java.util.List.of("ORG1")).isEmpty());
        assertFalse(dao.selectNoticeInfoByForm("2026", null, java.util.List.of("ORG2")).isEmpty());
    }

    @Test
    void monthFieldsRoundTripAndCanBeClearedWhenSwitchingToAnnual() {
        for (String column : java.util.List.of("start_month VARCHAR(7)", "end_month VARCHAR(7)",
                "title VARCHAR(32)", "content VARCHAR(256)", "start_time TIMESTAMP", "deadline_time TIMESTAMP",
                "target_scope_name VARCHAR(64)", "CREATED_USER_ID VARCHAR(32)", "CREATED_AT TIMESTAMP", "UPDATED_AT TIMESTAMP")) {
            sql("ALTER TABLE TSGZ_NOTICE_INFO ADD COLUMN " + column);
        }
        var notice = new com.szkingdom.module.workNotice.model.WorkNoticeInfo();
        notice.setNoticeId("MONTH");
        notice.setReportYear("2030");
        notice.setStartMonth("2030-01");
        notice.setEndMonth("2030-06");
        notice.setNoticeType("BS_NOTICE");
        notice.setNoticeStatus("YXF");
        notice.setSelectedForm("1030000");
        dao.insertNotice(notice);
        assertEquals("2030-01", dao.selectNoticeById("MONTH").getStartMonth());
        assertEquals("2030-06", dao.selectNoticeById("MONTH").getEndMonth());
        notice.setStartMonth(null);
        notice.setEndMonth(null);
        dao.updateNotice(notice);
        assertNull(dao.selectNoticeById("MONTH").getStartMonth());
        assertNull(dao.selectNoticeById("MONTH").getEndMonth());
        assertEquals("2030", dao.selectNoticeById("MONTH").getReportYear());
    }

    private void sql(String sql) {
        try (var statement = session.getConnection().createStatement()) {
            statement.execute(sql);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
