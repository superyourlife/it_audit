/*
 * <p>文件名称: TechRiskRunServiceImplTest.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.dao.TechRiskRunDao;
import com.szkingdom.audit.module.techrisk.dao.TechRiskScopeDao;
import com.szkingdom.audit.module.techrisk.exception.TechRiskNoRunnableObjectException;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskModel;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObject;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunBatch;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunObject;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRunScopeVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRunSubmitVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskRunBatchDetailVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskRunOptionVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskScopeVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeStrategyVo;
import com.szkingdom.audit.module.techrisk.service.TechRiskModelService;
import com.szkingdom.audit.module.techrisk.service.TechRiskRunBatchExecutor;
import com.szkingdom.audit.module.techrisk.service.TechRiskScopeService;
import com.szkingdom.audit.module.techrisk.service.TechRiskTimeStrategyService;
import com.szkingdom.koca.idgenerator.IdGenerator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** 手动运行、试跑、再次执行和批次详情统一范围集成测试。 */
class TechRiskRunServiceImplTest {

    private TechRiskRunDao runDao;
    private TechRiskScopeService scopeService;
    private TechRiskRunServiceImpl service;
    private TechRiskRunSubmitVo input;
    private TechRiskRunScopeVo requestedScope;

    /** 创建真实运行服务并仅隔离数据库、主键和异步执行边界。 */
    @BeforeEach
    void setUp() {
        // 第一步：建立模型版本、时间策略和统一范围依赖的稳定测试上下文。
        runDao = mock(TechRiskRunDao.class);
        scopeService = mock(TechRiskScopeService.class);
        TechRiskModelService modelService = mock(TechRiskModelService.class);
        TechRiskTimeStrategyService timeStrategyService = mock(TechRiskTimeStrategyService.class);
        TechRiskRunBatchExecutor executor = mock(TechRiskRunBatchExecutor.class);
        IdGenerator idGenerator = mock(IdGenerator.class);
        service = new TechRiskRunServiceImpl();
        ReflectionTestUtils.setField(service, "runDao", runDao);
        ReflectionTestUtils.setField(service, "scopeService", scopeService);
        ReflectionTestUtils.setField(service, "modelService", modelService);
        ReflectionTestUtils.setField(service, "timeStrategyService", timeStrategyService);
        ReflectionTestUtils.setField(service, "executor", executor);
        ReflectionTestUtils.setField(service, "idGenerator", idGenerator);

        // 第二步：默认提供一个可运行版本，并为每个批次和快照生成可区分主键。
        TechRiskModel model = new TechRiskModel();
        model.setId("model-1");
        model.setDomainId("domain-1");
        when(modelService.queryActiveById("tenant-1", "model-1")).thenReturn(model);
        TechRiskRunOptionVo option = new TechRiskRunOptionVo();
        option.setVersionId("version-1");
        when(runDao.selectRunOptions("tenant-1", "model-1")).thenReturn(List.of(option));
        TechRiskTimeStrategyVo strategy = new TechRiskTimeStrategyVo();
        strategy.setDomainId("domain-1");
        strategy.setState("1");
        when(timeStrategyService.queryById("time-1")).thenReturn(strategy);
        when(runDao.insertBatch(any())).thenReturn(1);
        AtomicInteger batchSequence = new AtomicInteger();
        when(idGenerator.getId("TECH_RISK_RUN_BATCH"))
            .thenAnswer(invocation -> "batch-" + batchSequence.incrementAndGet());
        AtomicInteger snapshotSequence = new AtomicInteger();
        when(idGenerator.getIdList(eq("TECH_RISK_RUN_OBJECT"), anyInt()))
            .thenAnswer(invocation -> snapshotIds(invocation.getArgument(1), snapshotSequence));

        // 第三步：构造完整嵌套协议，并启用提交后回调登记所需的事务同步上下文。
        requestedScope = scope("CATEGORY", List.of("category-1"), List.of());
        input = submit(requestedScope);
        TransactionSynchronizationManager.initSynchronization();
    }

    /** 清理当前测试线程的事务同步回调，避免批次间相互影响。 */
    @AfterEach
    void tearDown() {
        // 每个测试独立模拟一个尚未提交的事务边界。
        TransactionSynchronizationManager.clearSynchronization();
    }

    /** 验证新建或复用范围后，批次只保存范围主键且快照覆盖全部动态对象。 */
    @Test
    void submitStoresScopeIdAndSnapshotsEveryResolvedObject() {
        prepareScope("scope-1", List.of(object("object-1"), object("object-2")));

        service.submitInternal(input, null, false, "user-1", "tenant-1");

        ArgumentCaptor<TechRiskRunBatch> batchCaptor = ArgumentCaptor.forClass(TechRiskRunBatch.class);
        verify(runDao).insertBatch(batchCaptor.capture());
        assertEquals("scope-1", batchCaptor.getValue().getScopeId());
        assertEquals(2, batchCaptor.getValue().getObjectCount());
        ArgumentCaptor<List<TechRiskRunObject>> snapshots = snapshotsCaptor();
        verify(runDao).insertRunObjects(snapshots.capture());
        assertEquals(List.of("object-1", "object-2"), snapshots.getValue().stream()
            .map(TechRiskRunObject::getObjectId).toList());
        verify(scopeService).resolveOrCreate(
            "tenant-1", "domain-1", null, requestedScope, "user-1");
    }

    /** 验证真实范围解析结果的分类名称最终固化到待计算快照并提交持久化。 */
    @Test
    void resolvedCategoryNameIsPersistedAsSnapshotInstitutionTypeName() {
        TechRiskScopeDao scopeDao = mock(TechRiskScopeDao.class);
        TechRiskScopeDao.ScopeRecord root = scopeRoot("scope-1", "CATEGORY");
        when(scopeDao.selectById("tenant-1", "scope-1")).thenReturn(root);
        when(scopeDao.selectItems(List.of("scope-1")))
            .thenReturn(List.of(scopeItem("scope-1", "category-1")));
        when(scopeDao.selectObjectsByCategories("domain-1", List.of("category-1")))
            .thenReturn(List.of(object("object-1")));
        TechRiskScopeServiceImpl realScopeService = new TechRiskScopeServiceImpl();
        ReflectionTestUtils.setField(realScopeService, "scopeDao", scopeDao);
        ReflectionTestUtils.setField(service, "scopeService", realScopeService);
        input.setScopeId("scope-1");

        service.submitInternal(input, null, false, "user-1", "tenant-1");

        ArgumentCaptor<List<TechRiskRunObject>> snapshots = snapshotsCaptor();
        verify(runDao).insertRunObjects(snapshots.capture());
        TechRiskRunObject snapshot = snapshots.getValue().get(0);
        assertEquals("category-1", snapshot.getInstitutionTypeId());
        assertEquals("CATEGORY_CODE_1", snapshot.getCategoryCode());
        assertEquals("分类一", snapshot.getInstitutionTypeName());
    }

    /** 验证再次执行复用同一规则主键，但每次都重新解析当前有效对象。 */
    @Test
    void rerunReusesRuleButResolvesCurrentObjectsAgain() {
        input.setScopeId("scope-1");
        TechRiskScopeVo persistedScope = persistedScope("scope-1");
        when(scopeService.resolveOrCreate(
            "tenant-1", "domain-1", "scope-1", requestedScope, "user-1"))
            .thenReturn(persistedScope);
        when(scopeService.resolveObjects("tenant-1", "domain-1", "scope-1"))
            .thenReturn(List.of(object("old-object")))
            .thenReturn(List.of(object("new-object")));

        service.submitInternal(input, null, false, "user-1", "tenant-1");
        service.submitInternal(input, null, false, "user-1", "tenant-1");

        ArgumentCaptor<List<TechRiskRunObject>> snapshots = snapshotsCaptor();
        verify(runDao, times(2)).insertRunObjects(snapshots.capture());
        assertEquals("old-object", snapshots.getAllValues().get(0).get(0).getObjectId());
        assertEquals("new-object", snapshots.getAllValues().get(1).get(0).getObjectId());
        verify(scopeService, times(2)).resolveOrCreate(
            "tenant-1", "domain-1", "scope-1", requestedScope, "user-1");
        verify(scopeService, times(2))
            .resolveObjects("tenant-1", "domain-1", "scope-1");
    }

    /** 验证动态范围为空时抛出调度器可识别的窄异常且不创建批次。 */
    @Test
    void emptyResolvedScopeCreatesNoBatch() {
        prepareScope("scope-1", Collections.emptyList());

        TechRiskNoRunnableObjectException error = assertThrows(
            TechRiskNoRunnableObjectException.class,
            () -> service.submitInternal(input, null, false, "user-1", "tenant-1"));

        assertEquals("当前范围内没有可运行对象", error.getMessage());
        verify(runDao, never()).insertBatch(any());
        verify(runDao, never()).insertRunObjects(any());
    }

    /** 验证跑批开关关闭（互联网）时，执行、试跑、定时回调在创建批次之前就被拒绝。 */
    @Test
    void runSwitchOffRejectsBeforeCreatingBatch() {
        ReflectionTestUtils.setField(service, "runEnabled", false);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> service.submitInternal(input, null, false, "user-1", "tenant-1"));

        assertEquals(TechRiskRunSwitch.MESSAGE, error.getMessage());
        verify(runDao, never()).insertBatch(any());
        verify(runDao, never()).insertRunObjects(any());
    }

    /** 验证试跑仅截取十条对象快照，不改写或缩减持久化范围规则。 */
    @Test
    void trialLimitsSnapshotsToTenWithoutModifyingScopeRule() {
        List<String> categoryIds = new ArrayList<>();
        List<TechRiskObject> objects = new ArrayList<>();
        for (int index = 1; index <= 12; index++) {
            categoryIds.add("category-" + index);
            objects.add(object("object-" + index));
        }
        requestedScope = scope("CATEGORY", categoryIds, List.of());
        input.setScope(requestedScope);
        prepareScope("scope-trial", objects);

        service.submitInternal(input, null, true, "user-1", "tenant-1");

        ArgumentCaptor<List<TechRiskRunObject>> snapshots = snapshotsCaptor();
        verify(runDao).insertRunObjects(snapshots.capture());
        assertEquals(10, snapshots.getValue().size());
        assertEquals(categoryIds, requestedScope.getCategoryIds());
        verify(scopeService).resolveOrCreate(
            "tenant-1", "domain-1", null, requestedScope, "user-1");
        verify(scopeService).resolveObjects("tenant-1", "domain-1", "scope-trial");
    }

    /** 验证可信调度范围主键不受请求中冲突范围规则影响。 */
    @Test
    void scheduleUsesTrustedScopeIdAndIgnoresConflictingRequestScope() {
        TechRiskRunScopeVo conflictingScope = scope("SCENE", List.of(), List.of("scene-other"));
        input.setScope(conflictingScope);
        TechRiskScopeVo trustedScope = persistedScope(
            "scope-trusted", "domain-1", "CATEGORY", List.of("category-trusted"), List.of());
        TechRiskScopeVo changedScope = persistedScope(
            "scope-changed", "domain-1", "SCENE", List.of(), List.of("scene-other"));
        when(scopeService.queryById("tenant-1", "scope-trusted")).thenReturn(trustedScope);
        when(scopeService.resolveOrCreate(
            "tenant-1", "domain-1", "scope-trusted", conflictingScope, "user-1"))
            .thenReturn(changedScope);
        when(scopeService.resolveObjects("tenant-1", "domain-1", "scope-trusted"))
            .thenReturn(List.of(object("trusted-object")));
        when(scopeService.resolveObjects("tenant-1", "domain-1", "scope-changed"))
            .thenReturn(List.of(object("changed-object")));

        service.submitSchedule(
            "tenant-1", "user-1", "schedule-1", "scope-trusted", input);

        ArgumentCaptor<TechRiskRunBatch> batchCaptor = ArgumentCaptor.forClass(TechRiskRunBatch.class);
        verify(runDao).insertBatch(batchCaptor.capture());
        assertEquals("scope-trusted", batchCaptor.getValue().getScopeId());
        verify(scopeService, never()).resolveOrCreate(any(), any(), any(), any(), any());
        verify(scopeService).resolveObjects("tenant-1", "domain-1", "scope-trusted");
    }

    /** 验证调度范围必须与待运行模型属于同一领域。 */
    @Test
    void scheduleRejectsTrustedScopeOutsideModelDomain() {
        TechRiskScopeVo crossDomainScope = persistedScope(
            "scope-other-domain", "domain-2", "ALL", List.of(), List.of());
        when(scopeService.queryById("tenant-1", "scope-other-domain"))
            .thenReturn(crossDomainScope);
        when(scopeService.resolveOrCreate(any(), any(), any(), any(), any()))
            .thenReturn(crossDomainScope);
        when(scopeService.resolveObjects("tenant-1", "domain-1", "scope-other-domain"))
            .thenReturn(List.of(object("wrong-domain-object")));

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> service.submitSchedule(
                "tenant-1", "user-1", "schedule-1", "scope-other-domain", input));

        assertEquals("运行范围不属于当前领域", error.getMessage());
        verify(runDao, never()).insertBatch(any());
    }

    /** 验证批次详情按范围主键加载结构化规则，而不是解析逗号分隔文本。 */
    @Test
    void batchDetailLoadsStructuredScopeByScopeId() {
        TechRiskRunBatchDetailVo detail = new TechRiskRunBatchDetailVo();
        detail.setId("batch-1");
        detail.setScopeId("scope-1");
        TechRiskScopeVo scope = persistedScope("scope-1");
        when(runDao.selectBatchDetail(null, "batch-1")).thenReturn(detail);
        when(runDao.selectBatchRatingSegments(null, "batch-1")).thenReturn(List.of());
        when(runDao.selectRatingDistribution(null, "batch-1")).thenReturn(List.of());
        when(scopeService.queryById(null, "scope-1")).thenReturn(scope);

        TechRiskRunBatchDetailVo result = service.queryBatchDetail(
            "batch-1", null, false, false);

        assertEquals("scope-1", result.getScopeId());
        assertSame(scope, result.getScope());
        assertEquals(List.of("category-1"), result.getScope().getCategoryIds());
        verify(scopeService).queryById(null, "scope-1");
    }

    /** 配置统一范围创建结果及本次动态对象解析结果。 */
    private void prepareScope(String scopeId, List<TechRiskObject> objects) {
        // 第一步：范围规则独立持久化；第二步：执行时按该主键重新解析当前对象。
        when(scopeService.resolveOrCreate(
            "tenant-1", "domain-1", input.getScopeId(), requestedScope, "user-1"))
            .thenReturn(persistedScope(scopeId));
        when(scopeService.resolveObjects("tenant-1", "domain-1", scopeId)).thenReturn(objects);
    }

    /** 构造运行服务入口的嵌套范围协议。 */
    private TechRiskRunScopeVo scope(String type, List<String> categoryIds, List<String> sceneIds) {
        // 范围类型及引用使用手工确定的稳定值，避免测试复用生产归一化逻辑。
        TechRiskRunScopeVo scope = new TechRiskRunScopeVo();
        scope.setType(type);
        scope.setCategoryIds(categoryIds);
        scope.setSceneIds(sceneIds);
        return scope;
    }

    /** 构造完整运行提交参数。 */
    private TechRiskRunSubmitVo submit(TechRiskRunScopeVo scope) {
        // 提供通过模型、版本和时间策略校验所需的最小真实协议。
        TechRiskRunSubmitVo result = new TechRiskRunSubmitVo();
        result.setModelId("model-1");
        result.setVersionId("version-1");
        result.setTimeStrategyId("time-1");
        result.setScope(scope);
        return result;
    }

    /** 构造统一范围服务返回的结构化规则。 */
    private TechRiskScopeVo persistedScope(String scopeId) {
        // 结果完整镜像真实范围展示结构，防止缺字段的部分替身掩盖集成错误。
        return persistedScope(scopeId, "domain-1", requestedScope.getType(),
            requestedScope.getCategoryIds(), requestedScope.getSceneIds());
    }

    /** 构造指定领域和规则的统一范围展示结构。 */
    private TechRiskScopeVo persistedScope(String scopeId, String domainId, String type,
        List<String> categoryIds, List<String> sceneIds) {
        // 使用手工确定的字段模拟真实持久化结果，覆盖可信调度的领域与规则边界。
        TechRiskScopeVo scope = new TechRiskScopeVo();
        scope.setId(scopeId);
        scope.setDomainId(domainId);
        scope.setType(type);
        scope.setCategoryIds(new ArrayList<>(categoryIds));
        scope.setSceneIds(new ArrayList<>(sceneIds));
        return scope;
    }

    /** 构造动态解析得到的当前有效对象。 */
    private TechRiskObject object(String id) {
        // 对象身份和快照展示字段全部提供，确保快照构建覆盖真实结构。
        TechRiskObject object = new TechRiskObject();
        object.setId(id);
        object.setDomainId("domain-1");
        object.setCategoryId("category-1");
        object.setCategoryCode("CATEGORY_CODE_1");
        object.setCategoryName("分类一");
        object.setObjectCode("code-" + id);
        object.setObjectName("对象-" + id);
        object.setState("1");
        return object;
    }

    /** 构造真实范围服务加载的完整范围主表投影。 */
    private TechRiskScopeDao.ScopeRecord scopeRoot(String scopeId, String scopeType) {
        // 提供可信租户、领域、类型和审计字段，镜像数据库真实主表结构。
        TechRiskScopeDao.ScopeRecord root = new TechRiskScopeDao.ScopeRecord();
        root.setId(scopeId);
        root.setTenantId("tenant-1");
        root.setDomainId("domain-1");
        root.setScopeType(scopeType);
        root.setCreatedUserNo("user-created");
        root.setGmtCreated(Timestamp.valueOf("2026-08-21 10:00:00"));
        return root;
    }

    /** 构造真实范围服务加载的完整范围明细投影。 */
    private TechRiskScopeDao.ScopeItemRecord scopeItem(String scopeId, String referenceId) {
        // 明细严格镜像 ID、范围主键、引用主键和创建时间四列。
        TechRiskScopeDao.ScopeItemRecord item = new TechRiskScopeDao.ScopeItemRecord();
        item.setId("item-1");
        item.setScopeId(scopeId);
        item.setReferenceId(referenceId);
        item.setGmtCreated(Timestamp.valueOf("2026-08-21 10:00:00"));
        return item;
    }

    /** 按请求数量生成可区分的快照主键。 */
    private List<String> snapshotIds(int count, AtomicInteger sequence) {
        // 批量主键由测试替身一次返回，保持生产批量申请边界不变。
        List<String> result = new ArrayList<>();
        for (int index = 0; index < count; index++) {
            result.add("snapshot-" + sequence.incrementAndGet());
        }
        return result;
    }

    /** 创建批量快照参数捕获器。 */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private ArgumentCaptor<List<TechRiskRunObject>> snapshotsCaptor() {
        // Java 泛型擦除下集中封装一次安全的列表捕获器转换。
        return (ArgumentCaptor) ArgumentCaptor.forClass(List.class);
    }
}
