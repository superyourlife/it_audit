package com.szkingdom.module.warnNotice;

import com.szkingdom.module.warnNotice.model.NoticeForm;
import com.szkingdom.module.warnNotice.dto.WarnNoticeReceiptQueryDto;
import com.szkingdom.module.warnNotice.util.NoticeFormTemplate;
import com.szkingdom.module.warnNotice.dao.WarnNoticeDao;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.datasource.unpooled.UnpooledDataSource;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.*;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class NoticeFormTest {
    @Test void packagedDefaultAndSingleFieldRules() {
        NoticeForm f=NoticeFormTemplate.defaults();
        assertEquals(6,f.getFields().size());
        assertEquals("100",f.getFields().get(0).getMax());
        assertEquals(List.of("基础设施","应用系统","其他"),f.getFields().get(1).getDict());
        assertEquals("100",f.getFields().get(3).getMax());
        assertEquals("date",f.getFields().get(5).getType());
        Map<String,Object> row=new HashMap<>(Map.of("f1","自查","f2","其他","f3","规划中","f4","50","f5","0"));
        f.validateRows(List.of(row),true);
        assertThrows(RuntimeException.class,()->f.validateRows(List.of(row,row),true));
        f.setMultiple(true);
        f.validateRows(List.of(row,row),true);
        row.put("f4","101");
        f.validateRows(List.of(row),false);
        assertThrows(RuntimeException.class,()->f.validateRows(List.of(row),true));
        row.put("f4","50"); row.put("f6","2026-02-30");
        assertThrows(RuntimeException.class,()->f.validateRows(List.of(row),true));
        assertThrows(RuntimeException.class,()->f.validateRows(List.of(Map.of()),true));
    }

    @Test void receiptNameMatchesLiteralSubstringWithinNoticeAndStatus() throws Exception {
        var ds = new UnpooledDataSource("org.h2.Driver","jdbc:h2:mem:receipt_search;MODE=MySQL","sa","");
        var config = new Configuration(new Environment("test", new JdbcTransactionFactory(),ds));
        String path = "mybatis/WarnNoticeDao.xml";
        try (var in = Resources.getResourceAsStream(path)) {
            new XMLMapperBuilder(in,config,path,config.getSqlFragments()).parse();
        }
        try (var session = new SqlSessionFactoryBuilder().build(config).openSession(true);
             var st = session.getConnection().createStatement()) {
            st.execute("create table TSGZ_WARN_NOTICE(notice_id varchar, notice_no varchar, title varchar, notice_type varchar, urgency_level varchar, publisher_agency_name varchar, publish_time timestamp, deadline_time timestamp)");
            st.execute("create table TSGZ_WARN_RECEIPT(receipt_id varchar, notice_id varchar, org_name varchar, org_code varchar, org_type varchar, csrc_region_name varchar, custom_rows varchar, custom_revision int, read_time timestamp, feedback_status varchar, last_urge_time timestamp, submit_time timestamp, created_at timestamp, is_forward varchar)");
            st.execute("insert into TSGZ_WARN_NOTICE(notice_id) values ('n'),('other')");
            st.execute("insert into TSGZ_WARN_RECEIPT(receipt_id,notice_id,org_name,feedback_status) values "
                + "('1','n','上海ABC证券','PENDING'),('2','n','深圳ABC基金','FORM_PASS'),"
                + "('3','n','甲%_机构','PENDING'),('4','other','北京ABC证券','PENDING')");
            var dao = session.getMapper(WarnNoticeDao.class);
            var query = new WarnNoticeReceiptQueryDto();
            query.setNoticeId("n"); query.setOrgName("abc");
            assertEquals(2,dao.selectReceiptsByCondition(query).size());
            query.setFeedbackStatus("PENDING");
            assertEquals("1",dao.selectReceiptsByCondition(query).get(0).getReceiptId());
            query.setOrgName("%_");
            assertEquals("3",dao.selectReceiptsByCondition(query).get(0).getReceiptId());
            query.setOrgName("不存在");
            assertTrue(dao.selectReceiptsByCondition(query).isEmpty());
            query.setOrgName(""); query.setFeedbackStatus(null);
            assertEquals(3,dao.selectReceiptsByCondition(query).size());
            st.execute("update TSGZ_WARN_RECEIPT set is_forward = case when receipt_id='3' then '1' else '0' end");
            var receipts = dao.selectReceipts("n");
            assertEquals(2, receipts.stream().filter(row -> "0".equals(row.getIsForWard())).count());
            assertEquals(List.of("3"), receipts.stream().filter(row -> "1".equals(row.getIsForWard()))
                .map(row -> row.getReceiptId()).toList());
        }
    }

    @Test void workbenchCountsOnlyActionableReceiptsForTheCurrentOrganization() throws Exception {
        var ds = new UnpooledDataSource("org.h2.Driver", "jdbc:h2:mem:audience;MODE=MySQL", "sa", "");
        var config = new Configuration(new Environment("test", new JdbcTransactionFactory(), ds));
        String path = "mybatis/WarnNoticeDao.xml";
        try (var input = Resources.getResourceAsStream(path)) {
            new XMLMapperBuilder(input, config, path, config.getSqlFragments()).parse();
        }
        try (var session = new SqlSessionFactoryBuilder().build(config).openSession(true);
             var st = session.getConnection().createStatement()) {
            st.execute("create table TSGZ_WARN_NOTICE(notice_id varchar, notice_type varchar, notice_status varchar, custom_form varchar)");
            st.execute("create table TSGZ_WARN_RECEIPT(notice_id varchar, org_code varchar, feedback_status varchar)");
            st.execute("insert into TSGZ_WARN_NOTICE values ('q','DATA_QUALITY','PUBLISHED',null),('t','TRADE_RISK','PUBLISHED',null),('m','MINISTRY_NOTICE','PUBLISHED',null),"
                + "('v1','SOFTWARE_VULN','COMPLETED',null),('v2','SOFTWARE_VULN','COMPLETED',null),('v3','SOFTWARE_VULN','PUBLISHED',null),('draft','SOFTWARE_VULN','DRAFT',null)");
            st.execute("insert into TSGZ_WARN_RECEIPT values ('q','A','PENDING'),('t','A','PENDING'),('q','B','OVERDUE'),('t','A','SUBMITTED'),('t','A','FORM_REVIEW'),('m','A','FORM_RETURN'),('t','B','PENDING'),"
                + "('v1','A','SUBMITTED'),('v2','A','PENDING'),('v3','A','PENDING'),('draft','A','PENDING')");
            var dao = session.getMapper(WarnNoticeDao.class);
            var query = new com.szkingdom.module.warnNotice.dto.WarnNoticePageDto();
            query.setOrgCode("A");
            query.setFormOwnerOrg("A");
            for (boolean operations : List.of(false, true)) {
                query.setDataQualityAllowed(operations);
                var rows = dao.selectInstitutionTypeSummary(query);
                assertEquals(Map.of("TRADE_RISK", 1, "MINISTRY_NOTICE", 1, "SOFTWARE_VULN", 2),
                    rows.stream().collect(java.util.stream.Collectors.toMap(row -> row.getNoticeType(), row -> row.getTypeCount())));
            }
            query.setOrgCode("B");
            assertTrue(dao.selectInstitutionTypeSummary(query).isEmpty());
        }
    }

    @Test void ordinaryFeedbackAndFirstReadShareDatabaseClock() throws Exception {
        var ds = new UnpooledDataSource("org.h2.Driver","jdbc:h2:mem:feedback_clock;MODE=MySQL","sa","");
        var config = new Configuration(new Environment("test",new JdbcTransactionFactory(),ds));
        String path = "mybatis/WarnNoticeDao.xml";
        try (var in = Resources.getResourceAsStream(path)) {
            new XMLMapperBuilder(in,config,path,config.getSqlFragments()).parse();
        }
        try (var session = new SqlSessionFactoryBuilder().build(config).openSession(true);
             var st = session.getConnection().createStatement()) {
            st.execute("create table TSGZ_WARN_RECEIPT(receipt_id varchar, feedback_status varchar, dispose_conclusion varchar, finish_time timestamp, contact_name varchar, contact_phone varchar, feedback_content varchar, submit_user_id varchar, submit_user_name varchar, read_time timestamp, submit_time timestamp, updated_at timestamp)");
            st.execute("insert into TSGZ_WARN_RECEIPT(receipt_id,feedback_status,read_time,submit_time) values "
                + "('unread','PENDING',null,null),('read','PENDING','2020-01-01',null),('legacy','SUBMITTED',null,'2020-02-01')");
            var dao = session.getMapper(WarnNoticeDao.class);
            var feedback = new com.szkingdom.module.warnNotice.model.WarnNoticeFeedback();
            for (String id : List.of("unread","read")) {
                feedback.setReceiptId(id);
                assertEquals(1,dao.updateReceiptFeedback(feedback));
                assertEquals(0,dao.markRead(id));
            }
            assertEquals(1,dao.markRead("legacy"));
            try (var rs = st.executeQuery("select count(*) from TSGZ_WARN_RECEIPT where "
                + "(receipt_id in ('unread','legacy') and read_time=submit_time) or "
                + "(receipt_id='read' and read_time=timestamp '2020-01-01 00:00:00' and read_time<=submit_time)")) {
                rs.next(); assertEquals(3,rs.getInt(1));
            }
        }
    }

    @Test void latestSubmissionSurvivesDraftAndAllApprovalsAreRequired() throws Exception {
        var ds=new UnpooledDataSource("org.h2.Driver","jdbc:h2:mem:form;MODE=MySQL;DATABASE_TO_LOWER=TRUE","sa","");
        var config=new Configuration(new Environment("test",new JdbcTransactionFactory(),ds));
        String path="mybatis/WarnNoticeDao.xml";
        try(var in=Resources.getResourceAsStream(path)){ new XMLMapperBuilder(in,config,path,config.getSqlFragments()).parse(); }
        try(var session=new SqlSessionFactoryBuilder().build(config).openSession(true); var st=session.getConnection().createStatement()){
            st.execute("create table TSGZ_WARN_NOTICE(notice_id varchar primary key,notice_status varchar,updated_at timestamp)");
            st.execute("create table TSGZ_WARN_RECEIPT(receipt_id varchar primary key,notice_id varchar,org_code varchar,feedback_status varchar,custom_revision int, custom_draft varchar,custom_rows varchar,updated_at timestamp, read_time timestamp,submit_time timestamp,submit_user_id varchar,submit_user_name varchar)");
            st.execute("create table TSGZ_WARN_FORM_EVENT(event_id varchar primary key,receipt_id varchar,event_type varchar,actor varchar,opinion varchar,revision int,event_time timestamp)");
            st.execute("insert into TSGZ_WARN_NOTICE values('n','PUBLISHED',null)");
            st.execute("insert into TSGZ_WARN_RECEIPT(receipt_id,notice_id,org_code,feedback_status,custom_revision) values('a','n','A','PENDING',0),('b','n','B','OVERDUE',0)");
            var dao=session.getMapper(WarnNoticeDao.class);
            assertNotNull(dao.databaseTime());
            assertEquals(1,dao.markRead("a"));
            assertEquals(0,dao.markRead("a"));
            java.sql.Timestamp firstRead;
            try(var rs=st.executeQuery("select read_time from TSGZ_WARN_RECEIPT where receipt_id='a'")){
                rs.next(); firstRead=rs.getTimestamp(1); assertNotNull(firstRead);
            }
            assertEquals(0,dao.writeForm("a",0,"SUBMIT","X","user","u","B"));
            assertEquals(1,dao.writeForm("a",0,"SUBMIT","A","user","u","A"));
            assertEquals(0,dao.writeForm("a",0,"SUBMIT","X","user","u","A"));
            assertEquals(1,dao.writeForm("a",1,"FORM_RETURN",null,"reviewer","r",null));
            dao.formEvent("e1","a","FORM_RETURN","reviewer","请补正",2);
            assertEquals("请补正",dao.formEvents("a").get(0).get("opinion"));
            assertEquals(1,dao.writeForm("a",2,"DRAFT","B","user","u","A"));
            assertEquals("B",dao.formDraft("a"));
            try(var rs=st.executeQuery("select custom_rows from TSGZ_WARN_RECEIPT where receipt_id='a'")){rs.next();assertEquals("A",rs.getString(1));}
            assertEquals(1,dao.writeForm("a",3,"SUBMIT","B","user","u","A"));
            assertNull(dao.formDraft("a"));
            try(var rs=st.executeQuery("select read_time, submit_time from TSGZ_WARN_RECEIPT where receipt_id='a'")){
                rs.next(); assertEquals(firstRead,rs.getTimestamp(1)); assertFalse(firstRead.after(rs.getTimestamp(2)));
            }
            assertEquals(1,dao.writeForm("a",4,"FORM_PASS",null,"reviewer","r",null));
            assertEquals(0,dao.completeForm("n"));
            assertEquals(1,dao.writeForm("b",0,"SUBMIT","C","b","b","B"));
            try(var rs=st.executeQuery("select read_time, submit_time from TSGZ_WARN_RECEIPT where receipt_id='b'")){
                rs.next(); assertNotNull(rs.getTimestamp(1)); assertEquals(rs.getTimestamp(1),rs.getTimestamp(2));
            }
            assertEquals(1,dao.writeForm("b",1,"FORM_PASS",null,"reviewer","r",null));
            assertEquals(1,dao.completeForm("n"));
            assertEquals("COMPLETED",dao.lockFormNotice("n"));
        }
    }
}
