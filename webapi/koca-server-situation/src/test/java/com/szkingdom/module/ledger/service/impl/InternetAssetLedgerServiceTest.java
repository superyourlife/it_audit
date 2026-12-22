package com.szkingdom.module.ledger.service.impl;

import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.module.dataReport.util.DocUtil;
import com.szkingdom.module.ledger.dao.InternetAssetLedgerDao;
import com.szkingdom.module.ledger.model.LedgerAccessScope;
import com.szkingdom.module.ledger.service.LedgerAccessScopeService;
import com.szkingdom.module.ledger.vo.request.InternetAssetLedgerPageRequest;
import com.szkingdom.module.ledger.vo.request.InternetAssetLedgerQueryRequest;
import com.szkingdom.module.ledger.vo.response.InternetAssetLedgerVo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipInputStream;
import javax.xml.parsers.DocumentBuilderFactory;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class InternetAssetLedgerServiceTest {
    private final InternetAssetLedgerDao dao = mock(InternetAssetLedgerDao.class);
    private final LedgerAccessScopeService scopes = mock(LedgerAccessScopeService.class);
    private final InternetAssetLedgerServiceImpl service = new InternetAssetLedgerServiceImpl(dao, scopes);

    @BeforeEach
    void setUp() {
        when(scopes.currentScope()).thenReturn(new LedgerAccessScope(false, null));
    }

    @Test
    void missingRequiredFieldsAndInvalidLegacyRecordIdFailBeforeQuerying() {
        assertThrows(BizException.class, () -> service.queryPage(null));
        assertThrows(BizException.class, () -> service.export(null));
        assertThrows(BizException.class, () -> service.detail(null));
        assertThrows(BizException.class, () -> service.queryPage(new InternetAssetLedgerPageRequest()));
        assertThrows(BizException.class, () -> service.export(new InternetAssetLedgerQueryRequest()));
        var detail = query();
        assertThrows(BizException.class, () -> service.detail(detail));
        detail.setOrgCode("A");
        detail.setRecordId(0L);
        assertThrows(BizException.class, () -> service.detail(detail));
        detail.setRecordId(-1L);
        assertThrows(BizException.class, () -> service.detail(detail));
        verifyNoInteractions(dao, scopes);
    }

    @Test
    void normalizationAndBureauScopeApplyBeforePagedQuery() {
        when(scopes.currentScope()).thenReturn(new LedgerAccessScope(true, "广东证监局"));
        var request = new InternetAssetLedgerPageRequest();
        request.setReportYear(" 2026 ");
        request.setOrgNameOrCode(" 机构 ");
        request.setKeyword(" example ");
        request.setOrgType(" 证券公司 ");
        request.setCsrcRegionName("上海证监局");
        request.setPageNum(2);
        request.setPageSize(10);
        service.queryPage(request);
        assertEquals("2026", request.getReportYear());
        assertEquals("%机构%", request.getOrgNameOrCode());
        assertEquals("%example%", request.getKeyword());
        assertEquals("证券公司", request.getOrgType());
        assertEquals("广东证监局", request.getCsrcRegionName());
        assertEquals(2, request.getPageNum());
        verify(dao).selectPage(request);
        verifyNoMoreInteractions(dao);
    }

    @Test
    void exportJoinsAllNonblankAddressesAndDomainsIndependently() throws Exception {
        when(scopes.currentScope()).thenReturn(new LedgerAccessScope(true, "广东证监局"));
        var request = query();
        request.setOrgCode(" A ");
        request.setCsrcRegionName("上海证监局");
        var first = row("A");
        first.setInternetAddressSegment("1.1.1.1");
        first.setInternetDomain("a.example");
        var second = row("A");
        second.setInternetAddressSegment("1.1.1.2");
        second.setInternetDomain("   ");
        var third = row("A");
        third.setInternetDomain("b.example");
        when(dao.selectForExport(request)).thenReturn(List.of(first, second, third));
        var cells = cells(service.export(request));
        assertEquals(List.of("机构名称", "所属证监局", "机构类型", "互联网出口地址", "互联网主域名",
                "机构A", "广东证监局", "证券公司", "1.1.1.1、1.1.1.2", "a.example、b.example"), cells);
        assertEquals("A", request.getOrgCode());
        assertEquals("广东证监局", request.getCsrcRegionName());
        verify(dao).selectForExport(request);
        verifyNoMoreInteractions(dao);
    }

    @Test
    void exportingManyResourceRowsDoesNotIssueAnyPerInstitutionOrPerResourceQuery() {
        var rows = new ArrayList<InternetAssetLedgerVo>();
        for (int i = 0; i < 1001; i++) rows.add(row("ORG" + i));
        when(dao.selectForExport(any())).thenReturn(rows);
        service.export(query());
        verify(dao).selectForExport(any());
        verifyNoMoreInteractions(dao);
    }

    @Test
    void missingBureauConfigurationCannotFallBackToAnUnrestrictedQuery() {
        when(scopes.currentScope()).thenThrow(new BizException("200001", "请配置所属辖区"));
        var request = query();
        request.setOrgCode("A");
        request.setRecordId(1L);
        assertThrows(BizException.class, () -> service.detail(request));
        assertThrows(BizException.class, () -> service.export(query()));
        verifyNoInteractions(dao);
    }

    @Test
    void detailUsesExactResourceIdentityAndKeepsMissingFieldsWithoutHydration() {
        var request = query();
        request.setOrgCode(" A ");
        request.setRecordId(1L);
        var expected = row("A");
        expected.setInternetDomain("same.example");
        when(dao.selectDetails(request)).thenReturn(List.of(expected));
        var result = service.detail(request);
        assertEquals("A", request.getOrgCode());
        assertSame(expected, result);
        assertNull(result.getInternetAddressSegment());
        assertEquals("same.example", result.getInternetDomain());
        verify(dao).selectDetails(request);
        verifyNoMoreInteractions(dao);
    }

    @Test
    void masterOnlyExportPreservesMetadataAndLeavesBusinessCellsBlank() throws Exception {
        var row = row("A");
        row.setRecordId(null);
        when(dao.selectForExport(any())).thenReturn(List.of(row));
        assertEquals(List.of("机构名称", "所属证监局", "机构类型", "互联网出口地址", "互联网主域名",
                "机构A", "广东证监局", "证券公司", "", ""), cells(service.export(query())));
    }

    @Test
    void emptyExportStillHasHeadersAndDoesNotRunAdditionalQueries() throws Exception {
        var request = query();
        assertEquals(List.of("机构名称", "所属证监局", "机构类型", "互联网出口地址", "互联网主域名"),
                cells(service.export(request)));
        verify(dao).selectForExport(request);
        verifyNoMoreInteractions(dao);
    }

    private InternetAssetLedgerQueryRequest query() {
        var query = new InternetAssetLedgerQueryRequest();
        query.setReportYear("2026");
        return query;
    }

    private InternetAssetLedgerVo row(String code) {
        var row = new InternetAssetLedgerVo();
        row.setOrgCode(code);
        row.setRecordId("1");
        row.setReportYear("2026");
        row.setOrgName("机构" + code);
        row.setCsrcRegionName("广东证监局");
        row.setOrgType("证券公司");
        return row;
    }

    private List<String> cells(DocUtil.DownloadFile file) throws Exception {
        try (var zip = new ZipInputStream(new ByteArrayInputStream(file.getContent()))) {
            for (var entry = zip.getNextEntry(); entry != null; entry = zip.getNextEntry()) {
                if (!entry.getName().equals("xl/worksheets/sheet1.xml")) continue;
                var factory = DocumentBuilderFactory.newInstance();
                factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
                var nodes = factory.newDocumentBuilder().parse(new ByteArrayInputStream(zip.readAllBytes())).getElementsByTagName("c");
                var result = new ArrayList<String>();
                for (int i = 0; i < nodes.getLength(); i++) result.add(nodes.item(i).getTextContent());
                return result;
            }
        }
        throw new AssertionError("缺少Excel工作表");
    }
}
