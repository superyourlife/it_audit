package com.szkingdom.module.dataReport.dao;

import com.szkingdom.module.dataReport.dto.IndicatorQueryDTO;
import com.szkingdom.module.dataReport.service.impl.IndicatorDataServiceImpl;
import com.szkingdom.module.dataReport.vo.request.ReportListQuery;
import com.szkingdom.module.dataReport.vo.response.IndicatorQueryVo;
import com.szkingdom.module.dataReport.vo.response.ReportListVo;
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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.InputStream;
import java.sql.PreparedStatement;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 使用真实 MyBatis XML 和一次性 H2 MySQL 模式验证历史查询，不启动应用、不连接业务库。
 * 测试表只包含历史查询实际依赖的元数据列；不验证业务 JSON 列和生产数据库方言。
 */
class IndicatorDataHistoryMapperTest {

    private SqlSession session;
    private IndicatorDataDao dao;
    private IndicatorDao indicatorDao;
    private IndicatorDataServiceImpl service;

    @BeforeEach
    void setUp() throws Exception {
        UnpooledDataSource dataSource = new UnpooledDataSource("org.h2.Driver",
                "jdbc:h2:mem:history_" + UUID.randomUUID() + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE", "sa", "");
        Configuration configuration = new Configuration(new Environment("history-test",
                new JdbcTransactionFactory(), dataSource));
        for (String resource : List.of("mybatis/dataReport/IndicatorDataDao.xml", "mybatis/dataReport/IndicatorDao.xml")) {
            try (InputStream stream = Resources.getResourceAsStream(resource)) {
                new XMLMapperBuilder(stream, configuration, resource, configuration.getSqlFragments()).parse();
            }
        }
        session = new SqlSessionFactoryBuilder().build(configuration).openSession(true);
        dao = session.getMapper(IndicatorDataDao.class);
        indicatorDao = session.getMapper(IndicatorDao.class);
        service = new IndicatorDataServiceImpl();
        ReflectionTestUtils.setField(service, "indicatorDataDao", dao);
        ReflectionTestUtils.setField(service, "indicatorDao", indicatorDao);

        execute("CREATE TABLE koca_org_info_base (org_code VARCHAR(32) PRIMARY KEY, org_name VARCHAR(100))");
        execute("""
                CREATE TABLE TSGZ_NOTICE_INFO (
                    NOTICE_ID VARCHAR(32) PRIMARY KEY, TITLE VARCHAR(100), NOTICE_TYPE VARCHAR(32),
                    REPORT_YEAR CHAR(4), START_MONTH VARCHAR(7), END_MONTH VARCHAR(7), SELECTED_FORM VARCHAR(1000), START_TIME TIMESTAMP, DEADLINE_TIME TIMESTAMP)
                """);
        execute("""
                CREATE TABLE TSGZ_NOTICE_ORG_INFO (
                    NOTICE_ID VARCHAR(32), ORG_CODE VARCHAR(32), AUDIT_STATUS VARCHAR(32))
                """);
        execute("""
                CREATE TABLE TSGZ_ANNUAL_INDICATOR_REPORT_RECORD (
                    ID BIGINT PRIMARY KEY, NOTICE_ID VARCHAR(32), REPORT_YEAR CHAR(4), ORG_CODE VARCHAR(32),
                    REPORT_VERSION VARCHAR(32), REAL_TIME_VERSION VARCHAR(32), AUDIT_STATUS VARCHAR(32),
                    AUDIT_OPTION VARCHAR(500), UPDATED_AT TIMESTAMP, CREATED_AT TIMESTAMP)
                """);
        execute("""
                CREATE TABLE TSGZ_REALTIME_INDICATOR_REPORT_RECORD (
                    ID BIGINT PRIMARY KEY, NOTICE_ID VARCHAR(32), TITLE VARCHAR(64), REPORT_YEAR CHAR(4), ORG_CODE VARCHAR(32), REPORT_VERSION VARCHAR(32),
                    ANNUAL_VERSION VARCHAR(2000), AUDIT_STATUS VARCHAR(32), AUDIT_OPTION VARCHAR(500),
                    UPDATED_AT TIMESTAMP, CREATED_AT TIMESTAMP)
                """);
        execute("""
                CREATE TABLE TSGZ_INDICATOR (
                    INDICATOR_CODE VARCHAR(32), INDICATOR_NAME VARCHAR(100), INDICATOR_LEVEL VARCHAR(8),
                    UPDATE_FREQUENCY VARCHAR(16), SORT_NO INT, PARENT_CODE VARCHAR(32))
                """);
        execute("INSERT INTO koca_org_info_base VALUES ('ORG-A', '机构A'), ('ORG-B', '机构B')");
        // 普通二级按频率隔离；三个整表只返回注册一级，内部章节与字段不作为独立表单。
        execute("""
                INSERT INTO TSGZ_INDICATOR VALUES
                    ('1020000', '组织和人员', '1', '混合', 1, NULL),
                    ('1020100', '人员投入', '2', '定期', 2, '1020000'),
                    ('1020200', '信息技术治理委员会或类似机构', '2', '定期', 3, '1020000'),
                    ('1020300', '分管信息技术的公司领导', '2', '变更', 4, '1020000'),
                    ('1060000', '重要信息系统', '1', '定期', 5, NULL),
                    ('1060100', '重要信息系统基本情况', '2', '定期', 6, '1060000'),
                    ('1060600', '重要信息系统压力测试情况', '2', '定期', 7, '1060000'),
                    ('1100000', '重要及核心数据', '1', '定期', 8, NULL),
                    ('1100100', '重要及核心数据基本信息', '2', '定期', 9, '1100000'),
                    ('1090000', '生成式人工智能（大语言模型）', '1', '定期', 10, NULL),
                    ('1090100', '基本信息', '2', '定期', 11, '1090000'),
                    ('1090200', '安全评估', '2', '定期', 12, '1090000'),
                    ('1090300', '备案情况', '2', '定期', 13, '1090000'),
                    ('2010500', '信息技术审计', '2', '定期', 14, '2010000'),
                    ('2020100', '年度重大变更计划', '2', '定期', 15, '2020000'),
                    ('2020200', '重大变更记录', '2', '变更', 16, '2020000'),
                    ('2020201', '系统名称', '3', '变更', 17, '2020200'),
                    ('3010000', '其他', '1', '定期', 18, NULL)
                """);
    }

    @AfterEach
    void tearDown() {
        if (session != null) {
            session.close();
        }
    }

    @Test
    void unsavedNoticeRemainsVisibleWithoutFakeRecordAndOtherOrgIsExcluded() throws Exception {
        notice("N1", "ORG-A", "2026", "1060000;3010000", "NON_SUBMITTED");
        notice("N2", "ORG-B", "2026", "1100000", "NON_SUBMITTED");

        List<ReportListVo> rows = service.selectReportList(query("2026"));

        assertEquals(1, rows.size());
        ReportListVo parent = rows.get(0);
        assertEquals("NOTICE:N1", parent.getVersionKey());
        assertEquals("机构A", parent.getOrgName());
        assertEquals("1060000;3010000", parent.getSelectedForm());
        assertEquals("重要信息系统;其他", parent.getSelectedFormNames());
        assertEquals("NON_SUBMITTED", parent.getStatus());
        assertNull(parent.getRecordId());
        assertNull(parent.getReportVersion());
        assertTrue(parent.getChildren().isEmpty());
    }

    @Test
    void multipleFormsShareOneNoticeVersionWhileSeparateNoticesRemainSeparateParents() throws Exception {
        notice("N1", "ORG-A", "2026", "1060000;1100000;1020100", "PASS");
        notice("N2", "ORG-A", "2026", "2010500", "NON_SUBMITTED");
        annual(11, "N1", "ORG-A", "2026", "000001", "NON_SUBMITTED", "2026-10-01T10:00:00");
        annual(12, "N1", "ORG-A", "2026", "000010", "PASS", "2026-10-02T10:00:00");
        annual(13, "N2", "ORG-A", "2026", "000011", "NON_SUBMITTED", "2026-10-03T10:00:00");
        annual(14, "N1", "ORG-B", "2026", "999999", "REJECT", "2026-10-04T10:00:00");

        List<ReportListVo> rows = service.selectReportList(query("2026"));

        assertEquals(List.of("NOTICE:N2", "NOTICE:N1"), keys(rows));
        ReportListVo n1 = rows.get(1);
        assertEquals("000010", n1.getReportVersion());
        assertEquals("PASS", n1.getStatus());
        assertEquals(List.of(12L, 11L), ids(n1.getChildren()));
        assertEquals("sub版本2", n1.getChildren().get(0).getSubVersionName());
        assertEquals("sub版本1", n1.getChildren().get(1).getSubVersionName());
        assertEquals("NON_SUBMITTED", n1.getChildren().get(1).getStatus());
        assertEquals("1060000;1100000;1020100", n1.getSelectedForm());
        assertEquals("重要信息系统;重要及核心数据;人员投入", n1.getSelectedFormNames());
        assertEquals(n1.getSelectedForm(), n1.getChildren().get(0).getSelectedForm());
        assertEquals(n1.getSelectedFormNames(), n1.getChildren().get(0).getSelectedFormNames());
        assertEquals("R-REFERENCE", n1.getChildren().get(0).getRealTimeVersion());
        assertEquals(List.of(13L), ids(rows.get(0).getChildren()));
    }

    @Test
    void ordinaryFormsFromSameMixedFirstLevelCanStillBelongToSeparateNotices() throws Exception {
        notice("STAFF", "ORG-A", "2026", "1020100", "PASS");
        notice("COMMITTEE", "ORG-A", "2026", "1020200", "NON_SUBMITTED");
        annual(21, "STAFF", "ORG-A", "2026", "000001", "PASS", "2026-10-01T10:00:00");

        List<ReportListVo> rows = service.selectReportList(query("2026"));

        assertEquals(2, rows.size());
        assertEquals("NOTICE:STAFF", rows.get(0).getVersionKey());
        assertEquals("1020100", rows.get(0).getSelectedForm());
        assertEquals("人员投入", rows.get(0).getSelectedFormNames());
        assertEquals("NOTICE:COMMITTEE", rows.get(1).getVersionKey());
        assertEquals("1020200", rows.get(1).getSelectedForm());
        assertEquals("信息技术治理委员会或类似机构", rows.get(1).getSelectedFormNames());
        assertTrue(rows.get(1).getChildren().isEmpty());
    }

    @Test
    void realtimeParentsAreCreatedOnlyFromRealRowsAndGroupedByTaskWithNewCatalog() throws Exception {
        assertTrue(service.selectReportList(query(null)).isEmpty());
        realtime(31, "ORG-A", "2026", "000001", "REJECT", "2026-10-01T10:00:00");
        realtime(32, "ORG-A", "2026", "000002", "PASS", "2026-10-02T10:00:00");
        realtime(33, "ORG-A", "2025", "000001", "PASS", "2025-10-02T10:00:00");
        realtime(34, "ORG-B", "2026", "999999", "SUBMITTED", "2026-10-03T10:00:00");

        List<ReportListVo> rows = service.selectReportList(query(null));

        assertEquals(List.of("REALTIME:RT-2026", "REALTIME:RT-2025"), keys(rows));
        ReportListVo parent = rows.get(0);
        assertEquals("自主任务2026", parent.getVersionName());
        assertEquals("RT-2026", parent.getNoticeId());
        assertEquals("000002", parent.getReportVersion());
        assertEquals(List.of(32L, 31L), ids(parent.getChildren()));
        for (ReportListVo row : List.of(parent, parent.getChildren().get(0), parent.getChildren().get(1))) {
            assertEquals("1020300;2020200", row.getSelectedForm());
            assertEquals("分管信息技术的公司领导;重大变更记录", row.getSelectedFormNames());
            assertEquals("{\"1060600\":\"000007\"}", row.getAnnualVersion());
        }
        assertEquals("REJECT", parent.getChildren().get(1).getStatus());
        assertEquals(List.of(33L), ids(rows.get(1).getChildren()));
    }

    @Test
    void reportYearFiltersBothChainsButDoesNotDiscardEarlierSavedChildVersions() throws Exception {
        notice("N2026", "ORG-A", "2026", "1020100", "PASS");
        notice("N2025", "ORG-A", "2025", "1020100", "PASS");
        annual(41, "N2026", "ORG-A", "2026", "000001", "REJECT", "2026-10-01T10:00:00");
        annual(42, "N2026", "ORG-A", "2026", "000002", "PASS", "2026-10-02T10:00:00");
        annual(43, "N2025", "ORG-A", "2025", "000001", "PASS", "2025-10-02T10:00:00");
        realtime(44, "ORG-A", "2026", "000001", "PASS", "2026-10-03T10:00:00");
        realtime(45, "ORG-A", "2025", "000001", "PASS", "2025-10-03T10:00:00");
        ReportListQuery request = query("2026");
        request.setAuditStatus("PASS");
        request.setStartTime(LocalDateTime.parse("2026-10-02T10:00:00"));
        request.setEndTime(LocalDateTime.parse("2026-10-03T10:00:00"));

        List<ReportListVo> rows = service.selectReportList(request);

        assertEquals(List.of("NOTICE:N2026"), keys(rows));
        assertEquals(List.of(42L, 41L), ids(rows.get(0).getChildren()));
        assertEquals("REJECT", rows.get(0).getChildren().get(1).getStatus());
    }

    @Test
    void sealedNoticeStatusOverridesLatestRecordWithoutRewritingChildren() throws Exception {
        notice("N1", "ORG-A", "2026", "1060000", "SEALED");
        annual(51, "N1", "ORG-A", "2026", "000001", "PASS", "2026-10-01T10:00:00");
        ReportListQuery request = query("2026");
        request.setAuditStatus("SEALED");

        ReportListVo parent = service.selectReportList(request).get(0);

        assertEquals("SEALED", parent.getStatus());
        assertEquals("PASS", parent.getChildren().get(0).getStatus());
    }

    @Test
    void emptyChildKeyListsNeverSelectUnrelatedRows() throws Exception {
        notice("N1", "ORG-A", "2026", "1060000", "PASS");
        annual(61, "N1", "ORG-A", "2026", "000001", "PASS", "2026-10-01T10:00:00");
        realtime(62, "ORG-A", "2026", "000001", "PASS", "2026-10-01T10:00:00");

        assertTrue(dao.selectReportSubList(List.of(), List.of(), "ORG-A", null).isEmpty());
        assertEquals(List.of(61L), ids(dao.selectReportSubList(List.of("N1"), List.of(), "ORG-A", "2026")));
        assertEquals(List.of(62L), ids(dao.selectReportSubList(List.of(), List.of("RT-2026"), "ORG-A", "2026")));
    }

    @Test
    void completeDefinitionTreeReturnsSeventeenPeriodicUnitsAndSixChangeUnits() throws Exception {
        // 机构九项、资金五项仍是二级值指标，但有效填报单元为101/103一级整表。
        List<String> annualDefinitions = List.of("1020100", "1020200", "1030101", "1030102", "1030103", "1030104", "1030105", "1060100", "1060200",
                "1060300", "1060400", "1060500", "1060600", "1060700", "1060800",
                "1100100", "1100200", "1100300", "1100400", "1090100", "1090200", "1090300",
                "1120100", "1120200", "1120400", "1120500", "2010100", "2010200", "2010300", "2010400", "2010500", "2020100");
        List<String> changeDefinitions = List.of("1010101", "1010102", "1010103", "1010104", "1010105",
                "1010106", "1010107", "1010108", "1010109", "1020300", "1020400", "1120300",
                "1080101", "1080102", "1080103", "1080104", "1080105", "1080106", "2020200");
        List<String> noticeCodes = List.of("1020100", "1020200", "1030000", "1060000", "1090000", "1100000",
                "1120100", "1120200", "1120400", "1120500", "2010100", "2010200", "2010300", "2010400",
                "2010500", "2020100", "3010000");
        List<String> changeCodes = List.of("1010000", "1020300", "1020400", "1080000", "1120300", "2020200");
        execute("DELETE FROM TSGZ_INDICATOR");
        for (String code : annualDefinitions) {
            execute("INSERT INTO TSGZ_INDICATOR (INDICATOR_CODE, INDICATOR_NAME, INDICATOR_LEVEL, UPDATE_FREQUENCY, SORT_NO, PARENT_CODE) "
                    + "VALUES (?, ?, '2', '定期', ?, ?)", code, code, Integer.parseInt(code), code.substring(0, 3) + "0000");
        }
        for (String code : changeDefinitions) {
            execute("INSERT INTO TSGZ_INDICATOR (INDICATOR_CODE, INDICATOR_NAME, INDICATOR_LEVEL, UPDATE_FREQUENCY, SORT_NO, PARENT_CODE) "
                    + "VALUES (?, ?, '2', '变更', ?, ?)", code, code, Integer.parseInt(code), code.substring(0, 3) + "0000");
        }
        execute("INSERT INTO TSGZ_INDICATOR VALUES "
                + "('1010000', '机构基本信息', '1', '变更', 1010000, NULL),"
                + "('1060000', '重要信息系统', '1', '定期', 1060000, NULL),"
                + "('1090000', '生成式人工智能（大语言模型）', '1', '定期', 1090000, NULL),"
                + "('1100000', '重要及核心数据', '1', '定期', 1100000, NULL),"
                + "('3010000', '其他', '1', '定期', 3010000, NULL),"
                + "('2020000', '混合一级', '1', '混合', 2020000, NULL),"
                + "('1080000', '普通变更一级', '1', '变更', 1080000, NULL),"
                + "('1030000', '资金投入', '1', '定期', 1030000, NULL),"
                + "('2020201', '字段', '3', '变更', 2020201, '2020200')");
        execute("UPDATE TSGZ_INDICATOR SET PARENT_CODE = '1060000' WHERE INDICATOR_CODE IN "
                + "('1060100','1060200','1060300','1060400','1060500','1060600','1060700','1060800')");
        execute("UPDATE TSGZ_INDICATOR SET PARENT_CODE = '1090000' WHERE INDICATOR_CODE IN "
                + "('1090100','1090200','1090300')");
        execute("UPDATE TSGZ_INDICATOR SET PARENT_CODE = '1100000' WHERE INDICATOR_CODE IN "
                + "('1100100','1100200','1100300','1100400')");
        notice("ALL-ANNUAL", "ORG-A", "2026", String.join(";", noticeCodes), "NON_SUBMITTED");
        annual(72, "ALL-ANNUAL", "ORG-A", "2026", "000001", "NON_SUBMITTED", "2026-10-01T10:00:00");
        realtime(71, "ORG-A", "2026", "000001", "PASS", "2026-10-01T10:00:00");

        List<ReportListVo> rows = service.selectReportList(query("2026"));

        assertEquals(2, rows.size());
        assertEquals(noticeCodes, formCodes(indicatorDao.selectHistoryForms("定期")));
        assertEquals(noticeCodes, indicatorDao.selectPeriodicNoticeFormCodesForUpdate());
        assertEquals(changeCodes, formCodes(indicatorDao.selectHistoryForms("变更")));
        assertEquals(String.join(";", changeCodes), rows.get(0).getSelectedForm());
        assertEquals(String.join(";", changeCodes), rows.get(0).getChildren().get(0).getSelectedForm());
        assertEquals(6, rows.get(0).getSelectedForm().split(";").length);
        assertTrue(rows.get(0).getSelectedFormNames().startsWith("机构基本信息;"));
        assertEquals(String.join(";", noticeCodes), rows.get(1).getSelectedForm());
        assertEquals(17, rows.get(1).getSelectedForm().split(";").length);
        assertEquals("1020100;1020200;资金投入;重要信息系统;生成式人工智能（大语言模型）;重要及核心数据;1120100;1120200;1120400;1120500;2010100;2010200;2010300;2010400;2010500;2020100;其他",
                rows.get(1).getSelectedFormNames());
        assertEquals(rows.get(1).getSelectedForm(), rows.get(1).getChildren().get(0).getSelectedForm());
        assertEquals(rows.get(1).getSelectedFormNames(), rows.get(1).getChildren().get(0).getSelectedFormNames());
    }

    @Test
    void organizationProfileValuesAtSecondLevelFollowCatalogWithoutEnteringPeriodicNotices() throws Exception {
        List<String> codes = List.of("1010101", "1010102", "1010103", "1010104", "1010105",
                "1010106", "1010107", "1010108", "1010109");
        execute("INSERT INTO TSGZ_INDICATOR VALUES ('1010000', '机构基本信息', '1', '变更', 1010000, NULL)");
        for (String code : codes) {
            execute("INSERT INTO TSGZ_INDICATOR VALUES (?, ?, '2', '变更', ?, '1010000')",
                    code, "机构字段" + code, Integer.parseInt(code));
        }
        var definitions = indicatorDao.query(IndicatorQueryDTO.builder().indicatorLevels(List.of("1", "2")).build());
        var children = definitions.stream().filter(row -> "1010000".equals(row.getParentCode())).toList();
        assertEquals(codes, formCodes(children));
        assertTrue(children.stream().allMatch(row -> "2".equals(row.getIndicatorLevel())
                && "变更".equals(row.getUpdateFrequency()) && !row.getHasChildren()));
        assertTrue(definitions.stream().filter(row -> "1010000".equals(row.getIndicatorCode()))
                .findFirst().orElseThrow().getHasChildren());
        assertFalse(formCodes(definitions).contains("1010100"));

        List<String> changeCodes = formCodes(indicatorDao.selectHistoryForms("变更"));
        assertTrue(changeCodes.stream().noneMatch(codes::contains));
        assertTrue(changeCodes.contains("1010000"));
        assertFalse(changeCodes.contains("1010100"));
        assertTrue(indicatorDao.selectPeriodicNoticeFormCodesForUpdate().stream()
                .noneMatch(code -> "1010000".equals(code) || codes.contains(code)));
        assertTrue(formCodes(indicatorDao.query(IndicatorQueryDTO.builder().indicatorLevels(List.of("1", "2"))
                .updateFrequencies(List.of("定期", "混合")).build())).stream().noneMatch(codes::contains));

        realtime(73, "ORG-A", "2026", "000001", "PASS", "2026-10-01T10:00:00");
        var parent = service.selectReportList(query("2026")).get(0);
        assertEquals(String.join(";", changeCodes), parent.getSelectedForm());
        assertEquals(parent.getSelectedForm(), parent.getChildren().get(0).getSelectedForm());
        assertTrue(parent.getSelectedFormNames().contains("机构基本信息"));
        assertFalse(parent.getSelectedFormNames().contains("机构字段"));
        assertEquals(parent.getSelectedFormNames(), parent.getChildren().get(0).getSelectedFormNames());
    }

    @Test
    void missingWholeDefinitionsDoNotPromoteInternalChaptersOrFabricateNames() throws Exception {
        execute("DELETE FROM TSGZ_INDICATOR WHERE INDICATOR_CODE IN ('1060000', '1090000', '1100000', '3010000')");
        notice("N1", "ORG-A", "2026", "1060000;1100000;3010000", "NON_SUBMITTED");
        realtime(81, "ORG-A", "2026", "000001", "PASS", "2026-10-01T10:00:00");

        List<ReportListVo> rows = service.selectReportList(query("2026"));

        assertEquals("1020300;2020200", rows.get(0).getSelectedForm());
        assertEquals("1060000;1100000;3010000", rows.get(1).getSelectedForm());
        assertEquals("1060000;1100000;其他", rows.get(1).getSelectedFormNames());
    }

    @Test
    void multiValueQueryReturnsHierarchyAndUnfilteredChildExistenceWhileKeepingSingleValueContract() throws Exception {
        execute("INSERT INTO TSGZ_INDICATOR VALUES "
                + "('9000000','有变更二级的定期一级','1','定期',30,NULL),"
                + "('9000100','变更二级','2','变更',31,'9000000'),"
                + "('9050000','无二级的定期一级','1','定期',32,NULL)");
        var definitions = indicatorDao.query(IndicatorQueryDTO.builder()
                .indicatorLevels(List.of("1", "2")).updateFrequencies(List.of("定期", "混合")).build());
        var parent = definitions.stream().filter(row -> "9000000".equals(row.getIndicatorCode())).findFirst().orElseThrow();
        assertEquals("1", parent.getIndicatorLevel());
        assertTrue(parent.getHasChildren());
        assertFalse(formCodes(definitions).contains("9000100"));
        assertFalse(formCodes(indicatorDao.selectHistoryForms("定期")).contains("9000000"));
        assertTrue(formCodes(indicatorDao.selectHistoryForms("定期")).contains("9050000"));
        var child = indicatorDao.query(IndicatorQueryDTO.builder().indicatorLevel("2").updateFrequency("变更").build())
                .stream().filter(row -> "9000100".equals(row.getIndicatorCode())).findFirst().orElseThrow();
        assertEquals("9000000", child.getParentCode());
        assertFalse(child.getHasChildren());
        assertEquals("变更", child.getUpdateFrequency());
        assertEquals(31, child.getSortNo());
    }

    @Test
    void incorrectlyConfiguredWholeFormFrequencyDoesNotOpenTheOtherChain() throws Exception {
        execute("INSERT INTO TSGZ_INDICATOR VALUES "
                + "('1010000', '错配定期机构', '1', '定期', 1010000, NULL),"
                + "('1010101', '机构字段', '2', '定期', 1010101, '1010000'),"
                + "('1030000', '错配变更资金', '1', '变更', 1030000, NULL),"
                + "('1030101', '资金字段', '2', '变更', 1030101, '1030000')");
        execute("UPDATE TSGZ_INDICATOR SET UPDATE_FREQUENCY = '定期' WHERE INDICATOR_CODE = '1090000'");
        execute("UPDATE TSGZ_INDICATOR SET UPDATE_FREQUENCY = '变更' WHERE INDICATOR_CODE = '1060000'");

        List<String> periodicCodes = formCodes(indicatorDao.selectHistoryForms("定期"));
        List<String> changeCodes = formCodes(indicatorDao.selectHistoryForms("变更"));

        assertTrue(periodicCodes.contains("1090000"));
        assertTrue(indicatorDao.selectNoticeFormCodesForUpdate().contains("1090000"));
        assertTrue(indicatorDao.selectPeriodicNoticeFormCodesForUpdate().contains("1090000"));
        assertFalse(changeCodes.contains("1090000"));
        assertFalse(periodicCodes.contains("1010000"));
        assertFalse(periodicCodes.contains("1010101"));
        assertFalse(indicatorDao.selectPeriodicNoticeFormCodesForUpdate().contains("1010000"));
        assertFalse(changeCodes.contains("1060000"));
        assertFalse(changeCodes.contains("1030000"));
        assertFalse(changeCodes.contains("1030101"));
        assertTrue(periodicCodes.contains("1100000"));
        assertEquals(List.of("1020300", "2020200"), changeCodes);
    }

    @Test
    void genericSecondLevelQueryStillReturnsDefinitionsIncludingWholeFormChapters() {
        List<String> codes = formCodes(indicatorDao.query(IndicatorQueryDTO.builder()
                .indicatorLevel("2").updateFrequency("定期").build()));

        assertEquals(List.of("1020100", "1020200", "1060100", "1060600", "1100100",
                "1090100", "1090200", "1090300", "2010500", "2020100"), codes);
        assertEquals(List.of("1020300", "2020200"),
                formCodes(indicatorDao.selectHistoryForms("变更")));
    }

    @Test
    void historyCatalogRespectsSortOrderAndBreaksTiesByCode() throws Exception {
        execute("UPDATE TSGZ_INDICATOR SET SORT_NO = 30 WHERE INDICATOR_CODE IN ('1020300', '2020200')");

        assertEquals(List.of("1020300", "2020200"),
                formCodes(indicatorDao.selectHistoryForms("变更")));
    }

    @Test
    void legacyInternalNoticeCodesRemainUnchangedInsteadOfExpandingScope() throws Exception {
        notice("LEGACY", "ORG-A", "2026", "1060600;1100100;3010000", "NON_SUBMITTED");

        ReportListVo parent = service.selectReportList(query("2026")).get(0);

        assertEquals("1060600;1100100;3010000", parent.getSelectedForm());
        assertEquals("1060600;1100100;其他", parent.getSelectedFormNames());
    }

    @Test
    void genericFirstAndSecondLevelQueriesFollowCatalogInsertsAndDeletes() throws Exception {
        execute("INSERT INTO TSGZ_INDICATOR VALUES "
                + "('9050000', '新增一级', '1', '混合', 0, NULL),"
                + "('9050100', '新增二级', '2', '定期', 0, '9050000')");

        IndicatorQueryDTO firstLevel = IndicatorQueryDTO.builder().indicatorLevel("1").build();
        IndicatorQueryDTO secondLevel = IndicatorQueryDTO.builder().indicatorLevel("2").updateFrequency("定期").build();
        assertEquals("9050000", indicatorDao.query(firstLevel).get(0).getIndicatorCode());
        assertEquals("新增一级", indicatorDao.query(firstLevel).get(0).getIndicatorName());
        assertEquals("9050100", indicatorDao.query(secondLevel).get(0).getIndicatorCode());
        assertEquals("新增二级", indicatorDao.query(secondLevel).get(0).getIndicatorName());

        execute("DELETE FROM TSGZ_INDICATOR WHERE INDICATOR_CODE IN ('9050000', '9050100')");

        assertFalse(formCodes(indicatorDao.query(firstLevel)).contains("9050000"));
        assertFalse(formCodes(indicatorDao.query(secondLevel)).contains("9050100"));
        assertFalse(formCodes(indicatorDao.selectHistoryForms("定期")).contains("9050100"));
    }

    @Test
    void firstAndSecondLevelNamesAreReadFromCatalogForHistoryDisplay() throws Exception {
        notice("RENAMED", "ORG-A", "2026", "1060000;1020100", "NON_SUBMITTED");
        execute("UPDATE TSGZ_INDICATOR SET INDICATOR_NAME = '系统整表新名称' WHERE INDICATOR_CODE = '1060000'");
        execute("UPDATE TSGZ_INDICATOR SET INDICATOR_NAME = '人员投入新名称' WHERE INDICATOR_CODE = '1020100'");

        assertEquals("系统整表新名称;人员投入新名称",
                service.selectReportList(query("2026")).get(0).getSelectedFormNames());

        // 删除定义不改写既有通知范围；展示回退到原编码，不凭空恢复旧名称。
        execute("DELETE FROM TSGZ_INDICATOR WHERE INDICATOR_CODE = '1020100'");
        assertEquals("系统整表新名称;1020100",
                service.selectReportList(query("2026")).get(0).getSelectedFormNames());
    }

    @Test
    void genericQueriesUseCurrentDatabaseLevelAndFrequency() throws Exception {
        execute("UPDATE TSGZ_INDICATOR SET INDICATOR_LEVEL = '3' WHERE INDICATOR_CODE = '1020100'");
        execute("UPDATE TSGZ_INDICATOR SET UPDATE_FREQUENCY = '变更' WHERE INDICATOR_CODE = '1020200'");

        assertFalse(formCodes(indicatorDao.query(IndicatorQueryDTO.builder()
                .indicatorLevel("2").updateFrequency("定期").build())).contains("1020100"));
        assertTrue(formCodes(indicatorDao.query(IndicatorQueryDTO.builder()
                .indicatorLevel("3").updateFrequency("定期").build())).contains("1020100"));
        assertFalse(formCodes(indicatorDao.selectHistoryForms("定期")).contains("1020200"));
        assertTrue(formCodes(indicatorDao.selectHistoryForms("变更")).contains("1020200"));
    }

    @Test
    void realtimeHistoryUsesNewSecondLevelAndDropsItWhenDefinitionIsDeleted() throws Exception {
        realtime(91, "ORG-A", "2026", "000001", "PASS", "2026-10-01T10:00:00");
        execute("INSERT INTO TSGZ_INDICATOR VALUES "
                + "('9050000', '新增一级', '1', '混合', 90, NULL),"
                + "('9050200', '新增变更二级', '2', '变更', 91, '9050000')");

        ReportListVo added = service.selectReportList(query("2026")).get(0);
        assertTrue(added.getSelectedForm().endsWith(";9050200"));
        assertTrue(added.getSelectedFormNames().endsWith(";新增变更二级"));

        execute("DELETE FROM TSGZ_INDICATOR WHERE INDICATOR_CODE = '9050200'");

        ReportListVo deleted = service.selectReportList(query("2026")).get(0);
        assertFalse(deleted.getSelectedForm().contains("9050200"));
        assertFalse(deleted.getSelectedFormNames().contains("新增变更二级"));
    }

    @ParameterizedTest
    @CsvSource({"1010000,变更", "1030000,定期", "1060000,定期", "1080000,变更", "1100000,定期", "1090000,定期"})
    void wholeFormChapterMembershipFollowsParentCodeInsteadOfCodePrefix(String parent, String frequency) throws Exception {
        execute("INSERT INTO TSGZ_INDICATOR VALUES "
                + "('9050000', '普通一级', '1', '混合', 90, NULL),"
                + "('9050100', '新章节', '2', ?, 91, '9050000')", frequency);
        assertTrue(formCodes(indicatorDao.selectHistoryForms(frequency)).contains("9050100"));

        execute("UPDATE TSGZ_INDICATOR SET PARENT_CODE = ? WHERE INDICATOR_CODE = '9050100'", parent);

        assertFalse(formCodes(indicatorDao.selectHistoryForms(frequency)).contains("9050100"));
        assertTrue(formCodes(indicatorDao.query(IndicatorQueryDTO.builder()
                .indicatorLevel("2").updateFrequency(frequency).build())).contains("9050100"));

        execute("UPDATE TSGZ_INDICATOR SET PARENT_CODE = '9050000' WHERE INDICATOR_CODE = '9050100'");
        assertTrue(formCodes(indicatorDao.selectHistoryForms(frequency)).contains("9050100"));
    }

    @Test
    void ordinarySecondLevelIsNotExcludedJustBecauseItsCodeLooksLikeWholeFormPrefix() throws Exception {
        execute("INSERT INTO TSGZ_INDICATOR VALUES ('1069900', '普通新增二级', '2', '定期', 90, '1020000')");

        assertTrue(formCodes(indicatorDao.selectHistoryForms("定期")).contains("1069900"));
    }

    @Test
    void parentWindowQueriesProjectMetadataInsteadOfWholeBusinessSnapshots() {
        String sql = session.getConfiguration()
                .getMappedStatement(IndicatorDataDao.class.getName() + ".selectReportList")
                .getBoundSql(Map.of("query", query("2026"))).getSql()
                .replaceAll("\\s+", "").toLowerCase(Locale.ROOT);

        assertFalse(sql.contains("ar.*"));
        assertFalse(sql.contains("rr.*"));
        assertTrue(sql.contains("orderbysaved.report_versiondesc,saved.recordiddesc"));
        assertTrue(sql.contains("orderbyrr.report_versiondesc,rr.iddesc"));
    }

    @Test
    void metadataOnlyWindowQueriesKeepLatestVersionIdTieBreakAndAllSavedChildren() throws Exception {
        notice("TIE", "ORG-A", "2026", "1060000", "NON_SUBMITTED");
        annual(101, "TIE", "ORG-A", "2026", "000001", "PASS", "2026-10-01T10:00:00");
        annual(102, "TIE", "ORG-A", "2026", "000001", "REJECT", "2026-10-02T10:00:00");
        realtime(103, "ORG-A", "2026", "000002", "PASS", "2026-10-03T10:00:00");
        realtime(104, "ORG-A", "2026", "000002", "SUBMITTED", "2026-10-04T10:00:00");

        List<ReportListVo> rows = service.selectReportList(query("2026"));

        assertEquals(List.of("REALTIME:RT-2026", "NOTICE:TIE"), keys(rows));
        assertEquals("SUBMITTED", rows.get(0).getStatus());
        assertEquals("000002", rows.get(0).getReportVersion());
        assertEquals(List.of(104L, 103L), ids(rows.get(0).getChildren()));
        assertEquals("REJECT", rows.get(1).getStatus());
        assertEquals("000001", rows.get(1).getReportVersion());
        assertEquals(List.of(102L, 101L), ids(rows.get(1).getChildren()));
        assertEquals("R-REFERENCE", rows.get(1).getRealTimeVersion());
        assertEquals("{\"1060600\":\"000007\"}", rows.get(0).getAnnualVersion());
    }

    private static List<String> formCodes(List<IndicatorQueryVo> forms) {
        return forms.stream().map(IndicatorQueryVo::getIndicatorCode).collect(Collectors.toList());
    }

    private static ReportListQuery query(String year) {
        ReportListQuery query = new ReportListQuery();
        query.setOrgCode("ORG-A");
        query.setReportYear(year);
        return query;
    }

    @Test
    void frequencyMigrationProducesTwentyThreeUnitsAndExcludesInternalValues() throws Exception {
        execute("DELETE FROM TSGZ_INDICATOR");
        for (String code : List.of("1010000", "1020000", "1030000", "1060000", "1080000", "1090000",
                "1100000", "1120000", "2010000", "2020000", "3010000")) {
            String frequency = List.of("1010000", "1080000").contains(code)
                    ? "变更" : List.of("1020000", "1120000", "2020000").contains(code) ? "混合" : "定期";
            execute("INSERT INTO TSGZ_INDICATOR VALUES (?, ?, '1', ?, ?, NULL)",
                    code, code, frequency, Integer.parseInt(code));
        }
        List<String> periodic = List.of("1020100", "1020200", "1030000", "1060000", "1090000", "1100000",
                "1120100", "1120200", "1120400", "1120500", "2010100", "2010200", "2010300", "2010400",
                "2010500", "2020100", "3010000");
        List<String> change = List.of("1010000", "1020300", "1020400", "1080000", "1120300", "2020200");
        for (String code : java.util.stream.Stream.concat(periodic.stream(), change.stream())
                .filter(code -> !code.endsWith("0000")).toList()) {
            execute("INSERT INTO TSGZ_INDICATOR VALUES (?, ?, '2', ?, ?, ?)", code, code,
                    periodic.contains(code) ? "定期" : "变更", Integer.parseInt(code), code.substring(0, 3) + "0000");
        }
        for (String parent : List.of("1010000", "1030000", "1060000", "1080000", "1090000", "1100000")) {
            String code = parent.substring(0, 3) + "0101";
            execute("INSERT INTO TSGZ_INDICATOR VALUES (?, ?, '2', ?, ?, ?)", code, code,
                    List.of("1010000", "1080000").contains(parent) ? "变更" : "定期", 1, parent);
        }
        execute("INSERT INTO TSGZ_INDICATOR VALUES ('2010201', '三级字段', '3', '定期', 1, '2010200')");

        // 重现开发环境旧频率，然后执行实际升级脚本，不能只用已更新的模拟目录。
        execute("UPDATE TSGZ_INDICATOR SET UPDATE_FREQUENCY = '变更' WHERE INDICATOR_CODE IN "
                + "('1090000','1120100','1120200','1120400','1120500',"
                + "'2010100','2010200','2010300','2010400') OR PARENT_CODE = '1090000'");
        execute("UPDATE TSGZ_INDICATOR SET UPDATE_FREQUENCY = '变更' WHERE INDICATOR_CODE = '1120000'");
        execute("UPDATE TSGZ_INDICATOR SET UPDATE_FREQUENCY = '混合' WHERE INDICATOR_CODE = '2010000'");
        for (String parent : List.of("1090100", "1090200", "1090300", "1120100", "1120200",
                "1120300", "1120400", "1120500", "2010100", "2010300", "2010400")) {
            execute("INSERT INTO TSGZ_INDICATOR VALUES (?, ?, '3', '变更', 1, ?)",
                    parent.substring(0, 5) + "99", "频率回归字段", parent);
        }
        execute("UPDATE TSGZ_INDICATOR SET UPDATE_FREQUENCY = '变更' WHERE INDICATOR_CODE = '2010201'");
        String migration = java.nio.file.Files.readString(java.nio.file.Path.of(
                "src/main/java/com/szkingdom/module/dataReport/sql/V1_0_1_20261117_170000__update_indicator_frequency.sql"));
        // 连续执行两次，验证脚本可重复执行，不增删定义。
        for (int pass = 0; pass < 2; pass++) {
            for (String sql : migration.replaceAll("(?m)^--.*$", "").split(";")) {
                if (!sql.isBlank()) execute(sql);
            }
        }
        assertEquals("混合", indicatorDao.getUpdateFrequency("1120000"));
        assertEquals("定期", indicatorDao.getUpdateFrequency("2010000"));
        assertEquals("定期", indicatorDao.getUpdateFrequency("2010201"));
        for (String parent : List.of("1090100", "1090200", "1090300", "1120100", "1120200",
                "1120400", "1120500", "2010100", "2010300", "2010400")) {
            assertEquals("定期", indicatorDao.getUpdateFrequency(parent.substring(0, 5) + "99"));
        }
        assertEquals("变更", indicatorDao.getUpdateFrequency("1120399"));

        List<String> expected = java.util.stream.Stream.concat(periodic.stream(), change.stream()).sorted().toList();
        assertEquals(23, expected.size());
        assertEquals(expected, indicatorDao.selectNoticeFormCodesForUpdate());
        assertEquals(periodic.stream().sorted().toList(),
                formCodes(indicatorDao.selectHistoryForms("定期")).stream().sorted().toList());
        assertEquals(change.stream().sorted().toList(),
                formCodes(indicatorDao.selectHistoryForms("变更")).stream().sorted().toList());
        execute("INSERT INTO TSGZ_INDICATOR VALUES ('9990100', '孤立二级', '2', '变更', 1, '9990000')");
        assertEquals(expected, indicatorDao.selectNoticeFormCodesForUpdate());
        // 新增/改名的普通二级由目录决定，不依赖固定的23项编码白名单。
        execute("INSERT INTO TSGZ_INDICATOR VALUES ('7771234', '新增变更表单', '2', '变更', 2, '1120000')");
        assertTrue(indicatorDao.selectNoticeFormCodesForUpdate().contains("7771234"));
        execute("DELETE FROM TSGZ_INDICATOR WHERE INDICATOR_CODE = '1120100'");
        assertFalse(indicatorDao.selectNoticeFormCodesForUpdate().contains("1120100"));
    }

    @Test
    void autonomousHistoryUsesTaskIdAndExcludesRealNoticeSnapshots() throws Exception {
        notice("N1", "ORG-A", "2026", "1090000", "SUBMITTED");
        realtime(201, "ORG-A", "2026", "000001", "PASS", "2026-10-01T10:00:00");
        realtime(202, "ORG-A", "2026", "000002", "REJECT", "2026-10-02T10:00:00");
        noticeRealtime(203, "N1", "ORG-A", "2026", "999999", "SUBMITTED", "2026-10-03T10:00:00");

        List<ReportListVo> rows = service.selectReportList(query("2026"));

        assertEquals(List.of("NOTICE:N1", "REALTIME:RT-2026"), keys(rows));
        ReportListVo autonomous = rows.get(1);
        assertEquals("000002", autonomous.getReportVersion());
        assertEquals("REJECT", autonomous.getStatus());
        assertEquals("RT-2026", autonomous.getNoticeId());
        assertEquals(List.of(202L, 201L), ids(autonomous.getChildren()));
        assertEquals(List.of(203L), ids(rows.get(0).getChildren()));
        assertEquals("1090000", rows.get(0).getSelectedForm());
        assertEquals("生成式人工智能（大语言模型）", rows.get(0).getSelectedFormNames());
    }

    @Test
    void realtimeOnlyHistoricalNoticeHasRealChildrenWithoutCreatingAutonomousParent() throws Exception {
        notice("OLD", "ORG-A", "2001", "1090000;2020200", "PASS");
        notice("UNSAVED", "ORG-A", "2000", "1090000", "NON_SUBMITTED");
        noticeRealtime(211, "OLD", "ORG-A", "2001", "000001", "REJECT", "2026-10-01T10:00:00");
        noticeRealtime(212, "OLD", "ORG-A", "2001", "000002", "PASS", "2026-10-02T10:00:00");

        List<ReportListVo> rows = service.selectReportList(query(null));

        assertEquals(List.of("NOTICE:OLD", "NOTICE:UNSAVED"), keys(rows));
        ReportListVo parent = rows.get(0);
        assertEquals("2001", parent.getReportYear());
        assertEquals("000002", parent.getReportVersion());
        assertEquals("PASS", parent.getStatus());
        assertNull(parent.getRecordId());
        assertEquals(List.of(212L, 211L), ids(parent.getChildren()));
        ReportListVo child = parent.getChildren().get(0);
        assertNull(child.getAnnualRecordId());
        assertEquals(212L, child.getRealtimeRecordId());
        assertEquals("sub版本2", child.getSubVersionName());
        assertEquals("{\"1060600\":\"000007\"}", child.getAnnualVersion());
        assertEquals("生成式人工智能（大语言模型）;重大变更记录", child.getSelectedFormNames());
        assertTrue(rows.get(1).getChildren().isEmpty());
        assertNull(rows.get(1).getReportVersion());
    }

    @Test
    void mixedNoticePairsOnlySharedVersionsAndPreservesBothPhysicalIdsAndSnapshotLinks() throws Exception {
        notice("MIX", "ORG-A", "2024", "1020100;1090000", "PASS");
        annual(221, "MIX", "ORG-A", "2024", "000001", "REJECT", "2026-10-01T10:00:00");
        annual(222, "MIX", "ORG-A", "2024", "000003", "PASS", "2026-10-03T10:00:00");
        noticeRealtime(221, "MIX", "ORG-A", "2024", "000001", "REJECT", "2026-10-01T10:00:00");
        noticeRealtime(222, "MIX", "ORG-A", "2024", "000002", "NON_SUBMITTED", "2026-10-02T10:00:00");
        noticeRealtime(223, "MIX", "ORG-A", "2024", "000003", "PASS", "2026-10-03T11:00:00");

        ReportListVo parent = service.selectReportList(query("2024")).get(0);

        assertEquals("NOTICE:MIX", parent.getVersionKey());
        assertEquals("000003", parent.getReportVersion());
        assertEquals(LocalDateTime.parse("2026-10-03T11:00:00"), parent.getUpdateTime());
        assertEquals(List.of("000003", "000002", "000001"), parent.getChildren().stream()
                .map(ReportListVo::getReportVersion).toList());
        assertEquals(3, parent.getChildren().size());
        ReportListVo newest = parent.getChildren().get(0);
        assertEquals(222L, newest.getRecordId());
        assertEquals(222L, newest.getAnnualRecordId());
        assertEquals(223L, newest.getRealtimeRecordId());
        assertEquals("R-REFERENCE", newest.getRealTimeVersion());
        assertEquals("{\"1060600\":\"000007\"}", newest.getAnnualVersion());
        assertEquals("人员投入;生成式人工智能（大语言模型）", newest.getSelectedFormNames());
        assertNull(parent.getChildren().get(1).getAnnualRecordId());
        assertEquals(222L, parent.getChildren().get(1).getRealtimeRecordId());
        assertEquals("sub版本3", newest.getSubVersionName());
        assertEquals("sub版本1", parent.getChildren().get(2).getSubVersionName());
    }

    @Test
    void noticeRecordsNeverPairAcrossInstitutionsYearsOrNoticesAndAutonomousTaskRemainsIndependent() throws Exception {
        notice("N1", "ORG-A", "2024", "1020100;1090000", "NON_SUBMITTED");
        notice("N2", "ORG-A", "2024", "1090000", "NON_SUBMITTED");
        notice("OTHER", "ORG-B", "2024", "1090000", "NON_SUBMITTED");
        annual(231, "N1", "ORG-A", "2024", "000001", "PASS", "2026-10-01T10:00:00");
        noticeRealtime(231, "N1", "ORG-B", "2024", "000001", "REJECT", "2026-10-02T10:00:00");
        noticeRealtime(232, "N1", "ORG-A", "2023", "000001", "REJECT", "2026-10-03T10:00:00");
        noticeRealtime(233, "N2", "ORG-A", "2024", "000001", "SUBMITTED", "2026-10-04T10:00:00");
        noticeRealtime(234, "OTHER", "ORG-A", "2024", "999999", "REJECT", "2026-10-05T10:00:00");
        noticeRealtime(235, "MISSING", "ORG-A", "2024", "999999", "REJECT", "2026-10-06T10:00:00");

        List<ReportListVo> rows = service.selectReportList(query("2024"));

        assertEquals(List.of("REALTIME:MISSING", "NOTICE:N2", "NOTICE:N1"), keys(rows));
        assertEquals(List.of(235L), ids(rows.get(0).getChildren()));
        assertEquals(List.of(233L), ids(rows.get(1).getChildren()));
        assertEquals(List.of(231L), ids(rows.get(2).getChildren()));
        assertNull(rows.get(2).getChildren().get(0).getRealtimeRecordId());
        assertTrue(dao.selectReportSubList(List.of("N1"), List.of(), "ORG-A", "2023").isEmpty());
        assertEquals(1, dao.selectReportSubList(List.of("N1"), List.of(), "ORG-A", null).size());
    }

    @Test
    void realtimeNoticeUsesSameSealedParentAndLatestStateFiltersWithoutRewritingOlderChildren() throws Exception {
        notice("SEALED", "ORG-A", "2024", "1090000", "SEALED");
        noticeRealtime(241, "SEALED", "ORG-A", "2024", "000001", "REJECT", "2026-10-01T10:00:00");
        noticeRealtime(242, "SEALED", "ORG-A", "2024", "000002", "PASS", "2026-10-02T10:00:00");
        ReportListQuery request = query("2024");
        request.setAuditStatus("SEALED");
        request.setStartTime(LocalDateTime.parse("2026-10-02T00:00:00"));
        request.setEndTime(LocalDateTime.parse("2026-10-03T00:00:00"));

        ReportListVo parent = service.selectReportList(request).get(0);

        assertEquals("SEALED", parent.getStatus());
        assertEquals(List.of(242L, 241L), ids(parent.getChildren()));
        assertEquals("PASS", parent.getChildren().get(0).getStatus());
        assertEquals("REJECT", parent.getChildren().get(1).getStatus());
        request.setAuditStatus("REJECT");
        assertTrue(service.selectReportList(request).isEmpty());
        assertTrue(dao.selectReportSubList(List.of(), List.of(), "ORG-A", null).isEmpty());
    }

    @Test
    void portalValuesRemainDefinitionsButHistoryScopeUsesOnlyWholePortal() throws Exception {
        execute("INSERT INTO TSGZ_INDICATOR VALUES ('1080000', '门户网站', '1', '变更', 90, NULL)");
        for (int index = 1; index <= 6; index++) {
            execute("INSERT INTO TSGZ_INDICATOR VALUES (?, '门户字段', '2', '变更', ?, '1080000')",
                    "108010" + index, 90 + index);
        }
        notice("PORTAL", "ORG-A", "2024", "1080000", "PASS");
        noticeRealtime(251, "PORTAL", "ORG-A", "2024", "000001", "PASS", "2026-10-01T10:00:00");
        List<String> scope = formCodes(indicatorDao.selectHistoryForms("变更"));
        assertTrue(scope.contains("1080000"));
        assertFalse(scope.stream().anyMatch(code -> code.startsWith("10801")));
        ReportListVo parent = service.selectReportList(query("2024")).get(0);
        assertEquals("1080000", parent.getSelectedForm());
        assertEquals("门户网站", parent.getSelectedFormNames());
        assertEquals("门户网站", parent.getChildren().get(0).getSelectedFormNames());
    }

    @Test
    void monthlyHistoryKeepsParentAndSnapshotPeriodsWithoutChangingAnnualIdentity() throws Exception {
        notice("MONTH", "ORG-A", "2026", "1030000", "PASS");
        execute("UPDATE TSGZ_NOTICE_INFO SET START_MONTH = '2026-01', END_MONTH = '2026-06' WHERE NOTICE_ID = 'MONTH'");
        annual(99, "MONTH", "ORG-A", "2026", "000001", "PASS", "2026-10-01T10:00:00");
        var row = service.selectReportList(query("2026")).get(0);
        assertEquals("2026", row.getReportYear());
        assertEquals("2026-01", row.getStartMonth());
        assertEquals("2026-06", row.getEndMonth());
        assertEquals("2026-01", row.getChildren().get(0).getStartMonth());
        assertEquals("2026-06", row.getChildren().get(0).getEndMonth());
        assertEquals("NOTICE:MONTH", row.getVersionKey());
    }

    @Test
    void regulatorReportListReturnsMonthlyPeriodFromNoticeMaster() throws Exception {
        execute("ALTER TABLE koca_org_info_base ADD COLUMN org_type VARCHAR(32)");
        execute("ALTER TABLE koca_org_info_base ADD COLUMN csrc_region_name VARCHAR(100)");
        execute("CREATE TABLE koca_sys_dictionary_item (dict_code VARCHAR(32), dict_item VARCHAR(32), dict_item_name VARCHAR(100))");
        execute("ALTER TABLE TSGZ_NOTICE_ORG_INFO ADD COLUMN updated_at TIMESTAMP");
        execute("ALTER TABLE TSGZ_NOTICE_ORG_INFO ADD COLUMN report_year CHAR(4)");
        notice("MONTH", "ORG-A", "2026", "1030000", "PASS");
        execute("UPDATE TSGZ_NOTICE_ORG_INFO SET report_year = '2026'");
        execute("UPDATE TSGZ_NOTICE_INFO SET START_MONTH = '2026-01', END_MONTH = '2026-06' WHERE NOTICE_ID = 'MONTH'");
        annual(99, "MONTH", "ORG-A", "2026", "000001", "PASS", "2026-10-01T10:00:00");
        var request = new com.szkingdom.module.dataReport.vo.request.RegulatorReportListQuery();
        var row = dao.selectRegulatorReportList(request).get(0);
        assertEquals("2026", row.getReportYear());
        assertEquals("2026-01", row.getStartMonth());
        assertEquals("2026-06", row.getEndMonth());
    }

    @ParameterizedTest
    @CsvSource({"true", "false"})
    void regulatorRealtimeListExcludesNoticeSnapshotsBeforeChoosingLatest(boolean hasAutonomousRecord) throws Exception {
        execute("ALTER TABLE koca_org_info_base ADD COLUMN org_type VARCHAR(32)");
        execute("ALTER TABLE koca_org_info_base ADD COLUMN csrc_region_name VARCHAR(100)");
        execute("CREATE TABLE koca_sys_dictionary_item (dict_code VARCHAR(32), dict_item VARCHAR(32), dict_item_name VARCHAR(100))");
        execute("ALTER TABLE TSGZ_NOTICE_ORG_INFO ADD COLUMN updated_at TIMESTAMP");
        execute("ALTER TABLE TSGZ_NOTICE_ORG_INFO ADD COLUMN report_year CHAR(4)");
        String noticeId = "1569306138015567945";
        notice(noticeId, "ORG-A", "2026", "1030000;1010000", "PASS");
        execute("UPDATE TSGZ_NOTICE_ORG_INFO SET report_year = '2026'");
        annual(2062, noticeId, "ORG-A", "2026", "1794215301683", "PASS", "2026-11-10T10:29:20");
        noticeRealtime(2802, noticeId, "ORG-A", "2026", "1794215301683", "PASS", "2026-11-10T09:46:36");
        if (hasAutonomousRecord) {
            realtime(846, "ORG-A", "2026", "1793844864776", "PASS", "2026-11-05T10:11:28");
            realtime(847, "ORG-A", "2026", "1793844871183", "PASS", "2026-11-05T14:55:59");
        }

        var request = new com.szkingdom.module.dataReport.vo.request.RegulatorReportListQuery();
        request.setReportYear("2026");
        request.setOrgNameOrCode("ORG-A");
        var rows = dao.selectRegulatorReportList(request);
        assertEquals(hasAutonomousRecord ? 2 : 1, rows.size());
        var noticeRow = rows.stream().filter(row -> "NOTICE".equals(row.getVersionType())).findFirst().orElseThrow();
        assertEquals(noticeId, noticeRow.getNoticeId());
        assertEquals(2062L, noticeRow.getRecordId());
        assertEquals("1794215301683", noticeRow.getReportVersion());

        request.setVersionType("REALTIME");
        var realtimeRows = dao.selectRegulatorReportList(request);
        assertEquals(hasAutonomousRecord ? 1 : 0, realtimeRows.size());
        if (hasAutonomousRecord) {
            var realtimeRow = realtimeRows.get(0);
            assertEquals("RT-2026", realtimeRow.getNoticeId());
            assertEquals(847L, realtimeRow.getRecordId());
            assertEquals("1793844871183", realtimeRow.getReportVersion());
            assertEquals(LocalDateTime.parse("2026-11-05T14:55:59"), realtimeRow.getUpdateTime());
        }
    }

    @Test
    void autonomousTasksInSameYearKeepSeparateParentsAndAllTheirOwnDraftVersions() throws Exception {
        realtime(9001, "ORG-A", "2026", "000001", "REJECT", "2026-11-01T10:00:00");
        realtime(9002, "ORG-A", "2026", "000002", "NON_SUBMITTED", "2026-11-02T10:00:00");
        realtime(9003, "ORG-A", "2026", "000003", "PASS", "2026-11-03T10:00:00");
        execute("UPDATE TSGZ_REALTIME_INDICATOR_REPORT_RECORD SET NOTICE_ID = 'TASK-A', TITLE = '机构自主任务A' WHERE ID IN (9001, 9002)");
        execute("UPDATE TSGZ_REALTIME_INDICATOR_REPORT_RECORD SET NOTICE_ID = 'TASK-B', TITLE = '机构自主任务B' WHERE ID = 9003");
        notice("NOTICE-C", "ORG-A", "2026", "1010000", "SUBMITTED");
        noticeRealtime(9004, "NOTICE-C", "ORG-A", "2026", "000004", "SUBMITTED", "2026-11-04T10:00:00");

        List<ReportListVo> rows = service.selectReportList(query("2026"));
        assertEquals(List.of("NOTICE:NOTICE-C", "REALTIME:TASK-B", "REALTIME:TASK-A"), keys(rows));
        ReportListVo taskA = rows.get(2);
        assertEquals("TASK-A", taskA.getNoticeId());
        assertEquals("机构自主任务A", taskA.getVersionName());
        assertEquals("NON_SUBMITTED", taskA.getStatus());
        assertEquals(List.of(9002L, 9001L), ids(taskA.getChildren()));
        assertEquals(List.of(9003L), ids(rows.get(1).getChildren()));
        assertEquals(List.of(9004L), ids(rows.get(0).getChildren()));
        assertTrue(taskA.getChildren().stream().allMatch(child -> "TASK-A".equals(child.getNoticeId())
                && "机构自主任务A".equals(child.getVersionName())));

        // 模拟仅有一个父任务在当前分页中，不能把同年度另一任务的子版本带入。
        assertEquals(List.of(9002L, 9001L), ids(dao.selectReportSubList(
                List.of(), List.of("TASK-A"), "ORG-A", "2026")));
        ReportListQuery filtered = query("2026");
        filtered.setAuditStatus("PASS");
        assertEquals(List.of("REALTIME:TASK-B"), keys(service.selectReportList(filtered)));
    }

    @Test
    void regulatorKeepsLatestSubmittedVersionPerAutonomousTaskBeforeFilteringResults() throws Exception {
        execute("ALTER TABLE koca_org_info_base ADD COLUMN org_type VARCHAR(32)");
        execute("ALTER TABLE koca_org_info_base ADD COLUMN csrc_region_name VARCHAR(100)");
        execute("CREATE TABLE koca_sys_dictionary_item (dict_code VARCHAR(32), dict_item VARCHAR(32), dict_item_name VARCHAR(100))");
        execute("ALTER TABLE TSGZ_NOTICE_ORG_INFO ADD COLUMN updated_at TIMESTAMP");
        execute("ALTER TABLE TSGZ_NOTICE_ORG_INFO ADD COLUMN report_year CHAR(4)");
        realtime(9101, "ORG-A", "2026", "000001", "REJECT", "2026-11-01T10:00:00");
        realtime(9102, "ORG-A", "2026", "000002", "NON_SUBMITTED", "2026-11-02T10:00:00");
        realtime(9103, "ORG-A", "2026", "000003", "PASS", "2026-11-03T10:00:00");
        realtime(9104, "ORG-A", "2026", "000004", "SUBMITTED", "2026-11-04T10:00:00");
        realtime(9105, "ORG-A", "2026", "000005", "OVERDUE", "2026-11-05T10:00:00");
        realtime(9106, "ORG-A", "2026", "000006", "NON_SUBMITTED", "2026-11-06T10:00:00");
        realtime(9107, "ORG-B", "2026", "000007", "PASS", "2026-11-07T10:00:00");
        realtime(9108, "ORG-A", "2025", "000008", "PASS", "2025-11-08T10:00:00");
        execute("UPDATE TSGZ_REALTIME_INDICATOR_REPORT_RECORD SET NOTICE_ID = 'TASK-A', TITLE = '任务A' WHERE ID IN (9101, 9102)");
        execute("UPDATE TSGZ_REALTIME_INDICATOR_REPORT_RECORD SET NOTICE_ID = 'TASK-B', TITLE = '任务B' WHERE ID IN (9103, 9104, 9105)");
        execute("UPDATE TSGZ_REALTIME_INDICATOR_REPORT_RECORD SET NOTICE_ID = 'DRAFT-ONLY' WHERE ID = 9106");
        notice("NOTICE-C", "ORG-A", "2026", "1010000", "PASS");
        noticeRealtime(9109, "NOTICE-C", "ORG-A", "2026", "999999", "PASS", "2026-11-09T10:00:00");

        var request = new com.szkingdom.module.dataReport.vo.request.RegulatorReportListQuery();
        request.setVersionType("REALTIME");
        request.setReportYear("2026");
        request.setOrgNameOrCode("ORG-A");
        var rows = dao.selectRegulatorReportList(request);
        assertEquals(List.of(9104L, 9101L), rows.stream().map(row -> row.getRecordId()).toList());
        assertEquals(List.of("TASK-B", "TASK-A"), rows.stream().map(row -> row.getNoticeId()).toList());
        assertEquals(List.of("任务B", "任务A"), rows.stream().map(row -> row.getTitle()).toList());
        assertEquals("REJECT", rows.get(1).getStatus());
        request.setAuditStatus("PASS");
        assertTrue(dao.selectRegulatorReportList(request).isEmpty());
        request.setAuditStatus(null);
        request.setNoticeId("TASK-A");
        assertEquals(9101L, dao.selectRegulatorReportList(request).get(0).getRecordId());
    }

    @Test
    void regulatorReturnsCompleteTaskMetadataAndOpinionFromTheSelectedSubmittedVersion() throws Exception {
        execute("ALTER TABLE koca_org_info_base ADD COLUMN org_type VARCHAR(32)");
        execute("ALTER TABLE koca_org_info_base ADD COLUMN csrc_region_name VARCHAR(100)");
        execute("UPDATE koca_org_info_base SET csrc_region_name = '辖区A'");
        execute("CREATE TABLE koca_sys_dictionary_item (dict_code VARCHAR(32), dict_item VARCHAR(32), dict_item_name VARCHAR(100))");
        execute("ALTER TABLE TSGZ_NOTICE_ORG_INFO ADD COLUMN updated_at TIMESTAMP");
        execute("ALTER TABLE TSGZ_NOTICE_ORG_INFO ADD COLUMN report_year CHAR(4)");
        notice("MIXED", "ORG-A", "2026", "1020100;1020300;3010000", "REJECT");
        execute("UPDATE TSGZ_NOTICE_ORG_INFO SET report_year = '2026'");
        execute("UPDATE TSGZ_NOTICE_INFO SET start_month = '2026-01', end_month = '2026-06', "
                + "start_time = TIMESTAMP '2026-07-01 00:00:00', deadline_time = TIMESTAMP '2026-07-31 23:59:59'");
        annual(9201, "MIXED", "ORG-A", "2026", "000001", "REJECT", "2026-07-02T10:00:00");
        annual(9202, "MIXED", "ORG-A", "2026", "000002", "NON_SUBMITTED", "2026-07-03T10:00:00");
        noticeRealtime(9203, "MIXED", "ORG-A", "2026", "000001", "REJECT", "2026-07-02T10:00:00");
        noticeRealtime(9204, "MIXED", "ORG-A", "2026", "000002", "NON_SUBMITTED", "2026-07-03T10:00:00");
        execute("UPDATE TSGZ_ANNUAL_INDICATOR_REPORT_RECORD SET audit_option = NULL WHERE ID = 9201");
        execute("UPDATE TSGZ_REALTIME_INDICATOR_REPORT_RECORD SET audit_option = '同版本审批意见' WHERE ID = 9203");
        execute("UPDATE TSGZ_REALTIME_INDICATOR_REPORT_RECORD SET audit_option = '其他版本不可借用' WHERE ID = 9204");
        realtime(9205, "ORG-A", "2026", "000003", "REJECT", "2026-07-04T10:00:00");
        realtime(9206, "ORG-A", "2026", "000004", "NON_SUBMITTED", "2026-07-05T10:00:00");
        execute("UPDATE TSGZ_REALTIME_INDICATOR_REPORT_RECORD SET audit_option = '自主驳回意见' WHERE ID = 9205");

        var request = new com.szkingdom.module.dataReport.vo.request.RegulatorReportListQuery();
        request.setCsrcRegionName("辖区A");
        var rows = service.getRegulatorReportList(request);
        assertEquals(2, rows.size());
        var autonomous = rows.stream().filter(row -> "REALTIME".equals(row.getVersionType())).findFirst().orElseThrow();
        assertEquals("自主任务2026", autonomous.getTitle());
        assertEquals("2026", autonomous.getReportYear());
        assertEquals("000003", autonomous.getReportVersion());
        assertEquals("自主驳回意见", autonomous.getAuditOption());
        assertNull(autonomous.getStartTime());
        assertNull(autonomous.getDeadlineTime());
        assertEquals("1020300;2020200", autonomous.getSelectedForm());
        assertEquals("分管信息技术的公司领导;重大变更记录", autonomous.getSelectedFormNames());
        var mixed = rows.stream().filter(row -> "NOTICE".equals(row.getVersionType())).findFirst().orElseThrow();
        assertEquals("通知MIXED", mixed.getTitle());
        assertEquals("000001", mixed.getReportVersion());
        assertEquals("2026-01", mixed.getStartMonth());
        assertEquals("2026-06", mixed.getEndMonth());
        assertEquals(LocalDateTime.parse("2026-07-01T00:00:00"), mixed.getStartTime());
        assertEquals(LocalDateTime.parse("2026-07-31T23:59:59"), mixed.getDeadlineTime());
        assertEquals("1020100;1020300;3010000", mixed.getSelectedForm());
        assertEquals("人员投入;分管信息技术的公司领导;其他", mixed.getSelectedFormNames());
        assertEquals("同版本审批意见", mixed.getAuditOption());
        assertEquals("REJECT", mixed.getStatus());
        assertEquals(LocalDateTime.parse("2026-07-02T10:00:00"), mixed.getUpdateTime());
        execute("UPDATE TSGZ_ANNUAL_INDICATOR_REPORT_RECORD SET audit_option = '定期侧优先' WHERE ID = 9201");
        assertEquals("定期侧优先", service.getRegulatorReportList(request).stream()
                .filter(row -> "NOTICE".equals(row.getVersionType())).findFirst().orElseThrow().getAuditOption());
    }

    private void noticeRealtime(long id, String notice, String org, String year, String version, String status, String time)
            throws Exception {
        realtime(id, org, year, version, status, time);
        execute("UPDATE TSGZ_REALTIME_INDICATOR_REPORT_RECORD SET NOTICE_ID = ? WHERE ID = ?", notice, id);
    }

    private void notice(String id, String org, String year, String forms, String status) throws Exception {
        execute("INSERT INTO TSGZ_NOTICE_INFO (NOTICE_ID, TITLE, NOTICE_TYPE, REPORT_YEAR, SELECTED_FORM) "
                + "VALUES (?, ?, 'BS_NOTICE', ?, ?)", id, "通知" + id, year, forms);
        execute("INSERT INTO TSGZ_NOTICE_ORG_INFO (NOTICE_ID, ORG_CODE, AUDIT_STATUS) VALUES (?, ?, ?)", id, org, status);
    }

    private void annual(long id, String notice, String org, String year, String version, String status, String time)
            throws Exception {
        execute("""
                INSERT INTO TSGZ_ANNUAL_INDICATOR_REPORT_RECORD
                    (ID, NOTICE_ID, ORG_CODE, REPORT_YEAR, REPORT_VERSION, AUDIT_STATUS,
                     UPDATED_AT, CREATED_AT, REAL_TIME_VERSION, AUDIT_OPTION)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'R-REFERENCE', '定期审核意见')
                """, id, notice, org, year, version, status, LocalDateTime.parse(time), LocalDateTime.parse(time));
    }

    private void realtime(long id, String org, String year, String version, String status, String time) throws Exception {
        execute("""
                INSERT INTO TSGZ_REALTIME_INDICATOR_REPORT_RECORD
                    (ID, ORG_CODE, REPORT_YEAR, REPORT_VERSION, AUDIT_STATUS,
                     UPDATED_AT, CREATED_AT, ANNUAL_VERSION, NOTICE_ID, TITLE, AUDIT_OPTION)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, '变更审核意见')
                """, id, org, year, version, status, LocalDateTime.parse(time), LocalDateTime.parse(time),
                "{\"1060600\":\"000007\"}", "RT-" + year, "自主任务" + year);
    }

    private void execute(String sql, Object... params) throws Exception {
        try (PreparedStatement statement = session.getConnection().prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                statement.setObject(i + 1, params[i]);
            }
            statement.execute();
        }
        session.clearCache();
    }

    private static List<String> keys(List<ReportListVo> rows) {
        return rows.stream().map(ReportListVo::getVersionKey).collect(Collectors.toList());
    }

    private static List<Long> ids(List<ReportListVo> rows) {
        return rows.stream().map(ReportListVo::getRecordId).collect(Collectors.toList());
    }
}
