package com.szkingdom.module.ledger.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.koca.core.protocol.page.PageParam;
import com.szkingdom.module.dataReport.util.DocUtil;
import com.szkingdom.module.ledger.dao.InstitutionAssetLedgerDao;
import com.szkingdom.module.ledger.model.LedgerAccessScope;
import com.szkingdom.module.ledger.service.LedgerAccessScopeService;
import com.szkingdom.module.ledger.vo.request.InstitutionAssetLedgerPageRequest;
import com.szkingdom.module.ledger.vo.request.InstitutionAssetLedgerQueryRequest;
import com.szkingdom.module.ledger.vo.response.InstitutionAssetLedgerVo;
import com.szkingdom.module.ledger.vo.response.LedgerFilterOptionsVo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/** 只测试机构资产列表及列表导出，不启动应用、不触及详情。 */
class InstitutionAssetLedgerListServiceTest {

    private final InstitutionAssetLedgerDao dao = mock(InstitutionAssetLedgerDao.class);
    private final LedgerAccessScopeService scopes = mock(LedgerAccessScopeService.class);
    private final InstitutionAssetLedgerServiceImpl service = new InstitutionAssetLedgerServiceImpl(dao, scopes);

    @BeforeEach
    void setUp() {
        when(scopes.currentScope()).thenReturn(new LedgerAccessScope(false, null));
    }

    @Test
    void missingYearIsAllowedAndBlankFiltersAreNormalizedWithoutChangingPagination() {
        InstitutionAssetLedgerPageRequest request = new InstitutionAssetLedgerPageRequest();
        request.setReportYear("  ");
        request.setOrgCode(" ");
        request.setOrgNameOrCode(" 证券 ");
        request.setCsrcRegionName(" 广东证监局 ");
        request.setOrgType(" 证券公司 ");
        request.setKeyword(" 科技%_ ");
        request.setPageNum(2);
        request.setPageSize(10);
        when(dao.selectPage(request)).thenReturn(List.of());

        assertTrue(service.queryPage(request).isEmpty());

        assertNull(request.getReportYear());
        assertNull(request.getOrgCode());
        assertEquals("%证券%", request.getOrgNameOrCode());
        assertEquals("广东证监局", request.getCsrcRegionName());
        assertEquals("证券公司", request.getOrgType());
        assertEquals("科技%_", request.getKeyword());
        assertEquals(2, request.getPageNum());
        assertEquals(10, request.getPageSize());
        verify(dao).selectPage(request);
        verifyNoMoreInteractions(dao);
    }

    @Test
    void optionalHistoricalYearAndSingleDayRangeAreRetained() {
        InstitutionAssetLedgerPageRequest request = new InstitutionAssetLedgerPageRequest();
        request.setReportYear(" 2025 ");
        request.setUpdatedStart(LocalDate.of(2026, 10, 16));
        request.setUpdatedEnd(request.getUpdatedStart());

        service.queryPage(request);

        assertEquals("2025", request.getReportYear());
        assertEquals(request.getUpdatedStart(), request.getUpdatedEnd());
        verify(dao).selectPage(request);
    }

    @Test
    void nullRequestsFailBeforeScopeOrDatabaseCalls() {
        assertThrows(BizException.class, () -> service.queryPage(null));
        assertThrows(BizException.class, () -> service.export(null));
        verifyNoInteractions(dao, scopes);
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void reversedDateRangeIsRejectedForPageAndExport(boolean export) {
        InstitutionAssetLedgerPageRequest page = new InstitutionAssetLedgerPageRequest();
        page.setUpdatedStart(LocalDate.of(2026, 10, 17));
        page.setUpdatedEnd(LocalDate.of(2026, 10, 16));
        InstitutionAssetLedgerQueryRequest query = new InstitutionAssetLedgerQueryRequest();
        query.setUpdatedStart(page.getUpdatedStart());
        query.setUpdatedEnd(page.getUpdatedEnd());

        BizException error = assertThrows(BizException.class,
                () -> { if (export) service.export(query); else service.queryPage(page); });

        assertTrue(error.getMessage().contains("起始日期不能晚于结束日期"));
        verifyNoInteractions(dao, scopes);
    }

    @Test
    void bureauPageScopeOverridesClientRegion() {
        when(scopes.currentScope()).thenReturn(new LedgerAccessScope(true, "广东证监局"));
        InstitutionAssetLedgerPageRequest request = new InstitutionAssetLedgerPageRequest();
        request.setCsrcRegionName("上海证监局");

        service.queryPage(request);

        assertEquals("广东证监局", request.getCsrcRegionName());
        verify(dao).selectPage(request);
    }

    @Test
    void bureauExportScopeOverridesClientRegionAndDoesNotUsePagedDao() {
        when(scopes.currentScope()).thenReturn(new LedgerAccessScope(true, "广东证监局"));
        InstitutionAssetLedgerQueryRequest request = new InstitutionAssetLedgerQueryRequest();
        request.setCsrcRegionName("上海证监局");
        request.setKeyword(" 科技 ");
        request.setUpdatedEnd(LocalDate.of(2026, 10, 16));

        service.export(request);

        assertEquals("广东证监局", request.getCsrcRegionName());
        assertEquals("科技", request.getKeyword());
        assertEquals(LocalDate.of(2026, 10, 16), request.getUpdatedEnd());
        assertFalse(PageParam.class.isAssignableFrom(InstitutionAssetLedgerQueryRequest.class));
        verify(dao).selectForExport(request);
        verifyNoMoreInteractions(dao);
    }

    @Test
    void missingBureauConfigurationPropagatesInsteadOfQueryingUnrestrictedData() {
        when(scopes.currentScope()).thenThrow(new BizException("200001", "请配置所属辖区"));

        assertThrows(BizException.class, () -> service.queryPage(new InstitutionAssetLedgerPageRequest()));
        assertThrows(BizException.class, () -> service.export(new InstitutionAssetLedgerQueryRequest()));
        assertThrows(BizException.class, service::filterOptions);
        verifyNoInteractions(dao);
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void commonFilterOptionsKeepTheirExistingShapeAndServerScope(boolean bureau) {
        String region = bureau ? "广东证监局" : null;
        when(scopes.currentScope()).thenReturn(new LedgerAccessScope(bureau, region));
        when(dao.selectLedgerReportYears(region)).thenReturn(List.of("2026", "2025"));
        when(dao.selectLedgerCsrcRegionNames(region)).thenReturn(List.of("广东证监局"));
        when(dao.selectLedgerOrgTypes(region)).thenReturn(List.of("证券公司"));

        LedgerFilterOptionsVo result = service.filterOptions();

        assertEquals(List.of("2026", "2025"), result.getReportYears());
        assertEquals(List.of("广东证监局"), result.getCsrcRegionNames());
        assertEquals(List.of("证券公司"), result.getOrgTypes());
        verify(dao).selectLedgerReportYears(region);
        verify(dao).selectLedgerCsrcRegionNames(region);
        verify(dao).selectLedgerOrgTypes(region);
        verifyNoMoreInteractions(dao);
    }

    @Test
    void exportHasExactlyPrototypeColumnsAndPreservesColumnOrderUnitsAndZeroValues() throws Exception {
        InstitutionAssetLedgerVo row = new InstitutionAssetLedgerVo();
        row.setUpdateTime(LocalDateTime.of(2026, 10, 16, 15, 20));
        row.setOrgName("机构A");
        row.setCsrcRegionName("广东证监局");
        row.setSubsidiaryName("科技子公司A");
        row.setItLeaderName("张三");
        row.setItLeaderPhone("010-12345678");
        row.setItStaffTotal(0);
        row.setAnnualItInvestment(new BigDecimal("128600.50"));
        row.setImportantSystemCount(2);
        row.setMachineRoomCount(3);
        row.setCloudPlatformCount(4);
        row.setAiModelCount(5);
        row.setImportantCoreDataTotal(new BigDecimal("1520.00"));
        // 旧展示字段不混入新版导出。
        row.setOrgType("不应导出的机构类型");
        row.setWebsiteUrl("https://not-exported.example");
        when(dao.selectForExport(any())).thenReturn(List.of(row));

        List<List<String>> sheet = sheetRows(service.export(new InstitutionAssetLedgerQueryRequest()));

        assertEquals(List.of("最近更新时间", "机构名称", "所属证监局", "科技子公司名称",
                "分管信息技术的公司领导姓名", "分管信息技术的公司领导工作电话", "信息科技人员总数（人）",
                "年度信息技术投入（万元）", "重要信息系统数", "机房数", "云平台数", "人工智能模型数",
                "重要及核心数据总量（GB）"), sheet.get(0));
        assertEquals(List.of("2026-10-16 15:20:00", "机构A", "广东证监局", "科技子公司A", "张三",
                "010-12345678", "0", "128600.5", "2", "3", "4", "5", "1520"), sheet.get(1));
        assertEquals(2, sheet.size());
    }

    @Test
    void emptyAndNullValuedExportsStillHaveThirteenColumns() throws Exception {
        when(dao.selectForExport(any())).thenReturn(List.of());
        List<List<String>> empty = sheetRows(service.export(new InstitutionAssetLedgerQueryRequest()));
        assertEquals(1, empty.size());
        assertEquals(13, empty.get(0).size());

        when(dao.selectForExport(any())).thenReturn(List.of(new InstitutionAssetLedgerVo()));
        List<List<String>> nulls = sheetRows(service.export(new InstitutionAssetLedgerQueryRequest()));
        assertEquals(13, nulls.get(1).size());
        assertTrue(nulls.get(1).stream().allMatch(String::isEmpty));
    }

    @Test
    void requestDatesAndResponseTimestampHaveExplicitJsonContracts() throws Exception {
        ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();
        InstitutionAssetLedgerPageRequest request = mapper.readValue(
                "{\"updatedStart\":\"2026-10-16\",\"updatedEnd\":\"2026-10-17\"}",
                InstitutionAssetLedgerPageRequest.class);
        assertEquals(LocalDate.of(2026, 10, 16), request.getUpdatedStart());
        assertEquals(LocalDate.of(2026, 10, 17), request.getUpdatedEnd());
        InstitutionAssetLedgerVo row = new InstitutionAssetLedgerVo();
        row.setReportYear("2026");
        row.setUpdateTime(LocalDateTime.of(2026, 10, 16, 15, 20));
        assertEquals("2026-10-16 15:20:00", mapper.readTree(mapper.writeValueAsString(row))
                .get("updateTime").asText());
    }

    private static List<List<String>> sheetRows(DocUtil.DownloadFile file) throws Exception {
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(file.getContent()))) {
            for (ZipEntry entry; (entry = zip.getNextEntry()) != null;) {
                if (!"xl/worksheets/sheet1.xml".equals(entry.getName())) continue;
                DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
                factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
                NodeList rows = factory.newDocumentBuilder().parse(new ByteArrayInputStream(zip.readAllBytes()))
                        .getElementsByTagName("row");
                List<List<String>> result = new ArrayList<>();
                for (int i = 0; i < rows.getLength(); i++) {
                    NodeList cells = rows.item(i).getChildNodes();
                    List<String> values = new ArrayList<>();
                    for (int j = 0; j < cells.getLength(); j++) {
                        if ("c".equals(cells.item(j).getNodeName())) values.add(cells.item(j).getTextContent());
                    }
                    result.add(values);
                }
                return result;
            }
        }
        throw new AssertionError("未生成列表工作表");
    }
}
