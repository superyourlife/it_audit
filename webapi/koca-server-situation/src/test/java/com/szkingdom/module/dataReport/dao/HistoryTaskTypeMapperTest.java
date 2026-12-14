package com.szkingdom.module.dataReport.dao;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInterceptor;
import com.szkingdom.module.dataReport.vo.request.ReportListQuery;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.datasource.unpooled.UnpooledDataSource;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.*;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.junit.jupiter.api.*;
import java.time.LocalDateTime;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

/** 真实SQL验证任务类型在父任务分页、计数前筛选，不按快照表来源误判通知任务。 */
class HistoryTaskTypeMapperTest {
    private SqlSession session;
    private IndicatorDataDao dao;
    @BeforeEach void setup() throws Exception {
        var ds = new UnpooledDataSource("org.h2.Driver", "jdbc:h2:mem:task_type_" + UUID.randomUUID()
            + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE", "sa", "");
        var config = new Configuration(new Environment("test", new JdbcTransactionFactory(), ds));
        config.setMapUnderscoreToCamelCase(true);
        var interceptor = new PageInterceptor(); var properties = new Properties();
        properties.setProperty("helperDialect", "h2"); interceptor.setProperties(properties); config.addInterceptor(interceptor);
        for (String mapper : List.of("IndicatorDataDao", "IndicatorReportRecordDao")) {
            String resource = "mybatis/dataReport/" + mapper + ".xml";
            try (var input = Resources.getResourceAsStream(resource)) {
                new XMLMapperBuilder(input, config, resource, config.getSqlFragments()).parse();
            }
        }
        session = new SqlSessionFactoryBuilder().build(config).openSession(true);
        dao = session.getMapper(IndicatorDataDao.class);
        sql("create table koca_org_info_base (org_code varchar(32),org_name varchar(100))");
        sql("create table TSGZ_NOTICE_INFO (NOTICE_ID varchar(32),TITLE varchar(100),NOTICE_TYPE varchar(32),REPORT_YEAR char(4),START_MONTH varchar(7),END_MONTH varchar(7),SELECTED_FORM varchar(1000),START_TIME timestamp,DEADLINE_TIME timestamp)");
        sql("create table TSGZ_NOTICE_ORG_INFO (NOTICE_ID varchar(32),ORG_CODE varchar(32),AUDIT_STATUS varchar(32))");
        sql("create table TSGZ_ANNUAL_INDICATOR_REPORT_RECORD (ID bigint,NOTICE_ID varchar(32),REPORT_YEAR char(4),ORG_CODE varchar(32),REPORT_VERSION varchar(32),REAL_TIME_VERSION varchar(32),AUDIT_STATUS varchar(32),AUDIT_OPTION varchar(500),UPDATED_AT timestamp,CREATED_AT timestamp)");
        sql("create table TSGZ_REALTIME_INDICATOR_REPORT_RECORD (ID bigint,NOTICE_ID varchar(32),TITLE varchar(100),REPORT_YEAR char(4),ORG_CODE varchar(32),REPORT_VERSION varchar(32),ANNUAL_VERSION varchar(2000),AUDIT_STATUS varchar(32),AUDIT_OPTION varchar(500),UPDATED_AT timestamp,CREATED_AT timestamp)");
        sql("insert into koca_org_info_base values ('A','机构A'),('B','机构B')");
        sql("insert into TSGZ_NOTICE_INFO values ('N','年度任务','BS_NOTICE','2026',null,null,'1010000',null,null),('UNSAVED','未保存年度任务','BS_NOTICE','2026',null,null,'1010000',null,null)");
        sql("insert into TSGZ_NOTICE_ORG_INFO values ('N','A','PASS'),('UNSAVED','A','NON_SUBMITTED')");
        // 通知只保存过变更表单时快照位于实时报送表，仍属于年度通知。
        realtime(1,"N","A","PASS","2026-11-23 12:00:00");
        realtime(2,"R1","A","PASS","2026-11-22 12:00:00");
        realtime(3,"R2","A","REJECT","2026-11-21 12:00:00");
        realtime(4,"FOREIGN","B","PASS","2026-11-24 12:00:00");
    }
    @AfterEach void close() { PageHelper.clearPage(); if(session!=null) session.close(); }
    @Test void omittedAndClearedTypeKeepBothTaskSources() {
        var query = query(null);
        assertEquals(4,dao.selectReportList(query).size());
        query.setVersionType(""); assertEquals(4,dao.selectReportList(query).size());
    }
    @Test void annualFilterIncludesUnsavedAndRealtimeOnlyNoticeSnapshots() {
        var rows = dao.selectReportList(query("NOTICE"));
        assertEquals(Set.of("N","UNSAVED"),new HashSet<>(rows.stream().map(row -> row.getNoticeId()).toList()));
        assertTrue(rows.stream().allMatch(row -> "NOTICE".equals(row.getVersionType())));
        assertEquals(1,dao.selectReportSubList(List.of("N"),List.of(),"A","2026").size());
    }
    @Test void proactiveFilterDoesNotReadNoticeSnapshotsOrOtherInstitutions() {
        var rows = dao.selectReportList(query("REALTIME"));
        assertEquals(List.of("R1","R2"),rows.stream().map(row -> row.getNoticeId()).toList());
        assertEquals(1,dao.selectReportSubList(List.of(),List.of("R1"),"A","2026").size());
    }
    /** 验证带旧标题的年度快照不会被识别为主动报送任务或占用主动报送标题。 */
    @Test void proactiveDraftResolutionSkipsHistoricNoticeSnapshotsWithCopiedTitles() throws Exception {
        sql("update TSGZ_REALTIME_INDICATOR_REPORT_RECORD set REPORT_VERSION = '003', TITLE = '旧通知标题' where NOTICE_ID = 'N'");
        sql("update TSGZ_REALTIME_INDICATOR_REPORT_RECORD set REPORT_VERSION = '002' where NOTICE_ID = 'R2'");
        var records = session.getMapper(IndicatorReportRecordDao.class);
        assertEquals("REJECT", records.selectLatestRealtimeAuditStatus("A").getAuditStatus());
        assertEquals("R2", records.selectLatestRealtimeNoticeAndTitle("A", null).getNoticeId());
        assertEquals(0, records.countRealtimeTaskByTitle("A", "2026", "旧通知标题"));
    }
    @Test void taskTypeCombinesWithAuditTimeAndYearFilters() {
        var query = query("REALTIME"); query.setAuditStatus("PASS");
        query.setStartTime(LocalDateTime.parse("2026-11-22T00:00:00")); query.setEndTime(LocalDateTime.parse("2026-11-23T00:00:00"));
        assertEquals(List.of("R1"),dao.selectReportList(query).stream().map(row -> row.getNoticeId()).toList());
        query.setReportYear("2025"); assertTrue(dao.selectReportList(query).isEmpty());
    }
    @Test void paginationCountsFilteredParentsBeforeReturningThePage() {
        PageHelper.startPage(2,1);
        var rows = dao.selectReportList(query("REALTIME"));
        assertEquals(2,((Page<?>) rows).getTotal()); assertEquals(1,rows.size()); assertEquals("R2",rows.get(0).getNoticeId());
    }
    private ReportListQuery query(String type) { var query = new ReportListQuery();query.setOrgCode("A");query.setReportYear("2026");query.setVersionType(type);return query; }
    private void sql(String text) throws Exception {try(var statement=session.getConnection().createStatement()){statement.execute(text);}}
    private void realtime(int id,String task,String org,String status,String time) throws Exception {
        sql("insert into TSGZ_REALTIME_INDICATOR_REPORT_RECORD values ("+id+",'"+task+"','任务标题','2026','"+org+"','001',null,'"+status+"',null,'"+time+"','"+time+"')");
    }
}
