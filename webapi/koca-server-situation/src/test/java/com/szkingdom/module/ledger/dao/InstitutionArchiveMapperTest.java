package com.szkingdom.module.ledger.dao;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInterceptor;
import com.szkingdom.koca.support.mybatis.aop.PageAdvice;
import com.szkingdom.module.dataReport.dto.IndicatorDataDTO;
import com.szkingdom.module.ledger.constant.InstitutionArchiveConstants;
import com.szkingdom.module.ledger.model.LedgerAccessScope;
import com.szkingdom.module.ledger.service.LedgerAccessScopeService;
import com.szkingdom.module.ledger.service.impl.InstitutionArchiveServiceImpl;
import com.szkingdom.module.ledger.vo.request.InstitutionArchiveFilterCondition;
import com.szkingdom.module.ledger.vo.request.InstitutionArchivePageRequest;
import com.szkingdom.module.ledger.vo.response.InstitutionArchiveFilterOptionVo;
import com.szkingdom.module.ledger.vo.response.InstitutionArchivePageVo;
import com.szkingdom.module.ledger.vo.response.InstitutionArchiveRowVo;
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
import org.springframework.aop.framework.ProxyFactory;

import java.io.InputStream;
import java.sql.PreparedStatement;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** 真实Mapper/Service及KOCA分页；仅用新版定义和KV夹具，保持旧展示业务。 */
class InstitutionArchiveMapperTest {
    private SqlSession session;
    private InstitutionArchiveServiceImpl service;
    private LedgerAccessScopeService scopes;

    @BeforeEach
    void setUp() throws Exception {
        var dataSource = new UnpooledDataSource("org.h2.Driver", "jdbc:h2:mem:archive_" + UUID.randomUUID()
                + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE", "sa", "");
        var configuration = new Configuration(new Environment("archive-test", new JdbcTransactionFactory(), dataSource));
        var interceptor = new PageInterceptor();
        var properties = new Properties();
        properties.setProperty("helperDialect", "mysql");
        interceptor.setProperties(properties);
        configuration.addInterceptor(interceptor);
        String resource = "mybatis/ledger/InstitutionArchiveDao.xml";
        try (InputStream stream = Resources.getResourceAsStream(resource)) {
            new XMLMapperBuilder(stream, configuration, resource, configuration.getSqlFragments()).parse();
        }
        session = new SqlSessionFactoryBuilder().build(configuration).openSession(true);
        ProxyFactory factory = new ProxyFactory(session.getMapper(InstitutionArchiveDao.class));
        factory.addAdvice(new PageAdvice(1000));
        scopes = mock(LedgerAccessScopeService.class);
        when(scopes.currentScope()).thenReturn(new LedgerAccessScope(false, null));
        service = new InstitutionArchiveServiceImpl((InstitutionArchiveDao) factory.getProxy(), scopes);
        execute("""
                CREATE TABLE TSGZ_INDICATOR (
                    INDICATOR_CODE VARCHAR(32) PRIMARY KEY, INDICATOR_NAME VARCHAR(200),
                    INDICATOR_LEVEL VARCHAR(1), PARENT_CODE VARCHAR(32), SORT_NO INT,
                    UPDATE_FREQUENCY VARCHAR(20), INDICATOR_TYPE VARCHAR(40))
                """);
        execute("""
                CREATE TABLE TSGZ_INDICATOR_DATA (
                    ID BIGINT AUTO_INCREMENT PRIMARY KEY, ORG_CODE VARCHAR(32), REPORT_YEAR VARCHAR(4),
                    REPORT_PERIOD VARCHAR(16), PARENT_ID VARCHAR(64), INDICATOR_CODE VARCHAR(32),
                    INDICATOR_VALUE VARCHAR(1000), REMARK VARCHAR(1000))
                """);
        for (String code : List.of("1010000", "1020000", "1030000", "1060000", "1080000",
                "1090000", "1100000", "1120000", "2010000", "2020000", "3010000")) {
            definition(code, "1", null);
        }
        for (String code : List.of("1010101", "1010102", "1010103", "1010104", "1010105",
                "1010106", "1010107", "1010108", "1010109")) {
            definition(code, "2", "1010000");
        }
        for (String code : List.of("1020100", "1020200", "1020300", "1020400", "1030100",
                "1120100", "1120200", "1120300", "1120400", "1120500",
                "2010100", "2010200", "2010300", "2010400", "2010500", "2020100", "2020200")) {
            definition(code, "2", code.substring(0, 3) + "0000");
            field(code.substring(0, 5) + "01");
        }
        for (String root : List.of("106", "109", "110")) {
            int count = "106".equals(root) ? 8 : "109".equals(root) ? 3 : 4;
            for (int chapter = 1; chapter <= count; chapter++) {
                String prefix = root + String.format("%02d", chapter);
                definition(prefix + "00", "2", root + "0000");
                field(prefix + "01");
            }
        }
        for (String code : List.of("1020102",
                "1060602", "1060603", "1060604", "1060605", "1060606", "1090111",
                "1120102", "1120103", "1120104", "1120105", "1120202", "1120203", "1120204",
                "1120302", "1120402", "1120403", "2010102", "2010107",
                "2020102", "2020103", "2020104", "2020105",
                "2020202", "2020203", "2020204", "2020205", "2020206", "2020207", "2020208")) {
            field(code);
        }
        for (int index = 2; index <= 24; index++) field("11205" + String.format("%02d", index));
    }

    @AfterEach
    void tearDown() {
        PageHelper.clearPage();
        if (session != null) session.close();
    }

    @Test
    void newDefinitionTreeStillProducesTheThirteenOriginalPresentationEntries() {
        var pages = service.queryPages();
        assertEquals(InstitutionArchiveConstants.pageOrder(),
                pages.stream().map(InstitutionArchivePageVo::getPageCode).toList());
        assertTrue(pages.stream().allMatch(page -> "1".equals(page.getIndicatorLevel())));
        assertEquals("机房", pages.get(3).getPageName());
        assertEquals("网络安全等级保护", pages.get(9).getPageName());
        assertEquals("供应链安全", pages.get(12).getPageName());
        assertTrue(pages.stream().noneMatch(page -> page.getPageCode().startsWith("112")));
    }

    @ParameterizedTest
    @CsvSource({"1010000,,1010103,1090101", "1020000,,1020102,1020201",
            "1030000,,1030101,1020102", "1040000,,1120101,1120201", "1050000,,1120301,1120101",
            "1060000,,1060101,1060603", "1060600,,1060603,1060101",
            "1090000,,1090101,1100101", "1100000,,1100101,1090101",
            "2010000,,2010102,2010401", "2040000,,2010401,2010102",
            "2060000,PLAN,2020101,2020201", "2060000,RECORD,2020201,2020101",
            "2080000,NETWORK_DEVICE,1120401,1120201", "2080000,CLOUD_PLATFORM,1120201,1120401",
            "2080000,NETWORK_SECURITY_DEVICE,1120501,1120504",
            "2080000,HOST_ENDPOINT_SECURITY,1120504,1120501"})
    void oldPageOrTabReadsItsMappedCodesWithoutBroadeningItsOriginalBusiness(
            String page, String tab, String included, String excluded) throws Exception {
        kv("A", "2025", null, "2", included, "当前页面", null);
        kv("A", "2099", null, "2", excluded, "其他页面", null);
        assertEquals("2025", service.queryLatestReportYear(request(page, tab)));
        var rows = service.queryPage(request(page, tab)).getBody().getData();
        assertEquals(1, rows.size());
        assertEquals(page, rows.get(0).getPageCode());
        assertEquals(List.of(included), rows.get(0).getIndicatorDataList().stream().map(IndicatorDataDTO::getIndicatorCode).toList());
    }

    @Test
    void personnelDoesNotAccidentallyIncludeNewlyMovedLeadersDepartmentsOrCommittee() {
        var codes = metadata("1020000", null);
        assertEquals(List.of("1010101", "1010104", "1010107", "1020101", "1020102"), codes);
    }

    @Test
    void organizationProfileSecondLevelValuesKeepMetadataKvFiltersAndRegionScope() throws Exception {
        List<String> codes = List.of("1010101", "1010102", "1010103", "1010104", "1010105",
                "1010106", "1010107", "1010108", "1010109");
        var indicators = service.queryIndicators(request("1010000", null)).getIndicators();
        assertEquals(codes, indicators.stream().map(item -> item.getIndicatorCode()).toList());
        assertTrue(indicators.stream().allMatch(item -> "2".equals(item.getIndicatorLevel())
                && "1010000".equals(item.getParentCode())));
        org("A", "2026", "广东证监局", "证券公司");
        for (String code : List.of("1010102", "1010103", "1010105", "1010106", "1010108", "1010109")) {
            kv("A", "2026", null, null, code, "机构字段" + code, null);
        }
        org("B", "2099", "上海证监局", "基金公司");
        when(scopes.currentScope()).thenReturn(new LedgerAccessScope(true, "广东证监局"));

        assertEquals("2026", service.queryLatestReportYear(request("1010000", null)));
        var query = request("1010000", null);
        query.setFilterIndicatorCode("1010104");
        assertEquals(List.of("证券公司"), service.queryFilterOptions(query).stream()
                .map(InstitutionArchiveFilterOptionVo::getIndicatorValue).toList());
        query.setFilterConditions(List.of(filter("1010103", "机构字段1010103")));
        var page = service.queryPage(query).getBody();
        assertEquals(1, page.getTotal());
        var row = page.getData().get(0);
        assertEquals("A", row.getOrgCode());
        assertEquals("机构A", row.getOrgName());
        assertEquals("证券公司", row.getOrgType());
        assertEquals("广东证监局", row.getCsrcRegionName());
        assertNull(row.getParentId());
        // 元数据按定义排序，KV沿用原记录顺序；这里只验证九项完整取回，不改变原排序业务。
        assertEquals(codes, row.getIndicatorDataList().stream().map(IndicatorDataDTO::getIndicatorCode).sorted().toList());
    }

    @Test
    void fundingValueIndicatorsAtSecondLevelStillProvideMetadataAndReadKvWithoutDirectoryColumn() throws Exception {
        execute("DELETE FROM TSGZ_INDICATOR WHERE INDICATOR_CODE = '1030100'");
        execute("UPDATE TSGZ_INDICATOR SET INDICATOR_LEVEL='2', PARENT_CODE='1030000' WHERE INDICATOR_CODE='1030101'");
        for (String code : List.of("1030102", "1030103", "1030104", "1030105")) {
            definition(code, "2", "1030000");
        }
        var codes = metadata("1030000", null);
        assertTrue(codes.containsAll(List.of("1030101", "1030102", "1030103", "1030104", "1030105")));
        assertFalse(codes.contains("1030000"));
        assertFalse(codes.contains("1030100"));
        kv("A", "2026", null, null, "1030102", "100", null);
        assertEquals("2026", service.queryLatestReportYear(request("1030000", null)));
        assertEquals(List.of("1030102"), dataCodes("1030000", null));
        var query = request("1030000", null);
        query.setFilterIndicatorCode("1030102");
        // 金额不是旧页签支持的下拉筛选字段，层级改造不扩大原有筛选业务。
        assertThrows(com.szkingdom.koca.core.exception.BizException.class, () -> service.queryFilterOptions(query));
    }

    @Test
    void sharedNetworkSecurityDefinitionIsSplitUsingTheTwoOriginalTabs() throws Exception {
        for (String code : List.of("1120501", "1120502", "1120503", "1120504", "1120505", "1120506", "1120507")) {
            kv("A", "2026", null, "2", code, code, null);
        }
        assertEquals(List.of("1010101", "1010104", "1010107", "1120501", "1120502", "1120503"),
                metadata("2080000", "NETWORK_SECURITY_DEVICE"));
        assertEquals(List.of("1010101", "1010104", "1010107", "1120504", "1120505", "1120506"),
                metadata("2080000", "HOST_ENDPOINT_SECURITY"));
        assertEquals(List.of("1120501", "1120502", "1120503"), dataCodes("2080000", "NETWORK_SECURITY_DEVICE"));
        assertEquals(List.of("1120504", "1120505", "1120506"), dataCodes("2080000", "HOST_ENDPOINT_SECURITY"));
    }

    @Test
    void pressureIsStillSeparateFromImportantSystemsAndStillShowsSystemNameForTheSameGroup() throws Exception {
        kv("A", "2026", null, "2", "1060101", "系统A", null);
        kv("A", "2026", null, "2", "1060603", "3", null);
        kv("A", "2026", null, "2", "1060606", "问题事项", null);
        assertEquals(List.of("1060101"), dataCodes("1060000", null));
        assertEquals(List.of("1060101", "1060603", "1060606"), dataCodes("1060600", null));
        var query = request("1060600", null);
        query.setFilterConditions(List.of(filter("1060101", "系统A")));
        assertEquals(1, service.queryPage(query).getBody().getTotal());
        query.setFilterConditions(List.of(filter("1060101", "其他系统")));
        assertEquals(0, service.queryPage(query).getBody().getTotal());
    }

    @Test
    void groupingAndOrderRemainOriginalOrgYearParentRatherThanNewPeriodAndNumericSort() throws Exception {
        for (String parent : List.of("2", "10", "100")) {
            kv("A", "2026", "年报", parent, "1120101", "机房" + parent, null);
        }
        kv("A", "2026", "季报", "2", "1120101", "同一旧业务组", null);
        var rows = service.queryPage(request("1040000", null)).getBody().getData();
        assertEquals(3, rows.size());
        assertEquals(List.of("10", "100", "2"), rows.stream().map(InstitutionArchiveRowVo::getParentId).toList());
        assertEquals(2, rows.get(2).getIndicatorDataList().size());
        assertEquals(List.of("年报", "季报"),
                rows.get(2).getIndicatorDataList().stream().map(IndicatorDataDTO::getReportPeriod).toList());
    }

    @Test
    void originalLatestAccessibleYearIsGlobalForThePageNotPerInstitution() throws Exception {
        kv("A", "2025", null, "2", "1120101", "机构A旧年", null);
        kv("B", "2026", null, "2", "1120101", "机构B新年", null);
        var rows = service.queryPage(request("1040000", null)).getBody().getData();
        assertEquals(1, rows.size());
        assertEquals("B", rows.get(0).getOrgCode());
        assertEquals("2026", rows.get(0).getReportYear());
    }

    @Test
    void originalBureauConstraintsCoverLatestYearOptionsAndGroupPages() throws Exception {
        org("A", "2025", "广东证监局", "证券公司");
        kv("A", "2025", null, "2", "1120401", "路由器", null);
        org("B", "2099", "上海证监局", "基金公司");
        kv("B", "2099", null, "2", "1120401", "越权设备", null);
        when(scopes.currentScope()).thenReturn(new LedgerAccessScope(true, "广东证监局"));
        assertEquals("2025", service.queryLatestReportYear(request("2080000", "NETWORK_DEVICE")));
        var query = request("2080000", "NETWORK_DEVICE");
        query.setFilterIndicatorCode("1120401");
        assertEquals(List.of("路由器"), service.queryFilterOptions(query).stream()
                .map(InstitutionArchiveFilterOptionVo::getIndicatorValue).toList());
        query.setFilterConditions(List.of(filter("1010107", "上海证监局")));
        var rows = service.queryPage(query).getBody().getData();
        assertEquals(1, rows.size());
        assertEquals("A", rows.get(0).getOrgCode());
        assertEquals("广东证监局", rows.get(0).getCsrcRegionName());
        assertEquals("证券公司", rows.get(0).getOrgType());
    }

    @Test
    void optionPopulationKeepsOriginalSameYearAndRegionRuleNotANewFormPresenceRule() throws Exception {
        org("A", "2026", "广东证监局", "证券公司");
        kv("A", "2026", null, "2", "1120401", "路由器", null);
        org("C", "2026", "广东证监局", "期货公司");
        kv("C", "2026", null, "2", "2020101", "其他页面数据", null);
        when(scopes.currentScope()).thenReturn(new LedgerAccessScope(true, "广东证监局"));
        var query = request("2080000", "NETWORK_DEVICE");
        query.setFilterIndicatorCode("1010104");
        assertEquals(Set.of("证券公司", "期货公司"), new HashSet<>(service.queryFilterOptions(query)
                .stream().map(InstitutionArchiveFilterOptionVo::getIndicatorValue).toList()));
    }

    @Test
    void originalGroupFilterAndRootOrganizationProfileRulesAreRetained() throws Exception {
        org("A", "2026", "广东证监局", "证券公司");
        kv("A", "2026", null, "2", "1120101", "目标机房", null);
        kv("A", "2026", null, "10", "1120101", "其他机房", null);
        kv("A", "2026", null, "nested", "1010101", "非根机构名称", null);
        var query = request("1040000", null);
        query.setFilterConditions(List.of(filter("1120101", "目标")));
        var rows = service.queryPage(query).getBody().getData();
        assertEquals(1, rows.size());
        assertEquals("2", rows.get(0).getParentId());
        assertEquals("机构A", rows.get(0).getOrgName());
    }

    @Test
    void originalGroupPaginationStillCountsGroupsAndReadsTheirCompleteData() throws Exception {
        for (String parent : List.of("100", "2", "10")) {
            kv("A", "2026", null, parent, "1120101", "机房" + parent, null);
            kv("A", "2026", null, parent, "1120102", "标准", "A级");
            kv("A", "2026", null, parent, "1120102", "标准", "B级");
        }
        var query = request("1040000", null);
        query.setPageSize(2);
        var first = service.queryPage(query).getBody();
        query.setPageNum(2);
        var second = service.queryPage(query).getBody();
        assertEquals(3, first.getTotal());
        assertEquals(3, second.getTotal());
        assertEquals(List.of("10", "100"), first.getData().stream().map(InstitutionArchiveRowVo::getParentId).toList());
        assertEquals(List.of("2"), second.getData().stream().map(InstitutionArchiveRowVo::getParentId).toList());
        assertTrue(first.getData().stream().allMatch(row -> row.getIndicatorDataList().size() == 3));
        assertEquals(3, second.getData().get(0).getIndicatorDataList().size());
        query.setPageNum(3);
        var empty = service.queryPage(query).getBody();
        assertEquals(3, empty.getTotal());
        assertTrue(empty.getData().isEmpty());
    }

    @Test
    void pageReadbackKeepsNullEmptyAndNonNullParentIdsInSeparateCompleteGroups() throws Exception {
        for (String parent : Arrays.asList(null, "", "2")) {
            kv("A", "2026", null, parent, "1120101", "机房-" + parent, null);
            kv("A", "2026", null, parent, "1120102", "标准", "A级");
            kv("A", "2026", null, parent, "1120102", "标准", "B级");
        }
        kv("B", "2026", null, null, "1120101", "另一机构", null);
        kv("A", "2025", null, null, "1120101", "旧年度", null);

        var result = service.queryPage(request("1040000", null)).getBody();

        assertEquals(4, result.getTotal());
        var rows = result.getData().stream().filter(row -> "A".equals(row.getOrgCode())).toList();
        assertEquals(Arrays.asList(null, "", "2"), rows.stream().map(InstitutionArchiveRowVo::getParentId).toList());
        for (var row : rows) {
            assertEquals(3, row.getIndicatorDataList().size());
            assertTrue(row.getIndicatorDataList().stream().allMatch(data ->
                    "A".equals(data.getOrgCode()) && "2026".equals(data.getReportYear())
                            && Objects.equals(row.getParentId(), data.getParentId())));
        }
    }

    @Test
    void combinedMetadataLookupDoesNotExposeFilterOnlyFieldsAsDisplayColumns() {
        var query = request("2060000", "PLAN");
        query.setIndicatorPrefix("20202%");

        var result = service.queryIndicators(query);

        assertTrue(result.getIndicators().stream().anyMatch(item -> "2020201".equals(item.getIndicatorCode())));
        assertFalse(result.getIndicators().stream().anyMatch(item -> "2020101".equals(item.getIndicatorCode())));
        assertEquals(List.of("1010101", "1010104", "1010107", "2020101"), result.getFilterItems().stream()
                .map(item -> item.getIndicatorCode()).toList());
    }

    @Test
    void archiveDoesNotRequireOldOrNewSnapshotTableColumns() throws Exception {
        // 此夹具只建指标定义/KV，不建两张快照表，证明档案查询没有旧ORG_STAFF/LEADER_DEPT/SUPPLY_CHAIN列依赖。
        kv("A", "2026", null, "2", "1120101", "新机房编码", null);
        assertEquals(13, service.queryPages().size());
        assertFalse(service.queryIndicators(request("1040000", null)).getIndicators().isEmpty());
        assertEquals("2026", service.queryLatestReportYear(request("1040000", null)));
        var query = request("1040000", null);
        query.setFilterIndicatorCode("1120101");
        assertEquals(1, service.queryFilterOptions(query).size());
        assertEquals(1, service.queryPage(query).getBody().getTotal());
    }

    private List<String> metadata(String page, String tab) {
        return service.queryIndicators(request(page, tab)).getIndicators().stream()
                .map(item -> item.getIndicatorCode()).toList();
    }

    private List<String> dataCodes(String page, String tab) {
        var rows = service.queryPage(request(page, tab)).getBody().getData();
        assertEquals(1, rows.size());
        return rows.get(0).getIndicatorDataList().stream().map(IndicatorDataDTO::getIndicatorCode).toList();
    }

    private InstitutionArchivePageRequest request(String code, String tab) {
        var query = new InstitutionArchivePageRequest();
        query.setPageCode(code);
        query.setTabCode(tab);
        query.setPageNum(1);
        query.setPageSize(100);
        return query;
    }

    private InstitutionArchiveFilterCondition filter(String code, String value) {
        var filter = new InstitutionArchiveFilterCondition();
        filter.setIndicatorCode(code);
        filter.setIndicatorValue(value);
        return filter;
    }

    private void definition(String code, String level, String parent) throws Exception {
        execute("INSERT INTO TSGZ_INDICATOR VALUES (?, ?, ?, ?, ?, ?, ?)", code, "新版定义" + code, level,
                parent, Integer.parseInt(code), "新频率", "混合分类不作为过滤条件");
    }

    private void field(String code) throws Exception {
        definition(code, "3", code.substring(0, 5) + "00");
    }

    private void org(String org, String year, String region, String type) throws Exception {
        kv(org, year, null, null, "1010101", "机构" + org, null);
        kv(org, year, null, null, "1010107", region, null);
        kv(org, year, null, null, "1010104", type, null);
    }

    private void kv(String org, String year, String period, String parent, String code, String value, String remark) throws Exception {
        execute("""
                INSERT INTO TSGZ_INDICATOR_DATA
                (ORG_CODE, REPORT_YEAR, REPORT_PERIOD, PARENT_ID, INDICATOR_CODE, INDICATOR_VALUE, REMARK)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """, org, year, period, parent, code, value, remark);
    }

    private void execute(String sql, Object... params) throws Exception {
        try (PreparedStatement statement = session.getConnection().prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) statement.setObject(i + 1, params[i]);
            statement.execute();
        }
        session.clearCache();
    }
}
