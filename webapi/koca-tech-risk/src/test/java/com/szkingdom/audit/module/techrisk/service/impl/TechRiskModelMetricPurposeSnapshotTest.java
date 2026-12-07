/*
 * <p>文件名称: TechRiskModelMetricPurposeSnapshotTest.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.dao.TechRiskModelVersionDao;
import com.szkingdom.audit.module.techrisk.dao.TechRiskModelDao;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskModel;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetricUsage;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskModelMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskModelVersion;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMeasureType;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMetricHandler;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskModelDraftCloneVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskModelDraftSaveVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskModelMetricSaveVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeStrategyVo;
import com.szkingdom.audit.module.techrisk.service.TechRiskMetricService;
import com.szkingdom.audit.module.techrisk.service.TechRiskTimeStrategyService;
import com.szkingdom.koca.idgenerator.IdGenerator;
import com.szkingdom.koca.admin.tenant.holder.TenantIdHolder;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.context.AuthContextHolderStrategy;
import com.szkingdom.koca.auth.util.ApplicationContextUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationContext;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.when;

/** 模型指标按用途独立校验、保存和复制。 */
class TechRiskModelMetricPurposeSnapshotTest {

    private TechRiskMetricService metricService;
    private TechRiskModelDao modelDao;
    private TechRiskModelVersionDao versionDao;
    private TechRiskModelVersionServiceImpl service;
    private IdGenerator idGenerator;

    /** 初始化服务依赖和时间策略测试夹具。 */
    @BeforeEach
    void setUp() {
        metricService = mock(TechRiskMetricService.class);
        modelDao = mock(TechRiskModelDao.class);
        versionDao = mock(TechRiskModelVersionDao.class);
        TechRiskTimeStrategyService timeStrategyService = mock(TechRiskTimeStrategyService.class);
        service = new TechRiskModelVersionServiceImpl();
        ReflectionTestUtils.setField(service, "techRiskMetricService", metricService);
        ReflectionTestUtils.setField(service, "techRiskModelDao", modelDao);
        ReflectionTestUtils.setField(service, "techRiskModelVersionDao", versionDao);
        ReflectionTestUtils.setField(service, "techRiskTimeStrategyService", timeStrategyService);
        idGenerator = mock(IdGenerator.class);
        ReflectionTestUtils.setField(service, "idGenerator", idGenerator);
        TechRiskStatMetricHandler defaultStatHandler = mock(TechRiskStatMetricHandler.class);
        when(defaultStatHandler.getMeasureType()).thenReturn(TechRiskStatMeasureType.NUMBER);
        ReflectionTestUtils.setField(service, "statMetricHandlers", Map.of("statHandler", defaultStatHandler));
        when(idGenerator.getIdList(any(), any(Integer.class))).thenAnswer(invocation ->
            java.util.stream.IntStream.range(0, invocation.getArgument(1))
                .mapToObj(index -> "ID" + index).toList());
        TechRiskTimeStrategyVo strategy = new TechRiskTimeStrategyVo();
        strategy.setId("T1");
        strategy.setDomainId("D1");
        when(timeStrategyService.queryById("T1")).thenReturn(strategy);
        when(versionDao.deleteRules(any(), any())).thenReturn(1);
        when(versionDao.deleteMetrics(any(), any())).thenReturn(1);
        when(versionDao.insertMetrics(any())).thenAnswer(invocation -> ((List<?>) invocation.getArgument(0)).size());
        TenantIdHolder.setTenantId("TENANT");
        TrustedPrincipal principal = new TrustedPrincipal();
        principal.setUserNo("USER");
        AuthContextHolderStrategy holderStrategy = () -> principal;
        ApplicationContext applicationContext = mock(ApplicationContext.class);
        when(applicationContext.getBean(AuthContextHolderStrategy.class)).thenReturn(holderStrategy);
        new ApplicationContextUtils().setApplicationContext(applicationContext);
    }

    /** 清理框架静态上下文，避免测试相互影响。 */
    @AfterEach
    void tearDown() {
        TenantIdHolder.clear();
        new ApplicationContextUtils().setApplicationContext(null);
    }

    /** 评分执行边界只返回跑分指标，统计指标不得进入评分引擎。 */
    @Test
    void executionMetricsContainScorePurposeOnly() {
        TechRiskModelMetric score = snapshot("S1", "M1", 1);
        TechRiskModelMetric stat = snapshot("T1", "M2", 2);
        when(versionDao.selectMetrics("TENANT", "V1")).thenReturn(List.of(score, stat));
        when(versionDao.selectRules("TENANT", List.of("S1"))).thenReturn(List.of());

        List<TechRiskModelMetric> metrics = service.queryExecutionMetrics("TENANT", "V1");

        assertEquals(List.of("S1"), metrics.stream().map(TechRiskModelMetric::getId).toList());
    }

    /** 纯统计版本误入现有评分任务时应在执行边界明确拒绝，而不是进入评分引擎。 */
    @Test
    void pureStatVersionHasNoExecutableScoringMetrics() {
        when(versionDao.selectMetrics("TENANT", "V1")).thenReturn(List.of(snapshot("T1", "M1", 2)));

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> service.queryExecutionMetrics("TENANT", "V1"));

        assertEquals("运行版本没有评分指标快照", error.getMessage());
    }

    /** 保存前使用主档覆盖客户端伪造的指标业务快照字段。 */
    @Test
    void trustedMasterFieldsOverrideClientSnapshotFields() {
        TechRiskMetricVo master = masterMetric("M1", 1);
        master.setMetricCode("MASTER_CODE");
        master.setMetricName("主档指标");
        master.setDataType("BOOLEAN");
        master.setFormulaContent("MASTER_FORMULA");
        TechRiskModelMetricSaveVo client = scoreSave("M1");
        client.setMetricCode("FAKE_CODE");
        client.setMetricName("伪造名称");
        client.setDataType("STRING");
        client.setFormulaContent("FAKE_FORMULA");
        TechRiskModelDraftSaveVo draft = draft(client);

        ReflectionTestUtils.invokeMethod(service, "validateReferencedResources", draft);
        ReflectionTestUtils.invokeMethod(service, "replaceSnapshot", "TENANT", "V1", draft.getMetrics());

        ArgumentCaptor<List<TechRiskModelMetric>> captor = ArgumentCaptor.forClass(List.class);
        verify(versionDao).insertMetrics(captor.capture());
        TechRiskModelMetric saved = captor.getValue().get(0);
        assertEquals("MASTER_CODE", saved.getMetricCode());
        assertEquals("主档指标", saved.getMetricName());
        assertEquals("BOOLEAN", saved.getDataType());
        assertEquals("MASTER_FORMULA", saved.getFormulaContent());
    }

    /** 历史版本复制必须在创建或覆盖草稿前校验当前主档用途能力。 */
    @Test
    void cloneRejectsRemovedPurposeBeforeWritingDraft() {
        TechRiskModel model = TechRiskModel.create("MODEL", "TENANT", "D1", "模型", "MODEL_CODE", "USER");
        TechRiskModelVersion source = TechRiskModelVersion.draft("V1", "MODEL", "v1.0", "USER");
        source.setVersionState("PUBLISHED");
        when(modelDao.selectById("TENANT", "MODEL")).thenReturn(model);
        when(versionDao.selectDraftByModelId("TENANT", "MODEL")).thenReturn(null);
        when(versionDao.selectById("TENANT", "V1")).thenReturn(source);
        when(versionDao.selectMetrics("TENANT", "V1")).thenReturn(List.of(snapshot("T1", "M1", 2)));
        when(idGenerator.getId("TECH_RISK_MODEL_VERSION")).thenReturn("DRAFT");
        masterMetric("M1", 1);
        TechRiskModelDraftCloneVo clone = new TechRiskModelDraftCloneVo();
        clone.setModelId("MODEL");
        clone.setSourceVersionId("V1");

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> service.cloneDraft(clone));

        assertEquals("指标不支持参与统计：指标A", error.getMessage());
        verify(versionDao, never()).insertVersion(any());
    }

    /** 评分主档不能再被当成统计主档重复配置。 */
    @Test
    void rejectsSameMasterMetricAcrossPurposes() {
        TechRiskModelDraftSaveVo draft = draft(scoreSave("M1"), statSave("M1"));
        masterMetric("M1", 1);
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> ReflectionTestUtils.invokeMethod(service, "validateReferencedResources", draft));
        assertEquals("指标不支持参与统计：指标A", error.getMessage());
    }

    /** 同一用途内重复选择主指标必须被拒绝。 */
    @Test
    void rejectsDuplicateMetricWithinSamePurpose() {
        TechRiskModelDraftSaveVo draft = draft(scoreSave("M1"), scoreSave("M1"));
        masterMetric("M1", 1);
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> ReflectionTestUtils.invokeMethod(service, "validateReferencedResources", draft));
        assertEquals("模型指标重复：指标A（参与评分）", error.getMessage());
    }

    /** 主指标不具备当前用途能力时必须拒绝草稿。 */
    @Test
    void rejectsPurposeNotSupportedByMasterMetric() {
        masterMetric("M1", TechRiskMetricUsage.SCORE);
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> ReflectionTestUtils.invokeMethod(service, "validateReferencedResources",
                draft(statSave("M1"))));
        assertEquals("指标不支持参与统计：指标A", error.getMessage());
    }

    /** 统计快照字段应在读取、复制和重新持久化之间保持不变。 */
    @Test
    void preservesStatSnapshotAcrossLoadAndClone() {
        TechRiskModelMetric loaded = new TechRiskModelMetric();
        loaded.setId("MM1");
        loaded.setMetricId("M1");
        loaded.setMetricCode("STAT");
        loaded.setMetricName("统计指标");
        loaded.setDataType("NUMBER");
        loaded.setMetricUsage(2);
        loaded.setStatAggType("RATIO");
        loaded.setDisplayUnit("%");
        loaded.setDecimalScale(2);
        loaded.setStatSortNo(3);
        loaded.setStatHandlerCode("ratioHandler");
        when(versionDao.selectMetrics("TENANT", "V1")).thenReturn(List.of(loaded));
        when(versionDao.selectRules("TENANT", List.of("MM1"))).thenReturn(List.of());

        List<TechRiskModelMetric> metrics = ReflectionTestUtils.invokeMethod(service, "loadMetrics", "TENANT", "V1");
        ReflectionTestUtils.invokeMethod(service, "cloneSnapshot", "TENANT", "V2", metrics);

        ArgumentCaptor<List<TechRiskModelMetric>> captor = ArgumentCaptor.forClass(List.class);
        verify(versionDao).insertMetrics(captor.capture());
        TechRiskModelMetric copy = captor.getValue().get(0);
        assertEquals(2, copy.getMetricUsage());
        assertEquals("RATIO", copy.getStatAggType());
        assertEquals("%", copy.getDisplayUnit());
        assertEquals(2, copy.getDecimalScale());
        assertEquals(3, copy.getStatSortNo());
        assertEquals("ratioHandler", copy.getStatHandlerCode());
    }

    /** 保存时必须按统计处理器度量类型限制聚合方式，并固化处理器Code。 */
    @Test
    void saveRejectsAggregationIncompatibleWithHandlerMeasureType() {
        TechRiskStatMetricHandler handler = mock(TechRiskStatMetricHandler.class);
        when(handler.getMeasureType()).thenReturn(TechRiskStatMeasureType.NUMBER);
        ReflectionTestUtils.setField(service, "statMetricHandlers", Map.of("numberHandler", handler));
        TechRiskMetricVo master = masterMetric("M1", 2);
        master.setStatHandlerCode("numberHandler");
        TechRiskModelMetricSaveVo stat = statSave("M1"); stat.setStatAggType("MATCH_COUNT");

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> ReflectionTestUtils.invokeMethod(service, "validateReferencedResources", draft(stat)));

        assertEquals("指标A：NUMBER统计处理器只能使用SUM、MAX、MIN、MEDIAN或DISTINCT_COUNT聚合",
            error.getMessage());
    }

    /** 统计用途的运算指标不应要求独立统计处理器快照。 */
    @Test
    void saveAllowsFormulaMetricUsedForStatistics() {
        TechRiskMetricVo master = masterMetric("M1", 2);
        master.setSourceType("FORMULA");
        master.setFormulaContent("1");
        master.setStatHandlerCode(null);
        master.setStatSourceType(null);

        assertDoesNotThrow(() -> ReflectionTestUtils.invokeMethod(service,
            "validateReferencedResources", draft(statSave("M1"))));
    }

    /** 发布前必须使用版本快照处理器重新校验聚合兼容性，而非当前主档处理器Code。 */
    @Test
    void publishResourceCheckUsesSnapshotHandlerCompatibility() {
        TechRiskStatMetricHandler handler = mock(TechRiskStatMetricHandler.class);
        when(handler.getMeasureType()).thenReturn(TechRiskStatMeasureType.MATCH);
        ReflectionTestUtils.setField(service, "statMetricHandlers", Map.of("snapshotHandler", handler));
        masterMetric("M1", 2).setStatHandlerCode("changedMasterHandler");
        TechRiskModelMetric snapshot = snapshot("MM1", "M1", 2);
        snapshot.setMetricCode("A"); snapshot.setStatHandlerCode("snapshotHandler");
        snapshot.setStatAggType("SUM");

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> ReflectionTestUtils.invokeMethod(service, "assertCurrentMetricResources", "D1",
                List.of(snapshot)));

        assertEquals("指标A：MATCH统计处理器只能使用MATCH_COUNT聚合", error.getMessage());
    }

    /** 保存草稿时详情页元数据和两级分类只取自指标主档，评分模式取自模型配置。 */
    @Test
    void snapshotsDetailMetadataFromMasterMetric() {
        TechRiskMetricVo master = masterMetric("M1", 1);
        master.setCalcDesc("1030101 ÷ 1030102 × 100");
        master.setComplianceRequirement("IT投入占净利润不低于要求");
        master.setComplianceValue("≥0");
        master.setDisplayUnit("%");
        master.setResultType("NUMBER");
        master.setDetailVisible("1");
        master.setTypeSortNo(2);
        master.setParentTypeName("安全治理");
        master.setParentTypeSortNo(1);
        TechRiskModelMetricSaveVo client = scoreSave("M1");
        client.setScoreMode("RAW_ONLY");
        client.setComplianceValue("伪造合规值");
        client.setParentCategoryName("伪造分类");

        ReflectionTestUtils.invokeMethod(service, "validateReferencedResources", draft(client));

        assertEquals("RAW_ONLY", client.getScoreMode());
        assertEquals("1030101 ÷ 1030102 × 100", client.getCalcDesc());
        assertEquals("≥0", client.getComplianceValue());
        assertEquals("%", client.getDisplayUnit());
        assertEquals("NUMBER", client.getResultType());
        assertEquals("类型", client.getCategoryName());
        assertEquals(2, client.getCategorySortNo());
        assertEquals("安全治理", client.getParentCategoryName());
        assertEquals(1, client.getParentCategorySortNo());
    }

    /** 复制版本时评分模式和元数据快照原样保留，只取值指标不写评分规则。 */
    @Test
    void preservesRawOnlyModeAndMetadataAcrossClone() {
        TechRiskModelMetric loaded = snapshot("MM1", "M1", 1);
        loaded.setMetricCode("LOG_KEEP");
        loaded.setDataType("NUMBER");
        loaded.setScoreMode("RAW_ONLY");
        loaded.setDetailVisible("0");
        loaded.setResultType("NUMBER_BINNED");
        loaded.setDisplayUnit("月");
        loaded.setParentCategoryName("运行安全");
        loaded.setParentCategorySortNo(2);
        loaded.setCategorySortNo(5);
        when(versionDao.selectMetrics("TENANT", "V1")).thenReturn(List.of(loaded));
        when(versionDao.selectRules("TENANT", List.of("MM1"))).thenReturn(List.of());

        List<TechRiskModelMetric> metrics = ReflectionTestUtils.invokeMethod(service, "loadMetrics", "TENANT", "V1");
        ReflectionTestUtils.invokeMethod(service, "cloneSnapshot", "TENANT", "V2", metrics);

        ArgumentCaptor<List<TechRiskModelMetric>> captor = ArgumentCaptor.forClass(List.class);
        verify(versionDao).insertMetrics(captor.capture());
        verify(versionDao, never()).insertRules(any());
        TechRiskModelMetric copy = captor.getValue().get(0);
        assertEquals("RAW_ONLY", copy.getScoreMode());
        assertEquals("0", copy.getDetailVisible());
        assertEquals("NUMBER_BINNED", copy.getResultType());
        assertEquals("月", copy.getDisplayUnit());
        assertEquals("运行安全", copy.getParentCategoryName());
        assertEquals(2, copy.getParentCategorySortNo());
        assertEquals(5, copy.getCategorySortNo());
    }

    private TechRiskModelDraftSaveVo draft(TechRiskModelMetricSaveVo... metrics) {
        TechRiskModelDraftSaveVo draft = new TechRiskModelDraftSaveVo();
        draft.setDomainId("D1");
        draft.setTimeStrategyId("T1");
        draft.setMetrics(List.of(metrics));
        return draft;
    }

    private TechRiskModelMetricSaveVo scoreSave(String metricId) {
        TechRiskModelMetricSaveVo save = baseSave(metricId);
        save.setMetricUsage(1);
        return save;
    }

    private TechRiskModelMetricSaveVo statSave(String metricId) {
        TechRiskModelMetricSaveVo save = baseSave(metricId);
        save.setMetricUsage(2);
        save.setStatAggType("SUM");
        save.setDisplayUnit("家");
        save.setDecimalScale(0);
        save.setStatSortNo(0);
        return save;
    }

    private TechRiskModelMetricSaveVo baseSave(String metricId) {
        TechRiskModelMetricSaveVo save = new TechRiskModelMetricSaveVo();
        save.setMetricId(metricId);
        save.setMetricName("指标A");
        return save;
    }

    private TechRiskMetricVo masterMetric(String metricId, int usage) {
        TechRiskMetricVo metric = new TechRiskMetricVo();
        metric.setId(metricId);
        metric.setDomainId("D1");
        metric.setMetricName("指标A");
        metric.setMetricCode("A");
        metric.setTypeName("类型");
        metric.setState("1");
        metric.setVerifyStatus("NORMAL");
        metric.setMetricUsage(usage);
        if (TechRiskMetricUsage.supportsStat(usage)) {
            metric.setStatHandlerCode("statHandler");
        }
        when(metricService.query(any())).thenReturn(List.of(metric));
        return metric;
    }

    private TechRiskModelMetric snapshot(String id, String metricId, int usage) {
        TechRiskModelMetric metric = new TechRiskModelMetric();
        metric.setId(id);
        metric.setMetricId(metricId);
        metric.setMetricName("指标A");
        metric.setMetricUsage(usage);
        return metric;
    }

}
