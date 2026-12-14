/*
 * <p>文件名称: TechRiskInitialStatMetricHandlerTest.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.handler.stat;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.annual.AnnualDataRiskAssessmentOrgStatHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.annual.AnnualImportantCoreDataOrgStatHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.annual.AnnualImportantCoreDataTotalStatHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.annual.AnnualImportantDataCountStatHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.annual.AnnualImportantSystemCountStatHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.annual.AnnualImportantSystemTestedStatHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.annual.AnnualItInvestmentTotalStatHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.annual.AnnualItStaffTotalStatHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.annual.AnnualLocalDisasterRecoveryCountStatHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.annual.AnnualPersonalInformationTotalStatHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.annual.AnnualRemoteDisasterRecoveryCountStatHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.annual.AnnualSelfDevelopedSystemCountStatHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.TechRiskSecurityOrgStatHandlerUtils;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.realtime.RealtimeCriticalAssessmentOrgStatHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.annual.AnnualTradingExecutionModelCountStatHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.realtime.RealtimeCryptoAssessmentOrgStatHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.realtime.RealtimeIndustryDrillOrgStatHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.realtime.RealtimeLevelThreeSystemCountStatHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.realtime.RealtimeSecurityEventCountStatHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.realtime.RealtimeCiUnitCountStatHandler;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObject;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeRangeVo;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** 首批年报和实时统计处理器的机构级度量测试。 */
class TechRiskInitialStatMetricHandlerTest {

    /** 数值及行数处理器必须按机构汇总首批年报指标。 */
    @Test
    void calculatesAnnualNumberMeasures() {
        assertAnnualNumber(new AnnualItStaffTotalStatHandler(annualRows(
            row("ORG1", "1020102", null, "12"))), "1020102_SUM", "12");
        assertAnnualNumber(new AnnualItInvestmentTotalStatHandler(annualRows(
            row("ORG1", "1030101", null, "10.25"))), "1030101_SUM", "10.25");
        assertAnnualNumber(new AnnualImportantSystemCountStatHandler(annualRows(
            row("ORG1", "1060101", "P1", "系统A"),
            row("ORG1", "1060101", "P2", "系统B"))), "1060101_SUM", "2");
        assertAnnualNumber(new AnnualLocalDisasterRecoveryCountStatHandler(annualRows(
            row("ORG1", "1060302", "P1", "同城A"))), "1060302_SUM", "1");
        assertAnnualNumber(new AnnualRemoteDisasterRecoveryCountStatHandler(annualRows(
            row("ORG1", "1060304", "P1", "异地A"))), "1060304_SUM", "1");
        // 决策O：新字典三种“…自主开发”算自建；旧值“自主研发”、联合开发、外购不计入。
        assertAnnualNumber(new AnnualSelfDevelopedSystemCountStatHandler(annualRows(
            row("ORG1", "1060108", "P1", "完全自主开发"),
            row("ORG1", "1060108", "P2", "外购"),
            row("ORG1", "1060108", "P3", "核心自主开发"),
            row("ORG1", "1060108", "P4", "引进后自主开发"),
            row("ORG1", "1060108", "P5", "自主研发"),
            row("ORG1", "1060108", "P6", "联合开发"))), "1060108_IS_ZZYF_SUM", "3");
        assertAnnualNumber(new AnnualImportantDataCountStatHandler(annualRows(
            row("ORG1", "1100101", "P1", "数据A"),
            row("ORG1", "1100101", "P2", "数据B"))), "1100101_SUM", "2");
        assertAnnualNumber(new AnnualImportantCoreDataTotalStatHandler(annualRows(
            row("ORG1", "1100103", "P1", "2.5"),
            row("ORG1", "1100103", "P2", "3"))), "1100103_SUM", "5.5");
        assertAnnualNumber(new AnnualPersonalInformationTotalStatHandler(annualRows(
            row("ORG1", "1100104", "P1", "4"))), "1100104_SUM", "4");
    }

    /** 统计源指标应忽略目标编码后缀，并按内容去重计数。 */
    @Test
    void normalizesSourceCodeAndDeduplicatesCountByParent() {
        TechRiskStatMeasure measure = load(new AnnualImportantSystemCountStatHandler(annualRows(
            row("ORG1", "106010101", "P1", "系统A"),
            row("ORG1", "106010102", "P2", "系统A"),
            row("ORG1", "106010101", "P3", "系统B"))), "1060101_GC");

        assertEquals(new BigDecimal("2"), measure.getNumericValue());
    }

    /** 统计指标编码只取开头数字，纯数字编码保持不变。 */
    @Test
    void extractsBaseIndicatorCodeFromStatMetricCode() {
        assertEquals("1060407", TechRiskSecurityOrgStatHandlerUtils
            .baseIndicatorCode("1060407_GC"));
        assertEquals("1060408", TechRiskSecurityOrgStatHandlerUtils
            .baseIndicatorCode("1060408"));
    }

    /** 年报匹配处理器必须区分数据存在和风险评估备注口径。 */
    @Test
    void calculatesAnnualMatchMeasuresAndRiskAssessmentRemark() {
        TechRiskStatMeasure importantData = load(
            new AnnualImportantCoreDataOrgStatHandler(annualRows(
                row("ORG1", "1100101", "P1", "数据A"))), "1100101_COUNT_ORG");
        TechRiskStatMeasure riskAssessment = load(
            new AnnualDataRiskAssessmentOrgStatHandler(annualRows(
                row("ORG1", "1100402", "P1", "2026-01-02"),
                row("ORG1", "1100404", "P1", "未通过"))), "1100402_COUNT_ORG");

        assertEquals(BigDecimal.ONE, importantData.getNumericValue());
        assertEquals(BigDecimal.ONE, riskAssessment.getNumericValue());
    }

    /** 一年期日期判断必须包含阈值当天，并按同一机构去重。 */
    @Test
    void includesDateBoundaryForAnnualAndRealtimeMeasures() {
        TechRiskStatMeasure tested = load(
            new AnnualImportantSystemTestedStatHandler(annualRows(
                row("ORG1", "1060604", "P1", "2025-08"),
                row("ORG1", "1060604", "P1", "2025-09"),
                row("ORG1", "1060604", "P2", "2025-07"),
                row("ORG1", "1060603", "P3", "3"))),
            "1060603_IN_ONEYARE_SUM", oneYearWindow());
        TechRiskStatMeasure crypto = load(
            new RealtimeCryptoAssessmentOrgStatHandler(realtimeRows(
                row("ORG1", "2010205", "P1", "2025-08"),
                row("ORG1", "2010205", "P1", "2025-08"),
                row("ORG1", "2010205", "P2", "2026-01"),
                row("ORG1", "2010205", "P3", "2025-07"))),
            "2020103_ORG_COUNT_ONEYARE", oneYearWindow());
        TechRiskStatMeasure critical = load(
            new RealtimeCriticalAssessmentOrgStatHandler(realtimeRows(
                row("ORG1", "2010303", "P1", "2025-08-29"))),
            "2030103_ORG_COUNT_ONEYEAR", oneYearWindow());

        assertEquals(new BigDecimal("1"), tested.getNumericValue());
        assertEquals(BigDecimal.ONE, crypto.getNumericValue());
        assertEquals("1", crypto.getRawValue());
        assertEquals(BigDecimal.ZERO, critical.getNumericValue());
    }

    /** 实时行数和行业级攻防演练必须使用明细关联口径，并统计一年内参加次数。 */
    @Test
    void calculatesRealtimeLevelAndIndustryDrillMeasures() {
        TechRiskSecurityOrgDao levelDao = realtimeRows(
                row("ORG1", "2010102", "P1", "系统A"),
                row("ORG1", "2010104", "P1", "三级"),
                row("ORG1", "2010104", "P2", "四级"),
                row("ORG1", "201010202", "P3", "系统C"),
                row("ORG1", "2010104", "P3", "五级"));
        TechRiskStatMeasure level = load(new RealtimeLevelThreeSystemCountStatHandler(levelDao), "2010104_GTE3_SUM");
        org.mockito.Mockito.verify(levelDao).selectLatestRealtimeValues(List.of("ORG1"), List.of("2010102", "2010104"));
        TechRiskStatMeasure drill = load(
            new RealtimeIndustryDrillOrgStatHandler(realtimeRows(
                row("ORG1", "201040101", "P1", "行业级"),
                row("ORG1", "201040201", "P1", "2025-09-01—2025-09-02"),
                row("ORG1", "201040102", "P3", "行业级"),
                row("ORG1", "201040202", "P3", "2026-02-01至2026-02-02"),
                row("ORG1", "201040103", "P2", "机构级"),
                row("ORG1", "201040203", "P2", "2026-01-01—2026-01-02"))),
            "2040102_ORG_COUNT_ONEYARE");

        assertEquals(new BigDecimal("2"), level.getNumericValue());
        assertEquals(BigDecimal.ONE, drill.getNumericValue());
        assertEquals(TechRiskStatMeasureType.NUMBER,
            new RealtimeIndustryDrillOrgStatHandler(realtimeRows()).getMeasureType());
        assertEquals("1", drill.getRawValue());
    }

    /** 安全事件先按机构计数，并以数值度量交给统计引擎跨机构求和。 */
    @Test
    void calculatesSecurityEventCountAsInstitutionNumber() {
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        TechRiskSecurityOrgDao.SecurityEventCountRow row =
            new TechRiskSecurityOrgDao.SecurityEventCountRow();
        row.setOrgCode("ORG1");
        row.setEventCount(5L);
        when(dao.selectSecurityEventCounts(anyList(), any(), any(), anyBoolean()))
            .thenReturn(List.of(row));

        TechRiskStatMeasure measure = load(new RealtimeSecurityEventCountStatHandler(dao),
            "AQSJ_SUM", TechRiskTimeRangeVo.fixedPoint("2025"));

        java.time.LocalDateTime start = java.time.Year.now().atDay(1).atStartOfDay();
        org.mockito.Mockito.verify(dao).selectSecurityEventCounts(List.of("ORG1"), start, start.plusYears(1), true);
        assertEquals(new BigDecimal("5"), measure.getNumericValue());
        assertEquals("5", measure.getRawValue());
        assertEquals(TechRiskStatMeasureType.NUMBER,
            new RealtimeSecurityEventCountStatHandler(dao).getMeasureType());
    }

    /** 关基机构统计先按机构标识转换为一或零，再由统计引擎求和。 */
    @Test
    void calculatesCriticalInfrastructureOrganizationCount() {
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        TechRiskSecurityOrgDao.CiUnitFlagRow row = new TechRiskSecurityOrgDao.CiUnitFlagRow();
        row.setOrgCode("ORG1");
        row.setCiUnitFlag("Y");
        when(dao.selectCiUnitFlags(anyList())).thenReturn(List.of(row));

        TechRiskStatMeasure measure = load(new RealtimeCiUnitCountStatHandler(dao),
            "IS_GJ_JG_SUM", TechRiskTimeRangeVo.latestReport());

        assertEquals(new BigDecimal("1"), measure.getNumericValue());
        assertEquals("1", measure.getRawValue());
    }

    /** 行业攻防演练必须同时满足同一明细、行业级和日期阈值。 */
    @Test
    void rejectsIndustryDrillWhenDateOrParentDoesNotMatch() {
        TechRiskStatMeasure beforeThreshold = load(
            new RealtimeIndustryDrillOrgStatHandler(realtimeRows(
                row("ORG1", "2010401", "P1", "行业级"),
                row("ORG1", "2010402", "P1", "2025-08-29—2025-08-31"))),
            "2040102_ORG_COUNT_ONEYARE");
        TechRiskStatMeasure differentParent = load(
            new RealtimeIndustryDrillOrgStatHandler(realtimeRows(
                row("ORG1", "2010401", "P1", "行业级"),
                row("ORG1", "2010402", "P2", "2025-09-01—2025-09-02"))),
            "2040102_ORG_COUNT_ONEYARE");

        assertEquals(BigDecimal.ZERO, beforeThreshold.getNumericValue());
        assertEquals(BigDecimal.ZERO, differentParent.getNumericValue());
    }

    /** 新版灾备机房在没有灾备时填“无”，不能计为一个灾备机房。 */
    @Test
    void ignoresNoDisasterRecoveryPlaceholder() {
        assertAnnualNumber(new AnnualRemoteDisasterRecoveryCountStatHandler(annualRows(
            row("ORG1", "1060304", "P1", "异地A"),
            row("ORG1", "1060304", "P2", "无"),
            row("ORG1", "1060304", "P3", " 无 "))), "1060304_SUM", "1");
        TechRiskStatMeasure none = load(new AnnualLocalDisasterRecoveryCountStatHandler(annualRows(
            row("ORG1", "1060302", "P1", "无"))), "1060302_SUM");

        assertEquals("SUCCESS", none.getResultStatus());
        assertEquals(BigDecimal.ZERO, none.getNumericValue());
        assertTrue(none.getDistinctValues().isEmpty());
    }

    /** 灾备系统数按系统计（整体风险情况决策 B9）：两个系统共用同一个同城机房算 2 个系统。 */
    @Test
    void disasterRecoveryCountsSystemsSharingOneRoom() {
        TechRiskStatMeasure shared = load(new AnnualLocalDisasterRecoveryCountStatHandler(annualRows(
            row("ORG1", "1060302", "P1", "浦东机房"), row("ORG1", "1060302", "P2", "浦东机房"))), "1060302_SUM");

        assertEquals(new BigDecimal("2"), shared.getNumericValue());
        assertEquals(List.of("浦东机房"), shared.getDistinctValues());
    }

    /** 数据不涉及个人信息时填“无”，求和时应跳过而不是让整个机构失败。 */
    @Test
    void personalInformationTotalSkipsNotInvolvedPlaceholder() {
        assertAnnualNumber(new AnnualPersonalInformationTotalStatHandler(annualRows(
            row("ORG1", "1100104", "P1", "4"),
            row("ORG1", "1100104", "P2", "无"),
            row("ORG1", "1100104", "P3", "2.5"))), "1100104_SUM", "6.5");
    }

    /** 压力测试次数不再是日期，一年内测试只看1060604最近一次测试时间。 */
    @Test
    void importantSystemTestedUsesLatestTestTimeInsteadOfTestCount() {
        TechRiskSecurityOrgDao dao = annualRows(
            row("ORG1", "1060603", "P1", "5"),
            row("ORG1", "1060603", "P2", "9"),
            row("ORG1", "1060604", "P1", "2026-03"),
            row("ORG1", "1060604", "P2", "无"));

        TechRiskStatMeasure measure = load(new AnnualImportantSystemTestedStatHandler(dao),
            "1060603_IN_ONEYARE_SUM", oneYearWindow());

        assertEquals(BigDecimal.ONE, measure.getNumericValue());
    }

    /** 旧代码在新版中已改作他用或不存在，实时评估类处理器不能再读取旧代码。 */
    @Test
    void realtimeAssessmentHandlersIgnoreRetiredCodes() {
        TechRiskStatMeasure crypto = load(new RealtimeCryptoAssessmentOrgStatHandler(realtimeRows(
            row("ORG1", "2020103", "P1", "2026-01-01"))),
            "2020103_ORG_COUNT_ONEYARE", oneYearWindow());
        TechRiskStatMeasure critical = load(new RealtimeCriticalAssessmentOrgStatHandler(
            realtimeRows(row("ORG1", "2030103", "P1", "2026-01-01"),
                row("ORG1", "2010303", "P2", "2026-01"))),
            "2030103_ORG_COUNT_ONEYEAR", oneYearWindow());
        TechRiskStatMeasure drill = load(new RealtimeIndustryDrillOrgStatHandler(realtimeRows(
            row("ORG1", "2040101", "P1", "行业级"),
            row("ORG1", "2040102", "P1", "2026-01-01—2026-01-02"))),
            "2040102_ORG_COUNT_ONEYARE", oneYearWindow());

        assertEquals(BigDecimal.ZERO, crypto.getNumericValue());
        assertEquals(BigDecimal.ONE, critical.getNumericValue());
        assertEquals(BigDecimal.ZERO, drill.getNumericValue());
    }

    /** 第 5 版 2010202 为进度字典：只有完成进度的实例，其评估时间才计入“一年内通过密评”。 */
    @Test
    void cryptoStatRequiresDoneProgress() {
        TechRiskStatMeasure notDone = load(new RealtimeCryptoAssessmentOrgStatHandler(realtimeRows(
            row("ORG1", "2010202", "201020001", "开展商密改造"),
            row("ORG1", "2010205", "201020001", "2026-05"))),
            "2010205_ORG_COUNT_ONEYARE", oneYearWindow());
        TechRiskStatMeasure done = load(new RealtimeCryptoAssessmentOrgStatHandler(realtimeRows(
            row("ORG1", "2010202", "201020001", "开展商密改造"),
            row("ORG1", "2010205", "201020001", "2026-05"),
            row("ORG1", "2010202", "201020002", "将评估报告报密码局备案"),
            row("ORG1", "2010205", "201020002", "2026-06"))),
            "2010205_ORG_COUNT_ONEYARE", oneYearWindow());

        assertEquals(BigDecimal.ZERO, notDone.getNumericValue());
        assertEquals(BigDecimal.ONE, done.getNumericValue());
    }

    /** 第 5 版 1090105 多选拆成子实例后，交易执行模型数仍能识别。 */
    @Test
    void tradingExecutionCountReadsSceneSubInstances() {
        TechRiskStatMeasure measure = load(new AnnualTradingExecutionModelCountStatHandler(realtimeRows(
            row("ORG1", "1090101", "109000001", "模型A"), row("ORG1", "1090108", "109000001", "否"),
            row("ORG1", "109010501", "109000001", null), row("ORG1", "1090105", "109010501", "交易执行"),
            row("ORG1", "1090101", "109000002", "模型B"), row("ORG1", "1090108", "109000002", "否"),
            row("ORG1", "109010502", "109000002", null), row("ORG1", "1090105", "109010502", "客户营销"))),
            "1090108_IS_JYZX_SUM");

        assertEquals(BigDecimal.ONE, measure.getNumericValue());
    }

    /** 日期阈值按真实日期比较：年月按月精度，非日期文本和次数不再按字符串大小误判。 */
    @Test
    void comparesReportedDatesByCalendarInsteadOfText() {
        String threshold = "2025-08-30";

        assertTrue(TechRiskSecurityOrgStatHandlerUtils.onOrAfter("2025-08", threshold));
        assertFalse(TechRiskSecurityOrgStatHandlerUtils.onOrAfter("2025-07", threshold));
        assertTrue(TechRiskSecurityOrgStatHandlerUtils.onOrAfter("2025-08-30", threshold));
        assertFalse(TechRiskSecurityOrgStatHandlerUtils.onOrAfter("2025-08-29", threshold));
        assertTrue(TechRiskSecurityOrgStatHandlerUtils.onOrAfter("2025/09/01", threshold));
        assertTrue(TechRiskSecurityOrgStatHandlerUtils.onOrAfter("2025-09-01 10:00:00",
            threshold));
        assertTrue(TechRiskSecurityOrgStatHandlerUtils.onOrAfter("2025-09-01—2025-09-02",
            threshold));
        assertFalse(TechRiskSecurityOrgStatHandlerUtils.onOrAfter("2025-08-29—2025-09-02",
            threshold));
        // 2010402 实际格式：单个短横线连接两个完整日期，按开始日期判断。
        assertTrue(TechRiskSecurityOrgStatHandlerUtils.onOrAfter("2025-09-01-2025-09-02",
            threshold));
        assertFalse(TechRiskSecurityOrgStatHandlerUtils.onOrAfter("2025-08-29-2025-09-02",
            threshold));
        assertFalse(TechRiskSecurityOrgStatHandlerUtils.onOrAfter("无", threshold));
        assertFalse(TechRiskSecurityOrgStatHandlerUtils.onOrAfter("未开展", threshold));
        assertFalse(TechRiskSecurityOrgStatHandlerUtils.onOrAfter("3", threshold));
        assertFalse(TechRiskSecurityOrgStatHandlerUtils.onOrAfter("2025-13", threshold));
        assertFalse(TechRiskSecurityOrgStatHandlerUtils.onOrAfter(null, threshold));
        assertFalse(TechRiskSecurityOrgStatHandlerUtils.onOrAfter("2025-09-01", null));
    }

    /** 风险评估日期缺失时应返回未匹配，而不是抛出异常。 */
    @Test
    void returnsFalseWhenRiskAssessmentDateIsMissing() {
        TechRiskStatMeasure measure = load(new AnnualDataRiskAssessmentOrgStatHandler(
            annualRows(reportMarker("ORG1"))), "1100402_COUNT_ORG");

        assertEquals("SUCCESS", measure.getResultStatus());
        assertEquals(BigDecimal.ZERO, measure.getNumericValue());
    }

    /** 首批年报目录必须包含涉及交易执行模型数量处理器。 */
    @Test
    void providesTradingExecutionModelCountHandler() throws Exception {
        Class<?> handlerType = Class.forName(
            "com.szkingdom.audit.module.techrisk.handler.stat.securityorg.annual."
                + "AnnualTradingExecutionModelCountStatHandler");
        TechRiskStatMetricHandler handler = (TechRiskStatMetricHandler) handlerType
            .getConstructor(TechRiskSecurityOrgDao.class)
            .newInstance(realtimeRows(
                row("ORG1", "1090101", "109000001", "模型A"),
                row("ORG1", "1090108", "109000001", "是"),
                row("ORG1", "1090105", "109000001", "交易执行"),
                row("ORG1", "1090101", "109000002", "模型B"),
                row("ORG1", "1090108", "109000002", "否"),
                row("ORG1", "1090105", "109000002", "风险控制,交易执行")));

        TechRiskStatMeasure measure = load(handler, "1090108_IS_JYZX_SUM");

        assertEquals(new BigDecimal("2"), measure.getNumericValue());
    }

    /** 无最新有效报送不能伪装成零，有报送但无指标明细则返回真实零。 */
    @Test
    void distinguishesNoReportFromReportedZero() {
        TechRiskSecurityOrgDao noReportDao = annualRows();
        TechRiskSecurityOrgDao reportedDao = annualRows(reportMarker("ORG1"));

        TechRiskStatMeasure noReport = load(new AnnualImportantSystemCountStatHandler(noReportDao),
            "1060101_SUM");
        TechRiskStatMeasure zero = load(new AnnualImportantSystemCountStatHandler(reportedDao),
            "1060101_SUM");

        assertEquals("NO_REPORT", noReport.getResultStatus());
        assertNull(noReport.getNumericValue());
        assertEquals("SUCCESS", zero.getResultStatus());
        assertEquals(BigDecimal.ZERO, zero.getNumericValue());
    }

    /** 批次内部分机构没有报送时，不能沿用其他机构的报送状态。 */
    @Test
    void distinguishesNoReportPerInstitution() {
        TechRiskSecurityOrgDao dao = annualRows(
            row("ORG1", "1060101", "P1", "系统A"));
        when(dao.selectLatestAnnualValues(anyList(), anyList())).thenReturn(List.of(
            row("ORG1", "1060101", "P1", "系统A")));

        TechRiskObject reportedObject = object("OBJ1", "ORG1");
        TechRiskObject missingObject = object("OBJ2", "ORG2");
        TechRiskMetric metric = metric("1060101_SUM");
        TechRiskStatMetricLoadContext context = new TechRiskStatMetricLoadContext(
            "annualImportantSystemCountStatHandler", List.of(reportedObject, missingObject),
            List.of(metric), TechRiskTimeRangeVo.latestReport());

        List<TechRiskStatMeasure> measures =
            new AnnualImportantSystemCountStatHandler(dao).batchLoad(context);

        assertEquals("SUCCESS", measures.get(0).getResultStatus());
        assertEquals("NO_REPORT", measures.get(1).getResultStatus());
    }

    /** 非法数值必须形成机构指标失败，不能按零汇总。 */
    @Test
    void reportsInvalidNumericValue() {
        TechRiskStatMeasure measure = load(new AnnualItStaffTotalStatHandler(annualRows(
            row("ORG1", "1020102", null, "十二"))), "1020102_SUM");

        assertEquals("FAILED", measure.getResultStatus());
        assertNull(measure.getNumericValue());
        assertTrue(measure.getErrorMessage().contains("数值格式"));
    }

    /** 校验一个数值处理器并复用统一机构、时间上下文。 */
    private void assertAnnualNumber(TechRiskStatMetricHandler handler, String metricCode,
        String expected) {
        TechRiskStatMeasure measure = load(handler, metricCode);
        assertEquals("SUCCESS", measure.getResultStatus());
        assertEquals(new BigDecimal(expected), measure.getNumericValue());
        assertEquals(TechRiskStatMeasureType.NUMBER, handler.getMeasureType());
    }

    /** 执行单机构单指标统计处理器。 */
    private TechRiskStatMeasure load(TechRiskStatMetricHandler handler, String metricCode) {
        return load(handler, metricCode, TechRiskTimeRangeVo.latestReport());
    }

    /** 执行单机构单指标统计处理器并指定时间策略。 */
    private TechRiskStatMeasure load(TechRiskStatMetricHandler handler, String metricCode,
        TechRiskTimeRangeVo timeRange) {
        TechRiskObject object = object("OBJ1", "ORG1");
        TechRiskMetric metric = metric(metricCode);
        TechRiskStatMetricLoadContext context = new TechRiskStatMetricLoadContext(
            handler.getClass().getSimpleName(), List.of(object), List.of(metric), timeRange);

        List<TechRiskStatMeasure> measures = handler.batchLoad(context);

        assertEquals(1, measures.size());
        assertEquals("OBJ1", measures.get(0).getObjectId());
        assertEquals(metricCode, measures.get(0).getMetricCode());
        return measures.get(0);
    }

    /** 创建固定的一年窗口，避免边界测试随系统日期漂移。 */
    private TechRiskTimeRangeVo oneYearWindow() {
        return new TechRiskTimeRangeVo("2025-08-30 00:00:00", "2026-08-30 00:00:00");
    }

    /** 创建统计批次中的机构对象。 */
    private TechRiskObject object(String objectId, String orgCode) {
        TechRiskObject object = new TechRiskObject();
        object.setId(objectId);
        object.setObjectCode("DISPLAY-" + orgCode);
        object.setSourceId(orgCode);
        return object;
    }

    /** 创建统计模型指标快照。 */
    private TechRiskMetric metric(String metricCode) {
        TechRiskMetric metric = new TechRiskMetric();
        metric.setMetricCode(metricCode);
        return metric;
    }

    /** 创建模拟年报查询的数据访问对象。 */
    private TechRiskSecurityOrgDao annualRows(TechRiskSecurityOrgDao.IndicatorValueRow... rows) {
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        when(dao.selectLatestAnnualValues(anyList(), anyList())).thenReturn(List.of(rows));
        return dao;
    }

    /** 创建模拟实时查询的数据访问对象。 */
    private TechRiskSecurityOrgDao realtimeRows(TechRiskSecurityOrgDao.IndicatorValueRow... rows) {
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        when(dao.selectLatestRealtimeValues(anyList(), anyList())).thenReturn(List.of(rows));
        return dao;
    }

    /** 创建最新有效报送标记行。 */
    private TechRiskSecurityOrgDao.IndicatorValueRow reportMarker(String orgCode) {
        return row(orgCode, null, null, null);
    }

    /** 创建机构指标明细行。 */
    private TechRiskSecurityOrgDao.IndicatorValueRow row(String orgCode, String metricCode,
        String parentId, String value) {
        TechRiskSecurityOrgDao.IndicatorValueRow row = new TechRiskSecurityOrgDao.IndicatorValueRow();
        row.setOrgCode(orgCode);
        row.setReportYear("2025");
        row.setMetricCode(metricCode);
        row.setParentId(parentId);
        row.setIndicatorValue(value);
        return row;
    }
}
