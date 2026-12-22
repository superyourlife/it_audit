package com.szkingdom.module.ledger.dao;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInterceptor;
import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.koca.core.protocol.page.PageList;
import com.szkingdom.koca.support.mybatis.aop.PageAdvice;
import com.szkingdom.module.ledger.model.LedgerAccessScope;
import com.szkingdom.module.ledger.service.LedgerAccessScopeService;
import com.szkingdom.module.ledger.service.impl.InternetAssetLedgerServiceImpl;
import com.szkingdom.module.ledger.vo.request.InternetAssetLedgerPageRequest;
import com.szkingdom.module.ledger.vo.request.InternetAssetLedgerQueryRequest;
import com.szkingdom.module.ledger.vo.response.InternetAssetLedgerVo;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.datasource.unpooled.UnpooledDataSource;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.*;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.*;
import org.springframework.aop.framework.ProxyFactory;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.Properties;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Uses the real mapper and paging advice against an isolated H2 MySQL-mode database. */
class InternetAssetLedgerMapperTest {
    private SqlSession session;
    private InternetAssetLedgerDao dao;
    private LedgerAccessScopeService scopes;
    private InternetAssetLedgerServiceImpl service;

    @BeforeEach
    void setUp() throws Exception {
        var dataSource = new UnpooledDataSource("org.h2.Driver",
                "jdbc:h2:mem:internet_" + UUID.randomUUID() + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE", "sa", "");
        var configuration = new Configuration(new Environment("test", new JdbcTransactionFactory(), dataSource));
        var interceptor = new PageInterceptor();
        var properties = new Properties();
        properties.setProperty("helperDialect", "mysql");
        interceptor.setProperties(properties);
        configuration.addInterceptor(interceptor);
        String resource = "mybatis/ledger/InternetAssetLedgerDao.xml";
        try (InputStream stream = Resources.getResourceAsStream(resource)) {
            new XMLMapperBuilder(stream, configuration, resource, configuration.getSqlFragments()).parse();
        }
        session = new SqlSessionFactoryBuilder().build(configuration).openSession(true);
        dao = session.getMapper(InternetAssetLedgerDao.class);
        scopes = mock(LedgerAccessScopeService.class);
        when(scopes.currentScope()).thenReturn(new LedgerAccessScope(false, null));
        service = new InternetAssetLedgerServiceImpl(dao, scopes);
        execute("""
                CREATE TABLE koca_org_info_base (
                    org_code VARCHAR(32) PRIMARY KEY, org_name VARCHAR(100), org_full_name VARCHAR(200),
                    csrc_region_name VARCHAR(100), org_type VARCHAR(32) DEFAULT 'ZQGS',
                    org_tag VARCHAR(32) DEFAULT 'CUSTOM')
                """);
        execute("""
                CREATE TABLE koca_sys_dictionary_item (
                    dict_code VARCHAR(64), org_code VARCHAR(32), dict_item VARCHAR(32),
                    dict_item_name VARCHAR(100), PRIMARY KEY (dict_code, org_code, dict_item))
                """);
        execute("""
                INSERT INTO koca_sys_dictionary_item VALUES
                    ('ORG_TYPE', '-1', 'ZQGS', '证券公司'), ('ORG_TYPE', '-1', 'JJGS', '基金公司'),
                    ('ORG_TYPE', '-1', 'QTHX', '其他核心机构'),
                    ('ORG_TYPE', 'TENANT', 'ZQGS', '其他租户'), ('OTHER', '-1', 'ZQGS', '其他字典')
                """);
        execute("""
                CREATE TABLE TSGZ_INDICATOR_DATA (
                    ID BIGINT AUTO_INCREMENT PRIMARY KEY, ORG_CODE VARCHAR(32), REPORT_YEAR VARCHAR(4),
                    REPORT_PERIOD VARCHAR(16), REPORT_VERSION VARCHAR(32), PARENT_ID VARCHAR(32),
                    INDICATOR_CODE VARCHAR(32), INDICATOR_VALUE VARCHAR(4000))
                """);
    }

    @AfterEach
    void tearDown() {
        PageHelper.clearPage();
        if (session != null) session.close();
    }

    @Test
    void masterOnlyRowsRemainInPaginationAndExportWithoutInventingResourceIdentities() throws Exception {
        masterOrg("A", "机构A", "广东证监局");
        masterOrg("B", "机构B", "广东证监局");
        masterOrg("C", "机构C", "广东证监局");
        kv("ORPHAN", "2026", "1120301", "孤立资源", "p1", "v1");
        var factory = new ProxyFactory(dao);
        factory.addAdvice(new PageAdvice(1000));
        var paged = new InternetAssetLedgerServiceImpl((InternetAssetLedgerDao) factory.getProxy(), scopes);
        var request = page("2026");
        request.setPageNum(1);
        request.setPageSize(2);
        var first = paged.queryPage(request);
        request.setPageNum(2);
        var second = paged.queryPage(request);
        assertEquals(3, assertInstanceOf(PageList.class, first).getTotal());
        assertEquals(List.of("A", "B"), codes(first));
        assertEquals(List.of("C"), codes(second));
        var exported = dao.selectForExport(query("2026", null));
        assertEquals(List.of("A", "B", "C"), codes(exported));
        for (var row : exported) {
            assertEquals("2026", row.getReportYear());
            assertEquals("证券公司", row.getOrgType());
            assertEquals("广东证监局", row.getCsrcRegionName());
            assertNull(row.getRecordId());
            assertNull(row.getParentId());
            assertNull(row.getInternetAddressSegment());
            assertNull(row.getInternetDomain());
        }
        var detail = query("2026", "A");
        assertThrows(BizException.class, () -> service.detail(detail));
        detail.setRecordId(1L);
        assertThrows(BizException.class, () -> service.detail(detail));
    }

    @Test
    void paginationCountsInstitutionsIncludingThoseWithoutResources() throws Exception {
        org("A", "2026", "机构A", "广东证监局");
        masterOrg("B", "机构B", "广东证监局");
        masterOrg("C", "机构C", "广东证监局");
        kv("A", "2026", "1120301", "地址一", "p1", "v1");
        kv("A", "2026", "1120302", "域名二", "p2", "v1");
        kv("C", "2025", "1120301", "旧年度地址", "p1", "v1");
        var factory = new ProxyFactory(dao);
        factory.addAdvice(new PageAdvice(1000));
        var paged = new InternetAssetLedgerServiceImpl((InternetAssetLedgerDao) factory.getProxy(), scopes);
        var request = page("2026");
        request.setPageSize(3);
        var rows = paged.queryPage(request);
        assertEquals(3, assertInstanceOf(PageList.class, rows).getTotal());
        assertEquals(List.of("A", "B", "C"), codes(rows));
        assertEquals("地址一", rows.get(0).getInternetAddressSegment());
        assertEquals("域名二", rows.get(0).getInternetDomain());
        var all = dao.selectForExport(query("2026", null));
        assertEquals(List.of("A", "A", "B", "C"), codes(all));
        assertNull(all.get(3).getInternetAddressSegment());
        request.setKeyword("地址一");
        assertEquals(List.of("A"), codes(paged.queryPage(request)));
    }

    @Test
    void displaySearchTypeDictionaryAndJurisdictionAllUseCurrentMasterRatherThanKv() throws Exception {
        org("A", "2026", "旧机构名称", "上海证监局");
        kv("A", "2026", "1120301", "广东资源", "p1", "v1");
        masterOrg("A", "当前机构全称", "广东证监局");
        execute("UPDATE koca_org_info_base SET org_name = '当前简称', org_type = 'JJGS' WHERE org_code = 'A'");
        var request = page("2026");
        request.setOrgNameOrCode("当前简称");
        request.setOrgType("基金公司");
        assertEquals("当前机构全称", only(request).getOrgName());
        assertEquals("基金公司", only(request).getOrgType());
        request.setOrgType("JJGS");
        assertEquals("广东证监局", only(request).getCsrcRegionName());
        when(scopes.currentScope()).thenReturn(new LedgerAccessScope(true, "广东证监局"));
        var detail = query("2026", "A");
        detail.setRecordId(Long.parseLong(only(request).getRecordId()));
        assertEquals("基金公司", service.detail(detail).getOrgType());
        when(scopes.currentScope()).thenReturn(new LedgerAccessScope(true, "上海证监局"));
        assertTrue(service.queryPage(page("2026")).isEmpty());
        assertThrows(BizException.class, () -> service.detail(detail));
        when(scopes.currentScope()).thenReturn(new LedgerAccessScope(false, null));
        request.setOrgType("证券公司");
        assertTrue(service.queryPage(request).isEmpty());
        request.setOrgType(null);
        request.setOrgNameOrCode("旧机构名称");
        assertTrue(service.queryPage(request).isEmpty());
    }

    @Test
    void customTagControlsMasterScopeAndMissingMetadataOrDictionaryNeverDropsValidInstitutions() throws Exception {
        org("A", "2026", "KV名称", "KV辖区");
        masterOrg("B", "类型无字典", "广东证监局");
        masterOrg("C", "非CUSTOM机构", "上海证监局");
        masterOrg("D", "空标签机构", "北京证监局");
        masterOrg("E", "QTHX机构", "广东证监局");
        execute("UPDATE koca_org_info_base SET org_name = NULL, org_full_name = NULL, "
                + "csrc_region_name = NULL, org_type = NULL WHERE org_code = 'A'");
        execute("UPDATE koca_org_info_base SET org_type = 'UNKNOWN' WHERE org_code = 'B'");
        execute("UPDATE koca_org_info_base SET org_tag = 'OTHER' WHERE org_code = 'C'");
        execute("UPDATE koca_org_info_base SET org_tag = NULL WHERE org_code = 'D'");
        execute("UPDATE koca_org_info_base SET org_type = 'QTHX' WHERE org_code = 'E'");
        kv("C", "2026", "1120301", "应排除资源", "p1", "v1");
        var rows = service.queryPage(page("2026"));
        assertEquals(List.of("A", "B", "E"), codes(rows));
        assertNull(rows.get(0).getOrgName());
        assertNull(rows.get(0).getOrgType());
        assertNull(rows.get(0).getCsrcRegionName());
        assertEquals("UNKNOWN", rows.get(1).getOrgType());
        assertEquals("其他核心机构", rows.get(2).getOrgType());
        var denied = query("2026", "C");
        denied.setRecordId(4L);
        assertTrue(dao.selectForExport(denied).isEmpty());
        assertThrows(BizException.class, () -> service.detail(denied));
    }

    @Test
    void oneInstitutionHasMultiplePairedResourceRowsWithoutValueDeduplicationOrMaxVersionSelection() throws Exception {
        org("A", "2026", "机构A", "广东证监局");
        kv("A", "2026", "1120301", "192.0.2.0/28", "112030001", "v1");
        kv("A", "2026", "1120302", "example.com", "112030001", "v1");
        kv("A", "2026", "1120301", "198.51.100.0/28", "112030002", "v1");
        kv("A", "2026", "1120302", "example.net", "112030002", "v1");
        kv("A", "2026", "1120301", "192.0.2.0/28", "112030003", "v2");
        kv("A", "2026", "1050101", "旧地址不兼容读取", null, "v99");
        kv("A", "2026", "1050102", "old.example", null, "v99");

        var summary = only(page("2026"));
        assertEquals("192.0.2.0/28等", summary.getInternetAddressSegment());
        assertEquals("example.com等", summary.getInternetDomain());
        var detail = service.detail(query("2026", "A"));
        assertEquals(List.of("192.0.2.0/28", "198.51.100.0/28", "192.0.2.0/28"), detail.getInternetAddressSegments());
        assertEquals(List.of("example.com", "example.net"), detail.getInternetDomains());
        try (var workbook = exportWorkbook(query("2026", "A"))) {
            var sheet = workbook.getSheetAt(0);
            assertEquals(1, sheet.getLastRowNum());
            assertEquals("192.0.2.0/28、198.51.100.0/28、192.0.2.0/28", sheet.getRow(1).getCell(3).getStringCellValue());
            assertEquals("example.com、example.net", sheet.getRow(1).getCell(4).getStringCellValue());
        }
    }

    @Test
    void onlySelectedYearResourcesAndCurrentMasterOrganizationAttributesAreUsed() throws Exception {
        org("A", "2025", "历史机构A", "北京证监局");
        org("A", "2026", "当前机构A", "广东证监局");
        kv("A", "2025", "1120301", "历史地址", "112030001", "v1");
        kv("A", "2026", "1120301", "当前地址", "112030001", "v2");
        kv("A", "2025", "1010101", "错误的子节点名称", "child", "v99");
        kv("A", "2025", "1010107", "错误的子节点辖区", "child", "v99");
        InternetAssetLedgerVo old = only(page("2025"));
        assertEquals("当前机构A", old.getOrgName());
        assertEquals("广东证监局", old.getCsrcRegionName());
        assertEquals("历史地址", old.getInternetAddressSegment());
        assertEquals("当前地址", only(page("2026")).getInternetAddressSegment());
    }

    @Test
    void masterOrganizationsWithBlankOrRetiredResourcesGetEmptyRowsAndOrphanKvIsExcluded() throws Exception {
        for (String code : List.of("A", "B", "C", "D")) org(code, "2026", "机构" + code, "广东证监局");
        kv("A", "2026", "1120302", "only.example", "p1", "v1");
        kv("B", "2026", "1120301", "192.0.2.1", "p1", "v1");
        kv("C", "2026", "1120301", "   ", "p1", "v1");
        kv("C", "2026", "1120302", null, "p1", "v1");
        kv("D", "2026", "1050101", "retired", null, "v1");
        kv("E", "2026", "1120301", "未填机构属性的地址", "p1", "v1");
        var rows = service.queryPage(page("2026"));
        assertEquals(List.of("A", "B", "C", "D"), codes(rows));
        assertNull(rows.get(0).getInternetAddressSegment());
        assertNull(rows.get(1).getInternetDomain());
        for (int index : List.of(2, 3)) {
            assertNull(rows.get(index).getRecordId());
            assertNull(rows.get(index).getParentId());
            assertNull(rows.get(index).getInternetAddressSegment());
            assertNull(rows.get(index).getInternetDomain());
        }
    }

    @Test
    void keywordMatchesOnlyTheResourceRowAndExportUsesTheSameFilter() throws Exception {
        org("A", "2026", "机构A", "广东证监局");
        kv("A", "2026", "1120302", "z.example", "p1", "v1");
        kv("A", "2026", "1120302", "a.example", "p2", "v1");
        InternetAssetLedgerPageRequest request = page("2026");
        request.setKeyword(" a.example ");
        assertEquals("a.example", only(request).getInternetDomain());
        var query = query("2026", "A");
        query.setKeyword("%a.example%");
        var exported = dao.selectForExport(query);
        assertEquals(List.of("A"), codes(exported));
        assertEquals("a.example", exported.get(0).getInternetDomain());
    }

    @Test
    void exactCodeNameTypeAndRegionFiltersRemainEffective() throws Exception {
        for (String code : List.of("A", "A1")) {
            org(code, "2026", "机构" + code, "广东证监局");
            kv(code, "2026", "1120301", "地址" + code, "p1", "v1");
        }
        var request = page("2026");
        request.setOrgCode("A");
        request.setOrgNameOrCode("机构");
        request.setOrgType("证券公司");
        request.setCsrcRegionName("广东证监局");
        assertEquals("A", only(request).getOrgCode());
        request.setOrgType("期货公司");
        assertTrue(service.queryPage(request).isEmpty());
    }

    @Test
    void pagingCountsInstitutionsAndKeepsTheirResourcesTogether() throws Exception {
        for (String code : List.of("A", "B", "C")) {
            org(code, "2026", "机构" + code, "广东证监局");
            kv(code, "2026", "1120301", "地址1", "p1", "v1");
            kv(code, "2026", "1120301", "地址2", "p2", "v1");
        }
        var factory = new ProxyFactory(dao);
        factory.addAdvice(new PageAdvice(1000));
        var paged = new InternetAssetLedgerServiceImpl((InternetAssetLedgerDao) factory.getProxy(), scopes);
        var request = page("2026");
        request.setPageNum(2);
        request.setPageSize(1);
        var rows = paged.queryPage(request);
        assertEquals(List.of("B"), codes(rows));
        assertEquals(3, assertInstanceOf(PageList.class, rows).getTotal());
        assertEquals("地址1等", rows.get(0).getInternetAddressSegment());
        try (var workbook = exportWorkbook(query("2026", null))) {
            var sheet = workbook.getSheetAt(0);
            assertEquals(3, sheet.getLastRowNum());
            for (int i = 1; i <= 3; i++) {
                assertEquals("机构" + List.of("A", "B", "C").get(i - 1), sheet.getRow(i).getCell(0).getStringCellValue());
                assertEquals("地址1、地址2", sheet.getRow(i).getCell(3).getStringCellValue());
            }
        }
    }

    @Test
    void detailsAndPageOverrideClientRegionAndRejectUnauthorizedOrMissingOrganizations() throws Exception {
        org("A", "2026", "机构A", "广东证监局");
        org("B", "2026", "机构B", "上海证监局");
        kv("A", "2026", "1120301", "广东地址", "p1", "v1");
        kv("B", "2026", "1120301", "上海地址", "p1", "v1");
        long aId = Long.parseLong(dao.selectForExport(query("2026", "A")).get(0).getRecordId());
        long bId = Long.parseLong(dao.selectForExport(query("2026", "B")).get(0).getRecordId());
        when(scopes.currentScope()).thenReturn(new LedgerAccessScope(true, "广东证监局"));
        var request = page("2026");
        request.setCsrcRegionName("上海证监局");
        assertEquals(List.of("A"), codes(service.queryPage(request)));
        var detail = query("2026", "A");
        detail.setRecordId(aId);
        detail.setCsrcRegionName("上海证监局");
        assertEquals("广东地址", service.detail(detail).getInternetAddressSegment());
        var unauthorized = query("2026", "B");
        unauthorized.setRecordId(bId);
        assertThrows(BizException.class, () -> service.detail(unauthorized));
        detail.setRecordId(bId);
        assertThrows(BizException.class, () -> service.detail(detail));
        var missing = query("2026", "missing");
        missing.setRecordId(aId);
        assertThrows(BizException.class, () -> service.detail(missing));
    }

    @Test
    void detailAndSingleExportSelectOnlyOneResourceAndRejectStaleOrWrongYearIdentity() throws Exception {
        org("A", "2026", "机构A", "广东证监局");
        kv("A", "2026", "1120301", "地址1", "p1", "v1");
        kv("A", "2026", "1120302", "相同域名", "p1", "v1");
        kv("A", "2026", "1120302", "相同域名", "p2", "v1");
        var summary = only(page("2026"));
        assertEquals("地址1", summary.getInternetAddressSegment());
        assertEquals("相同域名等", summary.getInternetDomain());
        var request = query("2026", "A");
        var rows = dao.selectDetails(request);
        assertEquals(2, rows.size());
        request.setRecordId(Long.parseLong(rows.get(1).getRecordId()));
        var detail = service.detail(request);
        assertEquals("p2", detail.getParentId());
        assertNull(detail.getInternetAddressSegment());
        assertEquals("相同域名", detail.getInternetDomain());
        assertEquals(1, dao.selectForExport(request).size());
        request.setReportYear("2025");
        assertThrows(BizException.class, () -> service.detail(request));
        request.setReportYear("2026");
        execute("DELETE FROM TSGZ_INDICATOR_DATA WHERE ORG_CODE = ? AND PARENT_ID = ?", "A", "p2");
        assertThrows(BizException.class, () -> service.detail(request));
    }

    @Test
    void longDomainsRemainSeparateInDetailsAndAreJoinedInFullForExport() throws Exception {
        org("A", "2026", "机构A", "广东证监局");
        for (int i = 0; i < 6; i++) kv("A", "2026", "1120302", "a".repeat(480) + i, "p" + i, "v1");
        assertEquals("a".repeat(480) + "0等", only(page("2026")).getInternetDomain());
        var rows = dao.selectDetails(query("2026", "A"));
        assertEquals(6, rows.size());
        for (int i = 0; i < 6; i++) assertEquals("a".repeat(480) + i, rows.get(i).getInternetDomain());
        try (var workbook = exportWorkbook(query("2026", null))) {
            String expected = String.join("、", rows.stream().map(InternetAssetLedgerVo::getInternetDomain).toList());
            assertEquals(expected, workbook.getSheetAt(0).getRow(1).getCell(4).getStringCellValue());
        }
    }

    @Test
    void missingParentIdsAreNotMergedOrPairedWithUnrelatedFields() throws Exception {
        masterOrg("A", "机构A", "广东证监局");
        kv("A", "2026", "1120301", "孤立地址", null, "v1");
        kv("A", "2026", "1120302", "孤立域名", null, "v1");
        var rows = dao.selectDetails(query("2026", "A"));
        assertEquals(2, rows.size());
        assertEquals("孤立地址", rows.get(0).getInternetAddressSegment());
        assertNull(rows.get(0).getInternetDomain());
        assertNull(rows.get(1).getInternetAddressSegment());
        assertEquals("孤立域名", rows.get(1).getInternetDomain());
    }

    @Test
    void recordIdIsReturnedAsAnExactStringBeyondJavascriptSafeIntegerRange() throws Exception {
        masterOrg("A", "机构A", "广东证监局");
        execute("INSERT INTO TSGZ_INDICATOR_DATA (ID, ORG_CODE, REPORT_YEAR, INDICATOR_CODE, INDICATOR_VALUE, PARENT_ID) VALUES (?, ?, ?, ?, ?, ?)",
                9007199254740993L, "A", "2026", "1120301", "地址", "p1");
        assertEquals("9007199254740993", only(page("2026")).getRecordId());
    }

    private XSSFWorkbook exportWorkbook(InternetAssetLedgerQueryRequest request) throws Exception {
        return new XSSFWorkbook(new ByteArrayInputStream(service.export(request).getContent()));
    }

    private InternetAssetLedgerVo only(InternetAssetLedgerPageRequest request) {
        var rows = service.queryPage(request);
        assertEquals(1, rows.size());
        return rows.get(0);
    }

    private InternetAssetLedgerPageRequest page(String year) {
        var request = new InternetAssetLedgerPageRequest();
        request.setReportYear(year);
        return request;
    }

    private InternetAssetLedgerQueryRequest query(String year, String org) {
        var request = new InternetAssetLedgerQueryRequest();
        request.setReportYear(year);
        request.setOrgCode(org);
        return request;
    }

    private static List<String> codes(List<InternetAssetLedgerVo> rows) {
        return rows.stream().map(InternetAssetLedgerVo::getOrgCode).toList();
    }

    private void org(String org, String year, String name, String region) throws Exception {
        masterOrg(org, name, region);
        kv(org, year, "1010101", name, null, "org-v1");
        kv(org, year, "1010107", region, null, "org-v1");
        kv(org, year, "1010104", "证券公司", null, "org-v1");
    }

    private void masterOrg(String org, String name, String region) throws Exception {
        execute("MERGE INTO koca_org_info_base (org_code, org_name, org_full_name, csrc_region_name) "
                + "KEY (org_code) VALUES (?, ?, ?, ?)", org, name, name, region);
    }

    private void kv(String org, String year, String code, String value, String parent, String version) throws Exception {
        execute("INSERT INTO TSGZ_INDICATOR_DATA (ORG_CODE, REPORT_YEAR, INDICATOR_CODE, INDICATOR_VALUE, PARENT_ID, REPORT_VERSION) VALUES (?, ?, ?, ?, ?, ?)",
                org, year, code, value, parent, version);
    }

    private void execute(String sql, Object... values) throws Exception {
        try (PreparedStatement statement = session.getConnection().prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) statement.setObject(i + 1, values[i]);
            statement.execute();
        }
        session.clearCache();
    }
}
