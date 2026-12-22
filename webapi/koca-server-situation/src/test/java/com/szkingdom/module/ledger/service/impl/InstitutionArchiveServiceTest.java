package com.szkingdom.module.ledger.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.module.ledger.constant.InstitutionArchiveConstants;
import com.szkingdom.module.ledger.dao.InstitutionArchiveDao;
import com.szkingdom.module.ledger.model.InstitutionArchiveScope;
import com.szkingdom.module.ledger.model.LedgerAccessScope;
import com.szkingdom.module.ledger.service.LedgerAccessScopeService;
import com.szkingdom.module.ledger.vo.request.InstitutionArchiveFilterCondition;
import com.szkingdom.module.ledger.vo.request.InstitutionArchivePageRequest;
import com.szkingdom.module.ledger.vo.response.InstitutionArchiveIndicatorVo;
import com.szkingdom.module.ledger.vo.response.InstitutionArchivePageVo;
import com.szkingdom.module.ledger.vo.response.InstitutionArchiveRowVo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/** 旧展示和业务规则不变，只替换新版指标范围。 */
class InstitutionArchiveServiceTest {
    private InstitutionArchiveDao dao;
    private LedgerAccessScopeService scopes;
    private InstitutionArchiveServiceImpl service;

    @BeforeEach
    void setUp() {
        dao = mock(InstitutionArchiveDao.class);
        scopes = mock(LedgerAccessScopeService.class);
        when(scopes.currentScope()).thenReturn(new LedgerAccessScope(false, null));
        service = new InstitutionArchiveServiceImpl(dao, scopes);
    }

    static Stream<Arguments> legacyPages() {
        return Stream.of(
                Arguments.of("1010000", "", "1010%"),
                Arguments.of("1020000", "", "10201%"),
                Arguments.of("1030000", "", "1030%"),
                Arguments.of("1040000", "", "11201%"),
                Arguments.of("1050000", "", "11203%"),
                Arguments.of("1060000", "", "1060%"),
                Arguments.of("1090000", "", "1090%"),
                Arguments.of("1100000", "", "1100%"),
                Arguments.of("1060600", "", "10606%"),
                Arguments.of("2010000", "", "20101%"),
                Arguments.of("2040000", "", "20104%"),
                Arguments.of("2060000", "PLAN", "20201%"),
                Arguments.of("2060000", "RECORD", "20202%"),
                Arguments.of("2080000", "NETWORK_DEVICE", "11204%"),
                Arguments.of("2080000", "CLOUD_PLATFORM", "11202%"),
                Arguments.of("2080000", "NETWORK_SECURITY_DEVICE", "11205%"),
                Arguments.of("2080000", "HOST_ENDPOINT_SECURITY", "11205%"));
    }

    @ParameterizedTest
    @MethodSource("legacyPages")
    void oldPagesAndTabsResolveOnlyToTheirNewIndicatorRanges(String code, String tab, String prefix) {
        assertEquals(13, InstitutionArchiveConstants.pageOrder().size());
        var definition = InstitutionArchiveConstants.resolve(code, tab, null);
        assertEquals(code, definition.pageCode());
        assertEquals(List.of(prefix), definition.indicatorPrefixes());
        assertEquals(definition, InstitutionArchiveConstants.resolve(code, tab.toLowerCase(), prefix));
        assertEquals(definition, InstitutionArchiveConstants.resolve(code, tab, prefix.replace("%", "")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"1010100", "1020100", "1020200", "1020300", "1020400", "1030100",
            "1120000", "1120100", "1120200", "1120300", "1120400", "1120500", "2010100",
            "2010200", "2010400", "2020000", "2020100", "2020200", "3010000", "9999999"})
    void newDefinitionUnitsDoNotBecomeNewArchivePages(String code) {
        assertThrows(BizException.class, () -> service.queryPage(request(code, null)));
        verifyNoInteractions(dao);
    }

    @Test
    void nullRequestsAndMissingRequiredLegacyTabsRemainInvalid() {
        assertThrows(BizException.class, () -> service.queryPage(null));
        assertThrows(BizException.class, () -> service.queryPage(request(" ", null)));
        assertThrows(BizException.class, () -> InstitutionArchiveConstants.resolve("2060000", null, null));
        assertThrows(BizException.class, () -> InstitutionArchiveConstants.resolve("2080000", null, null));
        assertThrows(BizException.class, () -> InstitutionArchiveConstants.resolve("2080000", null, "11205%"));
        assertThrows(BizException.class, () -> InstitutionArchiveConstants.resolve("1040000", null, "1120%"));
        assertThrows(BizException.class, () -> InstitutionArchiveConstants.resolve("2010000", null, "2010%"));
    }

    @Test
    void definitionMovesDoNotChangeTheThirteenLegacyPresentationEntries() {
        when(dao.selectTopPages()).thenReturn(InstitutionArchiveConstants.pageOrder().stream()
                .map(code -> page(InstitutionArchiveConstants.sourcePageCode(code), "新版定义名称"))
                .toList());
        var pages = service.queryPages();
        assertEquals(InstitutionArchiveConstants.pageOrder(),
                pages.stream().map(InstitutionArchivePageVo::getPageCode).toList());
        assertTrue(pages.stream().allMatch(page -> "1".equals(page.getIndicatorLevel())));
        assertEquals("机房", pages.get(3).getPageName());
        assertEquals("互联网资源信息", pages.get(4).getPageName());
        assertEquals("人工智能模型", pages.get(6).getPageName());
        assertEquals("压力测试", pages.get(8).getPageName());
        assertEquals("网络安全等级保护", pages.get(9).getPageName());
        assertEquals("攻防演习情况", pages.get(10).getPageName());
        assertEquals("重大变更", pages.get(11).getPageName());
        assertEquals("供应链安全", pages.get(12).getPageName());
    }

    @Test
    void originalVirtualPressureAndMajorChangeEntriesAreStillAddedWhenDefinitionsAreMissing() {
        assertEquals(List.of("1060600", "2060000"),
                service.queryPages().stream().map(InstitutionArchivePageVo::getPageCode).toList());
    }

    @ParameterizedTest
    @ValueSource(strings = {"pages", "indicators", "filter-options", "latest-year", "page"})
    void allEntrypointsKeepTheExistingAccessScopeCheck(String endpoint) {
        when(scopes.currentScope()).thenThrow(new BizException("200001", "请配置所属辖区"));
        assertThrows(BizException.class, () -> {
            switch (endpoint) {
                case "pages" -> service.queryPages();
                case "indicators" -> service.queryIndicators(request("1040000", null));
                case "filter-options" -> service.queryFilterOptions(request("1040000", null));
                case "latest-year" -> service.queryLatestReportYear(request("1040000", null));
                default -> service.queryPage(request("1040000", null));
            }
        });
        verifyNoInteractions(dao);
    }

    @ParameterizedTest
    @CsvSource({"1040000,,1120101", "2040000,,2010401", "2060000,PLAN,2020101",
            "2060000,RECORD,2020201", "2080000,NETWORK_DEVICE,1120401",
            "2080000,CLOUD_PLATFORM,1120201", "2080000,NETWORK_SECURITY_DEVICE,1120501",
            "2080000,HOST_ENDPOINT_SECURITY,1120504"})
    void filterMeaningsAndControlTypesStayTheSameWithNewCodes(String page, String tab, String filterCode) {
        var definitions = InstitutionArchiveConstants.filterDefinitions(page, tab, null);
        assertEquals(List.of("1010101", "1010104", "1010107", filterCode),
                definitions.stream().map(InstitutionArchiveConstants.FilterDefinition::indicatorCode).toList());
    }

    @Test
    void doesNotAddFiltersOrFoldPressureBackIntoTheSystemPage() {
        assertEquals(List.of("1010101", "1010104", "1010107", "1010103"),
                InstitutionArchiveConstants.filterDefinitions("1010000", null, null).stream()
                        .map(InstitutionArchiveConstants.FilterDefinition::indicatorCode).toList());
        assertEquals(4, InstitutionArchiveConstants.filterDefinitions("1090000", null, null).size());
        assertEquals(List.of("10606%"),
                InstitutionArchiveConstants.resolve("1060000", null, null).excludedIndicatorPrefixes());
        assertEquals(List.of("1060101"), InstitutionArchiveConstants.displayIndicatorCodes("1060600", null, null));
    }

    @Test
    void oldSecurityTabsRemainSeparateDespiteSharingTheNewDefinitionParent() {
        assertEquals(List.of("1120501", "1120502", "1120503"),
                InstitutionArchiveConstants.resolve("2080000", "NETWORK_SECURITY_DEVICE", null).includedIndicatorCodes());
        assertEquals(List.of("1120504", "1120505", "1120506"),
                InstitutionArchiveConstants.resolve("2080000", "HOST_ENDPOINT_SECURITY", null).includedIndicatorCodes());
    }

    @Test
    void originalLatestYearAndBureauFilterRulesRemainUnchanged() {
        when(scopes.currentScope()).thenReturn(new LedgerAccessScope(true, "广东证监局"));
        when(dao.selectIndicators(any())).thenReturn(List.of(indicator("1120101")));
        when(dao.selectLatestReportYear(any())).thenReturn("2026");
        var request = request("1040000", null);
        request.setIndicatorCodes(List.of("1090101"));
        request.setAccessRegionName("上海证监局");
        request.setReportYear("2099");
        var name = filter("1120101", "  机房  ");
        name.setOrgLevel(true);
        name.setMatchType("EQUAL");
        request.setFilterConditions(List.of(name, filter("1010107", "上海证监局")));

        assertEquals(0, service.queryPage(request).getBody().getTotal());

        assertEquals(List.of("11201%"), request.getIndicatorPrefixes());
        assertEquals(List.of("1120101"), request.getIndicatorCodes());
        assertEquals("2026", request.getReportYear());
        assertEquals("机房", request.getFilterConditions().get(0).getIndicatorValue());
        assertEquals("LIKE", request.getFilterConditions().get(0).getMatchType());
        assertFalse(request.getFilterConditions().get(0).isOrgLevel());
        assertEquals("广东证监局", request.getFilterConditions().get(1).getIndicatorValue());
        ArgumentCaptor<InstitutionArchiveScope> scope = ArgumentCaptor.forClass(InstitutionArchiveScope.class);
        verify(dao).selectLatestReportYear(scope.capture());
        assertEquals("广东证监局", scope.getValue().getRegionName());
        verify(dao).selectPageGroups(request);
    }

    @Test
    void originalEmptyResultShortCircuitStillPrecedesFilterQuerying() {
        var request = request("1040000", null);
        request.setFilterConditions(List.of(filter("1040101", "旧码")));
        assertTrue(service.queryPage(request).getBody().getData().isEmpty());
        verify(dao, never()).selectLatestReportYear(any());
        verify(dao, never()).selectPageGroups(any());
    }

    @Test
    void latestYearAndOptionsStillUseTheOriginalDaoContract() {
        when(scopes.currentScope()).thenReturn(new LedgerAccessScope(true, "广东证监局"));
        when(dao.selectIndicators(any())).thenReturn(List.of(indicator("1120401")));
        when(dao.selectLatestReportYear(any())).thenReturn("2025");
        assertEquals("2025", service.queryLatestReportYear(request("2080000", "NETWORK_DEVICE")));
        var request = request("2080000", "NETWORK_DEVICE");
        request.setFilterIndicatorCode("1120401");
        service.queryFilterOptions(request);
        verify(dao).selectFilterOptions("2025", "1120401", "广东证监局");
        request.setFilterIndicatorCode("2080101");
        assertThrows(BizException.class, () -> service.queryFilterOptions(request));
    }

    @Test
    void pressureMetadataStillIncludesTheSystemNameAsDisplayOnlyData() {
        when(dao.selectIndicators(any())).thenReturn(List.of(indicator("1060603")));
        service.queryIndicators(request("1060600", null));
        verify(dao).selectIndicatorsByCodes(List.of("1010101", "1010104", "1010107", "1060603", "1060101"));
        verify(dao).selectIndicators(any());
        verifyNoMoreInteractions(dao);
    }

    @Test
    void displayAndFilterMetadataAreFetchedOnceWithoutChangingTheirSeparateRangesOrOrder() {
        var request = request("2060000", "PLAN");
        // 保留旧接口允许前缀覆盖页签取数范围的行为，筛选字段仍由原页签决定。
        request.setIndicatorPrefix("20202%");
        when(dao.selectIndicators(any())).thenReturn(List.of(indicator("2020202"), indicator("2020201")));
        when(dao.selectIndicatorsByCodes(anyList())).thenReturn(List.of(
                indicator("2020201"), indicator("1010104"), indicator("2020101"),
                indicator("1010101"), indicator("2020202")));

        var result = service.queryIndicators(request);

        assertEquals(List.of("2020201", "1010104", "1010101", "2020202"), result.getIndicators().stream()
                .map(InstitutionArchiveIndicatorVo::getIndicatorCode).toList());
        // 缺失的1010107仍不生成筛选项，筛选顺序仍按原定义而非元数据顺序。
        assertEquals(List.of("1010101", "1010104", "2020101"), result.getFilterItems().stream()
                .map(item -> item.getIndicatorCode()).toList());
        assertEquals("LIKE", result.getFilterItems().get(2).getMatchType());
        verify(dao).selectIndicators(any());
        verify(dao).selectIndicatorsByCodes(List.of(
                "1010101", "1010104", "1010107", "2020202", "2020201", "2020101"));
        verifyNoMoreInteractions(dao);
    }

    @Test
    void sharedMetadataCodesAreDeduplicatedAndAnEmptyDefinitionResultStaysEmpty() {
        when(dao.selectIndicators(any())).thenReturn(List.of(indicator("1010101"), indicator("1010103")));

        var result = service.queryIndicators(request("1010000", null));

        assertTrue(result.getIndicators().isEmpty());
        assertTrue(result.getFilterItems().isEmpty());
        verify(dao).selectIndicatorsByCodes(List.of("1010101", "1010104", "1010107", "1010103"));
    }

    @Test
    void securityScopeIsResolvedServerSideAndIgnoredInJson() throws Exception {
        var request = new ObjectMapper().readValue("""
                {"pageCode":"2080000","tabCode":"HOST_ENDPOINT_SECURITY",
                 "includedIndicatorCodes":["1120501"],"accessRegionName":"上海证监局",
                 "filterConditions":[{"indicatorCode":"1120504","indicatorValue":"A",
                                      "matchType":"LIKE","orgLevel":true}]}
                """, InstitutionArchivePageRequest.class);
        assertNull(request.getIncludedIndicatorCodes());
        assertNull(request.getAccessRegionName());
        assertNull(request.getFilterConditions().get(0).getMatchType());
        assertFalse(request.getFilterConditions().get(0).isOrgLevel());
        service.queryIndicators(request);
        assertEquals(List.of("1120504", "1120505", "1120506"), request.getIncludedIndicatorCodes());
    }

    @Test
    void responseShapeDoesNotGainPeriodOrFrequencyFields() throws Exception {
        var mapper = new ObjectMapper();
        assertFalse(mapper.readTree(mapper.writeValueAsString(new InstitutionArchiveRowVo())).has("reportPeriod"));
        assertFalse(mapper.readTree(mapper.writeValueAsString(new InstitutionArchivePageVo())).has("updateFrequency"));
    }

    private InstitutionArchivePageRequest request(String code, String tab) {
        var request = new InstitutionArchivePageRequest();
        request.setPageCode(code);
        request.setTabCode(tab);
        return request;
    }

    private InstitutionArchiveFilterCondition filter(String code, String value) {
        var condition = new InstitutionArchiveFilterCondition();
        condition.setIndicatorCode(code);
        condition.setIndicatorValue(value);
        return condition;
    }

    private InstitutionArchiveIndicatorVo indicator(String code) {
        var indicator = new InstitutionArchiveIndicatorVo();
        indicator.setIndicatorCode(code);
        return indicator;
    }

    private InstitutionArchivePageVo page(String code, String name) {
        var page = new InstitutionArchivePageVo();
        page.setPageCode(code);
        page.setPageName(name);
        return page;
    }
}
