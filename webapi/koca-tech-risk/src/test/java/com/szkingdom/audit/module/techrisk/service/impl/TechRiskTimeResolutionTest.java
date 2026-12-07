/*
 * <p>文件名称: TechRiskTimeResolutionTest.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.handler.time.report.TechRiskAnnualRealtimeTimeStrategyHandler;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunBatch;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeRangeVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeStrategyVo;
import com.szkingdom.audit.module.techrisk.service.TechRiskTimeStrategyService;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** 科技风险固定年份和年报实时动态年份解析测试。 */
class TechRiskTimeResolutionTest {

    /** 固定年份策略仅保留配置的固定值，不产生年报或实时年度。 */
    @Test
    void fixedPointKeepsConfiguredValueOnly() {
        TechRiskTimeStrategyService strategyService = mock(TechRiskTimeStrategyService.class);
        TechRiskTimeStrategyVo strategy = new TechRiskTimeStrategyVo();
        strategy.setStrategyType("FIXED");
        strategy.setFixedMode("POINT");
        strategy.setTimePoint("2025");
        when(strategyService.queryById("TIME-2025")).thenReturn(strategy);

        TechRiskRunBatch batch = new TechRiskRunBatch();
        batch.setTimeStrategyId("TIME-2025");
        TechRiskRunBatchExecutorImpl executor = new TechRiskRunBatchExecutorImpl();
        ReflectionTestUtils.setField(executor, "timeStrategyService", strategyService);

        TechRiskTimeRangeVo result = ReflectionTestUtils.invokeMethod(executor,
            "resolveTimeRange", batch);

        assertEquals("2025", result.getTimePoint());
        assertNull(result.getAnnualReportYear());
        assertNull(result.getRealtimeReportYear());
        assertNull(result.getStartTime());
        assertNull(result.getEndTime());
    }

    /** 年报加实时策略必须以同一执行时刻分别计算上一年和当前年。 */
    @Test
    void annualRealtimeHandlerSeparatesPreviousAndCurrentYear() {
        TechRiskTimeStrategyServiceImpl service = new TechRiskTimeStrategyServiceImpl();
        TechRiskAnnualRealtimeTimeStrategyHandler handler =
            new TechRiskAnnualRealtimeTimeStrategyHandler();
        ReflectionTestUtils.setField(service, "timeStrategyHandlers",
            Map.of("techRiskAnnualRealtimeTimeStrategyHandler", handler));

        TechRiskTimeRangeVo result = service.calculate(
            "techRiskAnnualRealtimeTimeStrategyHandler",
            LocalDateTime.of(2026, 8, 20, 10, 30));

        assertEquals("2025", result.getAnnualReportYear());
        assertEquals("2026", result.getRealtimeReportYear());
        assertNull(result.getStartTime());
        assertNull(result.getEndTime());
    }

    /** 时间策略服务只负责分发，年报实时策略的计算必须由 Handler 自身完成。 */
    @Test
    void serviceDelegatesAnnualRealtimeCalculationToHandler() {
        TechRiskTimeStrategyServiceImpl service = new TechRiskTimeStrategyServiceImpl();
        TechRiskAnnualRealtimeTimeStrategyHandler handler =
            new TechRiskAnnualRealtimeTimeStrategyHandler() {
                /** {@inheritDoc} */
                @Override
                public TechRiskTimeRangeVo calculate(LocalDateTime executionTime) {
                    return TechRiskTimeRangeVo.reportYears("HANDLER-ANNUAL", "HANDLER-REALTIME");
                }

                /** 年度拆分方法不应由时间策略服务直接调用。 */
                @Override
                public String resolveAnnualReportYear(LocalDateTime executionTime) {
                    throw new AssertionError("Service must delegate to calculate");
                }

                /** 年度拆分方法不应由时间策略服务直接调用。 */
                @Override
                public String resolveRealtimeReportYear(LocalDateTime executionTime) {
                    throw new AssertionError("Service must delegate to calculate");
                }
            };
        ReflectionTestUtils.setField(service, "timeStrategyHandlers",
            Map.of("techRiskAnnualRealtimeTimeStrategyHandler", handler));

        TechRiskTimeRangeVo result = service.calculate(
            "techRiskAnnualRealtimeTimeStrategyHandler",
            LocalDateTime.of(2026, 8, 20, 10, 30));

        assertEquals("HANDLER-ANNUAL", result.getAnnualReportYear());
        assertEquals("HANDLER-REALTIME", result.getRealtimeReportYear());
    }
}
