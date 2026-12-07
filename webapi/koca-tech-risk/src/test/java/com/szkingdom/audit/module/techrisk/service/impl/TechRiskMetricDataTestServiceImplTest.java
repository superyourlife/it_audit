/*
 * <p>文件名称: TechRiskMetricDataTestServiceImplTest.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.dao.TechRiskMetricDao;
import com.szkingdom.audit.module.techrisk.dao.TechRiskDomainDao;
import com.szkingdom.audit.module.techrisk.handler.metric.TechRiskMetricHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMetricHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMeasure;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMeasureType;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMetricLoadContext;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskMetricDataTestVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskMetricBatchDataTestVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskMetricDataTestItemVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricBatchDataTestResultVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricDataTestResultVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricValueVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricLoadContext;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskObjectVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeStrategyVo;
import com.szkingdom.audit.module.techrisk.service.TechRiskObjectService;
import com.szkingdom.audit.module.techrisk.service.TechRiskTimeStrategyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import org.mockito.ArgumentCaptor;

/** 指标真实对象和时间策略数据测试服务测试。 */
class TechRiskMetricDataTestServiceImplTest {

    private TechRiskMetricDao metricDao;
    private TechRiskDomainDao domainDao;
    private TechRiskMetricHandler handler;
    private TechRiskStatMetricHandler statHandler;
    private TechRiskObjectService objectService;
    private TechRiskTimeStrategyService timeStrategyService;
    private TechRiskMetricDataTestServiceImpl service;

    /** 组装隔离数据库、对象、策略和取数处理器的真实服务。 */
    @BeforeEach
    void setUp() {
        metricDao = mock(TechRiskMetricDao.class);
        domainDao = mock(TechRiskDomainDao.class);
        handler = mock(TechRiskMetricHandler.class);
        statHandler = mock(TechRiskStatMetricHandler.class);
        objectService = mock(TechRiskObjectService.class);
        timeStrategyService = mock(TechRiskTimeStrategyService.class);
        service = new TechRiskMetricDataTestServiceImpl() {
            @Override
            protected String currentUserNo() {
                return "U1";
            }
        };
        ReflectionTestUtils.setField(service, "metricDao", metricDao);
        ReflectionTestUtils.setField(service, "domainDao", domainDao);
        ReflectionTestUtils.setField(service, "objectService", objectService);
        ReflectionTestUtils.setField(service, "timeStrategyService", timeStrategyService);
        ReflectionTestUtils.setField(service, "metricHandlers", Map.of("handlerA", handler));
        ReflectionTestUtils.setField(service, "statMetricHandlers", Map.of("statHandlerA", statHandler));
        when(statHandler.getMeasureType()).thenReturn(TechRiskStatMeasureType.NUMBER);
        when(domainDao.selectById("D1"))
            .thenReturn(mock(com.szkingdom.audit.module.techrisk.pojo.TechRiskDomain.class));

        TechRiskObjectVo object = new TechRiskObjectVo();
        object.setId("O1");
        object.setDomainId("D1");
        object.setState("1");
        when(objectService.queryById("O1")).thenReturn(object);
        TechRiskTimeStrategyVo strategy = new TechRiskTimeStrategyVo();
        strategy.setId("T1");
        strategy.setDomainId("D1");
        strategy.setState("1");
        strategy.setStrategyType("FIXED");
        strategy.setFixedMode("POINT");
        strategy.setTimePoint("2025");
        when(timeStrategyService.queryById("T1")).thenReturn(strategy);
    }

    /** 固定指标只有取得非空且类型正确的真实值后才进入正常状态。 */
    @Test
    void fixedMetricBecomesNormalOnlyForNonBlankTypedValue() {
        // 同值更新返回零时仍须查询确认存在，并继续完成数据测试。
        when(domainDao.lockById("D1")).thenReturn(0);
        TechRiskMetric metric = fixed("M1", "BASE", "NORMAL");
        metric.setVerifyStatus("PENDING");
        when(metricDao.selectById("M1")).thenReturn(metric);
        when(metricDao.selectActiveByDomain("D1")).thenReturn(List.of(metric));
        when(handler.batchLoad(any())).thenReturn(List.of(value("BASE", "NUMBER", "12.50")));
        when(metricDao.updateVerifyStatus(metric)).thenReturn(1);

        TechRiskMetricDataTestResultVo result = service.testData(request("M1", 3));

        assertEquals("12.50", result.getRawValue());
        assertEquals("NORMAL", result.getVerifyStatus());
        assertTrue(metric.isVerified());
        verify(metricDao).updateVerifyStatus(metric);
        org.mockito.InOrder lockOrder = inOrder(domainDao);
        lockOrder.verify(domainDao).lockById("D1");
        lockOrder.verify(domainDao).selectById("D1");
    }

    /** 领域缺失时单笔测试必须在取得真实数据或修改验证状态前终止。 */
    @Test
    void rejectsMissingDomainBeforeSingleTestWrites() {
        // 第一步：指标存在，但所属领域已被删除。
        when(metricDao.selectById("M1")).thenReturn(fixed("M1", "BASE", "PENDING"));
        when(domainDao.selectById("D1")).thenReturn(null);
        // 第二步：保留原业务错误，禁止继续取数及写入。
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> service.testData(request("M1", 3)));
        assertEquals("所属领域不存在", error.getMessage());
        verify(domainDao).lockById("D1");
        verifyNoInteractions(handler, objectService, timeStrategyService);
        verify(metricDao, never()).updateVerifyStatus(any());
    }

    /** 领域缺失时批量测试也必须在指标查询与验证状态写入前终止。 */
    @Test
    void rejectsMissingDomainBeforeBatchTestWrites() {
        // 第一步：构造已删除领域的批量测试请求。
        TechRiskMetricBatchDataTestVo input = new TechRiskMetricBatchDataTestVo();
        input.setDomainId("D1");
        when(domainDao.selectById("D1")).thenReturn(null);
        // 第二步：批量入口同样先加锁后确认存在，不进入指标取数流程。
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> service.testDataBatch(input));
        assertEquals("所属领域不存在", error.getMessage());
        org.mockito.InOrder lockOrder = inOrder(domainDao);
        lockOrder.verify(domainDao).lockById("D1");
        lockOrder.verify(domainDao).selectById("D1");
        verifyNoInteractions(metricDao, handler, objectService, timeStrategyService);
    }

    /** 参与统计的固定指标必须使用统计处理器，并成功后进入正常状态。 */
    @Test
    void statisticalMetricUsesStatHandlerAndBecomesNormal() {
        TechRiskMetric metric = fixed("M1", "STAT_BASE", "PENDING");
        metric.setMetricUsage(2);
        metric.setHandlerCode(null);
        metric.setStatHandlerCode("statHandlerA");
        when(metricDao.selectById("M1")).thenReturn(metric);
        when(metricDao.selectActiveByDomain("D1")).thenReturn(List.of(metric));
        when(statHandler.batchLoad(any())).thenReturn(List.of(statMeasure("STAT_BASE", "12")));
        when(metricDao.updateVerifyStatus(metric)).thenReturn(1);

        TechRiskMetricDataTestResultVo result = service.testData(request("M1", 3));

        assertEquals("12", result.getRawValue());
        assertEquals("NORMAL", result.getVerifyStatus());
        verify(statHandler).batchLoad(any(TechRiskStatMetricLoadContext.class));
        verifyNoInteractions(handler);
        verify(metricDao).updateVerifyStatus(metric);
    }

    /** 引用评分指标时必须调用其最新固定取值配置，并映射为统计指标编码。 */
    @Test
    void referencedStatMetricUsesLatestScoringHandlerAndRemapsCode() {
        TechRiskMetric target = fixed("M1", "STAT_TOTAL", "PENDING");
        target.setMetricUsage(2);
        target.setHandlerCode(null);
        target.setStatHandlerCode(null);
        target.setStatSourceType("SCORING_METRIC_REFERENCE");
        target.setReferencedScoringMetricId("M2");
        TechRiskMetric referenced = fixed("M2", "SCORE_TOTAL", "NORMAL");
        referenced.setMetricUsage(1);
        when(metricDao.selectById("M1")).thenReturn(target);
        when(metricDao.selectActiveByDomain("D1")).thenReturn(List.of(target, referenced));
        when(handler.batchLoad(any())).thenReturn(List.of(value("SCORE_TOTAL", "NUMBER", "12.50")));
        when(metricDao.updateVerifyStatus(target)).thenReturn(1);

        TechRiskMetricDataTestResultVo result = service.testData(request("M1", 3));

        assertEquals("12.50", result.getRawValue());
        assertEquals("NORMAL", result.getVerifyStatus());
        assertEquals("STAT", result.getPurposeResults().get(0).getPurpose());
        assertEquals("handlerA", result.getPurposeResults().get(0).getHandlerCode());
        assertEquals("12.50", result.getPurposeResults().get(0).getRawValue());
        ArgumentCaptor<TechRiskMetricLoadContext> context =
            ArgumentCaptor.forClass(TechRiskMetricLoadContext.class);
        verify(handler).batchLoad(context.capture());
        assertEquals(List.of("SCORE_TOTAL"), context.getValue().getMetrics().stream()
            .map(TechRiskMetric::getMetricCode).toList());
        verifyNoInteractions(statHandler);
        verify(metricDao).updateVerifyStatus(target);
    }

    /** 统计处理器返回非法值时不能将统计指标标记为正常。 */
    @Test
    void statisticalMetricRemainsPendingWhenStatValueIsInvalid() {
        TechRiskMetric metric = fixed("M1", "STAT_BASE", "PENDING");
        metric.setMetricUsage(2);
        metric.setHandlerCode(null);
        metric.setStatHandlerCode("statHandlerA");
        when(metricDao.selectById("M1")).thenReturn(metric);
        when(metricDao.selectActiveByDomain("D1")).thenReturn(List.of(metric));
        when(statHandler.batchLoad(any())).thenReturn(List.of(statMeasure("STAT_BASE", "abc")));

        assertThrows(IllegalArgumentException.class, () -> service.testData(request("M1", 3)));

        verify(statHandler).batchLoad(any(TechRiskStatMetricLoadContext.class));
        verifyNoInteractions(handler);
        verify(metricDao, never()).updateVerifyStatus(any());
    }

    /** 组合用途指标不能执行数据获取测试。 */
    @Test
    void combinedMetricUsageIsRejected() {
        TechRiskMetric metric = fixed("M1", "BOTH_BASE", "PENDING");
        metric.setMetricUsage(3);
        metric.setStatHandlerCode("statHandlerA");
        when(metricDao.selectByIds(List.of("M1"))).thenReturn(List.of(metric));
        TechRiskMetricBatchDataTestVo request = batchRequest("M1", 3);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> service.testDataBatch(request));

        assertEquals("指标用途只能是评分或统计", error.getMessage());
        verifyNoInteractions(handler, statHandler);
    }


    /** 空白真实值不能把指标标记为正常。 */
    @Test
    void fixedMetricRejectsBlankValueWithoutWritingStatus() {
        TechRiskMetric metric = fixed("M1", "BASE", "PENDING");
        when(metricDao.selectById("M1")).thenReturn(metric);
        when(metricDao.selectActiveByDomain("D1")).thenReturn(List.of(metric));
        when(handler.batchLoad(any())).thenReturn(List.of(value("BASE", "NUMBER", "   ")));

        assertThrows(IllegalArgumentException.class, () -> service.testData(request("M1", 3)));

        verify(metricDao, never()).updateVerifyStatus(any());
    }

    /** 处理器声明的返回类型与指标定义不一致时不能通过验证。 */
    @Test
    void fixedMetricRejectsReturnedTypeMismatch() {
        TechRiskMetric metric = fixed("M1", "BASE", "PENDING");
        when(metricDao.selectById("M1")).thenReturn(metric);
        when(metricDao.selectActiveByDomain("D1")).thenReturn(List.of(metric));
        when(handler.batchLoad(any())).thenReturn(List.of(value("BASE", "STRING", "12.50")));

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> service.testData(request("M1", 3)));

        assertTrue(error.getMessage().contains("返回类型"));
        verify(metricDao, never()).updateVerifyStatus(any());
    }

    /** 跨领域对象必须在调用真实取数处理器前被拒绝。 */
    @Test
    void rejectsObjectFromAnotherDomainBeforeCallingHandler() {
        TechRiskMetric metric = fixed("M1", "BASE", "PENDING");
        when(metricDao.selectById("M1")).thenReturn(metric);
        TechRiskObjectVo object = new TechRiskObjectVo();
        object.setId("O1");
        object.setDomainId("D2");
        object.setState("1");
        when(objectService.queryById("O1")).thenReturn(object);

        assertThrows(IllegalArgumentException.class, () -> service.testData(request("M1", 3)));

        verifyNoInteractions(handler);
        verify(metricDao, never()).updateVerifyStatus(any());
    }

    /** 乐观锁冲突时即便已取得合法值也不能报告验证成功。 */
    @Test
    void rejectsRevisionConflictAfterValidRealValue() {
        TechRiskMetric metric = fixed("M1", "BASE", "PENDING");
        when(metricDao.selectById("M1")).thenReturn(metric);
        when(metricDao.selectActiveByDomain("D1")).thenReturn(List.of(metric));
        when(handler.batchLoad(any())).thenReturn(List.of(value("BASE", "NUMBER", "12.50")));
        when(metricDao.updateVerifyStatus(metric)).thenReturn(0);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> service.testData(request("M1", 3)));

        assertTrue(error.getMessage().contains("其他用户修改"));
    }

    /** 运算指标必须使用真实叶子值并按依赖顺序重新计算。 */
    @Test
    void formulaMetricLoadsRealLeafValuesAndEvaluatesTopologically() {
        TechRiskMetric a = fixed("A_ID", "A", "NORMAL");
        TechRiskMetric b = formula("B_ID", "B", "A + 1", "NORMAL");
        TechRiskMetric c = formula("C_ID", "C", "B * 2", "PENDING");
        when(metricDao.selectById("C_ID")).thenReturn(c);
        when(metricDao.selectActiveByDomain("D1")).thenReturn(List.of(a, b, c));
        when(handler.batchLoad(any())).thenReturn(List.of(value("A", "NUMBER", "4")));
        when(metricDao.updateVerifyStatus(c)).thenReturn(1);

        TechRiskMetricDataTestResultVo result = service.testData(request("C_ID", 7));

        assertEquals("10", result.getRawValue());
        assertEquals("NORMAL", result.getVerifyStatus());
        verify(handler).batchLoad(any());
    }

    /** 运算指标数据测试必须按领域候选指标识别纯数字代码。 */
    @Test
    void formulaMetricUsesNumericMetricCodeCandidates() {
        TechRiskMetric numerator = fixed("N_ID", "1020202", "NORMAL");
        TechRiskMetric denominator = fixed("D_ID", "1020201", "NORMAL");
        TechRiskMetric formula = formula("C_ID", "200", "1020202 / 1020201", "PENDING");
        when(metricDao.selectById("C_ID")).thenReturn(formula);
        when(metricDao.selectActiveByDomain("D1"))
            .thenReturn(List.of(numerator, denominator, formula));
        when(handler.batchLoad(any())).thenReturn(List.of(
            value("1020202", "NUMBER", "20"), value("1020201", "NUMBER", "4")));
        when(metricDao.updateVerifyStatus(formula)).thenReturn(1);

        TechRiskMetricDataTestResultVo result = service.testData(request("C_ID", 7));

        assertEquals("5", result.getRawValue());
    }

    /** 统计运算指标必须先加载统计固定依赖，再按公式计算最终值。 */
    @Test
    void statisticalFormulaMetricLoadsStatDependenciesAndEvaluatesFormula() {
        TechRiskMetric numerator = fixed("N_ID", "1060302_SUM", "NORMAL");
        numerator.setMetricUsage(2);
        numerator.setHandlerCode(null);
        numerator.setStatHandlerCode("statHandlerA");
        TechRiskMetric denominator = fixed("D_ID", "1060101_SUM", "NORMAL");
        denominator.setMetricUsage(2);
        denominator.setHandlerCode(null);
        denominator.setStatHandlerCode("statHandlerA");
        TechRiskMetric formula = formula("C_ID", "RATE", "1060302_SUM*100/1060101_SUM", "PENDING");
        formula.setMetricUsage(2);
        when(metricDao.selectById("C_ID")).thenReturn(formula);
        when(metricDao.selectActiveByDomain("D1"))
            .thenReturn(List.of(numerator, denominator, formula));
        when(statHandler.batchLoad(any())).thenReturn(List.of(
            statMeasure("1060302_SUM", "20"), statMeasure("1060101_SUM", "4")));
        when(metricDao.updateVerifyStatus(formula)).thenReturn(1);

        TechRiskMetricDataTestResultVo result = service.testData(request("C_ID", 7));

        assertEquals("500", result.getRawValue());
        ArgumentCaptor<TechRiskStatMetricLoadContext> context =
            ArgumentCaptor.forClass(TechRiskStatMetricLoadContext.class);
        verify(statHandler).batchLoad(context.capture());
        assertEquals(List.of("1060302_SUM", "1060101_SUM"), context.getValue().getMetrics()
            .stream().map(TechRiskMetric::getMetricCode).toList());
    }

    /** 批量统计运算指标也必须只把统计固定依赖交给统计处理器。 */
    @Test
    void batchTestCalculatesStatisticalFormulaFromStatDependencies() {
        TechRiskMetric numerator = fixed("N_ID", "1060302_SUM", "NORMAL");
        numerator.setMetricUsage(2);
        numerator.setHandlerCode(null);
        numerator.setStatHandlerCode("statHandlerA");
        TechRiskMetric denominator = fixed("D_ID", "1060101_SUM", "NORMAL");
        denominator.setMetricUsage(2);
        denominator.setHandlerCode(null);
        denominator.setStatHandlerCode("statHandlerA");
        TechRiskMetric formula = formula("C_ID", "RATE", "1060302_SUM*100/1060101_SUM", "PENDING");
        formula.setMetricUsage(2);
        when(metricDao.selectByIds(List.of("C_ID"))).thenReturn(List.of(formula));
        when(metricDao.selectActiveByDomain("D1"))
            .thenReturn(List.of(numerator, denominator, formula));
        when(statHandler.batchLoad(any())).thenReturn(List.of(
            statMeasure("1060302_SUM", "20"), statMeasure("1060101_SUM", "4")));
        when(metricDao.markNormalBatch(any())).thenReturn(1);

        TechRiskMetricBatchDataTestResultVo result = service.testDataBatch(
            batchRequest("C_ID", 7));

        assertTrue(result.getResults().get(0).isSuccess());
        assertEquals("500", result.getResults().get(0).getRawValue());
        verify(statHandler).batchLoad(any(TechRiskStatMetricLoadContext.class));
        verifyNoInteractions(handler);
    }

    /** 任一依赖指标待验证时必须在真实取数前拒绝运算指标测试。 */
    @Test
    void formulaMetricRejectsPendingDependencyBeforeCallingHandler() {
        TechRiskMetric a = fixed("A_ID", "A", "PENDING");
        TechRiskMetric c = formula("C_ID", "C", "A + 1", "PENDING");
        when(metricDao.selectById("C_ID")).thenReturn(c);
        when(metricDao.selectActiveByDomain("D1")).thenReturn(List.of(a, c));

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> service.testData(request("C_ID", 7)));

        assertTrue(error.getMessage().contains("A"));
        verifyNoInteractions(handler);
    }

    /** 同一处理器的多个目标必须一次取数，并按客户选择顺序返回结果。 */
    @Test
    void batchTestLoadsSameHandlerOnceAndKeepsRequestOrder() {
        TechRiskMetric first = fixed("M1", "A", "PENDING");
        TechRiskMetric second = fixed("M2", "B", "PENDING");
        when(metricDao.selectByIds(List.of("M2", "M1"))).thenReturn(List.of(first, second));
        when(metricDao.selectActiveByDomain("D1")).thenReturn(List.of(first, second));
        when(handler.batchLoad(any())).thenReturn(List.of(
            value("A", "NUMBER", "10"), value("B", "NUMBER", "20")));
        when(metricDao.markNormalBatch(any())).thenReturn(2);

        TechRiskMetricBatchDataTestVo request = new TechRiskMetricBatchDataTestVo();
        request.setObjectId("O1");
        request.setDomainId("D1");
        request.setTimeStrategyId("T1");
        request.setMetrics(List.of(item("M2", 3), item("M1", 3)));

        TechRiskMetricBatchDataTestResultVo result = service.testDataBatch(request);

        assertEquals(List.of("M2", "M1"), result.getResults().stream()
            .map(item -> item.getMetricId()).toList());
        assertEquals(List.of("20", "10"), result.getResults().stream()
            .map(item -> item.getRawValue()).toList());
        ArgumentCaptor<TechRiskMetricLoadContext> context =
            ArgumentCaptor.forClass(TechRiskMetricLoadContext.class);
        verify(handler).batchLoad(context.capture());
        assertEquals(2, context.getValue().getMetrics().size());
        verify(metricDao).markNormalBatch(any());
    }

    /** 批量测试部分缺值时只将取得合法值的指标改为正常。 */
    @Test
    void batchTestKeepsFailedItemPendingAndPersistsSuccessfulItem() {
        TechRiskMetric first = fixed("M1", "A", "PENDING");
        TechRiskMetric second = fixed("M2", "B", "PENDING");
        when(metricDao.selectByIds(List.of("M1", "M2"))).thenReturn(List.of(first, second));
        when(metricDao.selectActiveByDomain("D1")).thenReturn(List.of(first, second));
        when(handler.batchLoad(any())).thenReturn(List.of(value("A", "NUMBER", "10")));
        when(metricDao.markNormalBatch(any())).thenReturn(1);
        TechRiskMetricBatchDataTestVo request = new TechRiskMetricBatchDataTestVo();
        request.setObjectId("O1");
        request.setDomainId("D1");
        request.setTimeStrategyId("T1");
        request.setMetrics(List.of(item("M1", 3), item("M2", 3)));

        TechRiskMetricBatchDataTestResultVo result = service.testDataBatch(request);

        assertTrue(result.getResults().get(0).isSuccess());
        assertEquals("NORMAL", result.getResults().get(0).getVerifyStatus());
        assertTrue(!result.getResults().get(1).isSuccess());
        assertEquals("PENDING", result.getResults().get(1).getVerifyStatus());
        assertTrue(result.getResults().get(1).getErrorMessage().contains("未取得"));
        verify(metricDao).markNormalBatch(List.of(first));
        verify(objectService).queryById("O1");
        verify(timeStrategyService).queryById("T1");
    }

    /** 正常指标重测失败时不能绕过模型影响确认协议直接降为待验证。 */
    @Test
    void batchTestKeepsNormalStatusWhenRetestFails() {
        TechRiskMetric metric = fixed("M1", "A", "NORMAL");
        when(metricDao.selectByIds(List.of("M1"))).thenReturn(List.of(metric));
        when(metricDao.selectActiveByDomain("D1")).thenReturn(List.of(metric));
        when(handler.batchLoad(any())).thenReturn(List.of());
        TechRiskMetricBatchDataTestVo request = new TechRiskMetricBatchDataTestVo();
        request.setDomainId("D1");
        request.setObjectId("O1");
        request.setTimeStrategyId("T1");
        request.setMetrics(List.of(item("M1", 3)));

        TechRiskMetricBatchDataTestResultVo result = service.testDataBatch(request);

        assertTrue(!result.getResults().get(0).isSuccess());
        assertEquals("NORMAL", result.getResults().get(0).getVerifyStatus());
        assertEquals(3, result.getResults().get(0).getRevision());
        verify(metricDao, never()).updateVerifyStatuses(any());
        verify(metricDao, never()).markNormalBatch(any());
    }

    /** 类型校验失败时仍应把处理器实际返回值交给页面展示。 */
    @Test
    void batchTestReturnsRawValueWhenNumberValidationFails() {
        TechRiskMetric metric = fixed("M1", "A", "PENDING");
        when(metricDao.selectByIds(List.of("M1"))).thenReturn(List.of(metric));
        when(metricDao.selectActiveByDomain("D1")).thenReturn(List.of(metric));
        when(handler.batchLoad(any())).thenReturn(List.of(value("A", "NUMBER", "abc")));
        TechRiskMetricBatchDataTestVo request = new TechRiskMetricBatchDataTestVo();
        request.setDomainId("D1");
        request.setObjectId("O1");
        request.setTimeStrategyId("T1");
        request.setMetrics(List.of(item("M1", 3)));

        TechRiskMetricBatchDataTestResultVo result = service.testDataBatch(request);

        assertTrue(!result.getResults().get(0).isSuccess());
        assertEquals("abc", result.getResults().get(0).getRawValue());
        assertTrue(result.getResults().get(0).getErrorMessage().contains("不是有效数值"));
    }

    /** 单项版本冲突不能回滚同批其他通过指标。 */
    @Test
    void batchTestReturnsRevisionConflictPerItemWithoutRollingBackOthers() {
        TechRiskMetric current = fixed("M1", "A", "PENDING");
        current.setRevision(4);
        TechRiskMetric valid = fixed("M2", "B", "PENDING");
        when(metricDao.selectByIds(List.of("M1", "M2"))).thenReturn(List.of(current, valid));
        when(metricDao.selectActiveByDomain("D1")).thenReturn(List.of(current, valid));
        when(handler.batchLoad(any())).thenReturn(List.of(value("B", "NUMBER", "20")));
        when(metricDao.markNormalBatch(any())).thenReturn(1);
        TechRiskMetricBatchDataTestVo request = new TechRiskMetricBatchDataTestVo();
        request.setDomainId("D1");
        request.setObjectId("O1");
        request.setTimeStrategyId("T1");
        request.setMetrics(List.of(item("M1", 3), item("M2", 3)));

        TechRiskMetricBatchDataTestResultVo result = service.testDataBatch(request);

        assertTrue(!result.getResults().get(0).isSuccess());
        assertTrue(result.getResults().get(0).getErrorMessage().contains("其他用户修改"));
        assertEquals(4, result.getResults().get(0).getRevision());
        assertTrue(result.getResults().get(1).isSuccess());
        verify(metricDao).markNormalBatch(List.of(valid));
    }

    /** 创建批量测试中的单个指标入参。 */
    private TechRiskMetricDataTestItemVo item(String metricId, int revision) {
        TechRiskMetricDataTestItemVo item = new TechRiskMetricDataTestItemVo();
        item.setMetricId(metricId);
        item.setRevision(revision);
        return item;
    }

    private TechRiskMetricDataTestVo request(String metricId, int revision) {
        TechRiskMetricDataTestVo input = new TechRiskMetricDataTestVo();
        input.setMetricId(metricId);
        input.setObjectId("O1");
        input.setTimeStrategyId("T1");
        input.setRevision(revision);
        return input;
    }

    private TechRiskMetricBatchDataTestVo batchRequest(String metricId, int revision) {
        TechRiskMetricBatchDataTestVo input = new TechRiskMetricBatchDataTestVo();
        input.setDomainId("D1");
        input.setObjectId("O1");
        input.setTimeStrategyId("T1");
        input.setMetrics(List.of(item(metricId, revision)));
        return input;
    }

    private TechRiskMetric fixed(String id, String code, String verifyStatus) {
        TechRiskMetric metric = metric(id, code, verifyStatus);
        metric.setSourceType("FIXED");
        metric.setHandlerCode("handlerA");
        return metric;
    }

    private TechRiskMetric formula(String id, String code, String formula,
        String verifyStatus) {
        TechRiskMetric metric = metric(id, code, verifyStatus);
        metric.setSourceType("FORMULA");
        metric.setFormulaContent(formula);
        return metric;
    }

    private TechRiskMetric metric(String id, String code, String verifyStatus) {
        TechRiskMetric metric = new TechRiskMetric();
        metric.setId(id);
        metric.setDomainId("D1");
        metric.setMetricCode(code);
        metric.setMetricName(code);
        metric.setDataType("NUMBER");
        metric.setState("1");
        metric.setVerifyStatus(verifyStatus);
        metric.setRevision(id.startsWith("C") ? 7 : 3);
        return metric;
    }

    private TechRiskMetricValueVo value(String code, String dataType, String rawValue) {
        TechRiskMetricValueVo value = new TechRiskMetricValueVo();
        value.setObjectId("O1");
        value.setMetricCode(code);
        value.setDataType(dataType);
        value.setRawValue(rawValue);
        return value;
    }

    private TechRiskStatMeasure statMeasure(String code, String rawValue) {
        TechRiskStatMeasure measure = new TechRiskStatMeasure();
        measure.setObjectId("O1");
        measure.setMetricCode(code);
        measure.setRawValue(rawValue);
        measure.setNumericValue("abc".equals(rawValue) ? null : new java.math.BigDecimal(rawValue));
        measure.setResultStatus("SUCCESS");
        return measure;
    }
}
