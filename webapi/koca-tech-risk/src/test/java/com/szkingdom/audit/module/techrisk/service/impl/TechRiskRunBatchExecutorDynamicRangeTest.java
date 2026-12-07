package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.dao.TechRiskRunDao;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskModelVersion;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObject;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunBatch;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunObject;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskScoringResult;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeRangeVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeStrategyVo;
import com.szkingdom.audit.module.techrisk.service.TechRiskModelVersionService;
import com.szkingdom.audit.module.techrisk.service.TechRiskScoringEngine;
import com.szkingdom.audit.module.techrisk.service.TechRiskTimeStrategyService;
import com.szkingdom.koca.idgenerator.IdGenerator;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TechRiskRunBatchExecutorDynamicRangeTest {

    @Test
    void scoresAllPendingObjectsOnceAndPersistsInChunks() {
        TechRiskRunDao runDao = mock(TechRiskRunDao.class);
        TechRiskModelVersionService versionService = mock(TechRiskModelVersionService.class);
        TechRiskTimeStrategyService timeStrategyService = mock(TechRiskTimeStrategyService.class);
        TechRiskScoringEngine scoringEngine = mock(TechRiskScoringEngine.class);
        IdGenerator idGenerator = mock(IdGenerator.class);
        TransactionTemplate transactionTemplate = mock(TransactionTemplate.class);
        TechRiskRunBatchExecutorImpl executor = new TechRiskRunBatchExecutorImpl();
        ReflectionTestUtils.setField(executor, "runDao", runDao);
        ReflectionTestUtils.setField(executor, "modelVersionService", versionService);
        ReflectionTestUtils.setField(executor, "timeStrategyService", timeStrategyService);
        ReflectionTestUtils.setField(executor, "scoringEngine", scoringEngine);
        ReflectionTestUtils.setField(executor, "idGenerator", idGenerator);
        ReflectionTestUtils.setField(executor, "transactionTemplate", transactionTemplate);

        TechRiskRunBatch batch = batch();
        List<TechRiskRunObject> pending = pendingObjects(150);
        when(runDao.selectBatchForExecution("B1")).thenReturn(batch);
        when(runDao.startBatch(batch)).thenReturn(1);
        when(runDao.selectPendingObjects("T1", "B1")).thenReturn(pending);
        when(runDao.selectBatch("T1", "B1")).thenReturn(batch);
        TechRiskModelVersion version = new TechRiskModelVersion();
        version.setId("V1"); version.setModelId("M1"); version.setTotalScore(new BigDecimal("100"));
        when(versionService.queryExecutionVersion("T1", "V1")).thenReturn(version);
        when(versionService.queryExecutionMetrics("T1", "V1")).thenReturn(Collections.emptyList());
        when(runDao.selectExecutionMetricSources("T1", "V1")).thenReturn(Collections.emptyList());
        TechRiskTimeStrategyVo strategy = new TechRiskTimeStrategyVo();
        strategy.setStrategyType("FIXED"); strategy.setFixedMode("POINT"); strategy.setTimePoint("2025");
        when(timeStrategyService.queryById("TS1")).thenReturn(strategy);
        when(scoringEngine.score(any(), anyList(), any(TechRiskTimeRangeVo.class))).thenAnswer(invocation -> {
            List<TechRiskObject> objects = invocation.getArgument(1);
            List<TechRiskRunObject> results = new ArrayList<>();
            for (TechRiskObject object : objects) {
                results.add(TechRiskRunObject.success(object, Collections.emptyList(),
                        BigDecimal.ZERO, false, null));
            }
            return TechRiskScoringResult.of(results, Collections.emptyList());
        });
        doAnswer(invocation -> {
            Consumer<?> callback = invocation.getArgument(0);
            ((Consumer<Object>) callback).accept(null);
            return null;
        }).when(transactionTemplate).executeWithoutResult(any());

        executor.executeAsync("B1");

        verify(scoringEngine, times(1)).score(any(), anyList(), any(TechRiskTimeRangeVo.class));
        verify(runDao, times(2)).updateRunObjects(anyList());
    }

    private TechRiskRunBatch batch() {
        TechRiskRunBatch batch = new TechRiskRunBatch();
        batch.setId("B1"); batch.setTenantId("T1"); batch.setVersionId("V1");
        batch.setTimeStrategyId("TS1"); batch.setBatchStatus("PENDING");
        return batch;
    }

    private List<TechRiskRunObject> pendingObjects(int count) {
        List<TechRiskRunObject> result = new ArrayList<>();
        for (int index = 0; index < count; index++) {
            TechRiskObject object = new TechRiskObject(); object.setId("O" + index);
            result.add(TechRiskRunObject.pending("RO" + index, "T1", "B1", object));
        }
        return result;
    }
}
