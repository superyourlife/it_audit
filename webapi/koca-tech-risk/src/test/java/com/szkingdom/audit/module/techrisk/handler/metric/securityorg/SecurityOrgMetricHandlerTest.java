package com.szkingdom.audit.module.techrisk.handler.metric.securityorg;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObject;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricLoadContext;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricValueVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeRangeVo;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** 证券机构年报和实时指标取数处理器测试。 */
class SecurityOrgMetricHandlerTest {

    /** 覆盖率必须按机构和系统记录独立计算，并包含近两年窗口起始日。 */
    @Test
    void twoYearDrillCoverageRateUsesParentIdAndReportYearWindow() {
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        when(dao.selectValues(List.of("ORG-1", "ORG-2"), "2025",
            List.of("1060101", "1060801")))
            .thenReturn(List.of(
                groupedRow("ORG-1", "P1", "1060101", "交易系统"),
                groupedRow("ORG-1", "P1", "1060801", "2024-01-01"),
                groupedRow("ORG-1", "P2", "1060101", "行情系统"),
                groupedRow("ORG-1", "P2", "1060801", "2023-12-31"),
                groupedRow("ORG-2", "P3", "1060101", "清算系统"),
                groupedRow("ORG-2", "P3", "1060801", "2025-06-30")));
        SecurityOrgTwoYearDrillSystemCoverageRateMetricHandler handler =
            new SecurityOrgTwoYearDrillSystemCoverageRateMetricHandler(dao);

        Map<String, TechRiskMetricValueVo> values = handler.batchLoad(
                metricContext(List.of("ORG-1", "ORG-2"), "2025", "2026",
                    "TWO_YEAR_DRILL_SYS_COVERAGE_RATE", "NUMBER"))
            .stream().collect(Collectors.toMap(TechRiskMetricValueVo::getObjectId,
                Function.identity()));

        assertEquals("50", values.get("OBJECT-ORG-1").getRawValue());
        assertEquals("100", values.get("OBJECT-ORG-2").getRawValue());
        assertEquals("NUMBER", values.get("OBJECT-ORG-1").getDataType());
        org.junit.jupiter.api.Assertions.assertTrue(values.get("OBJECT-ORG-1")
            .getValueDescription().contains("行情系统"));
    }

    /** 新版1060801只精确到年月（“无/YYYY-MM”），年月和历史完整日期都必须参与窗口判断。 */
    @Test
    void twoYearDrillCoverageRateAcceptsYearMonthDrillTime() {
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        when(dao.selectValues(List.of("ORG-1"), "2025", List.of("1060101", "1060801")))
            .thenReturn(List.of(
                groupedRow("ORG-1", "P1", "1060101", "交易系统"),
                groupedRow("ORG-1", "P1", "1060801", "2024-01"),
                groupedRow("ORG-1", "P2", "1060101", "行情系统"),
                groupedRow("ORG-1", "P2", "1060801", "2023-12"),
                groupedRow("ORG-1", "P3", "1060101", "清算系统"),
                groupedRow("ORG-1", "P3", "1060801", "无"),
                groupedRow("ORG-1", "P4", "1060101", "风控系统"),
                groupedRow("ORG-1", "P4", "1060801", "2025-06-30")));
        SecurityOrgTwoYearDrillSystemCoverageRateMetricHandler handler =
            new SecurityOrgTwoYearDrillSystemCoverageRateMetricHandler(dao);

        TechRiskMetricValueVo value = handler.batchLoad(
            metricContext(List.of("ORG-1"), "2025", "2026",
                "TWO_YEAR_DRILL_SYS_COVERAGE_RATE", "NUMBER")).get(0);

        assertEquals("50", value.getRawValue());
        org.junit.jupiter.api.Assertions.assertTrue(value.getValueDescription()
            .contains("行情系统"));
        org.junit.jupiter.api.Assertions.assertTrue(value.getValueDescription()
            .contains("清算系统"));
    }

    /** 人工智能为变更类表单，最新报送必须读取实时报送而不是年报。 */
    @Test
    void aiModelBackUpHandlerReadsLatestRealtimeReport() {
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        when(dao.selectLatestRealtimeValues(List.of("ORG-1"), List.of("1090301")))
            .thenReturn(List.of(groupedRow("ORG-1", "P1", "1090301", "是"),
                groupedRow("ORG-1", "P2", "1090301", "否"),
                groupedRow("ORG-1", "P3", "1090301", "是")));
        SecurityOrgAiModelBackUpHandler handler = new SecurityOrgAiModelBackUpHandler(dao);

        TechRiskMetricValueVo value = handler.batchLoad(metricContextWithTimeRange(
            List.of("ORG-1"), "1090301_BA_IS_TRUE_COUNT", "NUMBER",
            TechRiskTimeRangeVo.latestReport())).get(0);

        assertEquals("2", value.getRawValue());
        verify(dao).selectLatestRealtimeValues(eq(List.of("ORG-1")), eq(List.of("1090301")));
        org.mockito.Mockito.verify(dao, org.mockito.Mockito.never())
            .selectLatestAnnualValues(org.mockito.ArgumentMatchers.anyList(),
                org.mockito.ArgumentMatchers.anyList());
    }

    @Test
    void explicitNoFilingReturnsZeroWhileMissingFilingStaysEmpty() {
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        List<String> orgs = List.of("ORG-1", "ORG-2");
        when(dao.selectLatestRealtimeValues(orgs, List.of("1090301")))
            .thenReturn(List.of(groupedRow("ORG-1", "P1", "1090301", "否"),
                groupedRow("ORG-1", "P2", "1090301", "否")));
        List<TechRiskMetricValueVo> values = new SecurityOrgAiModelBackUpHandler(dao).batchLoad(
            metricContextWithTimeRange(orgs, "1090301_BA_IS_TRUE_COUNT", "NUMBER", TechRiskTimeRangeVo.latestReport()));
        assertEquals("0", values.get(0).getRawValue());
        org.junit.jupiter.api.Assertions.assertNull(values.get(1).getRawValue());
    }

    /** 人工智能按年度取数时使用实时报送年度（当年），而不是年报年度（上一年）。 */
    @Test
    void aiModelHandlersUseRealtimeReportYear() {
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        when(dao.selectValues(List.of("ORG-1"), "2026", List.of("1090301")))
            .thenReturn(List.of(groupedRow("ORG-1", "P1", "1090301", "是")));
        when(dao.selectValues(List.of("ORG-1"), "2026", List.of("1090102", "1090113")))
            .thenReturn(List.of(groupedRow("ORG-1", "P1", "109010201", "自研"),
                groupedRow("ORG-1", "P2", "109010202", "自研"),
                groupedRow("ORG-1", "P3", "109010203", "外购")));

        TechRiskMetricValueVo backUp = new SecurityOrgAiModelBackUpHandler(dao).batchLoad(
            metricContext(List.of("ORG-1"), "2025", "2026", "1090301_BA_IS_TRUE_COUNT",
                "NUMBER")).get(0);
        TechRiskMetricValueVo bySelf = new SecurityOrgAiModelBySelfHandler(dao).batchLoad(
            metricContext(List.of("ORG-1"), "2025", "2026", "1090102_IS_ZY_COUNT",
                "NUMBER")).get(0);

        assertEquals("1", backUp.getRawValue());
        assertEquals("2", bySelf.getRawValue());
    }

    /** 没有重要信息系统时覆盖率返回空值（决策I），按缺失处理，不计入有效样本。 */
    @Test
    void twoYearDrillCoverageRateReturnsNullWithoutImportantSystems() {
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        when(dao.selectValues(List.of("ORG-1"), "2025", List.of("1060101", "1060801")))
            .thenReturn(List.of(groupedRow("ORG-1", "P1", "1060801", "2025-06-30")));
        SecurityOrgTwoYearDrillSystemCoverageRateMetricHandler handler =
            new SecurityOrgTwoYearDrillSystemCoverageRateMetricHandler(dao);

        TechRiskMetricValueVo value = handler.batchLoad(
            metricContext(List.of("ORG-1"), "2025", "2026",
                "TWO_YEAR_DRILL_SYS_COVERAGE_RATE", "NUMBER")).get(0);

        org.junit.jupiter.api.Assertions.assertNull(value.getRawValue());
        org.junit.jupiter.api.Assertions.assertTrue(value.getValueDescription()
            .contains("没有重要信息系统"));
    }

    /** 各机构必须只使用自身重要信息系统的等保级别和备案证书判断是否全部完成等保备案。 */
    @Test
    void importantSystemMlpsHandlerComparesEachOrganizationIndependently() {
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        when(dao.selectValues(List.of("ORG-1", "ORG-2"), "2025",
            List.of("1060101", "1060105", "1060106")))
            .thenReturn(List.of(
                groupedRow("ORG-1", "P1", "1060101", "交易系统"),
                groupedRow("ORG-1", "P1", "1060105", "三级"),
                groupedRow("ORG-1", "P1", "1060106", "11010043001-00001"),
                groupedRow("ORG-1", "P2", "1060101", "门户系统"),
                groupedRow("ORG-1", "P2", "1060105", "二级"),
                groupedRow("ORG-1", "P2", "1060106", "11010043001-00002"),
                groupedRow("ORG-2", "P3", "1060101", "行情系统"),
                groupedRow("ORG-2", "P3", "1060105", "四级"),
                groupedRow("ORG-2", "P3", "1060106", "11010043001-00003"),
                groupedRow("ORG-2", "P4", "1060101", "清算系统"),
                groupedRow("ORG-2", "P4", "1060105", "未定级"),
                groupedRow("ORG-2", "P4", "1060106", "无")));
        SecurityOrgImportantSystemMlpsClassifiedMetricHandler handler =
            new SecurityOrgImportantSystemMlpsClassifiedMetricHandler(dao);

        Map<String, TechRiskMetricValueVo> values = handler.batchLoad(
                classifiedContext(List.of("ORG-1", "ORG-2"), "2025", "2026"))
            .stream().collect(Collectors.toMap(TechRiskMetricValueVo::getObjectId,
                Function.identity()));

        assertEquals("true", values.get("OBJECT-ORG-1").getRawValue());
        assertEquals("false", values.get("OBJECT-ORG-2").getRawValue());
        assertEquals("BOOLEAN", values.get("OBJECT-ORG-1").getDataType());
        org.junit.jupiter.api.Assertions.assertTrue(values.get("OBJECT-ORG-2")
            .getValueDescription().contains("清算系统"));
        org.junit.jupiter.api.Assertions.assertFalse(values.get("OBJECT-ORG-2")
            .getValueDescription().contains("行情系统"));
    }

    /** 一级、证书为“无”或缺少级别/证书的系统都不算已完成等保备案，且级别与证书必须属于同一系统。 */
    @Test
    void importantSystemMlpsHandlerRequiresLevelAndCertificateOnSameSystem() {
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        when(dao.selectValues(List.of("ORG-1", "ORG-2", "ORG-3"), "2025",
            List.of("1060101", "1060105", "1060106")))
            .thenReturn(List.of(
                groupedRow("ORG-1", "P1", "1060101", "交易系统"),
                groupedRow("ORG-1", "P1", "1060105", "一级"),
                groupedRow("ORG-1", "P1", "1060106", "无"),
                groupedRow("ORG-2", "P2", "1060101", "交易系统"),
                groupedRow("ORG-2", "P2", "1060105", "三级"),
                groupedRow("ORG-3", "P3", "1060101", "交易系统"),
                groupedRow("ORG-3", "P3", "1060105", "三级"),
                groupedRow("ORG-3", "P4", "1060101", "行情系统"),
                groupedRow("ORG-3", "P4", "1060106", "11010043001-00004")));
        SecurityOrgImportantSystemMlpsClassifiedMetricHandler handler =
            new SecurityOrgImportantSystemMlpsClassifiedMetricHandler(dao);

        Map<String, TechRiskMetricValueVo> values = handler.batchLoad(
                classifiedContext(List.of("ORG-1", "ORG-2", "ORG-3"), "2025", "2026"))
            .stream().collect(Collectors.toMap(TechRiskMetricValueVo::getObjectId,
                Function.identity()));

        assertEquals("false", values.get("OBJECT-ORG-1").getRawValue());
        assertEquals("false", values.get("OBJECT-ORG-2").getRawValue());
        assertEquals("false", values.get("OBJECT-ORG-3").getRawValue());
    }

    /** 最新年度读取 KV 中的重要系统字段。 */
    @Test
    void importantSystemMlpsHandlerReadsLatestKvYear() {
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        when(dao.selectLatestRealtimeValues(List.of("ORG-1"),
            List.of("1060101", "1060105", "1060106")))
            .thenReturn(List.of(
                groupedRow("ORG-1", "P1", "1060101", "交易系统"),
                groupedRow("ORG-1", "P1", "1060105", "五级"),
                groupedRow("ORG-1", "P1", "1060106", "11010043001-00005")));
        SecurityOrgImportantSystemMlpsClassifiedMetricHandler handler =
            new SecurityOrgImportantSystemMlpsClassifiedMetricHandler(dao);

        TechRiskMetricValueVo value = handler.batchLoad(metricContextWithTimeRange(
            List.of("ORG-1"), "IMPORTANT_SYS_MLPS_CLASSIFIED", "BOOLEAN",
            TechRiskTimeRangeVo.latestReport())).get(0);

        assertEquals("true", value.getRawValue());
        org.mockito.Mockito.verify(dao, org.mockito.Mockito.never())
            .selectLatestAnnualValues(org.mockito.ArgumentMatchers.anyList(),
                org.mockito.ArgumentMatchers.anyList());
    }

    /** 没有重要信息系统数据时不得按空集合误判为已全部完成等保备案。 */
    @Test
    void importantSystemMlpsHandlerReturnsNullWhenImportantSystemsAreEmpty() {
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        when(dao.selectValues(List.of("ORG-1"), "2025",
            List.of("1060101", "1060105", "1060106")))
            .thenReturn(List.of(groupedRow("ORG-1", "P1", "1060105", "三级")));
        SecurityOrgImportantSystemMlpsClassifiedMetricHandler handler =
            new SecurityOrgImportantSystemMlpsClassifiedMetricHandler(dao);

        TechRiskMetricValueVo value = handler.batchLoad(
            classifiedContext(List.of("ORG-1"), "2025", "2026")).get(0);

        org.junit.jupiter.api.Assertions.assertNull(value.getRawValue());
        org.junit.jupiter.api.Assertions.assertTrue(value.getValueDescription()
            .contains("没有填报重要信息系统"));
    }

    /** 关基机构标识仅转换已查询到的机构，Y为真，其他值为假。 */
    @Test
    void ciUnitHandlerConvertsExistingOrganizationsAndSkipsMissingOrganization() {
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        when(dao.selectCiUnitFlags(List.of("ORG-Y", "ORG-N", "ORG-EMPTY", "ORG-MISSING")))
            .thenReturn(List.of(
                ciUnitRow("ORG-Y", "Y"),
                ciUnitRow("ORG-N", "N"),
                ciUnitRow("ORG-EMPTY", null)));
        SecurityOrgCiUnitMetricHandler handler = new SecurityOrgCiUnitMetricHandler(dao);

        Map<String, TechRiskMetricValueVo> values = handler.batchLoad(
                metricContext(List.of("ORG-Y", "ORG-N", "ORG-EMPTY", "ORG-MISSING"),
                    "2025", "2026", "IS_CI_UNIT", "BOOLEAN"))
            .stream().collect(Collectors.toMap(TechRiskMetricValueVo::getObjectId,
                Function.identity()));

        assertEquals(3, values.size());
        assertEquals("true", values.get("OBJECT-ORG-Y").getRawValue());
        assertEquals("false", values.get("OBJECT-ORG-N").getRawValue());
        assertEquals("false", values.get("OBJECT-ORG-EMPTY").getRawValue());
        assertEquals("BOOLEAN", values.get("OBJECT-ORG-Y").getDataType());
    }

    /** 固定年份必须统计完整自然年，并为没有安全事件的机构返回零。 */
    @Test
    void securityEventCountHandlerUsesFixedCalendarYearAndFillsZero() {
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        when(dao.selectSecurityEventCounts(List.of("ORG-1", "ORG-2"),
            LocalDateTime.of(2025, 1, 1, 0, 0),
            LocalDateTime.of(2026, 1, 1, 0, 0), true))
            .thenReturn(List.of(securityEventCountRow("ORG-1", 3L)));
        SecurityOrgSecurityEventCountMetricHandler handler =
            new SecurityOrgSecurityEventCountMetricHandler(dao);

        Map<String, TechRiskMetricValueVo> values = handler.batchLoad(
                metricContextWithTimeRange(List.of("ORG-1", "ORG-2"),
                    "SECURITY_EVENT_COUNT", "NUMBER", TechRiskTimeRangeVo.fixedPoint("2025")))
            .stream().collect(Collectors.toMap(TechRiskMetricValueVo::getObjectId,
                Function.identity()));

        assertEquals("3", values.get("OBJECT-ORG-1").getRawValue());
        assertEquals("0", values.get("OBJECT-ORG-2").getRawValue());
        assertEquals("NUMBER", values.get("OBJECT-ORG-1").getDataType());
    }

    /** 最新有效模式必须按执行时刻向前滚动一年统计安全事件。 */
    @Test
    void securityEventCountHandlerUsesLatestRollingYear() {
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        when(dao.selectSecurityEventCounts(List.of("ORG-1"),
            LocalDateTime.of(2025, 8, 28, 10, 15, 30),
            LocalDateTime.of(2026, 8, 28, 10, 15, 30), false))
            .thenReturn(List.of(securityEventCountRow("ORG-1", 2L)));
        Clock clock = Clock.fixed(Instant.parse("2026-08-28T02:15:30Z"),
            ZoneId.of("Asia/Shanghai"));
        SecurityOrgSecurityEventCountMetricHandler handler =
            new SecurityOrgSecurityEventCountMetricHandler(dao, clock);

        TechRiskMetricValueVo value = handler.batchLoad(
            metricContextWithTimeRange(List.of("ORG-1"), "SECURITY_EVENT_COUNT", "NUMBER",
                TechRiskTimeRangeVo.latestReport())).get(0);

        assertEquals("2", value.getRawValue());
    }

    /** 普通时间策略必须包含起止边界并直接用于安全事件统计。 */
    @Test
    void securityEventCountHandlerUsesConfiguredTimeRange() {
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        LocalDateTime startTime = LocalDateTime.of(2025, 3, 1, 8, 30);
        LocalDateTime endTime = LocalDateTime.of(2025, 9, 1, 18, 0);
        when(dao.selectSecurityEventCounts(List.of("ORG-1"), startTime, endTime, false))
            .thenReturn(List.of(securityEventCountRow("ORG-1", 4L)));
        SecurityOrgSecurityEventCountMetricHandler handler =
            new SecurityOrgSecurityEventCountMetricHandler(dao);

        TechRiskMetricValueVo value = handler.batchLoad(metricContextWithTimeRange(
            List.of("ORG-1"), "SECURITY_EVENT_COUNT", "NUMBER",
            new TechRiskTimeRangeVo("2025-03-01 08:30:00", "2025-09-01 18:00:00"))).get(0);

        assertEquals("4", value.getRawValue());
    }

    /** 年报处理器使用固定时间点直接查询对应年度。 */
    @Test
    void annualHandlerUsesFixedTimePoint() {
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        when(dao.selectValues(List.of("ORG-1"), "2025", List.of("REVENUE")))
            .thenReturn(List.of(row("ORG-1", "REVENUE", "100")));
        SecurityOrgReportedMetricHandler handler = new SecurityOrgReportedMetricHandler(dao);

        TechRiskMetricValueVo value = handler.batchLoad(context("ORG-1", "2025", null,
            "REVENUE")).get(0);

        assertEquals("100", value.getRawValue());
        verify(dao).selectValues(eq(List.of("ORG-1")), eq("2025"), eq(List.of("REVENUE")));
    }

    /** 年报处理器在年报实时策略下使用独立的上一年度字段。 */
    @Test
    void annualHandlerUsesAnnualReportYear() {
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        when(dao.selectValues(List.of("ORG-1"), "2025", List.of("REVENUE")))
            .thenReturn(List.of(row("ORG-1", "REVENUE", "100")));
        SecurityOrgReportedMetricHandler handler = new SecurityOrgReportedMetricHandler(dao);

        handler.batchLoad(contextWithYears("ORG-1", "2025", "2026", "REVENUE"));

        verify(dao).selectValues(eq(List.of("ORG-1")), eq("2025"), eq(List.of("REVENUE")));
    }

    /** 实时处理器使用实时年度查询同一指标明细表。 */
    @Test
    void realtimeHandlerUsesRealtimeReportYear() {
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        when(dao.selectValues(List.of("ORG-1"), "2026", List.of("REVENUE")))
            .thenReturn(List.of(row("ORG-1", "REVENUE", "120")));
        SecurityOrgRealtimeMetricHandler handler = new SecurityOrgRealtimeMetricHandler(dao);

        TechRiskMetricValueVo value = handler.batchLoad(context("ORG-1", null, "2026",
            "REVENUE")).get(0);

        assertEquals("120", value.getRawValue());
        verify(dao).selectValues(eq(List.of("ORG-1")), eq("2026"), eq(List.of("REVENUE")));
    }

    /** 年报最新策略必须一次查询并使用各机构返回的最新报送年度。 */
    @Test
    void annualHandlerUsesEachOrganizationsLatestReport() {
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        when(dao.selectLatestAnnualValues(List.of("ORG-1", "ORG-2"), List.of("REVENUE")))
            .thenReturn(List.of(rowWithYear("ORG-1", "2024", "REVENUE", "10"),
                rowWithYear("ORG-2", "2025", "REVENUE", "20")));
        SecurityOrgReportedMetricHandler handler = new SecurityOrgReportedMetricHandler(dao);

        List<TechRiskMetricValueVo> values = handler.batchLoad(latestContext());

        assertEquals(List.of("10", "20"), values.stream()
            .map(TechRiskMetricValueVo::getRawValue).collect(Collectors.toList()));
        verify(dao).selectLatestAnnualValues(eq(List.of("ORG-1", "ORG-2")),
            eq(List.of("REVENUE")));
    }

    /** 实时最新策略必须查询实时报送表对应的最新年度。 */
    @Test
    void realtimeHandlerUsesEachOrganizationsLatestReport() {
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        when(dao.selectLatestRealtimeValues(List.of("ORG-1", "ORG-2"), List.of("REVENUE")))
            .thenReturn(List.of(rowWithYear("ORG-1", "2026", "REVENUE", "30"),
                rowWithYear("ORG-2", "2026", "REVENUE", "40")));
        SecurityOrgRealtimeMetricHandler handler = new SecurityOrgRealtimeMetricHandler(dao);

        TechRiskMetricValueVo value = handler.batchLoad(latestContext()).get(0);

        assertEquals("30", value.getRawValue());
        verify(dao).selectLatestRealtimeValues(eq(List.of("ORG-1", "ORG-2")),
            eq(List.of("REVENUE")));
    }

    private TechRiskMetricLoadContext latestContext() {
        return new TechRiskMetricLoadContext("handler", List.of(object("ORG-1"), object("ORG-2")),
            List.of(metric("REVENUE")), TechRiskTimeRangeVo.latestReport());
    }

    private TechRiskObject object(String sourceId) {
        TechRiskObject object = new TechRiskObject();
        object.setId("OBJECT-" + sourceId);
        object.setSourceId(sourceId);
        return object;
    }

    private TechRiskMetric metric(String code) {
        TechRiskMetric metric = new TechRiskMetric();
        metric.setMetricCode(code);
        metric.setDataType("NUMBER");
        return metric;
    }

    private TechRiskMetricLoadContext context(String sourceId, String timePoint,
        String realtimeYear, String metricCode) {
        TechRiskObject object = new TechRiskObject();
        object.setId("OBJECT-1");
        object.setSourceId(sourceId);
        TechRiskMetric metric = new TechRiskMetric();
        metric.setMetricCode(metricCode);
        metric.setDataType("NUMBER");
        TechRiskTimeRangeVo range = timePoint == null
            ? TechRiskTimeRangeVo.reportYears(null, realtimeYear)
            : TechRiskTimeRangeVo.fixedPoint(timePoint);
        return new TechRiskMetricLoadContext("handler", List.of(object), List.of(metric), range);
    }

    private TechRiskMetricLoadContext contextWithYears(String sourceId, String annualYear,
        String realtimeYear, String metricCode) {
        TechRiskObject object = new TechRiskObject();
        object.setId("OBJECT-1");
        object.setSourceId(sourceId);
        TechRiskMetric metric = new TechRiskMetric();
        metric.setMetricCode(metricCode);
        metric.setDataType("NUMBER");
        return new TechRiskMetricLoadContext("handler", List.of(object), List.of(metric),
            TechRiskTimeRangeVo.reportYears(annualYear, realtimeYear));
    }

    /** 构建重要信息系统等保覆盖指标的多机构取数上下文。 */
    private TechRiskMetricLoadContext classifiedContext(List<String> sourceIds,
        String annualYear, String realtimeYear) {
        return metricContext(sourceIds, annualYear, realtimeYear,
            "IMPORTANT_SYS_MLPS_CLASSIFIED", "BOOLEAN");
    }

    /** 构建指定指标的多机构取数上下文。 */
    private TechRiskMetricLoadContext metricContext(List<String> sourceIds,
        String annualYear, String realtimeYear, String metricCode, String dataType) {
        List<TechRiskObject> objects = sourceIds.stream().map(sourceId -> {
            TechRiskObject object = new TechRiskObject();
            object.setId("OBJECT-" + sourceId);
            object.setSourceId(sourceId);
            return object;
        }).collect(Collectors.toList());
        TechRiskMetric metric = new TechRiskMetric();
        metric.setMetricCode(metricCode);
        metric.setDataType(dataType);
        return new TechRiskMetricLoadContext("handler", objects, List.of(metric),
            TechRiskTimeRangeVo.reportYears(annualYear, realtimeYear));
    }

    /** 构建指定时间范围的多机构指标采集上下文。 */
    private TechRiskMetricLoadContext metricContextWithTimeRange(List<String> sourceIds,
        String metricCode, String dataType, TechRiskTimeRangeVo timeRange) {
        List<TechRiskObject> objects = sourceIds.stream().map(this::object)
            .collect(Collectors.toList());
        TechRiskMetric targetMetric = metric(metricCode);
        targetMetric.setDataType(dataType);
        return new TechRiskMetricLoadContext("handler", objects, List.of(targetMetric), timeRange);
    }

    private TechRiskSecurityOrgDao.IndicatorValueRow row(String orgCode, String metricCode,
        String value) {
        TechRiskSecurityOrgDao.IndicatorValueRow row =
            new TechRiskSecurityOrgDao.IndicatorValueRow();
        row.setOrgCode(orgCode);
        row.setMetricCode(metricCode);
        row.setIndicatorValue(value);
        return row;
    }

    private TechRiskSecurityOrgDao.IndicatorValueRow rowWithYear(String orgCode, String reportYear,
        String metricCode, String value) {
        TechRiskSecurityOrgDao.IndicatorValueRow row = row(orgCode, metricCode, value);
        row.setReportYear(reportYear);
        return row;
    }

    /** 构建带父级记录标识的指标明细。 */
    private TechRiskSecurityOrgDao.IndicatorValueRow groupedRow(String orgCode, String parentId,
        String metricCode, String value) {
        TechRiskSecurityOrgDao.IndicatorValueRow row = row(orgCode, metricCode, value);
        row.setParentId(parentId);
        return row;
    }

    /** 构建机构关基标识查询结果。 */
    private TechRiskSecurityOrgDao.CiUnitFlagRow ciUnitRow(String orgCode, String ciUnitFlag) {
        TechRiskSecurityOrgDao.CiUnitFlagRow row = new TechRiskSecurityOrgDao.CiUnitFlagRow();
        row.setOrgCode(orgCode);
        row.setCiUnitFlag(ciUnitFlag);
        return row;
    }

    /** 构建机构安全事件数量查询结果。 */
    private TechRiskSecurityOrgDao.SecurityEventCountRow securityEventCountRow(String orgCode,
        Long eventCount) {
        TechRiskSecurityOrgDao.SecurityEventCountRow row =
            new TechRiskSecurityOrgDao.SecurityEventCountRow();
        row.setOrgCode(orgCode);
        row.setEventCount(eventCount);
        return row;
    }
}
