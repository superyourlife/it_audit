package com.szkingdom.module.ledger.dao;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInterceptor;
import com.szkingdom.koca.core.protocol.page.PageList;
import com.szkingdom.koca.support.mybatis.aop.PageAdvice;
import com.szkingdom.module.ledger.model.LedgerAccessScope;
import com.szkingdom.module.ledger.service.LedgerAccessScopeService;
import com.szkingdom.module.ledger.service.impl.InstitutionAssetLedgerServiceImpl;
import com.szkingdom.module.ledger.vo.request.InstitutionAssetLedgerPageRequest;
import com.szkingdom.module.ledger.vo.request.InstitutionAssetLedgerQueryRequest;
import com.szkingdom.module.ledger.vo.response.InstitutionAssetLedgerVo;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.datasource.unpooled.UnpooledDataSource;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.*;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.BeanUtils;
import org.springframework.aop.framework.ProxyFactory;

import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.PreparedStatement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** 真实视图脚本+MyBatis XML，在一次性H2 MySQL模式运行；不连接业务库。 */
class InstitutionAssetLedgerListMapperTest {

    private SqlSession session;
    private InstitutionAssetLedgerDao dao;

    @BeforeEach
    void setUp() throws Exception {
        UnpooledDataSource dataSource = new UnpooledDataSource("org.h2.Driver",
                // 旧公共选项SQL使用value别名，H2默认将其视为保留字；MySQL允许该别名。
                "jdbc:h2:mem:asset_list_" + UUID.randomUUID()
                        + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE;NON_KEYWORDS=VALUE", "sa", "");
        Configuration configuration = new Configuration(new Environment("asset-list-test",
                new JdbcTransactionFactory(), dataSource));
        PageInterceptor pageInterceptor = new PageInterceptor();
        Properties pageProperties = new Properties();
        pageProperties.setProperty("helperDialect", "mysql");
        pageInterceptor.setProperties(pageProperties);
        configuration.addInterceptor(pageInterceptor);
        String resource = "mybatis/ledger/InstitutionAssetLedgerDao.xml";
        try (InputStream stream = Resources.getResourceAsStream(resource)) {
            new XMLMapperBuilder(stream, configuration, resource, configuration.getSqlFragments()).parse();
        }
        session = new SqlSessionFactoryBuilder().build(configuration).openSession(true);
        dao = session.getMapper(InstitutionAssetLedgerDao.class);
        execute("""
                CREATE TABLE koca_org_info_base (
                    org_code VARCHAR(32) PRIMARY KEY, org_name VARCHAR(100),
                    org_full_name VARCHAR(200), csrc_region_name VARCHAR(100),
                    org_type VARCHAR(32) DEFAULT 'ZQGS', org_tag VARCHAR(32) DEFAULT 'CUSTOM')
                """);
        execute("""
                CREATE TABLE koca_sys_dictionary_item (
                    dict_code VARCHAR(64), org_code VARCHAR(32), dict_item VARCHAR(32),
                    dict_item_name VARCHAR(100), PRIMARY KEY (dict_code, org_code, dict_item))
                """);
        execute("""
                INSERT INTO koca_sys_dictionary_item VALUES
                    ('ORG_TYPE', '-1', 'ZQGS', '证券公司'),
                    ('ORG_TYPE', '-1', 'JJGS', '基金公司'),
                    ('ORG_TYPE', '-1', 'QTHX', '其他核心机构'),
                    ('OTHER_DICT', '-1', 'ZQGS', '其他字典不参与'),
                    ('ORG_TYPE', 'TENANT', 'ZQGS', '其他租户不参与')
                """);
        execute("""
                CREATE TABLE TSGZ_INDICATOR_DATA (
                    ID BIGINT AUTO_INCREMENT PRIMARY KEY, ORG_CODE VARCHAR(32), REPORT_YEAR VARCHAR(4),
                    REPORT_PERIOD VARCHAR(16), PARENT_ID VARCHAR(32), INDICATOR_CODE VARCHAR(32),
                    INDICATOR_VALUE VARCHAR(1000), REPORT_VERSION VARCHAR(32),
                    CREATED_AT TIMESTAMP, UPDATED_AT TIMESTAMP)
                """);
        execute(Files.readString(Path.of("src/main/java/com/szkingdom/module/ledger/sql/institution_asset_ledger_view.sql")));
    }

    @AfterEach
    void tearDown() {
        PageHelper.clearPage();
        if (session != null) session.close();
    }


    @Test
    void masterOrganizationsDefinePageTotalAndExportEvenWithoutAnyKv() throws Exception {
        masterOrg("A", "机构A", "广东证监局");
        masterOrg("B", "机构B", "广东证监局");
        masterOrg("C", "机构C", "广东证监局");
        // KV中的孤立机构不能增加机构主表的条数。
        kv("ORPHAN", "2026", "1010101", "无主数据机构");
        ProxyFactory factory = new ProxyFactory(dao);
        factory.addAdvice(new PageAdvice(1000));
        InstitutionAssetLedgerDao pagedDao = (InstitutionAssetLedgerDao) factory.getProxy();
        InstitutionAssetLedgerPageRequest request = new InstitutionAssetLedgerPageRequest();
        request.setPageSize(2);
        request.setPageNum(1);
        List<InstitutionAssetLedgerVo> first = pagedDao.selectPage(request);
        request.setPageNum(2);
        List<InstitutionAssetLedgerVo> second = pagedDao.selectPage(request);

        assertEquals(3, assertInstanceOf(PageList.class, first).getTotal());
        assertEquals(List.of("A", "B"), codes(first));
        assertEquals(List.of("C"), codes(second));
        assertEquals(List.of("A", "B", "C"), codes(pagedDao.selectForExport(new InstitutionAssetLedgerQueryRequest())));
        InstitutionAssetLedgerVo empty = first.get(0);
        assertEquals("机构A", empty.getOrgName());
        assertEquals("广东证监局", empty.getCsrcRegionName());
        assertNull(empty.getReportYear());
        assertNull(empty.getUpdateTime());
        assertEquals("证券公司", empty.getOrgType());
        assertNull(empty.getSubsidiaryName());
        assertNull(empty.getItLeaderName());
        assertNull(empty.getItLeaderPhone());
        assertNull(empty.getItStaffTotal());
        assertNull(empty.getAnnualItInvestment());
        assertNull(empty.getItGovernanceCommitteeTotal());
        assertNull(empty.getItDepartmentCount());
        assertNull(empty.getItStaffRatio());
        assertNull(empty.getItInvestmentRatio());
        assertNull(empty.getImportantSystemCount());
        assertNull(empty.getMachineRoomCount());
        assertNull(empty.getCloudPlatformCount());
        assertNull(empty.getAiModelCount());
        assertNull(empty.getImportantCoreDataTotal());
        assertNull(empty.getWebsiteUrl());
    }

    @ParameterizedTest
    @CsvSource({"''", "2026"})
    void onlyCustomMasterOrganizationsEnterPageTotalsAndExportsRegardlessOfTypeOrKv(String year) throws Exception {
        org("A", "2026", "保留机构", "广东证监局", "2026-10-16T00:00:00");
        masterOrg("B", "无KV保留机构", "广东证监局");
        org("C", "2026", "有KV排除机构", "广东证监局", "2026-10-16T00:00:00");
        masterOrg("D", "无KV排除机构", "广东证监局");
        masterOrg("E", "标签为空的机构", "广东证监局");
        masterOrg("F", "标签为空字符串的机构", "广东证监局");
        execute("UPDATE koca_org_info_base SET org_tag = 'OTHER' WHERE org_code IN ('C', 'D')");
        execute("UPDATE koca_org_info_base SET org_tag = NULL WHERE org_code = 'E'");
        execute("UPDATE koca_org_info_base SET org_tag = '' WHERE org_code = 'F'");
        execute("UPDATE koca_org_info_base SET org_type = 'QTHX' WHERE org_code IN ('A', 'D')");
        execute("UPDATE koca_org_info_base SET org_type = NULL WHERE org_code = 'B'");
        // 机构主表标签为CUSTOM即可入选，机构主表或KV的类型都不决定机构范围。
        execute("UPDATE TSGZ_INDICATOR_DATA SET INDICATOR_VALUE = 'QTHX' "
                + "WHERE ORG_CODE = 'A' AND INDICATOR_CODE = '1010104'");
        ProxyFactory factory = new ProxyFactory(dao);
        factory.addAdvice(new PageAdvice(1000));
        InstitutionAssetLedgerDao pagedDao = (InstitutionAssetLedgerDao) factory.getProxy();
        InstitutionAssetLedgerPageRequest request = new InstitutionAssetLedgerPageRequest();
        request.setReportYear(year);
        request.setPageNum(1);
        request.setPageSize(1);
        List<InstitutionAssetLedgerVo> first = pagedDao.selectPage(request);
        request.setPageNum(2);
        List<InstitutionAssetLedgerVo> second = pagedDao.selectPage(request);
        assertEquals(2, assertInstanceOf(PageList.class, first).getTotal());
        assertEquals(List.of("A"), codes(first));
        assertEquals(List.of("B"), codes(second));
        InstitutionAssetLedgerQueryRequest export = new InstitutionAssetLedgerQueryRequest();
        export.setReportYear(year);
        assertEquals(List.of("A", "B"), codes(pagedDao.selectForExport(export)));
        request.setOrgCode("C");
        assertTrue(dao.selectPage(request).isEmpty());
        export.setOrgCode("C");
        assertTrue(dao.selectForExport(export).isEmpty());
    }

    @Test
    void filterOptionsOnlyIncludeValuesContributedByCustomOrganizations() throws Exception {
        org("A", "2026", "保留机构", "广东证监局", "2026-10-16T00:00:00");
        org("B", "2025", "排除机构", "上海证监局", "2026-10-16T00:00:00");
        masterOrg("C", "无KV排除机构", "北京证监局");
        execute("UPDATE koca_org_info_base SET org_tag = 'OTHER' WHERE org_code IN ('B', 'C')");
        execute("UPDATE koca_org_info_base SET org_type = 'QTHX' WHERE org_code = 'A'");
        execute("UPDATE TSGZ_INDICATOR_DATA SET INDICATOR_VALUE = '排除机构专属类型' "
                + "WHERE ORG_CODE = 'B' AND INDICATOR_CODE = '1010104'");
        assertEquals(List.of("2026"), dao.selectLedgerReportYears(null));
        assertEquals(List.of("广东证监局"), dao.selectLedgerCsrcRegionNames(null));
        assertEquals(List.of("其他核心机构"), dao.selectLedgerOrgTypes(null));
        assertTrue(dao.selectLedgerReportYears("上海证监局").isEmpty());
        assertTrue(dao.selectLedgerCsrcRegionNames("上海证监局").isEmpty());
        assertTrue(dao.selectLedgerOrgTypes("上海证监局").isEmpty());
    }

    @Test
    void masterMetadataOverridesKvForDisplaySearchScopeAndOptionsAcrossYears() throws Exception {
        org("A", "2025", "KV旧名称", "上海证监局", "2026-10-16T00:00:00");
        masterOrg("A", "当前机构全称", "广东证监局");
        execute("UPDATE koca_org_info_base SET org_name = '当前简称' WHERE org_code = 'A'");
        masterOrg("B", "未填报机构", "北京证监局");
        InstitutionAssetLedgerPageRequest request = new InstitutionAssetLedgerPageRequest();
        request.setReportYear("2025");
        request.setCsrcRegionName("广东证监局");
        request.setKeyword("当前简称");
        InstitutionAssetLedgerVo row = only(request);
        assertEquals("当前机构全称", row.getOrgName());
        assertEquals("广东证监局", row.getCsrcRegionName());
        request.setKeyword("KV旧名称");
        assertTrue(dao.selectPage(request).isEmpty());
        request.setKeyword(null);
        request.setCsrcRegionName("上海证监局");
        assertTrue(dao.selectPage(request).isEmpty());
        assertEquals(List.of("2025"), dao.selectLedgerReportYears("广东证监局"));
        assertTrue(dao.selectLedgerReportYears("上海证监局").isEmpty());
        assertEquals(List.of("证券公司"), dao.selectLedgerOrgTypes("广东证监局"));
        assertEquals(List.of("北京证监局", "广东证监局"), dao.selectLedgerCsrcRegionNames(null));
        assertEquals(List.of("北京证监局"), dao.selectLedgerCsrcRegionNames("北京证监局"));
        assertTrue(dao.selectLedgerCsrcRegionNames("上海证监局").isEmpty());
    }

    @ParameterizedTest
    @CsvSource({"'',JJGS", "'',基金公司", "2024,JJGS", "2024,基金公司"})
    void masterTypeDictionaryDrivesDisplayFiltersPaginationAndExportWithoutKv(String year, String type) throws Exception {
        org("A", "2026", "机构A", "广东证监局", "2026-10-16T00:00:00");
        masterOrg("B", "无KV基金机构", "广东证监局");
        masterOrg("C", "证券机构", "上海证监局");
        execute("UPDATE koca_org_info_base SET org_type = 'JJGS' WHERE org_code IN ('A', 'B')");
        // A的KV机构类型仍为证券公司，查询及响应必须以主表基金公司为准。
        InstitutionAssetLedgerPageRequest request = new InstitutionAssetLedgerPageRequest();
        request.setReportYear(year);
        request.setOrgType(type);
        request.setPageNum(1);
        request.setPageSize(1);
        ProxyFactory factory = new ProxyFactory(dao);
        factory.addAdvice(new PageAdvice(1000));
        InstitutionAssetLedgerDao pagedDao = (InstitutionAssetLedgerDao) factory.getProxy();
        List<InstitutionAssetLedgerVo> first = pagedDao.selectPage(request);
        request.setPageNum(2);
        List<InstitutionAssetLedgerVo> second = pagedDao.selectPage(request);
        assertEquals(2, assertInstanceOf(PageList.class, first).getTotal());
        assertEquals(List.of("A"), codes(first));
        assertEquals(List.of("B"), codes(second));
        assertEquals("基金公司", first.get(0).getOrgType());
        assertEquals("基金公司", second.get(0).getOrgType());
        assertNull(second.get(0).getItStaffTotal());
        InstitutionAssetLedgerQueryRequest export = new InstitutionAssetLedgerQueryRequest();
        BeanUtils.copyProperties(request, export);
        List<InstitutionAssetLedgerVo> exported = pagedDao.selectForExport(export);
        assertEquals(List.of("A", "B"), codes(exported));
        assertTrue(exported.stream().allMatch(row -> "基金公司".equals(row.getOrgType())));
        assertEquals(List.of("基金公司"), dao.selectLedgerOrgTypes("广东证监局"));
        assertEquals(List.of("证券公司"), dao.selectLedgerOrgTypes("上海证监局"));
        request.setPageNum(1);
        request.setOrgType("证券公司");
        assertEquals(List.of("C"), codes(pagedDao.selectPage(request)));
    }

    @Test
    void missingDictionaryOrTypeDoesNotDropInstitutionsOrFallBackToKvType() throws Exception {
        org("A", "2026", "机构A", "广东证监局", "2026-10-16T00:00:00");
        masterOrg("B", "空主表类型", "广东证监局");
        masterOrg("C", "空字典名称", "广东证监局");
        execute("UPDATE koca_org_info_base SET org_type = 'UNKNOWN' WHERE org_code = 'A'");
        execute("UPDATE koca_org_info_base SET org_type = NULL WHERE org_code = 'B'");
        execute("UPDATE koca_org_info_base SET org_type = 'BLANK' WHERE org_code = 'C'");
        execute("INSERT INTO koca_sys_dictionary_item VALUES ('ORG_TYPE', '-1', 'BLANK', ' ')");
        List<InstitutionAssetLedgerVo> rows = dao.selectPage(new InstitutionAssetLedgerPageRequest());
        assertEquals(List.of("A", "B", "C"), codes(rows));
        assertEquals("UNKNOWN", rows.get(0).getOrgType());
        assertNull(rows.get(1).getOrgType());
        assertEquals("BLANK", rows.get(2).getOrgType());
        assertEquals(List.of("BLANK", "UNKNOWN"), dao.selectLedgerOrgTypes(null));
        InstitutionAssetLedgerPageRequest request = new InstitutionAssetLedgerPageRequest();
        request.setOrgType("UNKNOWN");
        assertEquals(List.of("A"), codes(dao.selectPage(request)));
        request.setOrgType("证券公司");
        assertTrue(dao.selectPage(request).isEmpty());
    }

    @Test
    void missingMasterMetadataDoesNotFallBackToKv() throws Exception {
        org("A", "2026", "KV名称", "KV证监局", "2026-10-16T00:00:00");
        masterOrg("A", null, null);
        InstitutionAssetLedgerVo row = only(new InstitutionAssetLedgerPageRequest());
        assertNull(row.getOrgName());
        assertNull(row.getCsrcRegionName());
        assertTrue(dao.selectLedgerCsrcRegionNames(null).isEmpty());
    }

    @Test
    void explicitYearWithoutKvPreservesMasterRowsAndDoesNotReuseAnotherYearsBusinessData() throws Exception {
        org("A", "2025", "机构A", "广东证监局", "2026-10-16T00:00:00");
        kv("A", "2025", "1020102", "123");
        masterOrg("B", "机构B", "广东证监局");
        InstitutionAssetLedgerPageRequest request = new InstitutionAssetLedgerPageRequest();
        request.setReportYear("2026");
        request.setCsrcRegionName("广东证监局");
        List<InstitutionAssetLedgerVo> rows = dao.selectPage(request);
        assertEquals(List.of("A", "B"), codes(rows));
        assertTrue(rows.stream().allMatch(row -> "2026".equals(row.getReportYear())));
        assertTrue(rows.stream().allMatch(row -> row.getItStaffTotal() == null && row.getUpdateTime() == null));
        InstitutionAssetLedgerQueryRequest export = new InstitutionAssetLedgerQueryRequest();
        BeanUtils.copyProperties(request, export);
        assertEquals(codes(rows), codes(dao.selectForExport(export)));
        request.setUpdatedStart(LocalDate.of(2026, 10, 1));
        assertTrue(dao.selectPage(request).isEmpty());
    }

    @Test
    void subsidiaryNamesWithParentsAreCombinedForPageSearchAndExportWithinSelectedYear() throws Exception {
        org("A", "2026", "长江证券", "深圳证监局", "2026-10-16T15:20:00");
        kv("A", "2026", "1010109", " 科技子公司甲 ", "101000001", "2026-10-16T00:00:00");
        kv("A", "2026", "1010109", "科技子公司乙", "101000002", "2026-10-16T00:00:00");
        kv("A", "2026", "1010109", "  ", "101000003", "2026-10-16T00:00:00");
        kv("A", "2025", "1010109", "历史子公司", "101000001", "2026-10-16T00:00:00");
        masterOrg("B", "无业务机构", "深圳证监局");
        kv("B", "2025", "1010109", "其他机构子公司");

        InstitutionAssetLedgerPageRequest request = new InstitutionAssetLedgerPageRequest();
        request.setReportYear("2026");
        List<InstitutionAssetLedgerVo> rows = dao.selectPage(request);
        assertEquals(List.of("A", "B"), codes(rows));
        assertEquals("科技子公司甲；科技子公司乙", rows.get(0).getSubsidiaryName());
        assertNull(rows.get(1).getSubsidiaryName());

        // 每一个子公司均可检索，且导出使用同一完整名称集合。
        for (String keyword : List.of("科技子公司甲", "科技子公司乙")) {
            request.setKeyword(keyword);
            assertEquals("科技子公司甲；科技子公司乙", only(request).getSubsidiaryName());
            InstitutionAssetLedgerQueryRequest export = new InstitutionAssetLedgerQueryRequest();
            BeanUtils.copyProperties(request, export);
            List<InstitutionAssetLedgerVo> exported = dao.selectForExport(export);
            assertEquals(List.of("A"), codes(exported));
            assertEquals("科技子公司甲；科技子公司乙", exported.get(0).getSubsidiaryName());
        }
        request.setKeyword("历史子公司");
        assertTrue(dao.selectPage(request).isEmpty());
    }

    @Test
    void blankSubsidiaryNamesRemainNull() throws Exception {
        org("A", "2026", "机构A", "广东证监局", "2026-10-16T15:20:00");
        kv("A", "2026", "1010109", "  ", "101000001", "2026-10-16T00:00:00");
        kv("A", "2026", "1010109", null, "101000002", "2026-10-16T00:00:00");
        assertNull(only(new InstitutionAssetLedgerPageRequest()).getSubsidiaryName());
    }

    @Test
    void newProjectionUsesCorrectCodesAndDoesNotMixRetiredAliasesOrLeaderPosition() throws Exception {
        org("A", "2026", "机构A", "广东证监局", "2026-10-16T15:20:00");
        kv("A", "2026", "1010109", "科技子公司A");
        kv("A", "2026", "1020301", "张三");
        kv("A", "2026", "1020302", "首席信息官");
        kv("A", "2026", "1020303", "010-12345678");
        kv("A", "2026", "1020102", "1286");
        kv("A", "2026", "1030101", "128600.5");
        kv("A", "2026", "1060101", "系统A");
        kv("A", "2026", "1060101", "系统B");
        kv("A", "2026", "1120101", "机房A");
        kv("A", "2026", "1120201", "云A");
        kv("A", "2026", "1120201", "云B");
        kv("A", "2026", "1090101", "模型A");
        kv("A", "2026", "1100103", "100.25");
        kv("A", "2026", "1100103", "200.5");
        for (String retired : List.of("1040101", "1110101", "1110102", "2080201")) {
            kv("A", "2026", retired, "旧值不应进入新列表", null, "2099-01-01T00:00:00");
        }

        InstitutionAssetLedgerVo row = only(new InstitutionAssetLedgerPageRequest());

        assertEquals("2026", row.getReportYear());
        assertEquals(LocalDateTime.parse("2026-10-16T15:20:00"), row.getUpdateTime());
        assertEquals("科技子公司A", row.getSubsidiaryName());
        assertEquals("张三", row.getItLeaderName());
        assertEquals("010-12345678", row.getItLeaderPhone());
        assertEquals(1286, row.getItStaffTotal());
        decimal("128600.5", row.getAnnualItInvestment());
        assertEquals(2, row.getImportantSystemCount());
        assertEquals(1, row.getMachineRoomCount());
        assertEquals(2, row.getCloudPlatformCount());
        assertEquals(1, row.getAiModelCount());
        decimal("300.75", row.getImportantCoreDataTotal());
    }

    @Test
    void defaultIsLatestYearPerInstitutionRatherThanGlobalYearOrLatestModifiedHistoricalYear() throws Exception {
        org("A", "2025", "旧机构A", "北京证监局", "2026-10-17T00:00:00");
        org("A", "2026", "机构A", "广东证监局", "2026-10-16T00:00:00");
        org("B", "2025", "机构B", "上海证监局", "2026-10-15T00:00:00");

        List<InstitutionAssetLedgerVo> rows = dao.selectPage(new InstitutionAssetLedgerPageRequest());

        assertEquals(List.of("A", "B"), codes(rows));
        assertEquals(List.of("2026", "2025"), rows.stream().map(InstitutionAssetLedgerVo::getReportYear).toList());
        assertEquals("机构A", rows.get(0).getOrgName());
    }

    @Test
    void historicalYearRemainsAnOptionalExactFilter() throws Exception {
        org("A", "2025", "旧机构A", "北京证监局", "2026-10-15T00:00:00");
        org("A", "2026", "机构A", "广东证监局", "2026-10-16T00:00:00");
        InstitutionAssetLedgerPageRequest request = new InstitutionAssetLedgerPageRequest();
        request.setReportYear("2025");

        assertEquals("机构A", only(request).getOrgName());
        assertEquals("2025", only(request).getReportYear());
        request.setReportYear("2024");
        InstitutionAssetLedgerVo emptyYear = only(request);
        assertEquals("机构A", emptyYear.getOrgName());
        assertEquals("2024", emptyYear.getReportYear());
        assertNull(emptyYear.getUpdateTime());
        assertNull(emptyYear.getMachineRoomCount());
    }

    @ParameterizedTest
    @CsvSource({"selectPage,2025", "selectPage,''", "selectForExport,2025", "selectForExport,''"})
    void onlyDefaultYearQueriesNeedTheYearRankingWindow(String statement, String year) {
        InstitutionAssetLedgerQueryRequest query = new InstitutionAssetLedgerQueryRequest();
        query.setReportYear(year);
        query.setOrgCode("A");
        String sql = session.getConfiguration().getMappedStatement(
                InstitutionAssetLedgerDao.class.getName() + "." + statement)
                .getBoundSql(query).getSql().replaceAll("\\s+", " ").toUpperCase();

        if (year.isEmpty()) {
            assertTrue(sql.contains("ROW_NUMBER() OVER"));
            assertTrue(sql.contains("WHERE LEDGER.ORG_CODE = ? ) A ON A.ORG_CODE = O.ORG_CODE AND A.YEAR_RANK = 1"));
        } else {
            assertFalse(sql.contains("ROW_NUMBER"));
            assertFalse(sql.contains("YEAR_RANK"));
            assertTrue(sql.contains("FROM KOCA_ORG_INFO_BASE O LEFT JOIN V_TSGZ_LEDGER_INSTITUTION_ASSET A"));
            assertTrue(sql.contains("ON A.ORG_CODE = O.ORG_CODE AND A.REPORT_YEAR = ?"));
        }
    }

    @ParameterizedTest
    @CsvSource({"2025,新机构A", "'',新机构A"})
    void organizationPushdownAndExplicitYearKeepPageTotalsAndExportAligned(String year, String name) throws Exception {
        org("A", "2025", "旧机构A", "广东证监局", "2026-10-15T23:59:59.999999");
        org("A", "2026", "新机构A", "广东证监局", "2026-10-16T23:59:59.999999");
        org("B", "2026", "其他机构", "广东证监局", "2026-10-16T23:59:59.999999");
        InstitutionAssetLedgerPageRequest request = new InstitutionAssetLedgerPageRequest();
        request.setReportYear(year);
        request.setOrgCode("A");
        request.setCsrcRegionName("广东证监局");
        request.setUpdatedEnd(LocalDate.of(2026, 10, 16));
        ProxyFactory factory = new ProxyFactory(dao);
        factory.addAdvice(new PageAdvice(1000));
        InstitutionAssetLedgerDao pagedDao = (InstitutionAssetLedgerDao) factory.getProxy();
        request.setPageSize(1);

        List<InstitutionAssetLedgerVo> rows = pagedDao.selectPage(request);
        InstitutionAssetLedgerQueryRequest query = new InstitutionAssetLedgerQueryRequest();
        BeanUtils.copyProperties(request, query);

        assertEquals(1, assertInstanceOf(PageList.class, rows).getTotal());
        assertEquals(name, rows.get(0).getOrgName());
        assertEquals(List.of(name), pagedDao.selectForExport(query).stream()
                .map(InstitutionAssetLedgerVo::getOrgName).toList());
    }

    @Test
    void keywordMatchesInstitutionOrTechSubsidiaryButNotLeaderOrNumericStatistics() throws Exception {
        org("A", "2026", "目标机构", "广东证监局", "2026-10-16T00:00:00");
        org("B", "2026", "机构B", "广东证监局", "2026-10-16T00:00:00");
        org("C", "2026", "机构C", "广东证监局", "2026-10-16T00:00:00");
        kv("B", "2026", "1010109", "目标科技公司");
        kv("C", "2026", "1020301", "目标领导");
        kv("C", "2026", "1020102", "1286");
        InstitutionAssetLedgerPageRequest request = new InstitutionAssetLedgerPageRequest();
        request.setKeyword("目标");

        assertEquals(List.of("A", "B"), codes(dao.selectPage(request)));
        request.setKeyword("1286");
        assertTrue(dao.selectPage(request).isEmpty());
    }

    @Test
    void keywordTreatsPercentUnderscoreAndSqlTextAsLiteralInput() throws Exception {
        org("A", "2026", "含%_的机构", "广东证监局", "2026-10-16T00:00:00");
        org("B", "2026", "其他机构", "广东证监局", "2026-10-16T00:00:00");
        InstitutionAssetLedgerPageRequest request = new InstitutionAssetLedgerPageRequest();
        request.setKeyword("%_");
        assertEquals(List.of("A"), codes(dao.selectPage(request)));
        request.setKeyword("' OR 1=1 --");
        assertTrue(dao.selectPage(request).isEmpty());
    }

    @Test
    void filteringDoesNotResurrectAnOlderMatchingYearOrAFormerJurisdiction() throws Exception {
        org("A", "2025", "旧名称", "广东证监局", "2026-10-15T00:00:00");
        org("A", "2026", "新名称", "上海证监局", "2026-10-16T00:00:00");
        InstitutionAssetLedgerPageRequest request = new InstitutionAssetLedgerPageRequest();
        request.setCsrcRegionName("广东证监局");
        assertTrue(dao.selectPage(request).isEmpty());
        request.setCsrcRegionName(null);
        request.setKeyword("旧名称");
        assertTrue(dao.selectPage(request).isEmpty());
    }

    @ParameterizedTest
    @CsvSource({"2026-10-16,2026-10-16,A|B", "2026-10-17,,C", ",2026-10-15,D"})
    void dateBoundsIncludeEntireEndDayAndSupportOpenRanges(String start, String end, String expected) throws Exception {
        org("A", "2026", "机构A", "广东证监局", "2026-10-16T23:59:59.999999");
        org("B", "2026", "机构B", "广东证监局", "2026-10-16T00:00:00");
        org("C", "2026", "机构C", "广东证监局", "2026-10-17T00:00:00");
        org("D", "2026", "机构D", "广东证监局", "2026-10-15T23:59:59");
        InstitutionAssetLedgerPageRequest request = new InstitutionAssetLedgerPageRequest();
        request.setUpdatedStart(start == null ? null : LocalDate.parse(start));
        request.setUpdatedEnd(end == null ? null : LocalDate.parse(end));

        assertEquals(List.of(expected.split("\\|")), codes(dao.selectPage(request)));
    }

    @Test
    void endDateAtMysqlUpperLimitDoesNotOverflowAndStillExcludesMissingTimestamps() throws Exception {
        org("A", "2026", "机构A", "广东证监局", "9999-12-31T23:59:59.999999");
        execute("INSERT INTO TSGZ_INDICATOR_DATA (ORG_CODE, REPORT_YEAR, INDICATOR_CODE, INDICATOR_VALUE) "
                + "VALUES ('B', '2026', '1010101', '无时间机构')");
        masterOrg("B", "无时间机构", "广东证监局");
        InstitutionAssetLedgerPageRequest request = new InstitutionAssetLedgerPageRequest();
        request.setUpdatedEnd(LocalDate.of(9999, 12, 31));

        assertEquals(List.of("A"), codes(dao.selectPage(request)));
    }

    @Test
    void updateTimeCoversOtherAssetFieldsButNotRiskFieldsAndFallsBackToCreationTime() throws Exception {
        org("A", "2026", "机构A", "广东证监局", "2026-10-15T00:00:00");
        kv("A", "2026", "1120507", "数据安全产品", null, "2026-10-16T12:00:00");
        kv("A", "2026", "2010102", "风险字段不更新时间", null, "2099-01-01T00:00:00");
        execute("INSERT INTO TSGZ_INDICATOR_DATA (ORG_CODE, REPORT_YEAR, INDICATOR_CODE, INDICATOR_VALUE, CREATED_AT) "
                + "VALUES ('B', '2026', '1010101', '机构B', ?)", LocalDateTime.parse("2026-10-16T13:00:00"));
        masterOrg("B", "机构B", "广东证监局");

        List<InstitutionAssetLedgerVo> rows = dao.selectPage(new InstitutionAssetLedgerPageRequest());

        assertEquals(List.of("B", "A"), codes(rows));
        assertEquals(LocalDateTime.parse("2026-10-16T13:00:00"), rows.get(0).getUpdateTime());
        assertEquals(LocalDateTime.parse("2026-10-16T12:00:00"), rows.get(1).getUpdateTime());
    }

    @Test
    void indexFriendlyPrefixesKeepThePreviousSubstringScopeIncludingUnprojectedAssetCodes() throws Exception {
        List<String> codes = Arrays.asList(null, "", "10", "101", "101 ", "1019999", "1029999",
                "1039999", "1069999", "1089999", "1099999", "1109999", "1129999",
                "1049999", "1119999", "2019999", "2089999");
        for (int index = 0; index < codes.size(); index++) {
            kv(String.format("ORG-%02d", index), "2026", codes.get(index), "未投影字段");
        }
        List<String> originalScope = new ArrayList<>();
        try (var statement = session.getConnection().prepareStatement("""
                SELECT DISTINCT ORG_CODE FROM TSGZ_INDICATOR_DATA
                WHERE SUBSTRING(INDICATOR_CODE, 1, 3) IN ('101', '102', '103', '106', '108', '109', '110', '112')
                ORDER BY ORG_CODE
                """); var result = statement.executeQuery()) {
            while (result.next()) originalScope.add(result.getString(1));
        }

        List<String> viewScope = new ArrayList<>();
        try (var statement = session.getConnection().prepareStatement(
                "SELECT ORG_CODE FROM V_TSGZ_LEDGER_INSTITUTION_ASSET ORDER BY ORG_CODE");
             var result = statement.executeQuery()) {
            while (result.next()) viewScope.add(result.getString(1));
        }
        assertEquals(originalScope, viewScope);
    }

    @Test
    void nullAndInvalidNumbersDoNotBreakAggregationAndZeroIsNotTreatedAsMissing() throws Exception {
        org("A", "2026", "机构A", "广东证监局", "2026-10-16T00:00:00");
        kv("A", "2026", "1020102", "0");
        kv("A", "2026", "1030101", "0");
        kv("A", "2026", "1100103", "0");
        kv("A", "2026", "1100103", "未知");
        for (String code : List.of("1120101", "1120201", "1060101", "1090101")) kv("A", "2026", code, " ");
        InstitutionAssetLedgerVo zero = only(new InstitutionAssetLedgerPageRequest());
        assertEquals(0, zero.getItStaffTotal());
        decimal("0", zero.getAnnualItInvestment());
        decimal("0", zero.getImportantCoreDataTotal());
        assertEquals(0, zero.getMachineRoomCount());
        assertEquals(0, zero.getCloudPlatformCount());
        assertEquals(0, zero.getImportantSystemCount());
        assertEquals(0, zero.getAiModelCount());

        org("B", "2026", "机构B", "广东证监局", "2026-10-16T00:00:00");
        kv("B", "2026", "1020102", "未知");
        kv("B", "2026", "1030101", "--");
        InstitutionAssetLedgerPageRequest request = new InstitutionAssetLedgerPageRequest();
        request.setOrgCode("B");
        InstitutionAssetLedgerVo missing = only(request);
        assertNull(missing.getItStaffTotal());
        assertNull(missing.getAnnualItInvestment());
        assertNull(missing.getImportantCoreDataTotal());
    }

    @Test
    void rootInstitutionMetadataCannotBeOverwrittenByNestedRowsAndOptionsRemainScoped() throws Exception {
        org("A", "2026", "机构A", "广东证监局", "2026-10-16T00:00:00");
        org("B", "2026", "机构B", "上海证监局", "2026-10-16T00:00:00");
        kv("A", "2026", "1010107", "虚假辖区", "nested", "2026-10-16T00:00:00");
        kv("A", "2026", "1010101", "虚假机构", "nested", "2026-10-16T00:00:00");
        kv("A", "2026", "1010104", "虚假类型", "nested", "2026-10-16T00:00:00");
        InstitutionAssetLedgerPageRequest request = new InstitutionAssetLedgerPageRequest();
        request.setCsrcRegionName("广东证监局");

        assertEquals("机构A", only(request).getOrgName());
        assertEquals(List.of("广东证监局"), dao.selectLedgerCsrcRegionNames("广东证监局"));
        assertEquals(List.of("证券公司"), dao.selectLedgerOrgTypes("广东证监局"));
        assertEquals(List.of("2026"), dao.selectLedgerReportYears("广东证监局"));
    }

    @Test
    void realServiceAndMapperEnforceBureauScopeBeforeReturningListRows() throws Exception {
        org("A", "2026", "机构A", "广东证监局", "2026-10-16T00:00:00");
        org("B", "2026", "机构B", "上海证监局", "2026-10-16T00:00:00");
        LedgerAccessScopeService scopes = mock(LedgerAccessScopeService.class);
        when(scopes.currentScope()).thenReturn(new LedgerAccessScope(true, "广东证监局"));
        InstitutionAssetLedgerServiceImpl service = new InstitutionAssetLedgerServiceImpl(dao, scopes);
        InstitutionAssetLedgerPageRequest request = new InstitutionAssetLedgerPageRequest();
        request.setCsrcRegionName("上海证监局");

        assertEquals(List.of("A"), codes(service.queryPage(request)));
        assertEquals(List.of("广东证监局"), service.filterOptions().getCsrcRegionNames());
    }

    @Test
    void stablePageSlicesAndUnpagedExportUseIdenticalFiltersWithoutSplittingInstitutionRows() throws Exception {
        org("B", "2026", "机构B", "广东证监局", "2026-10-16T00:00:00");
        org("A", "2026", "机构A", "广东证监局", "2026-10-16T00:00:00");
        org("A", "2025", "机构A旧年", "广东证监局", "2026-10-16T00:00:00");
        org("C", "2026", "机构C", "广东证监局", "2026-10-16T00:00:00");
        org("D", "2026", "机构D", "上海证监局", "2026-10-16T00:00:00");
        InstitutionAssetLedgerPageRequest request = new InstitutionAssetLedgerPageRequest();
        request.setCsrcRegionName("广东证监局");
        request.setKeyword("机构");
        request.setUpdatedEnd(LocalDate.of(2026, 10, 16));
        // 使用项目实际的KOCA分页切面及PageHelper SQL插件，检查count和跨页稳定性。
        ProxyFactory factory = new ProxyFactory(dao);
        factory.addAdvice(new PageAdvice(1000));
        InstitutionAssetLedgerDao pagedDao = (InstitutionAssetLedgerDao) factory.getProxy();
        request.setPageNum(1);
        request.setPageSize(2);
        List<InstitutionAssetLedgerVo> first = pagedDao.selectPage(request);
        request.setPageNum(2);
        List<InstitutionAssetLedgerVo> second = pagedDao.selectPage(request);
        InstitutionAssetLedgerQueryRequest query = new InstitutionAssetLedgerQueryRequest();
        BeanUtils.copyProperties(request, query);

        assertEquals(List.of("A", "B"), codes(first));
        assertEquals(List.of("C"), codes(second));
        assertEquals(3, assertInstanceOf(PageList.class, first).getTotal());
        assertEquals(3, assertInstanceOf(PageList.class, second).getTotal());
        assertEquals(List.of("A", "B", "C"), codes(pagedDao.selectForExport(query)));
    }

    private void org(String org, String year, String name, String region, String time) throws Exception {
        masterOrg(org, name, region);
        kv(org, year, "1010101", name, null, time);
        kv(org, year, "1010107", region, null, time);
        kv(org, year, "1010104", "证券公司", null, time);
    }

    private void masterOrg(String org, String name, String region) throws Exception {
        execute("MERGE INTO koca_org_info_base (org_code, org_name, org_full_name, csrc_region_name) "
                + "KEY (org_code) VALUES (?, ?, ?, ?)", org, name, name, region);
    }

    private void kv(String org, String year, String code, String value) throws Exception {
        kv(org, year, code, value, null, "2026-10-16T00:00:00");
    }

    private void kv(String org, String year, String code, String value, String parent, String time) throws Exception {
        execute("""
                INSERT INTO TSGZ_INDICATOR_DATA
                    (ORG_CODE, REPORT_YEAR, INDICATOR_CODE, INDICATOR_VALUE, PARENT_ID, CREATED_AT, UPDATED_AT)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """, org, year, code, value, parent, LocalDateTime.parse(time), LocalDateTime.parse(time));
    }

    private InstitutionAssetLedgerVo only(InstitutionAssetLedgerPageRequest request) {
        List<InstitutionAssetLedgerVo> rows = dao.selectPage(request);
        assertEquals(1, rows.size());
        return rows.get(0);
    }

    private void execute(String sql, Object... params) throws Exception {
        try (PreparedStatement statement = session.getConnection().prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) statement.setObject(i + 1, params[i]);
            statement.execute();
        }
        session.clearCache();
    }

    private static List<String> codes(List<InstitutionAssetLedgerVo> rows) {
        return rows.stream().map(InstitutionAssetLedgerVo::getOrgCode).toList();
    }

    private static void decimal(String expected, BigDecimal actual) {
        assertNotNull(actual);
        assertEquals(0, new BigDecimal(expected).compareTo(actual));
    }
}
