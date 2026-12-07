/*
 * <p>文件名称: TechRiskModelVersionSummaryStrategyTest.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.dao.TechRiskModelVersionDao;
import com.szkingdom.audit.module.techrisk.dao.TechRiskDomainDao;
import com.szkingdom.audit.module.techrisk.dao.TechRiskModelDao;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMeasureType;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMetricHandler;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskDomain;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskModel;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskModelMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskModelVersion;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskSummaryStrategy;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskModelDraftCloneVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskModelPublishVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricVo;
import com.szkingdom.audit.module.techrisk.service.TechRiskMetricService;
import com.szkingdom.audit.module.techrisk.service.TechRiskSummaryStrategyService;
import com.szkingdom.koca.admin.tenant.holder.TenantIdHolder;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.context.AuthContextHolderStrategy;
import com.szkingdom.koca.auth.util.ApplicationContextUtils;
import com.szkingdom.koca.idgenerator.IdGenerator;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationContext;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** 模型版本统一配置多汇总策略的快照与持久化测试。 */
class TechRiskModelVersionSummaryStrategyTest {

    /** 模型版本必须防御性保存有序策略快照，外部列表变更不得污染版本。 */
    @Test
    void versionCarriesMultipleOrderedImmutableSnapshots() {
        TechRiskModelVersion version = TechRiskModelVersion.draft("V1", "M1", "v1.0", "USER");
        List<TechRiskSummaryStrategy> supplied = new ArrayList<>(List.of(
            strategy("SCENE", null, "场景", "sceneHandler", 0),
            strategy("REGION", "D1", "证监局", "regionHandler", 1)));

        version.replaceSummaryStrategies(supplied);
        supplied.clear();

        assertEquals(List.of("SCENE", "REGION"), version.getSummaryStrategies().stream()
            .map(TechRiskSummaryStrategy::getId).toList());
        assertThrows(UnsupportedOperationException.class,
            () -> version.getSummaryStrategies().add(
                strategy("ALL", null, "全部机构", "allHandler", 2)));
    }

    /** 统计指标要求至少一个汇总策略，避免发布后没有可持久化的统计范围。 */
    @Test
    void statisticalMetricRequiresAtLeastOneSummaryStrategy() {
        TechRiskModelMetric statMetric = new TechRiskModelMetric();
        statMetric.setMetricUsage(2);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> TechRiskModelMetric.validateSummaryStrategyConfiguration(
                List.of(statMetric), List.of()));

        assertEquals("统计模型至少配置一个启用的汇总策略", error.getMessage());
    }

    /** 没有统计指标的模型允许不配置汇总策略。 */
    @Test
    void scoreOnlyModelAllowsEmptySummaryStrategies() {
        TechRiskModelMetric scoreMetric = new TechRiskModelMetric();
        scoreMetric.setMetricUsage(1);

        assertDoesNotThrow(() -> TechRiskModelMetric.validateSummaryStrategyConfiguration(
            List.of(scoreMetric), List.of()));
    }

    /** 策略关联必须与指标快照在同一服务事务中执行完整替换并保留顺序。 */
    @Test
    void associationReplacementDeletesOldRowsAndBatchInsertsNewSnapshots() {
        TechRiskModelVersionDao versionDao = mock(TechRiskModelVersionDao.class);
        TechRiskModelVersionServiceImpl service = new TechRiskModelVersionServiceImpl();
        ReflectionTestUtils.setField(service, "techRiskModelVersionDao", versionDao);
        List<TechRiskSummaryStrategy> snapshots = List.of(
            strategy("SCENE", null, "场景", "sceneHandler", 0),
            strategy("ALL", null, "全部机构", "allHandler", 1));
        when(versionDao.insertSummaryStrategies("TENANT", "V1", snapshots))
            .thenReturn(snapshots.size());

        ReflectionTestUtils.invokeMethod(service, "replaceSummaryStrategySnapshot",
            "TENANT", "V1", snapshots);

        verify(versionDao).deleteSummaryStrategies("TENANT", "V1");
        verify(versionDao).insertSummaryStrategies("TENANT", "V1", snapshots);
    }

    /** 空策略列表只清理旧关联，不执行无效批量插入。 */
    @Test
    void emptyAssociationReplacementSkipsBatchInsert() {
        TechRiskModelVersionDao versionDao = mock(TechRiskModelVersionDao.class);
        TechRiskModelVersionServiceImpl service = new TechRiskModelVersionServiceImpl();
        ReflectionTestUtils.setField(service, "techRiskModelVersionDao", versionDao);

        ReflectionTestUtils.invokeMethod(service, "replaceSummaryStrategySnapshot",
            "TENANT", "V1", List.of());

        verify(versionDao).deleteSummaryStrategies("TENANT", "V1");
        verify(versionDao, never()).insertSummaryStrategies("TENANT", "V1", List.of());
    }

    /** 执行态版本必须携带数据库固化的策略快照，不得返回空的领域默认值。 */
    @Test
    void executionVersionLoadsPersistedSummaryStrategySnapshots() {
        TechRiskModelVersionDao versionDao = mock(TechRiskModelVersionDao.class);
        TechRiskModelVersionServiceImpl service = new TechRiskModelVersionServiceImpl();
        ReflectionTestUtils.setField(service, "techRiskModelVersionDao", versionDao);
        TechRiskModelVersion version = TechRiskModelVersion.draft("V1", "M1", "v1.0", "USER");
        List<TechRiskSummaryStrategy> snapshots = List.of(
            strategy("SCENE", null, "场景", "sceneHandler", 0),
            strategy("REGION", "D1", "证监局", "regionHandler", 1));
        when(versionDao.selectById("TENANT", "V1")).thenReturn(version);
        when(versionDao.selectSummaryStrategies("TENANT", "V1")).thenReturn(snapshots);

        TechRiskModelVersion result = service.queryExecutionVersion("TENANT", "V1");

        assertEquals(List.of("SCENE", "REGION"), result.getSummaryStrategies().stream()
            .map(TechRiskSummaryStrategy::getId).toList());
    }

    /** 发布时必须加载版本策略快照并拒绝没有策略的统计版本。 */
    @Test
    void publishRejectsStatisticalVersionWithoutPersistedSummaryStrategy() {
        installTrustedContext();
        try {
            TechRiskModelDao modelDao = mock(TechRiskModelDao.class);
            TechRiskDomainDao domainDao = mock(TechRiskDomainDao.class);
            TechRiskModelVersionDao versionDao = mock(TechRiskModelVersionDao.class);
            TechRiskMetricService metricService = mock(TechRiskMetricService.class);
            TechRiskModelVersionServiceImpl service = new TechRiskModelVersionServiceImpl();
            ReflectionTestUtils.setField(service, "techRiskModelDao", modelDao);
            ReflectionTestUtils.setField(service, "techRiskDomainDao", domainDao);
            ReflectionTestUtils.setField(service, "techRiskModelVersionDao", versionDao);
            ReflectionTestUtils.setField(service, "techRiskMetricService", metricService);
            TechRiskStatMetricHandler statHandler = mock(TechRiskStatMetricHandler.class);
            when(statHandler.getMeasureType()).thenReturn(TechRiskStatMeasureType.NUMBER);
            ReflectionTestUtils.setField(service, "statMetricHandlers", Map.of("statHandler", statHandler));

            TechRiskModel model = TechRiskModel.create("M1", "TENANT", "D1",
                "统计模型", "MODEL", "USER");
            TechRiskModelVersion version = TechRiskModelVersion.createDraft("V1", "TENANT", "M1",
                "v1.0", "草稿", "T1", null, null, "USER");
            TechRiskModelMetric statMetric = statMetric();
            TechRiskMetricVo resource = statResource();
            when(modelDao.selectById("TENANT", "M1")).thenReturn(model);
            when(domainDao.selectById("D1")).thenReturn(new TechRiskDomain());
            when(versionDao.selectById("TENANT", "V1")).thenReturn(version);
            when(versionDao.selectMetrics("TENANT", "V1")).thenReturn(List.of(statMetric));
            when(versionDao.selectSummaryStrategies("TENANT", "V1")).thenReturn(List.of());
            when(metricService.query(any())).thenReturn(List.of(resource));
            TechRiskModelPublishVo publishVo = new TechRiskModelPublishVo();
            publishVo.setModelId("M1");
            publishVo.setVersionId("V1");

            IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> service.publish(publishVo));

            assertEquals("统计模型至少配置一个启用的汇总策略", error.getMessage());
            verify(versionDao, never()).updateVersion(any());
        } finally {
            clearTrustedContext();
        }
    }

    /** 草稿保存后策略被停用时发布必须失败，且不得覆盖版本已固化的展示字段。 */
    @Test
    void publishRejectsStrategyDisabledAfterDraftSaveWithoutMutatingSnapshot() {
        installTrustedContext();
        try {
            TechRiskModelDao modelDao = mock(TechRiskModelDao.class);
            TechRiskDomainDao domainDao = mock(TechRiskDomainDao.class);
            TechRiskModelVersionDao versionDao = mock(TechRiskModelVersionDao.class);
            TechRiskMetricService metricService = mock(TechRiskMetricService.class);
            TechRiskSummaryStrategyService strategyService = mock(TechRiskSummaryStrategyService.class);
            TechRiskModelVersionServiceImpl service = new TechRiskModelVersionServiceImpl();
            ReflectionTestUtils.setField(service, "techRiskModelDao", modelDao);
            ReflectionTestUtils.setField(service, "techRiskDomainDao", domainDao);
            ReflectionTestUtils.setField(service, "techRiskModelVersionDao", versionDao);
            ReflectionTestUtils.setField(service, "techRiskMetricService", metricService);
            ReflectionTestUtils.setField(service, "techRiskSummaryStrategyService", strategyService);
            TechRiskStatMetricHandler statHandler = mock(TechRiskStatMetricHandler.class);
            when(statHandler.getMeasureType()).thenReturn(TechRiskStatMeasureType.NUMBER);
            ReflectionTestUtils.setField(service, "statMetricHandlers", Map.of("statHandler", statHandler));

            TechRiskModel model = TechRiskModel.create("M1", "TENANT", "D1",
                "统计模型", "MODEL", "USER");
            TechRiskModelVersion version = TechRiskModelVersion.createDraft("V1", "TENANT", "M1",
                "v1.0", "草稿", "T1", null, null, "USER");
            TechRiskSummaryStrategy savedSnapshot = strategy("SCENE", null,
                "草稿保存时的场景名称", "savedSceneHandler", 0);
            when(modelDao.selectById("TENANT", "M1")).thenReturn(model);
            when(domainDao.selectById("D1")).thenReturn(new TechRiskDomain());
            when(versionDao.selectById("TENANT", "V1")).thenReturn(version);
            when(versionDao.selectMetrics("TENANT", "V1")).thenReturn(List.of(statMetric()));
            when(versionDao.selectSummaryStrategies("TENANT", "V1"))
                .thenReturn(List.of(savedSnapshot));
            when(metricService.query(any())).thenReturn(List.of(statResource()));
            when(strategyService.resolveEnabledSnapshots(List.of("SCENE"), "D1"))
                .thenThrow(new IllegalArgumentException("汇总策略已停用：场景汇总"));
            TechRiskModelPublishVo publishVo = new TechRiskModelPublishVo();
            publishVo.setModelId("M1");
            publishVo.setVersionId("V1");

            IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> service.publish(publishVo));

            assertEquals("汇总策略已停用：场景汇总", error.getMessage());
            assertEquals("草稿保存时的场景名称",
                version.getSummaryStrategies().get(0).getStrategyName());
            assertEquals("savedSceneHandler",
                version.getSummaryStrategies().get(0).getHandlerCode());
            verify(strategyService).resolveEnabledSnapshots(List.of("SCENE"), "D1");
            verify(versionDao, never()).updateVersion(any());
        } finally {
            clearTrustedContext();
        }
    }

    /** 复制历史版本必须重新解析当前启用主档，并把服务器快照写入新草稿。 */
    @Test
    void cloneDraftRefreshesAndPersistsCurrentSummaryStrategySnapshots() {
        installTrustedContext();
        try {
            TechRiskModelDao modelDao = mock(TechRiskModelDao.class);
            TechRiskModelVersionDao versionDao = mock(TechRiskModelVersionDao.class);
            TechRiskSummaryStrategyService strategyService = mock(TechRiskSummaryStrategyService.class);
            TechRiskMetricService metricService = mock(TechRiskMetricService.class);
            IdGenerator idGenerator = mock(IdGenerator.class);
            TechRiskModelVersionServiceImpl service = new TechRiskModelVersionServiceImpl();
            ReflectionTestUtils.setField(service, "techRiskModelDao", modelDao);
            ReflectionTestUtils.setField(service, "techRiskModelVersionDao", versionDao);
            ReflectionTestUtils.setField(service, "techRiskSummaryStrategyService", strategyService);
            ReflectionTestUtils.setField(service, "techRiskMetricService", metricService);
            ReflectionTestUtils.setField(service, "idGenerator", idGenerator);

            TechRiskModel model = TechRiskModel.create("M1", "TENANT", "D1",
                "模型", "MODEL", "USER");
            TechRiskModelVersion source = TechRiskModelVersion.createDraft("V1", "TENANT", "M1",
                "v1.0", "已发布", "T1", null, null, "USER");
            source.setVersionState("PUBLISHED");
            List<TechRiskSummaryStrategy> sourceSnapshots = List.of(
                strategy("SCENE", null, "旧场景名称", "sceneHandler", 0));
            List<TechRiskSummaryStrategy> refreshedSnapshots = List.of(
                strategy("SCENE", null, "场景汇总", "sceneHandler", 0));
            when(modelDao.selectById("TENANT", "M1")).thenReturn(model);
            when(versionDao.selectDraftByModelId("TENANT", "M1")).thenReturn(null);
            when(versionDao.selectById("TENANT", "V1")).thenReturn(source);
            when(versionDao.selectMetrics("TENANT", "V1")).thenReturn(List.of());
            when(versionDao.selectSummaryStrategies("TENANT", "V1")).thenReturn(sourceSnapshots);
            when(versionDao.selectVersions("TENANT", "M1")).thenReturn(List.of());
            when(strategyService.resolveEnabledSnapshots(List.of("SCENE"), "D1"))
                .thenReturn(refreshedSnapshots);
            when(idGenerator.getId("TECH_RISK_MODEL_VERSION")).thenReturn("V2");
            when(idGenerator.getId("TECH_RISK_MODEL_CHANGE_LOG")).thenReturn("LOG1");
            when(idGenerator.getIdList("TECH_RISK_MODEL_METRIC", 0)).thenReturn(List.of());
            when(versionDao.insertVersion(any())).thenReturn(1);
            when(versionDao.insertMetrics(List.of())).thenReturn(0);
            when(versionDao.insertSummaryStrategies("TENANT", "V2", refreshedSnapshots))
                .thenReturn(1);
            when(modelDao.update(model)).thenReturn(1);
            when(versionDao.insertChangeLog(any())).thenReturn(1);
            TechRiskModelDraftCloneVo cloneVo = new TechRiskModelDraftCloneVo();
            cloneVo.setModelId("M1");
            cloneVo.setSourceVersionId("V1");
            cloneVo.setVersionType("MINOR");
            cloneVo.setVersionName("新草稿");

            assertEquals("V2", service.cloneDraft(cloneVo));

            verify(strategyService).resolveEnabledSnapshots(List.of("SCENE"), "D1");
            verify(versionDao).insertSummaryStrategies("TENANT", "V2", refreshedSnapshots);
        } finally {
            clearTrustedContext();
        }
    }

    /** 构建版本策略快照。 */
    private TechRiskSummaryStrategy strategy(String id, String domainId, String name,
        String handlerCode, int sortNo) {
        return new TechRiskSummaryStrategy(id, domainId, name, handlerCode, "1", sortNo);
    }

    /** 构造可通过当前资源校验的统计指标快照。 */
    private TechRiskModelMetric statMetric() {
        TechRiskModelMetric metric = new TechRiskModelMetric();
        metric.setId("MM1");
        metric.setMetricId("METRIC1");
        metric.setMetricCode("STAT");
        metric.setMetricName("统计指标");
        metric.setMetricUsage(2);
        metric.setStatAggType("SUM");
        metric.setDisplayUnit("家");
        metric.setDecimalScale(0);
        metric.setStatSortNo(0);
        metric.setStatHandlerCode("statHandler");
        metric.setStatSourceType("HANDLER");
        return metric;
    }

    /** 构造与统计指标快照匹配的当前有效主档。 */
    private TechRiskMetricVo statResource() {
        TechRiskMetricVo resource = new TechRiskMetricVo();
        resource.setId("METRIC1");
        resource.setDomainId("D1");
        resource.setMetricCode("STAT");
        resource.setMetricName("统计指标");
        resource.setMetricUsage(2);
        resource.setState("1");
        resource.setVerifyStatus("NORMAL");
        return resource;
    }

    /** 安装服务边界使用的可信租户和用户上下文。 */
    private void installTrustedContext() {
        TenantIdHolder.setTenantId("TENANT");
        TrustedPrincipal principal = new TrustedPrincipal();
        principal.setUserNo("USER");
        AuthContextHolderStrategy holderStrategy = () -> principal;
        ApplicationContext applicationContext = mock(ApplicationContext.class);
        when(applicationContext.getBean(AuthContextHolderStrategy.class)).thenReturn(holderStrategy);
        new ApplicationContextUtils().setApplicationContext(applicationContext);
    }

    /** 清理静态可信上下文，避免影响其他测试。 */
    private void clearTrustedContext() {
        TenantIdHolder.clear();
        new ApplicationContextUtils().setApplicationContext(null);
    }
}
