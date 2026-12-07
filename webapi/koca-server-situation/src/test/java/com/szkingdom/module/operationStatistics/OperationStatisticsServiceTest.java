package com.szkingdom.module.operationStatistics;

import com.szkingdom.koca.admin.user.service.UserInfoService;
import com.szkingdom.koca.auth.bean.AuthRole;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.context.AuthContextHolder;
import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.module.operationStatistics.dao.OperationStatisticsDao;
import com.szkingdom.module.operationStatistics.model.StatisticsPeriod;
import com.szkingdom.module.operationStatistics.model.StatisticsScope;
import com.szkingdom.module.operationStatistics.service.OperationStatisticsService;
import com.szkingdom.module.operationStatistics.service.StatisticsScopeResolver;
import com.szkingdom.module.operationStatistics.vo.OperationStatisticsQuery;
import com.szkingdom.module.operationStatistics.vo.OperationStatisticsVo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class OperationStatisticsServiceTest {
    @ParameterizedTest
    @CsvSource({"2026-01,2026-03,20260101,20260401", "2024-02,2024-02,20240201,20240301",
        "2026-12,2027-01,20261201,20270201"})
    void periodIncludesWholeEndMonth(String start, String end, String firstDay, String nextMonth) {
        var period = StatisticsPeriod.of(start, end);
        assertEquals(firstDay, period.startDate());
        assertEquals(nextMonth, period.endDateExclusive());
    }

    @ParameterizedTest
    @ValueSource(strings = {"2026-1", "2026-00", "2026-13", "26-01", "2026-01-01", "", " 2026-01", "0000-01"})
    void rejectsMalformedMonths(String value) {
        assertThrows(BizException.class, () -> StatisticsPeriod.of(value, "2026-11"));
    }

    @Test
    void rejectsMissingAndReversedPeriod() {
        assertThrows(BizException.class, () -> StatisticsPeriod.of(null, "2026-11"));
        assertThrows(BizException.class, () -> StatisticsPeriod.of("2026-12", "2026-11"));
        assertThrows(BizException.class, () -> StatisticsPeriod.of("2026-01", null));
    }

    @Test
    void explicitInstitutionRequiresNoLoginOrRoleAndDoesNotCallUserService() {
        var users = mock(UserInfoService.class);
        var scope = new StatisticsScopeResolver(users).resolve(" A ");
        assertEquals(new StatisticsScope(false, "A", null), scope);
        verifyNoInteractions(users);
    }

    @ParameterizedTest
    @ValueSource(strings = {"科技司", "中证技术", "中证技术审核岗"})
    void nationalRolesSeeAllInstitutions(String roleName) {
        var users = mock(UserInfoService.class);
        var actor = principal(roleName);
        try (var context = mockStatic(AuthContextHolder.class)) {
            context.when(AuthContextHolder::getPrincipal).thenReturn(actor);
            assertEquals(new StatisticsScope(false, null, null), new StatisticsScopeResolver(users).resolve(null));
            verifyNoInteractions(users);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"上海", "上海证监局"})
    void bureauReadsJurisdictionFromServerUserDetail(String region) {
        var users = mock(UserInfoService.class);
        var actor = principal("证监局");
        when(users.userDetail("current")).thenReturn(Map.of("idIssAgcy", region));
        try (var context = mockStatic(AuthContextHolder.class)) {
            context.when(AuthContextHolder::getPrincipal).thenReturn(actor);
            assertEquals(new StatisticsScope(false, null, "上海证监局"), new StatisticsScopeResolver(users).resolve(""));
        }
    }

    @Test
    void bureauWithoutJurisdictionFailsInsteadOfReturningNationalData() {
        var users = mock(UserInfoService.class);
        var actor = principal("证监局");
        when(users.userDetail("current")).thenReturn(Map.of());
        try (var context = mockStatic(AuthContextHolder.class)) {
            context.when(AuthContextHolder::getPrincipal).thenReturn(actor);
            assertThrows(BizException.class, () -> new StatisticsScopeResolver(users).resolve(null));
        }
    }

    @Test
    void noPrincipalAndUnsupportedRolesReturnEmptyScope() {
        var resolver = new StatisticsScopeResolver(mock(UserInfoService.class));
        var institutionUser = principal("机构人员");
        var admin = principal("超级管理员");
        try (var context = mockStatic(AuthContextHolder.class)) {
            assertTrue(resolver.resolve(null).empty());
            context.when(AuthContextHolder::getPrincipal).thenThrow(new IllegalStateException());
            assertTrue(resolver.resolve(null).empty());
            context.when(AuthContextHolder::getPrincipal).thenReturn(institutionUser);
            assertTrue(resolver.resolve(null).empty());
            context.when(AuthContextHolder::getPrincipal).thenReturn(admin);
            assertTrue(resolver.resolve(null).empty());
        }
    }

    @Test
    void unsupportedScopeReturnsNullWithoutRunningAggregations() {
        var dao = mock(OperationStatisticsDao.class);
        var scopes = mock(StatisticsScopeResolver.class);
        when(scopes.resolve(null)).thenReturn(new StatisticsScope(true, null, null));
        assertNull(new OperationStatisticsService(dao, scopes).query(query()));
        verifyNoInteractions(dao);
    }

    @Test
    void summaryCombinesCountsAndFillsKnownNoticeTypesWithoutDroppingUnknownHistoricalType() {
        var dao = mock(OperationStatisticsDao.class);
        var scopes = mock(StatisticsScopeResolver.class);
        when(scopes.resolve(null)).thenReturn(new StatisticsScope(false, null, null));
        var audits = new OperationStatisticsVo();
        audits.setLoginCount(5);
        audits.setVisitorCount(2);
        when(dao.selectAuditCounts(any(), any())).thenReturn(audits);
        var accounts = new OperationStatisticsVo();
        accounts.setAccountCount(10);
        accounts.setNewAccountCount(3);
        when(dao.selectAccountCounts(any(), any())).thenReturn(accounts);
        when(dao.selectFileCount(any(), any())).thenReturn(7L);
        var notice = new OperationStatisticsVo.NoticeTypeCount();
        notice.setNoticeType("HISTORICAL_TYPE");
        notice.setCount(4);
        when(dao.selectNoticeCounts(any(), any())).thenReturn(List.of(notice));
        var result = new OperationStatisticsService(dao, scopes).query(query());
        assertEquals(5, result.getLoginCount());
        assertEquals(2, result.getVisitorCount());
        assertEquals(10, result.getAccountCount());
        assertEquals(3, result.getNewAccountCount());
        assertEquals(7, result.getFileInteractionCount());
        assertEquals(new BigDecimal("0.00"), result.getAverageVisitMinutes());
        assertEquals(10, result.getWarningNoticeCounts().size());
        assertEquals(4, result.getWarningNoticeCounts().stream().mapToLong(r -> r.getCount()).sum());
    }

    private TrustedPrincipal principal(String roleName) {
        var principal = mock(TrustedPrincipal.class);
        var role = mock(AuthRole.class);
        when(role.getRoleName()).thenReturn(roleName);
        when(principal.getAuthRoles()).thenReturn(Set.of(role));
        when(principal.getUserNo()).thenReturn("current");
        return principal;
    }

    private OperationStatisticsQuery query() {
        var query = new OperationStatisticsQuery();
        query.setStartTime("2026-11");
        query.setEndTime("2026-11");
        return query;
    }
}
