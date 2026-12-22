package com.szkingdom.module.ledger.dao;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.szkingdom.module.ledger.asset.*;
import com.szkingdom.module.ledger.asset.AssetClassificationModels.*;
import com.szkingdom.module.ledger.model.LedgerAccessScope;
import com.szkingdom.module.ledger.service.LedgerAccessScopeService;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.datasource.unpooled.UnpooledDataSource;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.*;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.sql.PreparedStatement;
import java.math.BigDecimal;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Real MyBatis SQL in MySQL-mode H2. Does not establish live MySQL query plans or HTTP auth. */
class AssetClassificationMapperTest {
    private SqlSession session;
    private AssetClassificationService service;
    private LedgerAccessScopeService permission;

    @BeforeEach
    void setup() throws Exception {
        var source = new UnpooledDataSource("org.h2.Driver", "jdbc:h2:mem:asset_" + UUID.randomUUID()
                + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE", "sa", "");
        var configuration = new Configuration(new Environment("asset", new JdbcTransactionFactory(), source));
        var resource = "mybatis/ledger/AssetClassificationDao.xml";
        try (var stream = Resources.getResourceAsStream(resource)) {
            new XMLMapperBuilder(stream, configuration, resource, configuration.getSqlFragments()).parse();
        }
        session = new SqlSessionFactoryBuilder().build(configuration).openSession(true);
        permission = mock(LedgerAccessScopeService.class);
        when(permission.currentScope()).thenReturn(new LedgerAccessScope(false, null));
        service = new AssetClassificationService(session.getMapper(AssetClassificationDao.class), permission);
        sql("CREATE TABLE koca_org_info_base (org_code VARCHAR(32) PRIMARY KEY, org_name VARCHAR(200), org_type VARCHAR(32), csrc_region_name VARCHAR(100), org_tag VARCHAR(32) DEFAULT 'CUSTOM')");
        sql("CREATE TABLE koca_sys_dictionary_item (dict_code VARCHAR(32), dict_item VARCHAR(32), dict_item_name VARCHAR(100))");
        sql("INSERT INTO koca_sys_dictionary_item VALUES ('ORG_TYPE', 'FUND', '基金公司')");
        int auditScopeIndex = 0;
        for (String name : List.of("全面审计", "专项审计", "信息技术治理", "信息技术合规与风险管理", "信息技术安全管理", "应急管理", "其他")) {
            sql("INSERT INTO koca_sys_dictionary_item VALUES ('IT_AUDIT_SCOPE', ?, ?)", String.valueOf(++auditScopeIndex), name);
        }
        sql("ALTER TABLE koca_sys_dictionary_item ADD parent_dict_item VARCHAR(64) DEFAULT '-1'");
        sql("ALTER TABLE koca_sys_dictionary_item ADD dict_ord INT DEFAULT 0");
        dictionary("YN_FLAG", "Y", "是", null);
        dictionary("YN_FLAG", "N", "否", null);
        dictionary("DATA_STORE_CLOUD", "PUBLIC", "公有云", null);
        dictionary("DATA_STORE_CLOUD", "PRIVATE", "私有云", null);
        dictionary("DATA_STORE_CLOUD", "UNUSED", "非云计算平台", null);
        dictionary("DATA_STORE_LOC", "IN", "境内", null);
        dictionary("DATA_STORE_LOC", "OUT", "境外", null);
        dictionary("COMPUTER_ROOM_LEVEL", "GB", "国标", null);
        dictionary("COMPUTER_ROOM_LEVEL", "A", "A级", "GB");
        dictionary("COMPUTER_ROOM_LEVEL", "B", "B级", "GB");
        dictionary("COMPUTER_ROOM_LEVEL", "TIER", "UptimeTier 认证标准", null);
        dictionary("COMPUTER_ROOM_LEVEL", "T1", "Tier I", "TIER");
        dictionary("COMPUTER_ROOM_LEVEL", "T3", "Tier III", "TIER");
        dictionary("ISOP_LEVEL", "L2", "二级", null);
        dictionary("ISOP_LEVEL", "L3", "三级", null);
        sql("CREATE TABLE TSGZ_INDICATOR (INDICATOR_CODE VARCHAR(32), INDICATOR_NAME VARCHAR(200), PARENT_CODE VARCHAR(32), SORT_NO INT)");
        sql("CREATE TABLE TSGZ_INDICATOR_DATA (ID BIGINT AUTO_INCREMENT PRIMARY KEY, ORG_CODE VARCHAR(32), REPORT_YEAR VARCHAR(4), REPORT_PERIOD VARCHAR(16), REPORT_VERSION VARCHAR(32), PARENT_ID VARCHAR(64), INDICATOR_CODE VARCHAR(32), INDICATOR_VALUE VARCHAR(1000), REMARK VARCHAR(1000))");
        for (String table : List.of("ANNUAL", "REALTIME")) sql("CREATE TABLE TSGZ_" + table + "_INDICATOR_REPORT_RECORD (ORG_CODE VARCHAR(32), REPORT_YEAR VARCHAR(4), REPORT_VERSION VARCHAR(32), IMPORTANT_SYSTEM CLOB, IMPORTANT_DATA CLOB, IT_DEPT_INFO CLOB)");
        for (String code : List.of("1010101", "1010104", "1010107", "1020101", "1030101", "1060101", "1060102", "1060103", "1060104", "1060105", "1060108", "1060601", "1060603", "1060801", "1060802", "1090111", "1090101", "1090102", "1090104", "1090105", "1090106", "1090108", "1090109", "1090110", "1090201", "1090301", "1100101", "1100102", "1100103", "1100201", "1100202", "1100204", "1100401", "1120101", "1120102", "1120103", "1120104", "1120105", "1120501", "1120502", "1120503", "1080101", "1080102", "1080105", "2020101", "2020102", "2020103")) {
            sql("INSERT INTO TSGZ_INDICATOR VALUES (?, ?, ?, 1)", code, "字段" + code, code.substring(0, 5) + "00");
        }
        for (Group group : AssetClassificationCatalog.GROUPS) {
            List<String> codes = new ArrayList<>(List.of(group.anchor()));
            AssetClassificationCatalog.metrics(group).stream().map(Metric::code).filter(code -> code.matches("[0-9]{7}")).forEach(codes::add);
            for (String code : codes) sql("INSERT INTO TSGZ_INDICATOR SELECT ?, ?, ?, 1 WHERE NOT EXISTS (SELECT 1 FROM TSGZ_INDICATOR WHERE INDICATOR_CODE = ?)", code, "字段" + code, code.substring(0, 5) + "00", code);
        }
    }
    @AfterEach void close() { if (session != null) session.close(); }

    @Test void catalogHasSevenCategoriesAndNewStructure() {
        var groups = service.catalog().groups();
        assertEquals(7, groups.stream().map(Group::category).distinct().count());
        assertEquals(8, groups.stream().filter(group -> group.category().equals("重要信息系统")).count());
        assertEquals(8, groups.stream().filter(group -> group.code().startsWith("11205")).count());
        assertEquals(1, groups.stream().filter(group -> group.category().equals("人工智能")).count());
    }

    static List<Group> everyGroup() { return AssetClassificationCatalog.GROUPS; }
    @ParameterizedTest @MethodSource("everyGroup")
    void everyPrototypeGroupSupportsPageStatisticsDetailAndExport(Group group) throws Exception {
        kv("A", "2026", "v", group.organizationGrain() ? null : group.code() + "01", group.anchor(), "主记录");
        var query = query(group.code(), "2026");
        var page = service.page(query);
        assertEquals(1, page.total());
        assertEquals(1, service.statistics(query).totals().records());
        query.setRecordId(page.rows().get(0).getRecordId());
        assertEquals("A", service.detail(query).getOrgCode());
        assertTrue(service.export(query).getContent().length > 100);
    }

    @Test void aiOptionsBelongToTheirApplicationAcrossListFiltersAndCharts() throws Exception {
        var query = query("1090000", "2026");
        String first = "109000001", second = "109000002";
        kv("A", "2026", "v", first, "1090111", "同名应用");
        kv("A", "2026", "v", second, "1090111", "同名应用");
        for (String code : List.of("1090104", "1090105", "1090106")) {
            kv("A", "2026", "v", first, code + "01", null);
            kv("A", "2026", "v", code + "01", code, "共同选项");
            kv("A", "2026", "v", first, code + "02", null);
            leaf("A", "2026", "v", code + "02", code, "其他", "自定义");
            kv("A", "2026", "v", second, code, "共同选项");
            kv("A", "2026", "old", code + "01", code, "过期选项");
        }
        var page = service.page(query);
        assertEquals(2, page.total());
        var statistics = service.statistics(query);
        for (String code : List.of("1090104", "1090105", "1090106")) {
            assertEquals(List.of("共同选项", "其他（自定义）"), page.rows().get(0).getValues().get(code));
            assertEquals(List.of("共同选项"), page.rows().get(1).getValues().get(code));
            var data = statistics.series().stream().filter(item -> code.equals(item.code())).findFirst().orElseThrow().data();
            assertEquals(List.of("共同选项", "其他"), data.stream().map(Bucket::getName).toList());
            assertEquals(List.of(new BigDecimal("2"), BigDecimal.ONE), data.stream().map(Bucket::getValue).toList());
            query.setFilters(List.of(new Filter(code, "其他", "EQUAL")));
            assertEquals(List.of(first), service.page(query).rows().stream().map(Row::getParentId).toList());
        }
    }

    @Test void sameNameApplicationsCountByMainCodeNotValueOrModels() throws Exception {
        org("A", "2026", "上海证监局", "历史名称");
        for (String parent : List.of("109000001", "109000002")) {
            kv("A", "2026", "ai-v", parent, "1090111", "同名应用");
            kv("A", "2026", "ai-v", parent, "1090102", "自建");
            kv("A", "2026", "ai-v", parent, "109010101", "模型一");
            kv("A", "2026", "ai-v", parent, "109010102", "模型二");
            kv("A", "2026", "ai-v", parent, "1090104", "智能客服");
        }
        var page = service.page(query("1090000", "2026"));
        assertEquals(2, page.total());
        assertEquals(2, service.statistics(query("1090000", "2026")).totals().records());
        assertEquals(new BigDecimal("2"), series(query("1090000", "2026"), "1090104").data().get(0).getValue());
        assertEquals(2, page.rows().get(0).getValues().get("1090101").size());
        assertEquals(new BigDecimal("2"), series(query("1090000", "2026"), "1090102").data().get(0).getValue());
        var filtered = query("1090000", "2026");
        filtered.setFilters(List.of(new Filter("1090101", "模型一", "EQUAL")));
        assertEquals(2, service.page(filtered).total());
    }

    @Test void historicalYearIsRespectedAndDifferentUnitVersionsAreNotDiscarded() throws Exception {
        org("A", "2025", "上海证监局", "旧名称"); org("A", "2026", "广东证监局", "新名称");
        kv("A", "2025", "site-1", "site1", "1080101", "https://same");
        kv("A", "2025", "site-1", "site2", "1080101", "https://same");
        kv("A", "2026", "new-site", "site3", "1080101", "https://new");
        var page = service.page(query("1080100", "2025"));
        assertEquals(2, page.total()); assertEquals(List.of("新名称"), page.rows().get(0).getValues().get("1010101"));
        assertEquals(1, service.page(query("1080100", null)).total());
        assertEquals(List.of("2026", "2025"), service.catalog().years());
    }

    @Test void scopedCatalogOptionsStatisticsDetailAndExportUseTheSameJurisdiction() throws Exception {
        org("A", "2026", "上海证监局", "A"); org("B", "2027", "广东证监局", "B");
        kv("A", "2026", "s", "a", "1080101", "allowed");
        kv("B", "2027", "s", "b", "1080101", "secret");
        when(permission.currentScope()).thenReturn(new LedgerAccessScope(true, "上海证监局"));
        assertEquals(List.of("2026"), service.catalog().years());
        assertEquals(1, service.page(query("1080100", null)).total());
        assertEquals(0, service.statistics(query("1080100", "2027")).totals().records());
        assertEquals(List.of(), service.options(query("1080100", "2026"), "1080101")); // Text input has no data-derived suggestions.
        var denied = query("1080100", "2027"); denied.setRecordId(8L);
        assertThrows(RuntimeException.class, () -> service.detail(denied));
        assertTrue(service.export(query("1080100", "2026")).getContent().length > 100);
    }

    @Test void productMultiSelectRemainsOneProductAndDoesNotInflateVendorStatistics() throws Exception {
        kv("A", "2026", "v", "p1", "1120502", "同一厂商");
        kv("A", "2026", "v", "p1", "112050101", "防火墙");
        kv("A", "2026", "v", "p1", "112050102", "网关");
        kv("A", "2026", "v", "p2", "1120502", "同一厂商");
        kv("A", "2026", "v", "p2", "112050101", "防火墙");
        var query = query("1120501", "2026");
        assertEquals(2, service.page(query).total());
        assertEquals(2, service.page(query).rows().get(0).getValues().get("1120501").size());
        var stack = series(query, "1120501");
        assertEquals("VENDOR_STACK", stack.kind());
        assertEquals(1, service.statistics(query).series().size());
        assertEquals(new BigDecimal("2"), stack.data().stream().filter(bucket -> bucket.getName().equals("防火墙")).findFirst().orElseThrow().getValue());
        assertEquals(new BigDecimal("3"), stack.data().stream().map(Bucket::getValue).reduce(BigDecimal.ZERO, BigDecimal::add));
        assertTrue(stack.data().stream().allMatch(bucket -> bucket.getGroup().equals("同一厂商")));
    }

    @Test void productVendorsMergeNamesAcrossCreditCodesAndKeepFivePlusOthers() throws Exception {
        for (int i = 0; i < 7; i++) {
            String parent = "product" + i;
            kv("A", "2026", "v", parent, "1120502", "厂商" + i);
            kv("A", "2026", "v", parent, "112050101", "防火墙");
            kv("A", "2026", "v", parent, "112050102", "防火墙");
            kv("A", "2026", "v", parent, "1120503", "信用代码" + i);
        }
        kv("A", "2026", "v", "extra", "1120502", " 厂商6 ");
        kv("A", "2026", "v", "extra", "112050101", "防火墙");
        kv("A", "2026", "v", "extra", "112050102", "网关");
        kv("A", "2026", "v", "extra", "1120503", "另一信用代码");
        // Same parent in a different year/version/org must not leak into the product dimensions.
        kv("A", "2025", "v", "extra", "112050101", "跨年类型");
        kv("A", "2026", "old", "extra", "112050101", "旧版本类型");
        kv("B", "2026", "v", "extra", "1120502", "其他机构厂商");
        kv("B", "2026", "v", "extra", "112050101", "其他机构类型");
        var query = query("1120501", "2026");
        query.setFilters(List.of(new Filter("1010101", "A", "EQUAL")));
        var buckets = series(query, "1120501").data();
        assertEquals(6, buckets.stream().map(Bucket::getGroup).distinct().count());
        assertEquals(Set.of("防火墙", "网关"), buckets.stream().map(Bucket::getName).collect(java.util.stream.Collectors.toSet()));
        assertEquals(new BigDecimal("9"), buckets.stream().map(Bucket::getValue).reduce(BigDecimal.ZERO, BigDecimal::add));
        assertEquals(new BigDecimal("2"), buckets.stream().filter(b -> b.getName().equals("防火墙") && b.getGroup().equals("厂商6")).findFirst().orElseThrow().getValue());
        assertEquals(new BigDecimal("2"), buckets.stream().filter(b -> b.getGroup().equals("其他")).map(Bucket::getValue).reduce(BigDecimal.ZERO, BigDecimal::add));
        assertEquals("防火墙", buckets.get(0).getName());
        assertEquals("厂商6", buckets.get(0).getGroup());
        assertEquals(8, service.page(query).total());
        query.setFilters(List.of(new Filter("1120501", "网关", "EQUAL")));
        assertEquals(1, service.page(query).total());
        assertEquals(Set.of("厂商6"), series(query, "1120501").data().stream().map(Bucket::getGroup).collect(java.util.stream.Collectors.toSet()));
    }

    @Test void pressureNumeratorIsTradingSystemsAboveZeroAndDenominatorIsAllSystems() throws Exception {
        for (int i = 1; i <= 4; i++) {
            kv("A", "2026", "v", "10600000" + i, "1060101", "系统" + i);
            kv("A", "2026", "v", "10600000" + i, "1060603", i < 3 ? "8" : "0");
            kv("A", "2026", "v", "10600000" + i, "1060601", i % 2 == 1 ? "是" : "否");
        }
        var result = service.statistics(query("1060600", "2026"));
        assertEquals(4, result.totals().records()); assertEquals(1, result.totals().pressureTested());
        var pressureDistribution = series(query("1060600", "2026"), "1060603").data();
        assertEquals(2, pressureDistribution.size());
        assertTrue(pressureDistribution.stream().allMatch(bucket -> bucket.getValue().compareTo(BigDecimal.ONE) == 0));
        assertEquals(Set.of("0", "3及以上"), pressureDistribution.stream().map(Bucket::getName).collect(java.util.stream.Collectors.toSet()));
        var query = query("1060100", "2026"); query.setFilters(List.of(new Filter("1060603", "1", "GT_ZERO")));
        assertEquals(2, service.page(query).total());
    }

    @Test void pressureTradingFlagMustMatchSystemYearVersionAndPeriodWithoutMultiplyingCounts() throws Exception {
        for (int i = 1; i <= 7; i++) {
            kv("A", "2026", "v", "s" + i, "1060101", "系统" + i);
            kv("A", "2026", "v", "s" + i, "1060603", "2");
        }
        kv("A", "2026", "v", "s1", "1060601", "是");
        kv("A", "2026", "v", "s1", "1060601", "是");
        kv("A", "2026", "v", "s2", "1060601", "否");
        // s3 has no flag; the other flags belong to a different version, year, period or system.
        kv("A", "2026", "other", "s4", "1060601", "是");
        kv("A", "2025", "v", "s5", "1060601", "是");
        kv("A", "2026", "v", "s6", "1060601", "是");
        sql("UPDATE TSGZ_INDICATOR_DATA SET REPORT_PERIOD='半年报' WHERE INDICATOR_CODE='1060601' AND PARENT_ID='s6'");
        kv("A", "2026", "v", "another-system", "1060601", "是");
        var totals = service.statistics(query("1060600", "2026")).totals();
        assertEquals(7, totals.records());
        assertEquals(1, totals.pressureTested());
        var distribution = series(query("1060600", "2026"), "1060603").data();
        assertEquals(1, distribution.size());
        assertEquals("2", distribution.get(0).getName());
        assertEquals(0, distribution.get(0).getValue().compareTo(BigDecimal.ONE));
    }

    @Test void pressureFrequencyBucketsAndFiltersUseExactCountsAndThreeOrMore() throws Exception {
        List<String> values = List.of("0", "1", "2", "3", "76", "不适用", "-1", "", "2.5");
        for (int i = 0; i < values.size(); i++) {
            kv("A", "2026", "v", "s" + i, "1060101", "系统" + i);
            kv("A", "2026", "v", "s" + i, "1060601", "是");
            kv("A", "2026", "v", "s" + i, "1060603", values.get(i));
        }
        var query = query("1060600", "2026");
        var buckets = series(query, "1060603").data();
        assertEquals(Set.of("0", "1", "2", "3及以上"), new HashSet<>(buckets.stream().map(Bucket::getName).toList()));
        assertEquals(0, buckets.stream().map(Bucket::getValue).reduce(BigDecimal.ZERO, BigDecimal::add).compareTo(BigDecimal.valueOf(5)));
        for (String name : List.of("0", "1", "2", "3及以上")) {
            query.setFilters(List.of(new Filter("1060603", name, "COUNT_BUCKET"), new Filter("1060601", "是", "EQUAL")));
            assertEquals(name.equals("3及以上") ? 2 : 1, service.page(query).total());
        }
        query.setFilters(List.of(new Filter("1060603", "76", "COUNT_BUCKET")));
        assertThrows(RuntimeException.class, () -> service.page(query));
    }

    @Test void annualDrillFrequencyCountsLinkedRecordsNotScenesAndPreservesMissing() throws Exception {
        for (int i = 1; i <= 6; i++) {
            kv("A", "2026", "v", "10600000" + i, "1060101", "系统" + i);
            kv("A", "2026", "v", "10600000" + i, "1060601", "否");
        }
        systemFixture("""
                [{"name":"系统1","emergencyDrill":[{"drillDate":"2026-01","drillScope":["场景1","场景2"]},{"drillDate":"2025-02"}]},
                 {"name":"系统2","emergencyDrill":[{"drillDate":"无"}]},
                 {"name":"系统3","emergencyDrill":[{"drillDate":"2026-01"},{"drillDate":"2026-02"},{"drillDate":"2026-03"}]},
                 {"name":"系统4","emergencyDrill":[{"drillDate":"2026-01"},{"drillDate":"2026-02"},{"drillDate":"2026-03"},{"drillDate":"2026-04"}]},
                 {"name":"系统5","emergencyDrill":[]},
                 {"name":"系统6","emergencyDrill":[{"drillDate":"2026-13"}]}]
                """);
        var query = query("1060600", "2026");
        var buckets = series(query, "DRILL_COUNT").data();
        assertEquals(Set.of("0", "1", "3及以上", "来源待匹配"), new HashSet<>(buckets.stream().map(Bucket::getName).toList()));
        assertEquals(0, buckets.stream().filter(b -> b.getName().equals("3及以上")).findFirst().orElseThrow().getValue().compareTo(BigDecimal.valueOf(2)));
        query.setFilters(List.of(new Filter("DRILL_COUNT", "3及以上", "COUNT_BUCKET")));
        assertEquals(2, service.page(query).total());
        query.setFilters(List.of(new Filter("DRILL_COUNT", "0", "COUNT_BUCKET")));
        assertEquals(1, service.page(query).total());
    }

    @Test void pressureDistributionExcludesNonTradingAndInapplicableSystems() throws Exception {
        for (String flag : List.of("否", "不适用", "")) {
            kv("A", "2026", "v", flag, "1060101", "系统");
            kv("A", "2026", "v", flag, "1060601", flag);
            kv("A", "2026", "v", flag, "1060603", "76");
        }
        assertTrue(series(query("1060600", "2026"), "1060603").data().isEmpty());
        assertEquals(3, service.page(query("1060600", "2026")).total());
    }

    @Test void ungradedSystemNameIsOmittedFromListAndWorkbook() throws Exception {
        sql("INSERT INTO TSGZ_INDICATOR VALUES ('2010107', '未定级系统名称', '2010100', 7)");
        kv("A", "2026", "v", "201010001", "2010102", "备案系统");
        kv("A", "2026", "v", "201010001", "2010107", "待定级系统");
        var query = query("2010100", "2026");
        var row = service.page(query).rows().get(0);
        assertEquals(List.of("备案系统"), row.getValues().get("2010102"));
        assertFalse(row.getValues().containsKey("2010107"));
        assertFalse(service.metadata(query).columns().stream().anyMatch(column -> column.code().equals("2010107")));
        try (var workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook(new java.io.ByteArrayInputStream(service.export(query).getContent()))) {
            var headers = new ArrayList<String>();
            workbook.getSheetAt(0).getRow(0).forEach(cell -> headers.add(cell.getStringCellValue()));
            assertTrue(headers.contains("字段2010102"));
            assertFalse(headers.contains("未定级系统名称"));
        }
        query.setRecordId(row.getRecordId());
        assertEquals(List.of("待定级系统"), service.detail(query).getValues().get("2010107"));
    }

    @Test void exerciseRectificationKeepsEachFileWithItsActivity() throws Exception {
        sql("INSERT INTO TSGZ_INDICATOR VALUES ('2010405', '整改情况', '2010400', 5)");
        for (String parent : List.of("a", "b", "c", "d")) kv("A", "2026", "v", parent, "2010401", "省级");
        leaf("A", "2026", "v", "a", "2010405", "file", "attachment-a");
        leaf("A", "2026", "v", "b", "2010405", "txt", "整改原文");
        leaf("A", "2026", "v", "c", "2010405", "file", " ");
        leaf("A", "2026", "v", "d", "2010405", "历史整改原文", null);
        leaf("A", "2026", "old", "b", "2010405", "file", "old-file");
        var rows = service.page(query("2010400", "2026")).rows();
        assertEquals("attachment-a", rows.get(0).getRectificationFileId());
        assertFalse(rows.get(0).getValues().containsKey("2010405"));
        assertNull(rows.get(1).getRectificationFileId());
        assertEquals(List.of("整改原文"), rows.get(1).getValues().get("2010405"));
        assertNull(rows.get(2).getRectificationFileId());
        assertEquals(List.of("历史整改原文"), rows.get(3).getValues().get("2010405"));
    }

    @Test void exerciseParticipationFollowsTheFormAndAppearsWithoutActivityDetails() throws Exception {
        sql("INSERT INTO TSGZ_INDICATOR VALUES ('2010406', '是否参加攻防演习', '2010400', 1)");
        kv("A", "2026", "v", "2010400", "2010406", "是");
        kv("A", "2026", "v", "201040001", "2010401", "省级");
        kv("A", "2026", "v", "201040002", "2010401", "行业级");
        kv("A", "2026", "old", "2010400", "2010406", "否");
        kv("B", "2026", "v", "201040001", "2010401", "国家级");
        var query = query("2010400", "2026");
        var page = service.page(query);
        assertEquals(4, page.total());
        var activities = page.rows().stream().filter(row -> row.getValues().containsKey("2010401")).toList();
        assertEquals(3, activities.size());
        for (Row row : activities) {
            if ("A".equals(row.getOrgCode())) assertEquals(List.of("是"), row.getValues().get("2010406"));
            else assertFalse(row.getValues().containsKey("2010406"));
        }
        assertEquals(3, service.statistics(query).totals().records());
        query.setFilters(List.of(new Filter("2010406", "否", "EQUAL")));
        query.setSortCode("2010406");
        var absent = service.page(query);
        assertEquals(1, absent.total());
        query.setRecordId(absent.rows().get(0).getRecordId());
        assertEquals(List.of("否"), service.detail(query).getValues().get("2010406"));
        query.setVisibleCodes(List.of("2010406"));
        try (var workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook(new java.io.ByteArrayInputStream(service.export(query).getContent()))) {
            assertEquals("否", workbook.getSheetAt(0).getRow(1).getCell(0).getStringCellValue());
        }
    }

    @Test void levelProtectionSixDetailsKeepTheirOwnFieldsAndInheritFormCoverage() throws Exception {
        for (String code : List.of("2010103", "2010105")) {
            sql("INSERT INTO TSGZ_INDICATOR VALUES (?, ?, '2010100', 1)", code, "字段" + code);
        }
        kv("JJJY0069", "2026", "1793873495607", "2010100", "2010101", "是");
        List<String> levels = List.of("三级", "二级", "一级", "二级", "三级", "四级");
        List<String> dates = List.of("2025-03", "2026-04", "无", "2026-06", "2026-04", "2025-05");
        for (int i = 0; i < 6; i++) {
            String parent = "2010100" + String.format("%02d", i + 1);
            kv("JJJY0069", "2026", "1793873495607", parent, "2010102", "系统" + (i + 1));
            kv("JJJY0069", "2026", "1793873495607", parent, "2010103", "证书" + (i + 1));
            kv("JJJY0069", "2026", "1793873495607", parent, "2010104", levels.get(i));
            kv("JJJY0069", "2026", "1793873495607", parent, "2010105", "2024-0" + (i + 1));
            kv("JJJY0069", "2026", "1793873495607", parent, "2010106", dates.get(i));
        }
        kv("JJJY0069", "2026", "old-version", "2010100", "2010101", "否");
        kv("JJJY0069", "2026", "old-version", "201010001", "2010104", "五级");
        kv("JJJY0069", "2026", "old-version", "201010001", "2010106", "2026-01");
        kv("JJJY0069", "2026", "1793873495607", "201010099", "2010104", "五级");
        kv("JJJY0069", "2026", "1793873495607", "201010001", "2010106", "2026-01");
        sql("UPDATE TSGZ_INDICATOR_DATA SET REPORT_PERIOD='半年报' WHERE INDICATOR_CODE='2010106' AND INDICATOR_VALUE='2026-01' AND REPORT_VERSION='1793873495607'");
        var query = query("2010100", "2026");
        var page = service.page(query);
        assertEquals(6, page.total());
        for (int i = 0; i < 6; i++) {
            var row = page.rows().get(i);
            assertEquals("2010100" + String.format("%02d", i + 1), row.getParentId());
            assertEquals(List.of("系统" + (i + 1)), row.getValues().get("2010102"));
            assertEquals(List.of("证书" + (i + 1)), row.getValues().get("2010103"));
            assertEquals(List.of(levels.get(i)), row.getValues().get("2010104"));
            assertEquals(List.of("2024-0" + (i + 1)), row.getValues().get("2010105"));
            assertEquals(List.of(dates.get(i)), row.getValues().get("2010106"));
            assertEquals(List.of("是"), row.getValues().get("2010101"));
        }
        var grades = series(query, "2010104").data();
        assertEquals(new BigDecimal("1"), cellByName(grades, "一级"));
        assertEquals(new BigDecimal("2"), cellByName(grades, "二级"));
        assertEquals(new BigDecimal("2"), cellByName(grades, "三级"));
        assertEquals(new BigDecimal("1"), cellByName(grades, "四级"));
        assertEquals(new BigDecimal("1"), cellByName(series(query, "2010101").data(), "是"));
        var assessment = series(query, "2010106").data();
        assertEquals(new BigDecimal("1"), cellByName(assessment, "已开展"));
        assertEquals(new BigDecimal("2"), cellByName(assessment, "未开展"));
        query.setFilters(List.of(new Filter("2010101", "是", "EQUAL"), new Filter("2010104", "二级", "EQUAL")));
        assertEquals(2, service.page(query).total());
        assertEquals(new BigDecimal("1"), cellByName(series(query, "2010101").data(), "是"));
        assertEquals(Set.of("二级", "三级", "未填报"), new HashSet<>(service.options(query, "2010104")));
        query.setFilters(List.of(new Filter("2010101", "否", "EQUAL")));
        assertEquals(0, service.page(query).total());
        query.setFilters(List.of(new Filter("2010104", "三级", "EQUAL"), new Filter("2010106", "2026-06", "EQUAL")));
        assertEquals(0, service.page(query).total());
        query.setFilters(List.of(new Filter("2010104", "三级", "EQUAL"), new Filter("2010106", "2026-04", "EQUAL")));
        var filtered = service.page(query);
        assertEquals(1, filtered.total());
        query.setRecordId(filtered.rows().get(0).getRecordId());
        assertEquals(List.of("系统5"), service.detail(query).getValues().get("2010102"));
        query.setRecordId(null);
        query.setVisibleCodes(List.of("2010101", "2010102", "2010104"));
        try (var workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook(new java.io.ByteArrayInputStream(service.export(query).getContent()))) {
            var sheet = workbook.getSheetAt(0);
            assertEquals(1, sheet.getLastRowNum());
            assertEquals("是", sheet.getRow(1).getCell(0).getStringCellValue());
            assertEquals("系统5", sheet.getRow(1).getCell(1).getStringCellValue());
            assertEquals("三级", sheet.getRow(1).getCell(2).getStringCellValue());
        }
    }

    @Test void levelProtectionCoverageCountsFormFieldOnceDespiteMultipleChildSystems() throws Exception {
        org("A", "2026", "上海证监局", "机构A");
        org("B", "2026", "广东证监局", "机构B");
        for (String parent : List.of("201010001", "201010002")) {
            kv("A", "2026", "v", parent, "2010102", "系统" + parent);
        }
        kv("A", "2026", "v", null, "2010101", "是");
        kv("B", "2026", "v", "201010001", "2010102", "系统B");
        kv("B", "2026", "v", "201010001", "2010101", "否");
        kv("C", "2026", "v", "201010001", "2010102", "未填写覆盖状态");
        kv("C", "2026", "v", null, "2010101", "");
        var query = query("2010100", "2026");
        var coverage = series(query, "2010101").data();
        assertEquals(new BigDecimal("1"), cellByName(coverage, "是"));
        assertEquals(new BigDecimal("1"), cellByName(coverage, "否"));
        assertEquals(new BigDecimal("1"), cellByName(coverage, "未填报"));
        query.setFilters(List.of(new Filter("1010101", "机构A", "EQUAL")));
        assertEquals(1, series(query, "2010101").data().size());
        assertEquals(new BigDecimal("1"), cellByName(series(query, "2010101").data(), "是"));
        when(permission.currentScope()).thenReturn(new LedgerAccessScope(true, "广东证监局"));
        var scoped = series(query("2010100", "2026"), "2010101").data();
        assertEquals(1, scoped.size());
        assertEquals(new BigDecimal("1"), cellByName(scoped, "否"));
    }

    @Test void levelProtectionCoverageChecksYearVersionAndPeriodButNotChildParentId() throws Exception {
        for (String org : List.of("A", "B", "C", "D", "E")) {
            kv(org, "2026", "v", "system", "2010102", "系统" + org);
        }
        kv("A", "2026", "v", "system", "2010101", "是");
        kv("B", "2026", "other", "system", "2010101", "是");
        kv("C", "2025", "v", "system", "2010101", "是");
        kv("D", "2026", "v", "another-system", "2010101", "是");
        kv("E", "2026", "v", "system", "2010101", "是");
        sql("UPDATE TSGZ_INDICATOR_DATA SET REPORT_PERIOD='半年报' WHERE ORG_CODE='E' AND INDICATOR_CODE='2010101'");
        var query = query("2010100", "2026");
        var coverage = series(query, "2010101").data();
        assertEquals(1, coverage.size());
        assertEquals(new BigDecimal("2"), cellByName(coverage, "是"));
        // Read-only statistics count existing field rows as-is, without institution deduplication.
        kv("A", "2026", "v", "another-copy", "2010101", "是");
        assertEquals(new BigDecimal("3"), cellByName(series(query, "2010101").data(), "是"));
    }

    @Test void levelAssessmentCountsOnlyLevelThreeToFiveSystemsBySelectedReportYear() throws Exception {
        org("A", "2026", "上海证监局", "机构A");
        org("B", "2026", "广东证监局", "机构B");
        String[][] cases = {{"三级", "2026-09"}, {"四级", "2025-06"}, {"五级", "无"},
                {"三级", ""}, {"二级", "2026-09"}, {"一级", "2026-09"},
                {"", "2026-09"}, {"三级", null}, {"五级", "2026-01"}, {"四级", "2026-99"}};
        for (int i = 0; i < cases.length; i++) {
            String parent = "assessment" + i;
            kv("A", "2026", "v", parent, "2010102", "同名备案系统");
            kv("A", "2026", "v", parent, "2010104", cases[i][0]);
            if (cases[i][1] != null) kv("A", "2026", "v", parent, "2010106", cases[i][1]);
        }
        kv("B", "2026", "v", "b", "2010102", "其他辖区系统");
        kv("B", "2026", "v", "b", "2010104", "三级");
        kv("B", "2026", "v", "b", "2010106", "2026-10");
        kv("A", "2025", "old", "historic", "2010102", "历史系统");
        kv("A", "2025", "old", "historic", "2010104", "三级");
        kv("A", "2025", "old", "historic", "2010106", "2025-09");
        var query = query("2010100", "2026");
        var assessment = series(query, "2010106");
        assertEquals("LEVEL_ASSESSMENT", assessment.kind());
        assertEquals("个", assessment.unit());
        assertEquals(new BigDecimal("3"), cellByName(assessment.data(), "已开展"));
        assertEquals(new BigDecimal("5"), cellByName(assessment.data(), "未开展"));
        query.setFilters(List.of(new Filter("1010101", "机构A", "EQUAL")));
        assertEquals(new BigDecimal("2"), cellByName(series(query, "2010106").data(), "已开展"));
        query.setFilters(List.of(new Filter("2010104", "二级", "EQUAL")));
        assertTrue(series(query, "2010106").data().isEmpty());
        when(permission.currentScope()).thenReturn(new LedgerAccessScope(true, "上海证监局"));
        assertEquals(new BigDecimal("2"), cellByName(series(query("2010100", "2026"), "2010106").data(), "已开展"));
        var historical = series(query("2010100", "2025"), "2010106").data();
        assertEquals(1, historical.size());
        assertEquals(new BigDecimal("1"), cellByName(historical, "已开展"));
    }

    @Test void levelAssessmentMatchesGradeAndDateToTheSameSystemVersionAndPeriod() throws Exception {
        for (int i = 1; i <= 5; i++) {
            kv("A", "2026", "v", "s" + i, "2010102", "系统" + i);
            kv("A", "2026", "v", "s" + i, "2010104", "三级");
        }
        kv("A", "2026", "v", "s1", "2010106", "2026-09");
        kv("A", "2026", "v", "s1", "2010106", "2026-09");
        kv("A", "2026", "other", "s2", "2010106", "2026-09");
        kv("A", "2025", "v", "s3", "2010106", "2026-09");
        kv("A", "2026", "v", "other-parent", "2010106", "2026-09");
        kv("A", "2026", "v", "s5", "2010106", "2026-09");
        sql("UPDATE TSGZ_INDICATOR_DATA SET REPORT_PERIOD='半年报' WHERE INDICATOR_CODE='2010106' AND PARENT_ID='s5'");
        kv("A", "2026", "v", "s6", "2010102", "级别来源不匹配");
        kv("A", "2026", "other", "s6", "2010104", "三级");
        kv("A", "2026", "v", "s6", "2010106", "2026-09");
        var buckets = series(query("2010100", "2026"), "2010106").data();
        assertEquals(new BigDecimal("1"), cellByName(buckets, "已开展"));
        assertEquals(new BigDecimal("4"), cellByName(buckets, "未开展"));
    }

    @Test void dataRiskChartCountsEntriesAndStorageAmountDoesNotMultiply() throws Exception {
        for (int i = 1; i <= 2; i++) {
            String parent = "11000000" + i;
            kv("A", "2026", "v", parent, "1100101", "数据" + i);
            kv("A", "2026", "v", parent, "1100102", "业务数据");
            kv("A", "2026", "v", parent, "1100103", "100");
            kv("A", "2026", "v", parent, "1100401", i == 1 ? "是" : "否");
            kv("A", "2026", "v", parent, "110020401", "境内");
            kv("A", "2026", "v", parent, "110020402", "境外");
        }
        assertEquals(2, series(query("1100000", "2026"), "1100401").data().size());
        var storage = series(query("1100000", "2026"), "1100204").data();
        assertEquals("境内外混合", storage.get(0).getName());
        assertEquals(0, new BigDecimal("200").compareTo(storage.get(0).getValue()));
    }

    @Test void roomMapUsesPhysicalAddressNotInstitutionAndCabinetSum() throws Exception {
        org("A", "2026", "上海证监局", "A");
        for (var entry : Map.of("p1", "深圳市南山区", "p2", "上海市浦东新区").entrySet()) {
            kv("A", "2026", "v", entry.getKey(), "1120101", "机房");
            kv("A", "2026", "v", entry.getKey(), "1120104", entry.getValue());
            kv("A", "2026", "v", entry.getKey(), "1120105", "10");
        }
        assertEquals(Set.of("广东", "上海"), new HashSet<>(series(query("1120100", "2026"), "PROVINCE").data().stream().map(Bucket::getName).toList()));
        var query = query("1120100", "2026"); query.setProvince("广东");
        assertEquals(1, service.page(query).total());
        assertEquals(0, new BigDecimal("10").compareTo(series(query, "CABINETS").data().get(0).getValue()));
    }

    @Test void roomProvinceSummaryAndModeFiltersUseSamePhysicalRoomRecords() throws Exception {
        for (int i = 0; i < 3; i++) {
            String parent = "room" + i;
            kv("A", "2026", "v", parent, "1120101", "同名机房");
            kv("A", "2026", "v", parent, "1120104", i == 2 ? "深圳市南山区" : "上海市浦东新区");
            kv("A", "2026", "v", parent, "1120103", i == 0 ? "自建机房,托管机房" : i == 1 ? "自建" : "托管机房");
            kv("A", "2026", "v", parent, "1120105", String.valueOf(10 + i));
            related("A", "2026", "v", parent, "1120102", i == 2 ? "B级" : "A级", null);
        }
        kv("A", "2026", "old", "room0", "1120103", "托管机房");
        var query = query("1120100", "2026");
        var summary = series(query, "ROOM_SUMMARY").data();
        assertEquals(new BigDecimal("2"), cell(summary, "上海", "ROOMS"));
        assertEquals(new BigDecimal("2"), cell(summary, "上海", "SELF"));
        assertEquals(BigDecimal.ONE, cell(summary, "上海", "HOSTED"));
        assertEquals(new BigDecimal("21"), cell(summary, "上海", "CABINETS"));
        query.setProvince("上海");
        assertEquals(2, service.page(query).total());
        assertEquals(Set.of("A级"), series(query, "1120102").data().stream().map(Bucket::getName).collect(java.util.stream.Collectors.toSet()));
        query.setFilters(List.of(new Filter("1120103", "托管机房", "EQUAL")));
        assertEquals(1, service.page(query).total());
        assertEquals(BigDecimal.ONE, cell(series(query, "ROOM_SUMMARY").data(), "上海", "ROOMS"));
        query.setProvince(null);
        query.setFilters(List.of(new Filter("1120103", "自建机房", "EQUAL")));
        assertEquals(2, service.page(query).total());
    }

    @Test void linkedKvKeepsDrillParentsAndDoesNotDependOnSnapshots() throws Exception {
        for (int i = 1; i <= 2; i++) kv("A", "2026", "v", "10600000" + i, "1060101", "系统" + i);
        systemFixture("""
                [{"name":"系统1","emergencyDrill":[{"drillDate":"2026-01","drillScope":["场景1","场景2"]},{"drillDate":"无"}]},
                 {"name":"系统2","emergencyDrill":[{"drillDate":"2026-02","drillScope":"场景3"},{"drillDate":"2026-03","drillScope":"场景4"}]}]
                """);
        var rows = service.page(query("1060800", "2026")).rows();
        assertEquals(List.of("1"), rows.get(0).getValues().get("DRILL_COUNT"));
        assertEquals(List.of("2"), rows.get(1).getValues().get("DRILL_COUNT"));
        assertEquals(List.of("2026-01"), rows.get(0).getValues().get("1060801"));
        assertTrue(rows.get(0).getWarnings().isEmpty());
        sql("UPDATE TSGZ_ANNUAL_INDICATOR_REPORT_RECORD SET REPORT_VERSION='draft'");
        rows = service.page(query("1060800", "2026")).rows();
        assertTrue(rows.get(0).getWarnings().isEmpty());
        assertEquals(List.of("1"), rows.get(0).getValues().get("DRILL_COUNT"));
    }

    @Test void paginationDoesNotChangeStatisticsAndInvalidScopesFailClosed() throws Exception {
        for (int i = 0; i < 3; i++) kv("A", "2026", "v", "p" + i, "1080101", "site");
        var query = query("1080100", "2026"); query.setPageSize(1); query.setPageNum(2);
        assertEquals(1, service.page(query).rows().size()); assertEquals(3, service.statistics(query).totals().records());
        query.setFilters(List.of(new Filter("1090111", "x", "EQUAL")));
        assertThrows(RuntimeException.class, () -> service.page(query));
        assertThrows(RuntimeException.class, () -> service.page(query("bad", "2026")));
        assertThrows(RuntimeException.class, () -> service.page(query("1080100", "2026' OR 1=1")));
    }

    @Test void productNameFilterSearchesAllProductFamiliesWithinTheSameSystem() throws Exception {
        for (int i = 1; i <= 2; i++) kv("A", "2026", "v", "10600000" + i, "1060101", "系统" + i);
        systemFixture("""
                [{"name":"系统1","os":[{"dictValue":"银河麒麟","version":"V10"}]},
                 {"name":"系统2","db":[{"dictValue":"达梦数据库","version":"V8"}]}]
                """);
        var query = query("1060400", "2026");
        assertTrue(service.metadata(query).filterColumns().stream().anyMatch(column -> column.code().equals("PRODUCT_NAME")));
        assertTrue(service.options(query, "PRODUCT_NAME").isEmpty()); // Preserve text search, avoid a snapshot scan for suggestions.
        query.setFilters(List.of(new Filter("PRODUCT_NAME", "达梦", "LIKE")));
        assertEquals(1, service.page(query).total());
        assertEquals(List.of("系统2"), service.page(query).rows().get(0).getValues().get("1060101"));
        assertEquals(1, service.statistics(query).totals().records());
        assertTrue(service.export(query).getContent().length > 100);
        query.setFilters(List.of(new Filter("PRODUCT_NAME", "银河", "LIKE"), new Filter("1060101", "系统2", "LIKE")));
        assertEquals(0, service.page(query).total());
    }

    @Test void complexDrillFilterKeepsListStatisticsAndExportInTheSameScope() throws Exception {
        for (int i = 1; i <= 2; i++) kv("A", "2026", "v", "10600000" + i, "1060101", "系统" + i);
        systemFixture("""
                [{"name":"系统1","emergencyDrill":[{"drillDate":"2026-01"}]},
                 {"name":"系统2","emergencyDrill":[{"drillDate":"2026-02"},{"drillDate":"2026-03"}]}]
                """);
        var query = query("1060800", "2026"); query.setFilters(List.of(new Filter("DRILL_COUNT", "2", "EQUAL")));
        assertEquals(1, service.page(query).total());
        assertEquals(List.of("系统2"), service.page(query).rows().get(0).getValues().get("1060101"));
        assertEquals(1, service.statistics(query).totals().records());
        assertEquals("2", series(query, "DRILL_COUNT").data().get(0).getName());
        assertTrue(service.export(query).getContent().length > 100);
    }

    @Test void dictionaryParentAndChildAreBothPreservedInRoomGradeChartAndFilter() throws Exception {
        kv("A", "2026", "v", "r1", "1120101", "同名机房");
        kv("A", "2026", "v", "r2", "1120101", "同名机房");
        related("A", "2026", "v", "r1", "1120102", "国标", "A级");
        related("A", "2026", "v", "r2", "1120102", "国标", "B级");
        var query = query("1120100", "2026");
        assertTrue(service.options(query, "1120102").containsAll(List.of("国标", "A级", "B级", "Tier I", "未填报")));
        assertEquals(2, series(query, "1120102").data().size());
        query.setFilters(List.of(new Filter("1120102", "国标 / A级", "EQUAL")));
        assertEquals(1, service.page(query).total());
        assertEquals(1, service.statistics(query).totals().records());
    }

    @Test void businessFiltersMustMatchTheSameRecordAndSourceVersion() throws Exception {
        kv("A", "2026", "v", "app1", "1090111", "甲");
        kv("A", "2026", "v", "app2", "1090111", "乙");
        kv("A", "2026", "v", "app1", "1090104", "客服");
        kv("A", "2026", "v", "app2", "1090104", "投研");
        kv("A", "2026", "draft", "app1", "1090104", "投研");
        var query = query("1090000", "2026"); query.setFilters(List.of(new Filter("1090111", "甲", "EQUAL"), new Filter("1090104", "投研", "EQUAL")));
        assertEquals(0, service.page(query).total());
        assertEquals(0, service.statistics(query).totals().records());
    }

    @Test void tradingCustomerCountsUseNumericBandsAndExactApplicationIdentity() throws Exception {
        var counts = List.of("0", "111", "500", "501", "1000", "1001", "5000", "5001", "10000",
                "10001", "24935", "100000", "100001", "805331", "1000000", "1000001", "2004490",
                "", "未知", "-1", "1.5", "500-1000", " 750 ");
        for (int i = 0; i < counts.size(); i++) {
            String parent = "app" + i;
            kv("A", "2026", "v", parent, "1090111", "应用" + i);
            kv("A", "2026", "v", parent, "1090108", "是");
            kv("A", "2026", "v", parent, "1090109", counts.get(i));
        }
        kv("A", "2026", "v", "missing", "1090111", "客户量缺失");
        kv("A", "2026", "v", "missing", "1090108", "是");
        // The magnitude field must never substitute for the numeric customer count.
        kv("A", "2026", "v", "missing", "1090107", "100万人以上");
        for (String flag : List.of("否", "", "不适用")) {
            kv("A", "2026", "v", flag, "1090111", "排除" + flag);
            kv("A", "2026", "v", flag, "1090108", flag);
            kv("A", "2026", "v", flag, "1090109", "100");
        }
        kv("A", "2026", "v", "noFlag", "1090111", "交易标识缺失");
        kv("A", "2026", "old", "noFlag", "1090108", "是");
        kv("A", "2026", "v", "app0", "1090109", "9999999");
        sql("UPDATE TSGZ_INDICATOR_DATA SET REPORT_PERIOD='半年报' WHERE INDICATOR_VALUE='9999999'");
        kv("A", "2026", "old", "app0", "1090109", "9999999");
        var query = query("1090000", "2026");
        var buckets = series(query, "1090109").data();
        var expected = Map.of("0-500", 3, "500-1000", 3, "1000-5000", 2, "5000-1万", 2,
                "1万-10万人", 3, "10万-100万人", 3, "100万人以上", 2, "未填报", 6);
        assertEquals(expected.keySet(), new HashSet<>(buckets.stream().map(Bucket::getName).toList()));
        for (var entry : expected.entrySet()) {
            assertEquals(BigDecimal.valueOf(entry.getValue()), cellByName(buckets, entry.getKey()));
            query.setFilters(List.of(new Filter("1090109", entry.getKey(), "TRADING")));
            assertEquals(entry.getValue().longValue(), service.page(query).total());
        }
        when(permission.currentScope()).thenReturn(new LedgerAccessScope(true, "广东证监局"));
        assertTrue(series(query("1090000", "2026"), "1090109").data().isEmpty());
    }

    @Test void halfYearAndCustomerCountUseTheActualKvValues() throws Exception {
        kv("A", "2026", "v", "app1", "1090111", "甲");
        kv("A", "2026", "v", "app1", "1090110", "2024-07");
        kv("A", "2026", "v", "app1", "1090108", "是");
        kv("A", "2026", "v", "app1", "1090109", "750");
        kv("A", "2026", "v", "app2", "1090111", "乙");
        kv("A", "2026", "v", "app2", "1090108", "否");
        kv("A", "2026", "v", "app2", "1090109", "3000");
        for (String month : List.of("2025-01", "2025-06", "2025-07", "2025-12", "2026-01", "2026-06",
                "2027-01", "2025-13", "2025-02x")) {
            kv("A", "2026", "v", month, "1090111", month);
            kv("A", "2026", "v", month, "1090110", month);
        }
        var query = query("1090000", "2026");
        var buckets = series(query, "1090110").data();
        assertEquals(List.of("2025年以前", "2025上半年", "2025下半年", "2026上半年", "2026下半年"),
                buckets.stream().map(Bucket::getName).toList());
        assertEquals(List.of(1, 2, 2, 2, 0), buckets.stream().map(b -> b.getValue().intValueExact()).toList());
        for (var bucket : buckets) {
            query.setFilters(List.of(new Filter("1090110", bucket.getName(), "HALF_YEAR")));
            assertEquals(bucket.getValue().longValueExact(), service.page(query).total());
        }
        assertEquals(List.of("500-1000"), series(query("1090000", "2026"), "1090109").data().stream().map(Bucket::getName).toList());
    }

    @Test void institutionAuditTypeCombinesInternalExternalAndDrillsToAllScopedRecords() throws Exception {
        kv("A", "2026", "v", "a1", "2010501", "内部审计");
        kv("A", "2026", "v", "a2", "2010501", "外部审计");
        kv("B", "2026", "v", "b1", "2010501", "内部审计");
        kv("A", "2026", "v", "a1", "201050201", "全面审计");
        kv("A", "2026", "v", "a2", "201050201", "全面审计");
        var query = query("2010500", "2026");
        assertEquals(Set.of("内部和外部", "内部审计"), new HashSet<>(series(query, "2010501").data().stream().map(Bucket::getName).toList()));
        assertEquals(new BigDecimal("1"), series(query, "2010502").data().stream().filter(bucket -> bucket.getName().equals("全面审计")).findFirst().orElseThrow().getValue());
        query.setFilters(List.of(new Filter("2010501", "内部和外部", "AUDIT_TYPE")));
        assertEquals(2, service.page(query).total());
        assertEquals(1, service.statistics(query).totals().institutions());
        query.setRecordId(service.page(query).rows().get(0).getRecordId());
        assertEquals("A", service.detail(query).getOrgCode());
    }

    @Test void assessmentUsesSelectedYearAndAnyMatchingAssessmentWinsPerInstitution() throws Exception {
        for (var record : List.of(List.of("A", "a1", "2025-01"), List.of("A", "a2", "2026-09"), List.of("B", "b1", "无"))) {
            kv(record.get(0), "2026", "v", record.get(1), "2010301", "评估机构");
            kv(record.get(0), "2026", "v", record.get(1), "2010303", record.get(2));
        }
        var query = query("2010300", "2026");
        assertEquals(Set.of("已开展", "未开展"), new HashSet<>(series(query, "2010303").data().stream().map(Bucket::getName).toList()));
        query.setFilters(List.of(new Filter("2010303", "已开展", "ASSESSMENT_YEAR")));
        assertEquals(2, service.page(query).total());
        assertEquals(1, service.statistics(query).totals().institutions());
    }

    @Test void auditScopeSplitsSelectionsExcludesUnperformedAndDeduplicatesInstitutions() throws Exception {
        kv("A", "2026", "v", "a1", "2010501", "外部审计");
        kv("A", "2026", "v", "a1", "2010502", "专项审计,信息技术治理,信息技术合规与风险管理,专项审计");
        kv("A", "2026", "v", "a2", "2010501", "内部审计");
        kv("A", "2026", "v", "a2", "201050201", "信息技术治理");
        kv("A", "2026", "v", "a2", "201050202", "全面审计");
        kv("B", "2026", "v", "b1", "2010501", "内部审计");
        kv("B", "2026", "v", "b1", "2010502", " 专项审计 ， 信息技术安全管理；应急管理、其他 ");
        kv("C", "2026", "v", "c1", "2010501", "未开展");
        kv("C", "2026", "v", "c1", "2010502", "专项审计,应急管理");
        kv("D", "2025", "v", "d1", "2010501", "外部审计");
        kv("D", "2025", "v", "d1", "2010502", "专项审计");
        kv("A", "2026", "old", "a1", "2010502", "其他");
        var query = query("2010500", "2026");
        var buckets = series(query, "2010502").data();
        Map<String, BigDecimal> counts = buckets.stream().collect(java.util.stream.Collectors.toMap(Bucket::getName, Bucket::getValue));
        assertEquals(7, counts.size());
        assertEquals(new BigDecimal("2"), counts.get("专项审计"));
        assertEquals(BigDecimal.ONE, counts.get("信息技术治理"));
        assertEquals(BigDecimal.ONE, counts.get("全面审计"));
        assertEquals(BigDecimal.ONE, counts.get("应急管理"));
        assertEquals(BigDecimal.ONE, counts.get("其他"));
        assertTrue(service.options(query, "2010502").contains("信息技术治理"));
        assertFalse(service.options(query, "2010502").stream().anyMatch(name -> name.contains(",")));
        query.setFilters(List.of(new Filter("2010502", "信息技术治理", "EQUAL")));
        assertEquals(2, service.page(query).total());
        assertEquals(BigDecimal.ONE, series(query, "2010502").data().stream().filter(b -> b.getName().equals("信息技术治理")).findFirst().orElseThrow().getValue());
        query.setFilters(List.of(new Filter("2010501", "未开展", "EQUAL")));
        assertTrue(series(query, "2010502").data().isEmpty());
        query.setFilters(List.of());
        when(permission.currentScope()).thenReturn(new LedgerAccessScope(true, "上海证监局"));
        sql("UPDATE koca_org_info_base SET csrc_region_name = CASE WHEN org_code = 'A' THEN '上海证监局' ELSE '广东证监局' END");
        counts = series(query, "2010502").data().stream().collect(java.util.stream.Collectors.toMap(Bucket::getName, Bucket::getValue));
        assertEquals(BigDecimal.ONE, counts.get("专项审计"));
        assertEquals(BigDecimal.ZERO, counts.get("其他"));
    }

    @Test void auditScopeDeduplicationSurvivesStatisticsBatchBoundaries() throws Exception {
        for (int i = 0; i < 501; i++) {
            kv("A", "2026", "v", "audit" + i, "2010501", "内部审计");
            kv("A", "2026", "v", "audit" + i, "2010502", "全面审计,专项审计");
        }
        var data = series(query("2010500", "2026"), "2010502").data();
        assertEquals(BigDecimal.ONE, data.stream().filter(b -> b.getName().equals("全面审计")).findFirst().orElseThrow().getValue());
        assertEquals(BigDecimal.ONE, data.stream().filter(b -> b.getName().equals("专项审计")).findFirst().orElseThrow().getValue());
    }

    @ParameterizedTest @org.junit.jupiter.params.provider.ValueSource(strings = {"2020100", "2020200"})
    void changeOrganizationReportsCountRecordsKeepFiveAndMergeOthers(String groupCode) throws Exception {
        String anchor = AssetClassificationCatalog.resolve(groupCode).anchor();
        String[] names = {"甲机构", "乙机构", "丙机构", "丁机构", "戊机构", "己机构", "庚机构"};
        for (int i = 0; i < names.length; i++) {
            String orgCode = "O" + i;
            org(orgCode, "2026", "上海证监局", names[i]);
            for (int j = 0; j < (i == 6 ? 3 : 1); j++) {
                kv(orgCode, "2026", "v", "record" + j, anchor, "同名系统");
            }
        }
        kv("OTHER_YEAR", "2025", "v", "r", anchor, "去年计划");
        var query = query(groupCode, "2026");
        var statistics = service.statistics(query);
        assertEquals(3, statistics.series().size());
        assertEquals("ORG_REPORTS", statistics.series().get(1).code());
        assertFalse(statistics.series().stream().anyMatch(s -> s.code().equals("2020201")));
        var data = series(query, "ORG_REPORTS").data();
        assertEquals(6, data.size());
        assertEquals("庚机构", data.get(0).getName());
        assertEquals(new BigDecimal("3"), data.get(0).getValue());
        List<String> tiedNames = new ArrayList<>(List.of(names).subList(0, 6));
        tiedNames.sort(java.text.Collator.getInstance(Locale.CHINA));
        assertEquals(tiedNames.subList(0, 4), data.subList(1, 5).stream().map(Bucket::getName).toList());
        assertEquals("其他", data.get(5).getName());
        assertEquals(new BigDecimal("2"), data.get(5).getValue());
        assertEquals(new BigDecimal("9"), data.stream().map(Bucket::getValue).reduce(BigDecimal.ZERO, BigDecimal::add));
        query.setFilters(List.of(new Filter("1010101", "庚机构", "EQUAL")));
        assertEquals(1, series(query, "ORG_REPORTS").data().size());
        assertEquals(new BigDecimal("3"), series(query, "ORG_REPORTS").data().get(0).getValue());
        query.setFilters(List.of());
        sql("UPDATE koca_org_info_base SET csrc_region_name = '广东证监局' WHERE org_code = 'O6'");
        when(permission.currentScope()).thenReturn(new LedgerAccessScope(true, "广东证监局"));
        assertEquals(List.of("庚机构"), series(query, "ORG_REPORTS").data().stream().map(Bucket::getName).toList());
    }

    @Test void missingTamperAndTradingChartFiltersUseTheSameDerivedSemantics() throws Exception {
        for (int i = 1; i <= 3; i++) kv("A", "2026", "v", "w" + i, "1080101", "网站" + i);
        kv("A", "2026", "v", "w1", "1080105", "安全厂商");
        kv("A", "2026", "v", "w2", "1080105", "无");
        var query = query("1080100", "2026");
        query.setFilters(List.of(new Filter("1080105", "有", "TAMPER_STATE")));
        assertEquals(1, service.page(query).total());
        query.setFilters(List.of(new Filter("1080105", "未填报", "MISSING")));
        assertEquals(List.of("网站3"), service.page(query).rows().get(0).getValues().get("1080101"));
        assertTrue(series(query, "1080105").data().isEmpty());
        for (int i = 1; i <= 2; i++) {
            kv("A", "2026", "v", "app" + i, "1090111", "应用");
            kv("A", "2026", "v", "app" + i, "1090108", i == 1 ? "是" : "否");
            kv("A", "2026", "v", "app" + i, "1090109", "750");
        }
        query = query("1090000", "2026");
        query.setFilters(List.of(new Filter("1090109", "500-1000", "TRADING")));
        assertEquals(1, service.page(query).total());
        query.setFilters(List.of(new Filter("1090110", "未填报", "HALF_YEAR")));
        assertEquals(2, service.page(query).total());
    }

    @Test void portalTamperDeploymentCountsDistinctInstitutionsWithinEachCategory() throws Exception {
        String[] vendors = {"安全厂商甲", "安全厂商乙", " 自建 ", "无", " 无 ", "   "};
        for (int i = 0; i < vendors.length; i++) {
            kv("A", "2026", "v", "site" + i, "1080101", "网站" + i);
            kv("A", "2026", "v", "site" + i, "1080105", vendors[i]);
        }
        kv("A", "2026", "v", "missing", "1080101", "未填报供应商网站");
        kv("B", "2026", "v", "site0", "1080101", "B网站");
        kv("B", "2026", "v", "site0", "1080105", "另一厂商");
        kv("B", "2026", "v", "site1", "1080101", "B自建网站");
        kv("B", "2026", "v", "site1", "1080105", "自建");
        kv("C", "2025", "v", "site0", "1080101", "去年网站");
        kv("C", "2025", "v", "site0", "1080105", "无");
        // Unmatched vendor values in other versions/periods do not classify A's sites.
        kv("A", "2026", "old", "missing", "1080105", "无");
        sql("INSERT INTO TSGZ_INDICATOR_DATA (ORG_CODE,REPORT_YEAR,REPORT_VERSION,REPORT_PERIOD,PARENT_ID,INDICATOR_CODE,INDICATOR_VALUE) VALUES ('A','2026','v','other','missing','1080105','无')");
        var query = query("1080100", "2026");
        var result = series(query, "1080105");
        assertEquals("家", result.unit());
        assertEquals("门户网站防篡改部署分布", result.title());
        Map<String, BigDecimal> counts = result.data().stream().collect(java.util.stream.Collectors.toMap(Bucket::getName, Bucket::getValue));
        assertEquals(Map.of("部署厂商产品", new BigDecimal("2"), "自建", new BigDecimal("2"), "无防篡改", BigDecimal.ONE), counts);
        query.setFilters(List.of(new Filter("1080105", "自建", "TAMPER_STATE")));
        assertEquals(2, service.page(query).total());
        assertEquals(Set.of("自建"), series(query, "1080105").data().stream().map(Bucket::getName).collect(java.util.stream.Collectors.toSet()));
        query.setFilters(List.of(new Filter("1080105", "部署厂商产品", "TAMPER_STATE")));
        assertEquals(3, service.page(query).total());
        query.setFilters(List.of(new Filter("1080105", "无防篡改", "TAMPER_STATE")));
        assertEquals(2, service.page(query).total());
        when(permission.currentScope()).thenReturn(new LedgerAccessScope(true, "上海证监局"));
        sql("UPDATE koca_org_info_base SET csrc_region_name = CASE WHEN org_code = 'A' THEN '上海证监局' ELSE '广东证监局' END");
        query.setFilters(List.of());
        assertTrue(series(query, "1080105").data().stream().allMatch(bucket -> bucket.getValue().compareTo(BigDecimal.ONE) == 0));
        assertEquals(3, series(query, "1080105").data().size());
    }

    @Test void dataLocationDrillDoesNotMatchOneComponentOfAMixedRecord() throws Exception {
        for (int i = 1; i <= 2; i++) {
            kv("A", "2026", "v", "d" + i, "1100101", "数据" + i);
            kv("A", "2026", "v", "d" + i, "110020401", "境内");
            kv("A", "2026", "v", "d" + i, "1100103", "20");
        }
        kv("A", "2026", "v", "d1", "110020402", "境外");
        var query = query("1100000", "2026");
        query.setFilters(List.of(new Filter("1100204", "境内", "STORAGE_LOCATION")));
        assertEquals(List.of("数据2"), service.page(query).rows().get(0).getValues().get("1100101"));
        assertEquals(new BigDecimal("20"), series(query, "1100204").data().get(0).getValue().stripTrailingZeros().setScale(0));
        query.setFilters(List.of(new Filter("1100204", "境内外混合", "STORAGE_LOCATION")));
        assertEquals(1, service.page(query).total());
    }

    @Test void sumsExcludeMeetingDetailsAndKeepLargeNumbers() throws Exception {
        for (String code : List.of("1020202", "1020203", "1020204", "1020205"))
            sql("INSERT INTO TSGZ_INDICATOR VALUES (?, ?, '1020200', 1)", code, "字段" + code);
        kv("A", "2026", "v", null, "1020201", "32213123123");
        kv("A", "2026", "v", null, "1020202", "2");
        kv("A", "2026", "v", null, "1020203", "4");
        kv("A", "2026", "v", "meeting1", "1020204", "2026-01");
        kv("A", "2026", "v", "meeting1", "1020205", "12345");
        var series = series(query("1020200", "2026"), "TOTALS");
        assertEquals(3, series.data().size());
        assertEquals(0, new BigDecimal("32213123123").compareTo(series.data().stream().filter(bucket -> bucket.getName().equals("字段1020201")).findFirst().orElseThrow().getValue()));
    }

    @Test void numericSortAndExcelUseAllFilteredRowsAndOnlyVisibleColumns() throws Exception {
        sql("UPDATE TSGZ_INDICATOR SET INDICATOR_NAME = '机柜数量（个）' WHERE INDICATOR_CODE = '1120105'");
        for (var entry : Map.of("小机房", "2", "大机房", "10").entrySet()) {
            kv("A", "2026", "v", entry.getKey(), "1120101", entry.getKey());
            kv("A", "2026", "v", entry.getKey(), "1120105", entry.getValue());
        }
        var query = query("1120100", "2026"); query.setSortCode("1120105"); query.setPageSize(1);
        assertEquals(List.of("小机房"), service.page(query).rows().get(0).getValues().get("1120101"));
        query.setDescending(true); query.setVisibleCodes(List.of("1120101"));
        try (var workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook(new java.io.ByteArrayInputStream(service.export(query).getContent()))) {
            var sheet = workbook.getSheetAt(0);
            assertEquals(2, sheet.getLastRowNum());
            assertEquals(1, sheet.getRow(0).getLastCellNum());
            assertEquals("大机房", sheet.getRow(1).getCell(0).getStringCellValue());
            assertEquals("小机房", sheet.getRow(2).getCell(0).getStringCellValue());
        }
    }

    @Test void drillCountIsAnExportableVisibleColumn() throws Exception {
        kv("A", "2026", "v", "106000001", "1060101", "系统");
        systemFixture("""
                [{"name":"系统","emergencyDrill":[{"drillDate":"2026-01"},{"drillDate":"无"}]}]
                """);
        var query = query("1060800", "2026"); query.setVisibleCodes(List.of("DRILL_COUNT"));
        assertTrue(service.metadata(query).columns().stream().anyMatch(column -> column.code().equals("DRILL_COUNT")));
        try (var workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook(new java.io.ByteArrayInputStream(service.export(query).getContent()))) {
            assertEquals("演练次数", workbook.getSheetAt(0).getRow(0).getCell(0).getStringCellValue());
            assertEquals("1", workbook.getSheetAt(0).getRow(1).getCell(0).getStringCellValue());
        }
    }

    @Test void filedAssessmentAndPersonalAmountUseTheirOwnGrain() throws Exception {
        for (String code : List.of("1100301", "1100104")) sql("INSERT INTO TSGZ_INDICATOR VALUES (?, ?, '1100000', 1)", code, "字段" + code);
        org("A", "2026", "上海证监局", "A"); org("B", "2026", "广东证监局", "B");
        for (String parent : List.of("d1", "d2")) {
            kv("A", "2026", "v", parent, "1100101", "数据");
            kv("A", "2026", "v", parent, "1100301", "是");
            kv("A", "2026", "v", parent, "1100104", "3.5");
        }
        kv("A", "2026", "v", "d1", "1100302", "无");
        kv("A", "2026", "v", "d2", "1100302", "2026-07");
        kv("B", "2026", "v", "d3", "1100101", "数据");
        kv("B", "2026", "v", "d3", "1100301", "否");
        var query = query("1100000", "2026");
        var assessment = series(query, "1100302");
        assertEquals(1, assessment.data().size()); assertEquals("开展", assessment.data().get(0).getName());
        assertEquals(new BigDecimal("1"), assessment.data().get(0).getValue());
        assertEquals(0, new BigDecimal("7").compareTo(series(query, "1010104").data().get(0).getValue()));
        query.setFilters(List.of(new Filter("1100302", "开展", "EXPORT_ASSESSMENT")));
        assertEquals(2, service.page(query).total());
    }

    @Test void systemJointBucketsCountAnchorsAndUseSameYearIndependentInstitutionVersion() throws Exception {
        org("A", "2025", "上海证监局", "A"); org("B", "2025", "广东证监局", "B");
        sql("UPDATE TSGZ_INDICATOR_DATA SET INDICATOR_VALUE='证券公司' WHERE ORG_CODE='B' AND INDICATOR_CODE='1010104'");
        sql("UPDATE koca_org_info_base SET org_type='证券公司' WHERE org_code='B'");
        org("A", "2026", "上海证监局", "A新");
        sql("UPDATE TSGZ_INDICATOR_DATA SET INDICATOR_VALUE='其他' WHERE ORG_CODE='A' AND REPORT_YEAR='2026' AND INDICATOR_CODE='1010104'");
        for (int i = 1; i <= 2; i++) {
            kv("A", "2025", "systems-v", "s" + i, "1060101", "同名系统");
            kv("A", "2025", "systems-v", "s" + i, "1060102", i == 1 ? "交易" : "内部支撑");
        }
        kv("B", "2025", "other-systems-v", "s1", "1060101", "同名系统");
        kv("B", "2025", "other-systems-v", "s1", "1060102", "交易");
        kv("A", "2025", "draft", "s1", "1060102", "草稿类型");
        var query = query("1060100", "2025");
        var cells = series(query, "1060102").data();
        assertEquals(3, cells.size());
        assertEquals(new BigDecimal("1"), cell(cells, "交易", "基金公司"));
        assertEquals(new BigDecimal("1"), cell(cells, "内部支撑", "基金公司"));
        assertEquals(new BigDecimal("1"), cell(cells, "交易", "证券公司"));
        query.setFilters(List.of(new Filter("1060102", "交易", "EQUAL"), new Filter("1010104", "基金公司", "EQUAL")));
        assertEquals(1, service.page(query).total());
        assertEquals(1, series(query, "1060102").data().size());
        when(permission.currentScope()).thenReturn(new LedgerAccessScope(true, "上海证监局"));
        assertEquals(2, service.statistics(query("1060100", "2025")).totals().records());
    }

    @Test void dataJointAmountsKeepCloudParentVersionAndYearBoundaries() throws Exception {
        sql("INSERT INTO TSGZ_INDICATOR VALUES ('1100203','云平台','1100200',1)");
        for (int i = 1; i <= 3; i++) {
            kv("A", "2026", "data-v", "d" + i, "1100101", "同名数据");
            kv("A", "2026", "data-v", "d" + i, "1100102", i == 3 ? "核心数据" : "重要数据");
            kv("A", "2026", "data-v", "d" + i, "1100203", i == 2 ? "云乙" : "云甲");
            kv("A", "2026", "data-v", "d" + i, "1100103", String.valueOf(i * 10));
        }
        kv("A", "2026", "draft", "d1", "1100203", "草稿云");
        kv("A", "2026", "draft", "d1", "1100103", "999");
        kv("A", "2026", "data-v", "detached", "1100203", "孤立云");
        kv("A", "2025", "data-v", "d1", "1100103", "888");
        var query = query("1100000", "2026");
        var cells = series(query, "1100102").data();
        assertEquals(3, cells.size());
        assertEquals(0, new BigDecimal("10").compareTo(cell(cells, "重要数据", "云甲")));
        assertEquals(0, new BigDecimal("20").compareTo(cell(cells, "重要数据", "云乙")));
        assertEquals(0, new BigDecimal("30").compareTo(cell(cells, "核心数据", "云甲")));
        query.setFilters(List.of(new Filter("1100102", "重要数据", "EQUAL"), new Filter("1100203", "云乙", "EQUAL")));
        assertEquals(1, service.page(query).total());
        assertEquals(0, new BigDecimal("20").compareTo(series(query, "1100102").data().get(0).getValue()));
    }

    @Test void peopleTotalsDoNotMultiplyByDepartmentsAndRespectSelectedInstitutions() throws Exception {
        org("A", "2026", "上海证监局", "A"); org("B", "2026", "广东证监局", "B");
        kv("A", "2026", "dept-v", "dept1", "1020401", "科技一部");
        kv("A", "2026", "dept-v", "dept2", "1020401", "科技二部");
        kv("B", "2026", "dept-b", "dept1", "1020401", "科技一部");
        kv("A", "2026", "people-v", null, "1020101", "12");
        kv("A", "2026", "funds-v", null, "1030101", "35.5");
        kv("B", "2026", "people-b", null, "1020101", "100");
        kv("B", "2026", "funds-b", null, "1030101", "200");
        kv("A", "2025", "old", null, "1020101", "999");
        var query = query("1020400", "2026");
        var totals = series(query, "PEOPLE_TOTALS").data();
        assertEquals(0, new BigDecimal("112").compareTo(totals.stream().filter(bucket -> bucket.getName().equals("1020101")).findFirst().orElseThrow().getValue()));
        when(permission.currentScope()).thenReturn(new LedgerAccessScope(true, "上海证监局"));
        totals = series(query, "PEOPLE_TOTALS").data();
        assertEquals(2, service.page(query).total());
        assertEquals(0, new BigDecimal("12").compareTo(totals.stream().filter(bucket -> bucket.getName().equals("1020101")).findFirst().orElseThrow().getValue()));
        assertEquals(0, new BigDecimal("35.5").compareTo(totals.stream().filter(bucket -> bucket.getName().equals("1030101")).findFirst().orElseThrow().getValue()));
        query.setFilters(List.of(new Filter("1020401", "科技一部", "EQUAL")));
        assertEquals(1, service.page(query).total());
        assertEquals(0, new BigDecimal("12").compareTo(series(query, "PEOPLE_TOTALS").data().stream().filter(bucket -> bucket.getName().equals("1020101")).findFirst().orElseThrow().getValue()));
    }

    @Test void technologySubsidiariesCountDistinctNonblankNamesWithinYearAndScope() throws Exception {
        org("A", "2026", "上海证监局", "机构A");
        org("B", "2026", "广东证监局", "机构B");
        kv("A", "2026", "v", "101000001", "1010109", "科技甲");
        kv("A", "2026", "v", "101000002", "1010109", "科技甲");
        kv("A", "2026", "v", "101000003", "1010109", " 科技乙 ");
        kv("A", "2026", "v", "101000004", "1010109", "");
        kv("A", "2026", "v", "101000005", "1010109", "   ");
        kv("A", "2026", "v", "101000006", "1010109", null);
        kv("B", "2026", "v", "101000001", "1010109", "科技甲");
        kv("B", "2026", "v", "101000002", "1010109", "科技丙");
        kv("A", "2025", "old", "101000001", "1010109", "历史子公司");
        kv("SYSTEM", "2026", "v", "101000001", "1010109", "排除子公司");
        sql("UPDATE koca_org_info_base SET org_tag='SYSTEM' WHERE org_code='SYSTEM'");
        var query = query("1010000", "2026");
        assertEquals(new BigDecimal("3"), cellByName(series(query, "PEOPLE_TOTALS").data(), "1010109"));
        assertEquals(new BigDecimal("1"), cellByName(series(query("1010000", "2025"), "PEOPLE_TOTALS").data(), "1010109"));
        query.setFilters(List.of(new Filter("1010101", "机构B", "EQUAL")));
        assertEquals(new BigDecimal("2"), cellByName(series(query, "PEOPLE_TOTALS").data(), "1010109"));
        when(permission.currentScope()).thenReturn(new LedgerAccessScope(true, "上海证监局"));
        assertEquals(new BigDecimal("2"), cellByName(series(query("1010000", "2026"), "PEOPLE_TOTALS").data(), "1010109"));
        assertEquals(BigDecimal.ZERO, cellByName(series(query, "PEOPLE_TOTALS").data(), "1010109"));
    }

    private BigDecimal cellByName(List<Bucket> buckets, String name) {
        return buckets.stream().filter(bucket -> bucket.getName().equals(name)).findFirst().orElseThrow().getValue();
    }

    @Test void recoveryBucketsAndDrillsUseIdenticalPerSystemIdentity() throws Exception {
        for (int i = 1; i <= 4; i++) kv("A", "2026", "system-v", "s" + i, "1060101", "系统" + i);
        kv("A", "2026", "system-v", "s1", "1060302", "同城机房");
        kv("A", "2026", "system-v", "s1", "1060304", "异地机房");
        kv("A", "2026", "system-v", "s2", "1060302", "同城机房");
        kv("A", "2026", "system-v", "s2", "1060304", "无");
        kv("A", "2026", "system-v", "s3", "1060302", "不适用");
        kv("A", "2026", "system-v", "s3", "1060304", "异地机房");
        kv("A", "2026", "system-v", "s4", "1060302", "—");
        kv("A", "2026", "draft", "s4", "1060304", "草稿机房");
        var buckets = series(query("1060300", "2026"), "1060302").data();
        assertEquals(Set.of("同城+异地", "同城", "异地", "无"), new HashSet<>(buckets.stream().map(Bucket::getName).toList()));
        for (Bucket bucket : buckets) {
            assertEquals(new BigDecimal("1"), bucket.getValue());
            var query = query("1060300", "2026");
            query.setFilters(List.of(new Filter("1060302", bucket.getName(), "RECOVERY")));
            assertEquals(1, service.page(query).total());
            assertEquals(List.of(bucket.getName()), series(query, "1060302").data().stream().map(Bucket::getName).toList());
        }
        var invalid = query("1060300", "2026");
        invalid.setFilters(List.of(new Filter("1060302", "任意标签", "RECOVERY")));
        assertThrows(RuntimeException.class, () -> service.statistics(invalid));
    }

    @Test void positiveDrillKpiExcludesNoDrillAndUnmatchedSources() throws Exception {
        for (int i = 1; i <= 3; i++) kv("A", "2026", "v", "10600000" + i, "1060101", "系统" + i);
        kv("B", "2026", "v", "106000001", "1060101", "来源缺失系统");
        systemFixture("""
                [{"name":"系统1","emergencyDrill":[{"drillDate":"2026-01","drillScope":["场景1","场景2"]}]},
                 {"name":"系统2","emergencyDrill":[{"drillDate":"无"}]},
                 {"name":"系统3","emergencyDrill":[]}]
                """);
        var query = query("1060100", "2026");
        assertEquals(4, service.statistics(query).totals().records());
        query.setFilters(List.of(new Filter("DRILL_COUNT", "1", "GT_ZERO")));
        assertEquals(1, service.page(query).total());
        assertEquals(List.of("系统1"), service.page(query).rows().get(0).getValues().get("1060101"));
        assertEquals(List.of("1"), series(query, "DRILL_COUNT").data().stream().map(Bucket::getName).toList());
        query.setFilters(List.of(new Filter("DRILL_COUNT", "0", "EQUAL")));
        assertEquals(1, service.page(query).total());
    }

    private BigDecimal cell(List<Bucket> buckets, String name, String group) { return buckets.stream().filter(bucket -> bucket.getName().equals(name) && bucket.getGroup().equals(group)).findFirst().orElseThrow().getValue(); }
    private Series series(Query query, String code) { return service.statistics(query).series().stream().filter(series -> series.code().equals(code)).findFirst().orElseThrow(); }
    private Query query(String group, String year) { var query = new Query(); query.setGroupCode(group); query.setReportYear(year); return query; }
    @ParameterizedTest @MethodSource("everyGroup")
    void everyCategoryIncludesMasterOnlyOrganizationsWithoutInventingBusinessRecords(Group group) throws Exception {
        sql("INSERT INTO koca_org_info_base (org_code,org_name,org_type,csrc_region_name) VALUES ('EMPTY', '主表机构', 'FUND', '上海证监局')");
        var query = query(group.code(), "2026");
        var page = service.page(query);
        assertEquals(1, page.total());
        assertEquals(1, page.institutions());
        var row = page.rows().get(0);
        assertNull(row.getRecordId());
        assertEquals(List.of("主表机构"), row.getValues().get("1010101"));
        assertEquals(List.of("基金公司"), row.getValues().get("1010104"));
        assertEquals(List.of("上海证监局"), row.getValues().get("1010107"));
        assertEquals(3, row.getValues().size());
        assertTrue(row.getWarnings().isEmpty());
        assertEquals(group.code().equals("1010000") ? 1 : 0, service.statistics(query).totals().records());
        query.setOrgCode("EMPTY");
        assertEquals("EMPTY", service.detail(query).getOrgCode());
    }

    @Test void basicInformationListsAndCountsAllMasterInstitutionsWhenOnlyOneHasIndicators() throws Exception {
        org("A", "2025", "深圳证监局", "有指标机构");
        sql("INSERT INTO TSGZ_INDICATOR VALUES ('1010102', '机构简称', '1010000', 1)");
        kv("A", "2025", "org-v", "", "1010102", "已有业务简称");
        sql("UPDATE TSGZ_INDICATOR_DATA SET PARENT_ID='' WHERE ORG_CODE='A'");
        sql("INSERT INTO koca_org_info_base (org_code,org_name,org_type,csrc_region_name) VALUES ('B', '无指标基金一', 'FUND', '深圳证监局')");
        sql("INSERT INTO koca_org_info_base (org_code,org_name,org_type,csrc_region_name) VALUES ('C', '无指标基金二', 'FUND', '深圳证监局')");
        sql("INSERT INTO koca_org_info_base (org_code,org_name,org_type,csrc_region_name) VALUES ('D', '无指标期货', 'FUTURES', '广东证监局')");
        sql("INSERT INTO koca_org_info_base (org_code,org_name,org_type,csrc_region_name) VALUES ('E', '无指标证券', 'SECURITIES', '上海证监局')");
        dictionary("ORG_TYPE", "FUTURES", "期货公司", null);
        dictionary("ORG_TYPE", "SECURITIES", "证券公司", null);
        var query = query("1010000", "2025");
        var page = service.page(query);
        assertEquals(5, page.total());
        assertEquals(5, page.institutions());
        assertEquals(List.of("A", "B", "C", "D", "E"), page.rows().stream().map(Row::getOrgCode).toList());
        assertEquals(4, page.rows().stream().filter(row -> row.getRecordId() == null).count());
        assertEquals("", page.rows().get(0).getParentId());
        assertEquals(List.of("已有业务简称"), page.rows().get(0).getValues().get("1010102"));
        var statistics = service.statistics(query);
        assertEquals(5, statistics.totals().records());
        assertEquals(5, statistics.totals().institutions());
        var types = statistics.series().stream().filter(item -> item.code().equals("1010104")).findFirst().orElseThrow().data();
        assertEquals(new BigDecimal("3"), types.stream().filter(item -> item.getName().equals("基金公司")).findFirst().orElseThrow().getValue());
        assertEquals(new BigDecimal("1"), types.stream().filter(item -> item.getName().equals("期货公司")).findFirst().orElseThrow().getValue());
        assertEquals(new BigDecimal("1"), types.stream().filter(item -> item.getName().equals("证券公司")).findFirst().orElseThrow().getValue());
        when(permission.currentScope()).thenReturn(new LedgerAccessScope(true, "深圳证监局"));
        assertEquals(3, service.page(query).total());
        assertEquals(3, service.statistics(query).totals().institutions());
    }

    @Test void masterOnlyRowsParticipateInPaginationFiltersExportAndJurisdiction() throws Exception {
        org("A", "2026", "上海证监局", "主表A");
        sql("INSERT INTO koca_org_info_base (org_code,org_name,org_type,csrc_region_name) VALUES ('B', '主表B', 'FUND', '上海证监局')");
        sql("INSERT INTO koca_org_info_base (org_code,org_name,org_type,csrc_region_name) VALUES ('C', '其他辖区', 'FUND', '广东证监局')");
        for (String parent : List.of("one", "two")) kv("A", "2026", "v", parent, "1120101", "机房");
        sql("UPDATE TSGZ_INDICATOR_DATA SET INDICATOR_VALUE='错误名称' WHERE INDICATOR_CODE='1010101'");
        when(permission.currentScope()).thenReturn(new LedgerAccessScope(true, "上海证监局"));
        var query = query("1120100", "2026");
        query.setPageSize(2);
        var page = service.page(query);
        assertEquals(3, page.total());
        assertEquals(2, page.institutions());
        assertEquals(List.of("主表A"), page.rows().get(0).getValues().get("1010101"));
        query.setPageNum(2);
        assertEquals("B", service.page(query).rows().get(0).getOrgCode());
        assertEquals(2, service.statistics(query).totals().records());
        query.setFilters(List.of(new Filter("1010101", "主表B", "EQUAL")));
        query.setPageNum(1);
        assertEquals(1, service.page(query).total());
        assertTrue(service.export(query).getContent().length > 100);
        query.setOrgCode("C");
        assertThrows(RuntimeException.class, () -> service.detail(query));
    }

    @Test void businessFiltersExcludeEmptyRowsAndDictionaryDuplicatesDoNotMultiplyRows() throws Exception {
        org("A", "2026", "上海证监局", "A");
        sql("INSERT INTO koca_org_info_base (org_code,org_name,org_type,csrc_region_name) VALUES ('B', 'B', 'FUND', '上海证监局')");
        dictionary("ORG_TYPE", "FUND", "基金公司", null);
        kv("A", "2026", "v", "one", "1120101", "目标机房");
        var query = query("1120100", "2026");
        query.setFilters(List.of(new Filter("1120101", "目标", "LIKE")));
        assertEquals(1, service.page(query).total());
        assertEquals(List.of("基金公司"), service.page(query).rows().get(0).getValues().get("1010104"));
        query.setFilters(List.of());
        assertEquals(2, service.page(query).total());
    }

    @Test void noKvStillProvidesAYearAndOrganizationFieldsAndSecondaryBusinessValuesRemainVisible() throws Exception {
        sql("INSERT INTO koca_org_info_base (org_code,org_name,org_type,csrc_region_name) VALUES ('A', '只有主表', 'FUND', '上海证监局')");
        assertEquals(List.of(java.time.Year.now().toString()), service.catalog().years());
        assertEquals(1, service.page(query("1030000", null)).total());
        sql("INSERT INTO TSGZ_INDICATOR VALUES ('1030102', '运行费用', '1030000', 1)");
        kv("A", "2026", "v", null, "1030102", "123");
        assertEquals(List.of("123"), service.page(query("1030000", "2026")).rows().get(0).getValues().get("1030102"));
        assertEquals(List.of(), service.options(query("1120100", "2026"), "1010101"));
    }

    @ParameterizedTest @MethodSource("everyGroup")
    void systemOrganizationsAreExcludedFromEveryAssetCategory(Group group) throws Exception {
        kv("A", "2026", "v", group.organizationGrain() ? null : "one", group.anchor(), "保留记录");
        kv("B", "2026", "v", group.organizationGrain() ? null : "two", group.anchor(), "排除记录");
        kv("C", "2025", "v", group.organizationGrain() ? null : "three", group.anchor(), "空标签记录");
        sql("UPDATE koca_org_info_base SET org_tag='SYSTEM' WHERE org_code='B'");
        sql("UPDATE koca_org_info_base SET org_tag=NULL WHERE org_code='C'");
        sql("INSERT INTO koca_org_info_base (org_code,org_name,org_type,csrc_region_name) VALUES ('EMPTY', '空业务自建机构', 'FUND', '上海证监局')");
        sql("INSERT INTO koca_org_info_base (org_code,org_name,org_type,org_tag) VALUES ('SYSTEM_EMPTY', '空业务系统机构', 'FUND', 'SYSTEM')");
        var query = query(group.code(), "2026");
        var page = service.page(query);
        assertEquals(2, page.total());
        assertEquals(Set.of("A", "EMPTY"), new HashSet<>(page.rows().stream().map(Row::getOrgCode).toList()));
        assertEquals(2, page.institutions());
        assertEquals(group.code().equals("1010000") ? 2 : 1, service.statistics(query).totals().institutions());
        assertEquals(List.of(), service.options(query, "1010101"));
        assertEquals(List.of("2026"), service.catalog().years());
        try (var workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook(
                new java.io.ByteArrayInputStream(service.export(query).getContent()))) {
            String cells = java.util.stream.StreamSupport.stream(workbook.getSheetAt(0).spliterator(), false)
                    .flatMap(row -> java.util.stream.StreamSupport.stream(row.spliterator(), false))
                    .map(Object::toString).collect(java.util.stream.Collectors.joining("|"));
            assertFalse(cells.contains("空业务系统机构"));
            assertEquals(2, workbook.getSheetAt(0).getLastRowNum());
        }
        query.setOrgCode("B");
        assertThrows(RuntimeException.class, () -> service.detail(query));
    }

    private void org(String org, String year, String region, String name) throws Exception {
        kv(org, year, "org-v", null, "1010101", name);
        kv(org, year, "org-v", null, "1010104", "基金公司");
        kv(org, year, "org-v", null, "1010107", region);
        sql("UPDATE koca_org_info_base SET org_name=?, org_type='FUND', csrc_region_name=? WHERE org_code=?", name, region, org);
    }
    @Test void standardFiltersDoNotReadKvOrSnapshotsAndKeepAllDictionaryItems() {
        var dao = mock(AssetClassificationDao.class);
        when(dao.definitions()).thenReturn(List.of(new Column("1100203", "云平台", "1100000")));
        when(dao.dictionaryItems(anyList())).thenReturn(List.of(
                new DictionaryItem("DATA_STORE_CLOUD", "PUBLIC", "公有云", null),
                new DictionaryItem("DATA_STORE_CLOUD", "PRIVATE", "私有云", null)));
        when(dao.filterRegions(null)).thenReturn(List.of());
        var isolated = new AssetClassificationService(dao, permission);
        var query = query("1100000", "2026");
        query.setFilters(List.of(new Filter("1100203", "不应执行业务筛选", "LIKE")));
        assertEquals(List.of("公有云", "私有云", "未填报"), isolated.filterDefinitions(query).fields().get(0)
                .options().stream().map(FilterOption::label).toList());
        query.setReportYear("2025");
        isolated.filterDefinitions(query);
        verify(dao, times(1)).dictionaryItems(anyList());
        verify(dao, never()).roots(any());
        verify(dao, never()).options(any());
        verify(dao, never()).totals(any());
    }

    @Test void cloudOptionMatchesCombinedValueButNotRemarkOtherYearVersionOrRecord() throws Exception {
        sql("INSERT INTO TSGZ_INDICATOR VALUES ('1100203','云平台','1100000',1)");
        for (String parent : List.of("one", "two", "three")) kv("A", "2026", "v", parent, "1100101", parent);
        kv("A", "2026", "v", "one", "1100203", "私有云,公有云,混合云");
        kv("A", "2026", "v", "two", "1100203", "私有云");
        sql("UPDATE TSGZ_INDICATOR_DATA SET REMARK='公有云' WHERE PARENT_ID='two' AND INDICATOR_CODE='1100203'");
        kv("A", "2025", "v", "three", "1100203", "公有云");
        kv("A", "2026", "old", "three", "1100203", "公有云");
        var query = query("1100000", "2026");
        query.setFilters(List.of(new Filter("1100203", "PUBLIC", "OPTION")));
        assertEquals(1, service.page(query).total());
        assertEquals(List.of("one"), service.page(query).rows().get(0).getValues().get("1100101"));
        assertEquals(1, service.statistics(query).totals().records());
        assertTrue(service.export(query).getContent().length > 100);
        query.setFilters(List.of(new Filter("1100203", "UNUSED", "OPTION")));
        assertEquals(0, service.page(query).total());
        query.setFilters(List.of(new Filter("1100203", "nonexistent", "OPTION")));
        assertThrows(RuntimeException.class, () -> service.page(query));
        query.setFilters(List.of(new Filter("1100203", "公有云", "DICT_CONTAINS", List.of(new FilterTerm("私有云", null)))));
        assertThrows(RuntimeException.class, () -> service.page(query));
    }

    @Test void roomTreeSelectionKeepsParentChildOnSameKvAndRemarkOnlyStandardIsFilled() throws Exception {
        for (String parent : List.of("full", "remarkOnly", "wrongPath", "empty", "prefix"))
            kv("A", "2026", "v", parent, "1120101", parent);
        related("A", "2026", "v", "full", "1120102", "UptimeTier 认证标准", "Tier I");
        related("A", "2026", "v", "remarkOnly", "1120102", "", "UptimeTier 认证标准");
        related("A", "2026", "v", "wrongPath", "1120102", "国标", "Tier I");
        related("A", "2026", "v", "wrongPath", "1120102", "UptimeTier 认证标准", "Tier III");
        related("A", "2026", "v", "empty", "1120102", "  ", " ");
        related("A", "2026", "v", "prefix", "1120102", "UptimeTier 认证标准", "Tier III");
        var query = query("1120100", "2026");
        query.setFilters(List.of(new Filter("1120102", "T1", "OPTION")));
        assertEquals(1, service.page(query).total());
        assertEquals(List.of("full"), service.page(query).rows().get(0).getValues().get("1120101"));
        query.setFilters(List.of(new Filter("1120102", "TIER", "OPTION")));
        assertEquals(4, service.page(query).total());
        query.setFilters(List.of(new Filter("1120102", "@missing", "OPTION")));
        assertEquals(1, service.page(query).total());
        assertEquals(List.of("empty"), service.page(query).rows().get(0).getValues().get("1120101"));
    }

    @Test void mixedStorageRequiresBothLocationsInOneBusinessRecord() throws Exception {
        for (String parent : List.of("mixed", "in", "out")) kv("A", "2026", "v", parent, "1100101", parent);
        kv("A", "2026", "v", "mixed", "110020401", "境内");
        kv("A", "2026", "v", "mixed", "110020402", "境外");
        kv("A", "2026", "v", "in", "110020401", "境内");
        kv("A", "2026", "v", "out", "110020401", "境外");
        var query = query("1100000", "2026");
        query.setFilters(List.of(new Filter("1100204", "@mixed", "OPTION")));
        assertEquals(1, service.page(query).total());
        assertEquals(List.of("mixed"), service.page(query).rows().get(0).getValues().get("1100101"));
        query.setFilters(List.of(new Filter("1100204", "IN", "OPTION")));
        assertEquals(2, service.page(query).total());
    }

    @Test void dictionaryOptionsAndQueriesPreserveJurisdictionAndZeroResultItems() throws Exception {
        when(permission.currentScope()).thenReturn(new LedgerAccessScope(true, "上海证监局"));
        org("A", "2026", "上海证监局", "A");
        org("B", "2026", "北京证监局", "B");
        kv("A", "2026", "v", "a", "1120101", "上海机房");
        kv("B", "2026", "v", "b", "1120101", "北京机房");
        related("A", "2026", "v", "a", "1120102", "国标", null);
        related("B", "2026", "v", "b", "1120102", "国标", null);
        var query = query("1120100", "2026");
        var definitions = service.filterDefinitions(query).fields();
        assertEquals(List.of("上海证监局", "未填报"), definitions.stream().filter(f -> f.code().equals("1010107"))
                .findFirst().orElseThrow().options().stream().map(FilterOption::label).toList());
        query.setFilters(List.of(new Filter("1120102", "GB", "OPTION")));
        assertEquals(1, service.page(query).total());
        assertEquals("A", service.page(query).rows().get(0).getOrgCode());
    }

    @Test void repeatedBusinessCategoryNamesStayWithinTheSelectedInstitutionBranch() throws Exception {
        sql("INSERT INTO TSGZ_INDICATOR VALUES ('1060111','业务类别','1060000',1)");
        dictionary("ORG_TYPE", "ZQJY", "证券公司", null);
        dictionary("ORG_TYPE", "JJJY", "基金公司", null);
        dictionary("SYS_BUSINESS_TYPE", "ZQJY", "证券公司", null);
        dictionary("SYS_BUSINESS_TYPE", "JJJY", "基金公司", null);
        dictionary("SYS_BUSINESS_TYPE", "ZQ_BUS", "业务管理", "ZQJY");
        dictionary("SYS_BUSINESS_TYPE", "JJ_BUS", "业务管理", "JJJY");
        dictionary("SYS_BUSINESS_TYPE", "TY", "通用", null);
        dictionary("SYS_BUSINESS_TYPE", "COMMON", "通用业务", "TY");
        for (String org : List.of("A", "B")) {
            kv(org, "2026", "v", "sys", "1060101", org + "系统");
            kv(org, "2026", "v", "sys", "106011101", "业务管理");
            kv(org, "2026", "v", "sys", "106011102", "通用业务");
        }
        sql("UPDATE koca_org_info_base SET org_type='ZQJY' WHERE org_code='A'");
        sql("UPDATE koca_org_info_base SET org_type='JJJY' WHERE org_code='B'");
        var query = query("1060100", "2026");
        for (String option : List.of("ZQJY", "ZQ_BUS")) {
            query.setFilters(List.of(new Filter("1060111", option, "OPTION")));
            assertEquals(1, service.page(query).total());
            assertEquals("A", service.page(query).rows().get(0).getOrgCode());
        }
        query.setFilters(List.of(new Filter("1060111", "COMMON", "OPTION")));
        assertEquals(2, service.page(query).total());
    }

    @Test void interactionsPairProcessorsByChildWithinEachImportantDataRecord() throws Exception {
        sql("INSERT INTO TSGZ_INDICATOR VALUES ('1100205','与其他数据处理者的交互情况','1100200',5)");
        sql("INSERT INTO TSGZ_INDICATOR VALUES ('1100206','其他数据处理者','1100200',6)");
        kv("A", "2026", "v", "110000001", "1100101", "数据甲");
        kv("A", "2026", "v", "110000001", "1100205001", null);
        kv("A", "2026", "v", "1100205001", "1100205", "无交互");
        kv("A", "2026", "v", "110000002", "1100101", "数据乙");
        kv("A", "2026", "v", "110000002", "1100205002", null);
        kv("A", "2026", "v", "110000002", "1100205003", null);
        kv("A", "2026", "v", "1100205002", "1100205", "对外提供给_");
        kv("A", "2026", "v", "1100205003", "1100205", "委托_处理");
        // Processor rows intentionally arrive in the opposite order.
        kv("A", "2026", "v", "1100205003", "1100206", "乙公司");
        kv("A", "2026", "v", "1100205002", "1100206", "甲公司");
        kv("A", "2026", "old", "1100205002", "1100206", "旧版本");
        kv("B", "2026", "v", "110000002", "1100101", "数据丙");
        kv("B", "2026", "v", "110000002", "1100205002", null);
        kv("B", "2026", "v", "1100205002", "1100205", "与_共同处理");
        kv("B", "2026", "v", "1100205002", "1100206", "丙公司");

        var query = query("1100000", "2026");
        Map<String, List<String>> interactions = new HashMap<>();
        for (Row row : service.page(query).rows()) {
            interactions.put(row.getValues().get("1100101").get(0), row.getValues().get("1100205"));
        }
        assertEquals(Map.of("数据甲", List.of("无交互"), "数据乙", List.of("对外提供给甲公司，委托乙公司处理"),
                "数据丙", List.of("与丙公司共同处理")), interactions);

        query.setVisibleCodes(List.of("1100205"));
        try (var workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook(new java.io.ByteArrayInputStream(service.export(query).getContent()))) {
            var cells = new ArrayList<String>();
            workbook.getSheetAt(0).forEach(row -> cells.add(row.getCell(0).getStringCellValue()));
            assertTrue(cells.contains("对外提供给甲公司，委托乙公司处理"));
        }
    }

    @Test void historicalInteractionTextStillBelongsToItsOwnDataRecord() throws Exception {
        sql("INSERT INTO TSGZ_INDICATOR VALUES ('1100205','与其他数据处理者的交互情况','1100200',5)");
        kv("A", "2025", "v", "110000001", "1100101", "历史数据");
        kv("A", "2025", "v", "110000001", "1100205", "委托甲公司处理");
        var row = service.page(query("1100000", "2025")).rows().get(0);
        assertEquals(List.of("委托甲公司处理"), row.getValues().get("1100205"));
    }

    @Test void linkedStorageCriteriaMustMatchTheSameChildAndKeepDetailPairs() throws Exception {
        kv("A", "2026", "v", "data", "1100101", "重要数据");
        String first = related("A", "2026", "v", "data", "1100201", "系统甲", null);
        leaf("A", "2026", "v", first, "1100202", "二级", null);
        String second = related("A", "2026", "v", "data", "1100201", "系统乙", null);
        leaf("A", "2026", "v", second, "1100202", "三级", null);
        var query = query("1100000", "2026");
        query.setFilters(List.of(new Filter("1100201", "系统甲", "LIKE"), new Filter("1100202", "L3", "OPTION")));
        assertEquals(0, service.page(query).total());
        query.setFilters(List.of(new Filter("1100201", "系统乙", "LIKE"), new Filter("1100202", "L3", "OPTION")));
        var page = service.page(query);
        assertEquals(1, page.total());
        assertEquals(List.of(Map.of("systemName", "系统甲", "protectionLevel", "二级"),
                Map.of("systemName", "系统乙", "protectionLevel", "三级")), page.rows().get(0).getDetails().get("数据存储系统"));
        assertEquals(1, service.statistics(query).totals().records());
        query.setRecordId(page.rows().get(0).getRecordId());
        assertEquals(page.rows().get(0).getDetails(), service.detail(query).getDetails());
        assertTrue(service.export(query).getContent().length > 100);
    }

    @Test void linkedProductsKeepPartialChildrenAndFilterVersionAndDomesticOnOneProduct() throws Exception {
        for (String code : List.of("1060401", "1060402", "1060411"))
            sql("INSERT INTO TSGZ_INDICATOR VALUES (?,?,'1060400',1)", code, code);
        kv("A", "2026", "v", "system", "1060101", "系统");
        String first = related("A", "2026", "v", "system", "1060401", "其他", "自定义产品");
        leaf("A", "2026", "v", first, "1060411", "是", null);
        String second = related("A", "2026", "v", "system", "1060401", "产品乙", null);
        leaf("A", "2026", "v", second, "1060402", "V2", null);
        leaf("A", "2026", "v", second, "1060411", "否", null);
        var query = query("1060400", "2026");
        assertEquals(List.of("其他（自定义产品）", "产品乙 / V2"), service.page(query).rows().get(0).getValues().get("1060401"));
        query.setFilters(List.of(new Filter("1060401", "自定义产品", "LIKE"), new Filter("1060402", "V2", "EQUAL")));
        assertEquals(0, service.page(query).total());
        query.setFilters(List.of(new Filter("1060401", "产品乙", "LIKE"), new Filter("1060402", "V2", "EQUAL"),
                new Filter("1060411", "N", "OPTION")));
        assertEquals(1, service.page(query).total());
        query.setFilters(List.of(new Filter("PRODUCT_NAME", "自定义产品", "LIKE")));
        assertEquals(1, service.page(query).total());
        query.setFilters(List.of(new Filter("PRODUCT_NAME", "V2", "LIKE")));
        assertEquals(0, service.page(query).total());
    }

    @Test void roomGradeCountsEachRoomOncePerBucketAndIgnoresEmptyLinks() throws Exception {
        kv("A", "2026", "v", "room", "1120101", "多等级机房");
        related("A", "2026", "v", "room", "1120102", "国标", "A级");
        related("A", "2026", "v", "room", "1120102", "国标", "A级");
        related("A", "2026", "v", "room", "1120102", "UptimeTier 认证标准", "Tier III");
        kv("A", "2026", "v", "empty", "1120101", "空机房");
        kv("A", "2026", "v", "empty", "112010299", null);
        var query = query("1120100", "2026");
        assertEquals(2, service.page(query).total());
        assertEquals(BigDecimal.ONE, series(query, "1120102").data().stream()
                .filter(bucket -> bucket.getName().equals("国标 / A级")).findFirst().orElseThrow().getValue());
        query.setFilters(List.of(new Filter("1120102", "@missing", "OPTION")));
        assertEquals(List.of("空机房"), service.page(query).rows().get(0).getValues().get("1120101"));
        query.setFilters(List.of(new Filter("1120102", "GB", "OPTION")));
        assertEquals(1, service.page(query).total());
        assertEquals(3, service.page(query).rows().get(0).getValues().get("1120102").size());
        assertEquals(1, service.statistics(query).totals().records());
    }

    @Test void relationLinksNeverCrossOrganizationYearPeriodVersionOrFamily() throws Exception {
        org("A", "2026", "上海证监局", "A"); org("B", "2026", "北京证监局", "B");
        kv("A", "2026", "v", "room", "1120101", "目标机房");
        related("A", "2026", "v", "room", "1120102", "国标", "B级");
        // Colliding node codes outside the exact scope cannot attach a grade to the target room.
        for (String[] scope : new String[][]{{"B", "2026", "v"}, {"A", "2025", "v"}, {"A", "2026", "old"}}) {
            kv(scope[0], scope[1], scope[2], "room", "112010201", null);
            leaf(scope[0], scope[1], scope[2], "112010201", "1120102", "国标", "A级");
        }
        kv("A", "2026", "v", "room", "112010298", null);
        leaf("A", "2026", "v", "112010298", "1120102", "国标", "A级");
        sql("UPDATE TSGZ_INDICATOR_DATA SET REPORT_PERIOD='半年报' WHERE INDICATOR_CODE='112010298' OR PARENT_ID='112010298'");
        kv("A", "2026", "v", "room", "110020099", null);
        leaf("A", "2026", "v", "110020099", "1120102", "国标", "A级");
        when(permission.currentScope()).thenReturn(new LedgerAccessScope(true, "上海证监局"));
        var query = query("1120100", "2026");
        query.setFilters(List.of(new Filter("1120102", "A", "OPTION")));
        assertEquals(0, service.page(query).total());
        query.setFilters(List.of(new Filter("1120102", "B", "OPTION")));
        var page = service.page(query);
        assertEquals(1, page.total());
        assertEquals(List.of("国标（B级）"), page.rows().get(0).getValues().get("1120102"));
        query.setRecordId(page.rows().get(0).getRecordId());
        query.setFilters(List.of(new Filter("1120102", "A", "OPTION")));
        assertThrows(RuntimeException.class, () -> service.detail(query));
    }

    @Test void linkedDutiesAndStressCategoriesSupportDictionaryFiltersWithoutSnapshots() throws Exception {
        for (String code : List.of("1020402", "1060602"))
            sql("INSERT INTO TSGZ_INDICATOR VALUES (?,?,?,1)", code, code, code.substring(0,5) + "00");
        dictionary("DEPT_DUTY_TYPE", "DEV", "开发", null);
        dictionary("SYS_STRESS_TEST_CATEGORY", "TRADE", "交易", null);
        kv("A", "2026", "v", "department", "1020401", "部门");
        related("A", "2026", "v", "department", "1020402", "开发", null);
        related("A", "2026", "v", "department", "1020402", "运维", null);
        var query = query("1020400", "2026");
        query.setFilters(List.of(new Filter("1020402", "DEV", "OPTION")));
        assertEquals(List.of("开发", "运维"), service.page(query).rows().get(0).getValues().get("1020402"));
        kv("A", "2026", "v", "system", "1060101", "系统");
        related("A", "2026", "v", "system", "1060602", "交易", null);
        query = query("1060600", "2026");
        query.setFilters(List.of(new Filter("1060602", "TRADE", "OPTION")));
        assertEquals(1, service.page(query).total());
        assertEquals(1, service.statistics(query).totals().records());
    }

    @Test void drillDateValidationAndScopePairingUseLinkedRecordsOnly() throws Exception {
        kv("A", "2026", "v", "106000001", "1060101", "系统");
        systemFixture("""
                [{"emergencyDrill":[{"drillDate":"2026-02-29","drillScope":"无效日期"},
                  {"drillDate":"2026-04-31"},{"drillDate":"2026-06-30","drillScope":["场景甲","场景乙"]},
                  {"drillDate":"2025-01"},{"drillDate":"2026-12"}]}]
                """);
        var query = query("1060800", "2026");
        assertEquals(List.of("2"), service.page(query).rows().get(0).getValues().get("DRILL_COUNT"));
        query.setFilters(List.of(new Filter("1060801", "2026-06-30", "EQUAL"), new Filter("1060802", "场景乙", "LIKE")));
        assertEquals(1, service.page(query).total());
        query.setFilters(List.of(new Filter("1060801", "2026-12", "EQUAL"), new Filter("1060802", "场景乙", "LIKE")));
        assertEquals(0, service.page(query).total());
    }

    static List<String> nestedLeaves() { return AssetClassificationCatalog.RELATIONS.keySet().stream().sorted().toList(); }

    @ParameterizedTest @MethodSource("nestedLeaves")
    void everyNestedLeafSupportsLinkedFilteringWithoutSnapshotTables(String code) throws Exception {
        String prefix = AssetClassificationCatalog.RELATIONS.get(code);
        String groupCode = prefix.startsWith("10604") ? "1060400" : switch (prefix) {
            case "1020402" -> "1020400"; case "1120102" -> "1120100"; case "1100200", "1100205" -> "1100000";
            case "1060602" -> "1060600"; default -> "1060800";
        };
        Group group = AssetClassificationCatalog.resolve(groupCode);
        sql("INSERT INTO TSGZ_INDICATOR SELECT ?,?,'',1 WHERE NOT EXISTS (SELECT 1 FROM TSGZ_INDICATOR WHERE INDICATOR_CODE=?)", code, code, code);
        kv("A", "2026", "v", "outer", group.anchor(), "主记录");
        related("A", "2026", "v", "outer", code, "命中", null);
        sql("DROP TABLE TSGZ_ANNUAL_INDICATOR_REPORT_RECORD");
        sql("DROP TABLE TSGZ_REALTIME_INDICATOR_REPORT_RECORD");
        var query = query(groupCode, "2026");
        query.setFilters(List.of(new Filter(code, "命中", "EQUAL")));
        var page = service.page(query);
        assertEquals(1, page.total());
        assertTrue(page.rows().get(0).getWarnings().isEmpty());
        assertEquals(1, service.statistics(query).totals().records());
        query.setRecordId(page.rows().get(0).getRecordId());
        assertEquals("A", service.detail(query).getOrgCode());
        assertTrue(service.export(query).getContent().length > 100);
        query.setFilters(List.of(new Filter(code, "不匹配", "EQUAL")));
        assertEquals(0, service.page(query).total());
    }

    @Test
    @org.junit.jupiter.api.condition.EnabledIfSystemProperty(named = "asset.kv.fixture", matches = ".+")
    void suppliedLatestKvFixtureSupportsEveryTabWithoutSnapshots() throws Exception {
        sql("ALTER TABLE TSGZ_INDICATOR_DATA ADD CREATED_AT VARCHAR(32)");
        sql("ALTER TABLE TSGZ_INDICATOR_DATA ADD UPDATED_AT VARCHAR(32)");
        sql("INSERT INTO koca_org_info_base (org_code,org_name,org_type,csrc_region_name) VALUES ('JJJY0004','样例机构','FUND','上海证监局')");
        var fixture = java.nio.file.Path.of(System.getProperty("asset.kv.fixture"));
        for (String line : java.nio.file.Files.readAllLines(fixture, java.nio.charset.StandardCharsets.UTF_8)) {
            if (line.isBlank()) continue;
            assertTrue(line.startsWith("INSERT INTO `TSGZ_INDICATOR_DATA` "));
            sql(line);
        }
        sql("DROP TABLE TSGZ_ANNUAL_INDICATOR_REPORT_RECORD");
        sql("DROP TABLE TSGZ_REALTIME_INDICATOR_REPORT_RECORD");
        for (Group group : AssetClassificationCatalog.GROUPS) {
            var query = query(group.code(), "2026");
            var page = service.page(query);
            assertFalse(page.rows().isEmpty(), group.code());
            assertTrue(page.rows().stream().allMatch(row -> row.getWarnings().isEmpty()), group.code());
            service.statistics(query);
            assertTrue(service.export(query).getContent().length > 100);
        }
        var data = service.page(query("1100000", "2026"));
        assertEquals(4, data.total());
        assertTrue(data.rows().stream().allMatch(row -> ((List<?>) row.getDetails().get("数据存储系统")).size() == 2));
        var rooms = service.page(query("1120100", "2026"));
        assertEquals(4, rooms.total());
        assertTrue(rooms.rows().stream().allMatch(row -> row.getValues().get("1120102").size() == 1));
    }

    private long relationSequence;

    private String related(String org, String year, String version, String parent, String code, String value, String remark) throws Exception {
        String relation = AssetClassificationCatalog.RELATIONS.get(code) + String.format("%02d", ++relationSequence);
        kv(org, year, version, parent, relation, null);
        leaf(org, year, version, relation, code, value, remark);
        return relation;
    }

    private void leaf(String org, String year, String version, String parent, String code, String value, String remark) throws Exception {
        kv(org, year, version, parent, code, value);
        sql("UPDATE TSGZ_INDICATOR_DATA SET REMARK=? WHERE ID=(SELECT MAX(ID) FROM TSGZ_INDICATOR_DATA)", remark);
    }

    /** Fixture data only: explicitly emit linked KV instead of requiring report snapshots. */
    private void systemFixture(String json) throws Exception {
        var systems = new ObjectMapper().readTree(json);
        for (int i = 0; i < systems.size(); i++) {
            var system = systems.get(i);
            String parent = "1060000" + String.format("%02d", i + 1);
            for (var drill : system.path("emergencyDrill")) {
                String relation = related("A", "2026", "v", parent, "1060801", drill.path("drillDate").asText(""), null);
                var scope = drill.path("drillScope");
                List<String> terms = new ArrayList<>();
                if (scope.isArray()) scope.forEach(item -> terms.add(item.asText()));
                else if (!scope.isMissingNode()) terms.add(scope.asText());
                leaf("A", "2026", "v", relation, "1060802", String.join(",", terms), null);
            }
            for (String[] product : new String[][]{{"os", "1060401", "1060402"}, {"db", "1060403", "1060404"}}) {
                for (var item : system.path(product[0])) {
                    String relation = related("A", "2026", "v", parent, product[1], item.path("dictValue").asText(""), item.path("actualValue").asText(null));
                    leaf("A", "2026", "v", relation, product[2], item.path("version").asText(""), null);
                }
            }
        }
    }

    private void dictionary(String code, String item, String label, String parent) throws Exception {
        sql("INSERT INTO koca_sys_dictionary_item (dict_code,dict_item,dict_item_name,parent_dict_item) VALUES (?,?,?,?)", code, item, label, parent);
    }

    private void kv(String org, String year, String version, String parent, String code, String value) throws Exception {
        sql("INSERT INTO koca_org_info_base (org_code,org_name,org_type,csrc_region_name) SELECT ?, ?, 'FUND', NULL WHERE NOT EXISTS (SELECT 1 FROM koca_org_info_base WHERE org_code=?)", org, org, org);
        sql("INSERT INTO TSGZ_INDICATOR_DATA (ORG_CODE,REPORT_YEAR,REPORT_PERIOD,REPORT_VERSION,PARENT_ID,INDICATOR_CODE,INDICATOR_VALUE) VALUES (?,?,'年报',?,?,?,?)", org, year, version, parent, code, value);
    }
    private void sql(String sql, Object... parameters) throws Exception { try (PreparedStatement statement = session.getConnection().prepareStatement(sql)) { for (int i = 0; i < parameters.length; i++) statement.setObject(i + 1, parameters[i]); statement.execute(); session.clearCache(); } }
}

