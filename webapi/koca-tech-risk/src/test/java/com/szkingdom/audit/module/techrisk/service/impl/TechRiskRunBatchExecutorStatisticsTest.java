package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.dao.TechRiskRunDao;
import com.szkingdom.audit.module.techrisk.handler.summary.common.TechRiskAllSummaryStrategyHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMeasure;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMeasureType;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMetricHandler;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetricAcquisition;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskModelMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskModelVersion;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObject;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunBatch;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunObject;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunStat;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunStatResult;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskScoringResult;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskStatisticsCalculation;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskSummaryStrategy;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeStrategyVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeRangeVo;
import com.szkingdom.audit.module.techrisk.service.TechRiskMetricAcquisitionService;
import com.szkingdom.audit.module.techrisk.service.TechRiskModelVersionService;
import com.szkingdom.audit.module.techrisk.service.TechRiskScoringEngine;
import com.szkingdom.audit.module.techrisk.service.TechRiskStatisticsEngine;
import com.szkingdom.audit.module.techrisk.service.TechRiskTimeStrategyService;
import com.szkingdom.koca.idgenerator.IdGenerator;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.inOrder;
import static org.junit.jupiter.api.Assertions.assertEquals;

class TechRiskRunBatchExecutorStatisticsTest {

    @Test
    void runsPureStatisticsVersionWithoutCallingScoringEngine() {
        TechRiskRunDao runDao = mock(TechRiskRunDao.class);
        TechRiskModelVersionService versionService = mock(TechRiskModelVersionService.class);
        TechRiskTimeStrategyService timeService = mock(TechRiskTimeStrategyService.class);
        TechRiskScoringEngine scoringEngine = mock(TechRiskScoringEngine.class);
        TechRiskStatisticsEngine statisticsEngine = mock(TechRiskStatisticsEngine.class);
        TechRiskStatMetricHandler handler = mock(TechRiskStatMetricHandler.class);
        when(handler.getMeasureType()).thenReturn(TechRiskStatMeasureType.NUMBER);
        IdGenerator idGenerator = mock(IdGenerator.class);
        TransactionTemplate transactionTemplate = mock(TransactionTemplate.class);
        TechRiskRunBatchExecutorImpl executor = new TechRiskRunBatchExecutorImpl();
        ReflectionTestUtils.setField(executor, "runDao", runDao);
        ReflectionTestUtils.setField(executor, "modelVersionService", versionService);
        ReflectionTestUtils.setField(executor, "timeStrategyService", timeService);
        ReflectionTestUtils.setField(executor, "scoringEngine", scoringEngine);
        ReflectionTestUtils.setField(executor, "statisticsEngine", statisticsEngine);
        ReflectionTestUtils.setField(executor, "statMetricHandlers", Map.of("staffHandler", handler));
        ReflectionTestUtils.setField(executor, "idGenerator", idGenerator);
        ReflectionTestUtils.setField(executor, "transactionTemplate", transactionTemplate);

        TechRiskRunBatch batch = batch();
        TechRiskRunObject runObject = object();
        TechRiskModelMetric statMetric = statMetric();
        statMetric.setStatHandlerCode("staffHandler");
        TechRiskMetric source = new TechRiskMetric();
        source.setId("M1"); source.setMetricCode("STAFF_SUM"); source.setStatHandlerCode("changedMasterHandler");
        TechRiskStatMeasure measure = new TechRiskStatMeasure();
        measure.setObjectId("O1"); measure.setMetricCode("STAFF_SUM");
        measure.setNumericValue(new BigDecimal("10")); measure.setResultStatus("SUCCESS");
        TechRiskStatisticsCalculation calculation = calculation();

        when(runDao.selectBatchForExecution("B1")).thenReturn(batch);
        when(runDao.startBatch(batch)).thenReturn(1);
        when(runDao.selectPendingObjects("T1", "B1")).thenReturn(List.of(runObject));
        when(runDao.selectExecutionMetrics("T1", "V1")).thenReturn(List.of(statMetric));
        when(runDao.selectExecutionMetricSources("T1", "V1")).thenReturn(List.of(source));
        when(runDao.selectBatch("T1", "B1")).thenReturn(batch);
        TechRiskModelVersion version = new TechRiskModelVersion(); version.setId("V1"); version.setModelId("MODEL1");
        when(versionService.queryExecutionVersion("T1", "V1")).thenReturn(version);
        prepareSummaryStrategy(executor, runDao, idGenerator, version);
        TechRiskTimeStrategyVo strategy = new TechRiskTimeStrategyVo();
        strategy.setStrategyType("FIXED"); strategy.setFixedMode("POINT"); strategy.setTimePoint("2025");
        when(timeService.queryById("TS1")).thenReturn(strategy);
        when(handler.batchLoad(any())).thenReturn(List.of(measure));
        when(statisticsEngine.calculateWithSummaryStrategies(any(), any(), anyList(), anyList(),
            anyList(), anyList(), anyList(), anyList(), anyList())).thenReturn(calculation);
        when(idGenerator.getIdList("TECH_RISK_RUN_STAT", 1)).thenReturn(List.of("S1"));
        when(idGenerator.getIdList("TECH_RISK_STAT_RESULT", 1)).thenReturn(List.of("R1"));
        doAnswer(invocation -> {
            Consumer<?> callback = invocation.getArgument(0); ((Consumer<Object>) callback).accept(null); return null;
        }).when(transactionTemplate).executeWithoutResult(any());

        executor.executeAsync("B1");

        verify(scoringEngine, never()).score(any(), anyList(), any(TechRiskTimeRangeVo.class));
        verify(runDao).insertRunStats(anyList());
        verify(runDao).insertRunStatResults(anyList());
        verify(runDao, never()).deleteRunStatResults("T1", "B1");
        verify(runDao, never()).deleteRunStats("T1", "B1");
        org.mockito.InOrder persistence = inOrder(runDao);
        persistence.verify(runDao).insertRunStats(anyList());
        persistence.verify(runDao).insertRunStatResults(anyList());
        verify(runDao, times(2)).updateBatchStatisticsStatus(batch);
        verify(runDao).updateRunObjects(anyList());
    }

    @Test
    void pureStatisticsFailureFinishesBatchAndObjectAsFailed() {
        ExecutionFixture fixture = failedPureStatisticsFixture();

        fixture.executor.executeAsync("B1");

        assertEquals("FAILED", fixture.batch.getBatchStatus());
        assertEquals("FAILED", fixture.object.getResultStatus());
        verify(fixture.scoringEngine, never()).score(any(), anyList(), any(TechRiskTimeRangeVo.class));
        verify(fixture.runDao).finishBatch(fixture.batch);
    }

    @Test
    void runtimeRejectsAggregationIncompatibleWithSnapshotHandler() {
        TechRiskRunBatchExecutorImpl executor = new TechRiskRunBatchExecutorImpl();
        TechRiskStatMetricHandler handler = mock(TechRiskStatMetricHandler.class);
        when(handler.getMeasureType()).thenReturn(TechRiskStatMeasureType.NUMBER);
        ReflectionTestUtils.setField(executor, "statMetricHandlers", Map.of("numberHandler", handler));
        TechRiskModelMetric metric = statMetric(); metric.setStatAggType("MATCH_COUNT");
        metric.setStatHandlerCode("numberHandler");
        TechRiskObject object = new TechRiskObject(); object.setId("O1"); object.setObjectCode("ORG1");
        TechRiskTimeRangeVo range = TechRiskTimeRangeVo.fixedPoint("2025");

        List<TechRiskStatMeasure> measures = ReflectionTestUtils.invokeMethod(executor,
            "loadStatisticMeasures", List.of(metric), List.of(object), range);

        assertEquals(1, measures.size());
        assertEquals("FAILED", measures.get(0).getResultStatus());
        assertEquals("STAFF_SUM：NUMBER统计处理器只能使用SUM、MAX、MIN、MEDIAN或DISTINCT_COUNT聚合",
            measures.get(0).getErrorMessage());
        verify(handler, never()).batchLoad(any());
    }

    /** 统一取值必须先于评分，评分完成后才允许执行统计。 */
    @Test
    void unifiedAcquisitionRunsBeforeScoringAndStatistics() {
        MixedExecutionFixture fixture = mixedExecutionFixture();

        fixture.executor.executeAsync("B1");

        org.mockito.InOrder execution = inOrder(fixture.acquisitionService,
            fixture.scoringEngine, fixture.statisticsEngine);
        execution.verify(fixture.acquisitionService).acquire(any(), anyList(),
            any(TechRiskTimeRangeVo.class));
        execution.verify(fixture.scoringEngine).score(any(), anyList(),
            same(fixture.acquisition));
        execution.verify(fixture.statisticsEngine).calculateWithSummaryStrategies(any(), any(),
            anyList(), anyList(), anyList(), anyList(), anyList(), anyList(), anyList());
    }

    /** 评分基础设施失败时仍必须执行统计分支并保留统计结果。 */
    @Test
    void scoringFailureStillExecutesStatistics() {
        MixedExecutionFixture fixture = mixedExecutionFixture();
        when(fixture.scoringEngine.score(any(), anyList(), same(fixture.acquisition)))
            .thenThrow(new IllegalStateException("评分服务不可用"));

        fixture.executor.executeAsync("B1");

        verify(fixture.statisticsEngine).calculateWithSummaryStrategies(any(), any(), anyList(),
            anyList(), anyList(), anyList(), anyList(), anyList(), anyList());
        verify(fixture.runDao).insertRunStats(anyList());
        verify(fixture.runDao).insertRunStatResults(anyList());
        assertEquals("FAILED", fixture.batch.getBatchStatus());
        assertEquals("FAILED", fixture.object.getResultStatus());
    }

    private TechRiskRunBatch batch() {
        TechRiskRunBatch batch = new TechRiskRunBatch();
        batch.setId("B1"); batch.setTenantId("T1"); batch.setVersionId("V1");
        batch.setTimeStrategyId("TS1"); batch.setBatchStatus("PENDING"); batch.setRevision(0);
        return batch;
    }

    private TechRiskRunObject object() {
        TechRiskRunObject object = new TechRiskRunObject();
        object.setId("RO1"); object.setObjectId("O1"); object.setObjectCode("ORG1");
        object.setObjectName("机构1"); object.setResultStatus("PENDING"); object.setVetoFlag("0");
        return object;
    }

    private TechRiskModelMetric statMetric() {
        TechRiskModelMetric metric = new TechRiskModelMetric();
        metric.setId("MM1"); metric.setMetricId("M1"); metric.setMetricCode("STAFF_SUM");
        metric.setMetricUsage(2); metric.setStatAggType("SUM");
        return metric;
    }

    private ExecutionFixture failedPureStatisticsFixture() {
        TechRiskRunDao runDao = mock(TechRiskRunDao.class);
        TechRiskModelVersionService versionService = mock(TechRiskModelVersionService.class);
        TechRiskTimeStrategyService timeService = mock(TechRiskTimeStrategyService.class);
        TechRiskScoringEngine scoringEngine = mock(TechRiskScoringEngine.class);
        TechRiskStatisticsEngine statisticsEngine = mock(TechRiskStatisticsEngine.class);
        TechRiskStatMetricHandler handler = mock(TechRiskStatMetricHandler.class);
        when(handler.getMeasureType()).thenReturn(TechRiskStatMeasureType.NUMBER);
        TechRiskRunBatchExecutorImpl executor = new TechRiskRunBatchExecutorImpl();
        ReflectionTestUtils.setField(executor, "runDao", runDao);
        ReflectionTestUtils.setField(executor, "modelVersionService", versionService);
        ReflectionTestUtils.setField(executor, "timeStrategyService", timeService);
        ReflectionTestUtils.setField(executor, "scoringEngine", scoringEngine);
        ReflectionTestUtils.setField(executor, "statisticsEngine", statisticsEngine);
        ReflectionTestUtils.setField(executor, "statMetricHandlers", Map.of("staffHandler", handler));
        ReflectionTestUtils.setField(executor, "idGenerator", mock(IdGenerator.class));
        TransactionTemplate transactionTemplate = mock(TransactionTemplate.class);
        ReflectionTestUtils.setField(executor, "transactionTemplate", transactionTemplate);
        TechRiskRunBatch batch = batch(); TechRiskRunObject object = object();
        TechRiskModelMetric metric = statMetric(); metric.setStatHandlerCode("staffHandler");
        when(runDao.selectBatchForExecution("B1")).thenReturn(batch);
        when(runDao.startBatch(batch)).thenReturn(1);
        when(runDao.selectPendingObjects("T1", "B1")).thenReturn(List.of(object));
        when(runDao.selectExecutionMetrics("T1", "V1")).thenReturn(List.of(metric));
        when(runDao.selectExecutionMetricSources("T1", "V1")).thenReturn(Collections.emptyList());
        when(runDao.selectBatch("T1", "B1")).thenReturn(batch);
        TechRiskModelVersion version = new TechRiskModelVersion(); version.setId("V1");
        when(versionService.queryExecutionVersion("T1", "V1")).thenReturn(version);
        prepareSummaryStrategy(executor, runDao,
            (IdGenerator) ReflectionTestUtils.getField(executor, "idGenerator"), version);
        TechRiskTimeStrategyVo strategy = new TechRiskTimeStrategyVo();
        strategy.setStrategyType("FIXED"); strategy.setFixedMode("POINT"); strategy.setTimePoint("2025");
        when(timeService.queryById("TS1")).thenReturn(strategy);
        when(handler.batchLoad(any())).thenReturn(Collections.emptyList());
        TechRiskRunStat detail = new TechRiskRunStat();
        detail.setRunObjectId("RO1"); detail.setResultStatus("FAILED"); detail.setErrorMessage("无报送");
        TechRiskStatisticsCalculation failed = new TechRiskStatisticsCalculation();
        failed.setDetails(List.of(detail)); failed.setResults(Collections.emptyList());
        failed.setStatisticsStatus("FAILED");
        when(statisticsEngine.calculateWithSummaryStrategies(any(), any(), anyList(), anyList(),
            anyList(), anyList(), anyList(), anyList(), anyList())).thenReturn(failed);
        when(((IdGenerator) ReflectionTestUtils.getField(executor, "idGenerator"))
            .getIdList("TECH_RISK_RUN_STAT", 1)).thenReturn(List.of("S1"));
        doAnswer(invocation -> {
            Consumer<?> callback = invocation.getArgument(0); ((Consumer<Object>) callback).accept(null); return null;
        }).when(transactionTemplate).executeWithoutResult(any());
        return new ExecutionFixture(executor, runDao, scoringEngine, batch, object);
    }

    /** 创建同时包含评分和统计指标的统一取值执行环境。 */
    private MixedExecutionFixture mixedExecutionFixture() {
        TechRiskRunDao runDao = mock(TechRiskRunDao.class);
        TechRiskModelVersionService versionService = mock(TechRiskModelVersionService.class);
        TechRiskTimeStrategyService timeService = mock(TechRiskTimeStrategyService.class);
        TechRiskMetricAcquisitionService acquisitionService =
            mock(TechRiskMetricAcquisitionService.class);
        TechRiskScoringEngine scoringEngine = mock(TechRiskScoringEngine.class);
        TechRiskStatisticsEngine statisticsEngine = mock(TechRiskStatisticsEngine.class);
        IdGenerator idGenerator = mock(IdGenerator.class);
        TransactionTemplate transactionTemplate = mock(TransactionTemplate.class);
        TechRiskRunBatchExecutorImpl executor = new TechRiskRunBatchExecutorImpl();
        ReflectionTestUtils.setField(executor, "runDao", runDao);
        ReflectionTestUtils.setField(executor, "modelVersionService", versionService);
        ReflectionTestUtils.setField(executor, "timeStrategyService", timeService);
        ReflectionTestUtils.setField(executor, "metricAcquisitionService", acquisitionService);
        ReflectionTestUtils.setField(executor, "scoringEngine", scoringEngine);
        ReflectionTestUtils.setField(executor, "statisticsEngine", statisticsEngine);
        ReflectionTestUtils.setField(executor, "idGenerator", idGenerator);
        ReflectionTestUtils.setField(executor, "transactionTemplate", transactionTemplate);

        TechRiskRunBatch batch = batch();
        TechRiskRunObject object = object();
        TechRiskModelMetric scoreMetric = new TechRiskModelMetric();
        scoreMetric.setId("MM_SCORE"); scoreMetric.setMetricId("M_SCORE");
        scoreMetric.setMetricCode("SCORE_TOTAL"); scoreMetric.setMetricUsage(1);
        TechRiskModelMetric statMetric = statMetric();
        when(runDao.selectBatchForExecution("B1")).thenReturn(batch);
        when(runDao.startBatch(batch)).thenReturn(1);
        when(runDao.selectPendingObjects("T1", "B1")).thenReturn(List.of(object));
        when(runDao.selectExecutionMetrics("T1", "V1"))
            .thenReturn(List.of(scoreMetric, statMetric));
        when(runDao.selectExecutionMetricSources("T1", "V1"))
            .thenReturn(Collections.emptyList());
        when(runDao.selectBatch("T1", "B1")).thenReturn(batch);
        TechRiskModelVersion version = new TechRiskModelVersion();
        version.setId("V1"); version.setModelId("MODEL1");
        when(versionService.queryExecutionVersion("T1", "V1")).thenReturn(version);
        when(versionService.queryExecutionMetrics("T1", "V1")).thenReturn(List.of(scoreMetric));
        prepareSummaryStrategy(executor, runDao, idGenerator, version);
        TechRiskTimeStrategyVo strategy = new TechRiskTimeStrategyVo();
        strategy.setStrategyType("FIXED"); strategy.setFixedMode("POINT");
        strategy.setTimePoint("2025");
        when(timeService.queryById("TS1")).thenReturn(strategy);

        TechRiskMetricAcquisition acquisition = new TechRiskMetricAcquisition();
        TechRiskStatMeasure measure = new TechRiskStatMeasure();
        measure.setObjectId("O1"); measure.setMetricCode("STAFF_SUM");
        measure.setRawValue("10"); measure.setNumericValue(BigDecimal.TEN);
        measure.setResultStatus("SUCCESS");
        acquisition.addStatisticMeasures(List.of(measure));
        when(acquisitionService.acquire(any(), anyList(), any(TechRiskTimeRangeVo.class)))
            .thenReturn(acquisition);
        TechRiskObject scoredObject = new TechRiskObject();
        scoredObject.setId("O1"); scoredObject.setObjectCode("ORG1");
        scoredObject.setObjectName("机构1");
        TechRiskRunObject scored = TechRiskRunObject.success(scoredObject,
            Collections.emptyList(), BigDecimal.TEN, false, null);
        when(scoringEngine.score(any(), anyList(), same(acquisition)))
            .thenReturn(TechRiskScoringResult.of(List.of(scored), Collections.emptyList()));
        when(statisticsEngine.calculateWithSummaryStrategies(any(), any(), anyList(), anyList(),
            anyList(), anyList(), anyList(), anyList(), anyList()))
            .thenReturn(calculation());
        when(idGenerator.getIdList("TECH_RISK_RUN_STAT", 1)).thenReturn(List.of("S1"));
        when(idGenerator.getIdList("TECH_RISK_STAT_RESULT", 1)).thenReturn(List.of("R1"));
        doAnswer(invocation -> {
            Consumer<?> callback = invocation.getArgument(0);
            ((Consumer<Object>) callback).accept(null);
            return null;
        }).when(transactionTemplate).executeWithoutResult(any());
        return new MixedExecutionFixture(executor, runDao, acquisitionService,
            scoringEngine, statisticsEngine, acquisition, batch, object);
    }

    private static class ExecutionFixture {
        private final TechRiskRunBatchExecutorImpl executor;
        private final TechRiskRunDao runDao;
        private final TechRiskScoringEngine scoringEngine;
        private final TechRiskRunBatch batch;
        private final TechRiskRunObject object;

        private ExecutionFixture(TechRiskRunBatchExecutorImpl executor, TechRiskRunDao runDao,
            TechRiskScoringEngine scoringEngine, TechRiskRunBatch batch, TechRiskRunObject object) {
            this.executor = executor; this.runDao = runDao; this.scoringEngine = scoringEngine;
            this.batch = batch; this.object = object;
        }
    }

    private static class MixedExecutionFixture {
        private final TechRiskRunBatchExecutorImpl executor;
        private final TechRiskRunDao runDao;
        private final TechRiskMetricAcquisitionService acquisitionService;
        private final TechRiskScoringEngine scoringEngine;
        private final TechRiskStatisticsEngine statisticsEngine;
        private final TechRiskMetricAcquisition acquisition;
        private final TechRiskRunBatch batch;
        private final TechRiskRunObject object;

        private MixedExecutionFixture(TechRiskRunBatchExecutorImpl executor,
            TechRiskRunDao runDao, TechRiskMetricAcquisitionService acquisitionService,
            TechRiskScoringEngine scoringEngine, TechRiskStatisticsEngine statisticsEngine,
            TechRiskMetricAcquisition acquisition, TechRiskRunBatch batch,
            TechRiskRunObject object) {
            this.executor = executor; this.runDao = runDao;
            this.acquisitionService = acquisitionService; this.scoringEngine = scoringEngine;
            this.statisticsEngine = statisticsEngine; this.acquisition = acquisition;
            this.batch = batch; this.object = object;
        }
    }

    /**
     * 统计模型版本至少配置一个汇总策略（发布时校验），执行器据此生成批次汇总快照。
     * 这里配置“全部对象”策略，并补齐快照主键与持久化桩。
     */
    private void prepareSummaryStrategy(TechRiskRunBatchExecutorImpl executor, TechRiskRunDao runDao,
        IdGenerator idGenerator, TechRiskModelVersion version) {
        version.replaceSummaryStrategies(List.of(new TechRiskSummaryStrategy("S-ALL", null, "全部对象",
            "techRiskAllSummaryStrategyHandler", "1", 10)));
        ReflectionTestUtils.setField(executor, "summaryStrategyHandlers",
            Map.of("techRiskAllSummaryStrategyHandler", new TechRiskAllSummaryStrategyHandler()));
        when(runDao.selectBatchDomainId("T1", "B1")).thenReturn("D1");
        when(idGenerator.getIdList("TECH_RISK_RUN_SUM_STRATEGY", 1)).thenReturn(List.of("RS1"));
        when(idGenerator.getIdList("TECH_RISK_RUN_SUM_GROUP", 1)).thenReturn(List.of("RG1"));
        when(idGenerator.getIdList("TECH_RISK_RUN_SUM_MEMBER", 1)).thenReturn(List.of("RM1"));
        when(runDao.insertRunSummaryStrategies(anyList())).thenReturn(1);
        when(runDao.insertRunSummaryGroups(anyList())).thenReturn(1);
        when(runDao.insertRunSummaryMembers(anyList())).thenReturn(1);
    }

    private TechRiskStatisticsCalculation calculation() {
        TechRiskRunStat detail = new TechRiskRunStat(); detail.setRunObjectId("RO1");
        detail.setResultStatus("SUCCESS");
        TechRiskRunStatResult result = new TechRiskRunStatResult(); result.setResultStatus("SUCCESS");
        result.setSummaryStrategyId("RS1"); result.setSummaryGroupId("RG1");
        TechRiskStatisticsCalculation calculation = new TechRiskStatisticsCalculation();
        calculation.setDetails(List.of(detail)); calculation.setResults(List.of(result));
        calculation.setStatisticsStatus("SUCCESS");
        return calculation;
    }
}
