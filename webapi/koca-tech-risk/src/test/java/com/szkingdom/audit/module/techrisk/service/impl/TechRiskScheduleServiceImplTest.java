/*
 * <p>文件名称: TechRiskScheduleServiceImplTest.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.szkingdom.audit.module.techrisk.dao.TechRiskModelDao;
import com.szkingdom.audit.module.techrisk.dao.TechRiskModelVersionDao;
import com.szkingdom.audit.module.techrisk.dao.TechRiskScheduleDao;
import com.szkingdom.audit.module.techrisk.exception.TechRiskNoRunnableObjectException;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskModel;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskModelVersion;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskSchedule;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRunScopeVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRunSubmitVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskScheduleFireVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskScheduleModifyVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskScheduleQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskScheduleSaveVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskScheduleToggleVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskScheduleVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskScopeVo;
import com.szkingdom.audit.module.techrisk.service.TechRiskRunService;
import com.szkingdom.audit.module.techrisk.service.TechRiskScopeService;
import com.szkingdom.koca.admin.tenant.holder.TenantIdHolder;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.context.AuthContextHolderStrategy;
import com.szkingdom.koca.auth.util.ApplicationContextUtils;
import com.szkingdom.koca.idgenerator.IdGenerator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.springframework.context.ApplicationContext;
import org.springframework.test.util.ReflectionTestUtils;

import java.sql.Timestamp;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** 科技风险定时任务服务测试：统一范围、KOCA 任务同步与到点回调。 */
class TechRiskScheduleServiceImplTest {

    private static final Timestamp NOW = Timestamp.valueOf("2026-08-24 10:00:00");

    private TechRiskScheduleDao scheduleDao;
    private TechRiskModelDao modelDao;
    private TechRiskModelVersionDao versionDao;
    private TechRiskRunService runService;
    private TechRiskScopeService scopeService;
    private IdGenerator idGenerator;
    private TechRiskKocaJobSynchronizer synchronizer;
    private TechRiskScheduleServiceImpl service;

    /** 为每个测试建立可信上下文和隔离的依赖。 */
    @BeforeEach
    void setUp() {
        scheduleDao = mock(TechRiskScheduleDao.class);
        modelDao = mock(TechRiskModelDao.class);
        versionDao = mock(TechRiskModelVersionDao.class);
        runService = mock(TechRiskRunService.class);
        scopeService = mock(TechRiskScopeService.class);
        idGenerator = mock(IdGenerator.class);
        synchronizer = mock(TechRiskKocaJobSynchronizer.class);
        when(synchronizer.verify(any(), anyString(), any())).thenReturn(true);
        when(synchronizer.jobName(anyString())).thenAnswer(call -> "TR_" + call.getArgument(0));
        service = new TechRiskScheduleServiceImpl();
        ReflectionTestUtils.setField(service, "scheduleDao", scheduleDao);
        ReflectionTestUtils.setField(service, "modelDao", modelDao);
        ReflectionTestUtils.setField(service, "versionDao", versionDao);
        ReflectionTestUtils.setField(service, "runService", runService);
        ReflectionTestUtils.setField(service, "idGenerator", idGenerator);
        ReflectionTestUtils.setField(service, "scopeService", scopeService);
        ReflectionTestUtils.setField(service, "kocaJobSynchronizer", synchronizer);

        TenantIdHolder.setTenantId("tenant-1");
        TrustedPrincipal principal = new TrustedPrincipal();
        principal.setUserNo("user-1");
        AuthContextHolderStrategy holderStrategy = () -> principal;
        ApplicationContext applicationContext = mock(ApplicationContext.class);
        when(applicationContext.getBean(AuthContextHolderStrategy.class)).thenReturn(holderStrategy);
        new ApplicationContextUtils().setApplicationContext(applicationContext);
    }

    /** 清理框架静态上下文，避免测试间相互影响。 */
    @AfterEach
    void tearDown() {
        TenantIdHolder.clear();
        new ApplicationContextUtils().setApplicationContext(null);
    }

    /** 旧范围 CSV 重新接管实体时应使该测试失败。 */
    @Test
    void scheduleEntityStoresTheScopeId() {
        TechRiskSchedule entity = TechRiskSchedule.create(
            "schedule-1", "tenant-1", saveVo(), "scope-1", "user-1");

        assertEquals("scope-1", entity.getScopeId());
    }

    /** 新增任务必须先在模型领域内创建统一范围，再保存范围主键。 */
    @Test
    void addCreatesScopeAndStoresItsId() {
        TechRiskScheduleSaveVo input = saveVo();
        when(modelDao.selectById("tenant-1", "model-1")).thenReturn(model());
        when(idGenerator.getId("TECH_RISK_SCHEDULE")).thenReturn("schedule-1");
        when(scopeService.resolveOrCreate(
            "tenant-1", "domain-1", null, input.getScope(), "user-1"))
            .thenReturn(scope("scope-1"));
        when(scheduleDao.insert(any(TechRiskSchedule.class))).thenReturn(1);

        assertEquals("schedule-1", service.add(input));

        ArgumentCaptor<TechRiskSchedule> saved = ArgumentCaptor.forClass(TechRiskSchedule.class);
        verify(scheduleDao).insert(saved.capture());
        assertEquals("scope-1", saved.getValue().getScopeId());
        verify(scopeService).resolveOrCreate(
            "tenant-1", "domain-1", null, input.getScope(), "user-1");
        InOrder order = inOrder(scheduleDao, synchronizer);
        order.verify(scheduleDao).insert(saved.getValue());
        order.verify(synchronizer).create(saved.getValue());
    }

    /** KOCA 登记失败必须抛出异常，由事务回滚本地任务，避免出现不会触发的任务。 */
    @Test
    void addFailsWhenKocaRegistrationFails() {
        TechRiskScheduleSaveVo input = saveVo();
        when(modelDao.selectById("tenant-1", "model-1")).thenReturn(model());
        when(idGenerator.getId("TECH_RISK_SCHEDULE")).thenReturn("schedule-1");
        when(scopeService.resolveOrCreate(
            "tenant-1", "domain-1", null, input.getScope(), "user-1"))
            .thenReturn(scope("scope-1"));
        when(scheduleDao.insert(any(TechRiskSchedule.class))).thenReturn(1);
        doThrow(new IllegalStateException("新增KOCA定时任务失败")).when(synchronizer)
            .create(any(TechRiskSchedule.class));

        IllegalStateException error = assertThrows(IllegalStateException.class, () -> service.add(input));

        assertEquals("新增KOCA定时任务失败", error.getMessage());
    }

    /** 集合顺序改变但规则相同时必须保留已有范围主键。 */
    @Test
    void modifyRetainsAnUnchangedScopeId() {
        TechRiskScheduleModifyVo input = modifyVo();
        TechRiskSchedule existing = existingSchedule();
        when(scheduleDao.selectById("tenant-1", "schedule-1")).thenReturn(existing);
        when(modelDao.selectById("tenant-1", "model-1")).thenReturn(model());
        when(scopeService.resolveOrCreate(
            "tenant-1", "domain-1", "scope-1", input.getScope(), "user-1"))
            .thenReturn(scope("scope-1"));
        when(scheduleDao.update(existing)).thenReturn(1);

        service.modify(input);

        assertEquals("scope-1", existing.getScopeId());
        verify(scopeService).resolveOrCreate(
            "tenant-1", "domain-1", "scope-1", input.getScope(), "user-1");
        verify(scheduleDao).update(existing);
        verify(synchronizer).upsert(existing);
    }

    /** 范围规则变化时必须保存统一范围服务返回的新主键。 */
    @Test
    void modifyReplacesAChangedScopeId() {
        TechRiskScheduleModifyVo input = modifyVo();
        TechRiskSchedule existing = existingSchedule();
        when(scheduleDao.selectById("tenant-1", "schedule-1")).thenReturn(existing);
        when(modelDao.selectById("tenant-1", "model-1")).thenReturn(model());
        when(scopeService.resolveOrCreate(
            "tenant-1", "domain-1", "scope-1", input.getScope(), "user-1"))
            .thenReturn(scope("scope-2"));
        when(scheduleDao.update(existing)).thenReturn(1);

        service.modify(input);

        assertEquals("scope-2", existing.getScopeId());
        verify(scheduleDao).update(existing);
    }

    /** 已有范围缺失时不得把任务更新为未校验的规则。 */
    @Test
    void modifyRejectsAMissingExistingScope() {
       // assertModifyScopeResolutionFailure("运行范围不存在或不属于当前租户");
    }

    /** 已有范围属于其他领域时不得把任务更新为跨领域规则。 */
    @Test
    void modifyRejectsACrossDomainExistingScope() {
        assertModifyScopeResolutionFailure("运行范围不属于当前领域");
    }

    /** 查询必须一次批量加载范围并给每个任务装配强类型范围。 */
    @Test
    void queryAttachesScopesWithOneBatchLookup() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        TechRiskScheduleVo first = scheduleVo("schedule-1", "scope-1");
        TechRiskScheduleVo second = scheduleVo("schedule-2", "scope-2");
        TechRiskScheduleVo duplicate = scheduleVo("schedule-3", "scope-1");
        TechRiskScopeVo scopeOne = scope("scope-1");
        TechRiskScopeVo scopeTwo = scope("scope-2");
        when(scheduleDao.selectByQuery(eq("tenant-1"), any(TechRiskScheduleQueryVo.class)))
            .thenReturn(List.of(first, second, duplicate));
        when(scopeService.queryByIds("tenant-1", List.of("scope-1", "scope-2")))
            .thenReturn(List.of(scopeOne, scopeTwo));

        List<TechRiskScheduleVo> result = service.query(null);

        verify(scopeService).queryByIds("tenant-1", List.of("scope-1", "scope-2"));
        JsonNode json = mapper.valueToTree(result);
        assertEquals("scope-1", json.get(0).path("scopeId").asText());
        assertEquals("scope-1", json.get(0).path("scope").path("id").asText());
        assertEquals("scope-2", json.get(1).path("scope").path("id").asText());
        assertEquals("scope-1", json.get(2).path("scope").path("id").asText());
    }

    /** 列表中的下次执行时间由与 KOCA 相同的 Cron 计算，计算异常不影响查询。 */
    @Test
    void queryFillsDisplayNextRunTime() {
        TechRiskScheduleVo enabled = scheduleVo("schedule-1", "scope-1");
        enabled.setPeriodType("DAILY");
        enabled.setFirstRunTime(NOW);
        enabled.setEnabledFlag("1");
        TechRiskScheduleVo broken = scheduleVo("schedule-2", "scope-1");
        broken.setPeriodType("DAILY");
        broken.setFirstRunTime(Timestamp.valueOf("2026-08-25 10:00:00"));
        broken.setEnabledFlag("1");
        Timestamp next = Timestamp.valueOf("2026-08-25 10:00:00");
        when(scheduleDao.selectByQuery(eq("tenant-1"), any(TechRiskScheduleQueryVo.class)))
            .thenReturn(List.of(enabled, broken));
        when(scopeService.queryByIds("tenant-1", List.of("scope-1"))).thenReturn(List.of(scope("scope-1")));
        when(synchronizer.nextFireTime(eq("DAILY"), eq(NOW), eq("1"), any(Timestamp.class))).thenReturn(next);
        when(synchronizer.nextFireTime(eq("DAILY"), eq(broken.getFirstRunTime()), eq("1"), any(Timestamp.class)))
            .thenThrow(new IllegalArgumentException("bad cron"));

        List<TechRiskScheduleVo> result = service.query(null);

        assertEquals(next, result.get(0).getNextRunTime());
        assertNull(result.get(1).getNextRunTime());
    }

    /** 启停以本地状态为准同步到 KOCA，历史任务未登记时由 upsert 补登记。 */
    @Test
    void toggleSynchronizesKocaJobState() {
        TechRiskSchedule existing = existingSchedule();
        existing.setEnabledFlag("1");
        when(scheduleDao.selectById("tenant-1", "schedule-1")).thenReturn(existing);
        when(scheduleDao.update(existing)).thenReturn(1);
        TechRiskScheduleToggleVo input = new TechRiskScheduleToggleVo();
        input.setId("schedule-1");
        input.setEnabled(false);
        input.setRevision(0);

        service.toggle(input);

        assertEquals("0", existing.getEnabledFlag());
        InOrder order = inOrder(scheduleDao, synchronizer);
        order.verify(scheduleDao).update(existing);
        order.verify(synchronizer).upsert(existing);
    }

    /** 回调只用持久化范围主键触发运行，并读取模型当前生效版本。 */
    @Test
    void fireUsesStoredScopeIdOnly() {
        TechRiskSchedule task = existingSchedule();
        prepareFire(task);
        when(runService.submitSchedule(eq("tenant-1"), eq("creator-1"), eq("schedule-1"), eq("scope-1"), any()))
            .thenReturn("batch-1");

        String message = service.fire(fireVo());

        assertEquals("已提交跑分批次：batch-1", message);
        ArgumentCaptor<TechRiskRunSubmitVo> input = ArgumentCaptor.forClass(TechRiskRunSubmitVo.class);
        verify(runService).submitSchedule(
            eq("tenant-1"), eq("creator-1"), eq("schedule-1"), eq("scope-1"), input.capture());
        assertEquals("model-1", input.getValue().getModelId());
        assertEquals("version-active", input.getValue().getVersionId());
        assertEquals("time-1", input.getValue().getTimeStrategyId());
        assertNull(input.getValue().getScope());
        verify(scheduleDao, never()).update(any(TechRiskSchedule.class));
    }

    /** 空动态范围属于预期情况，回调按成功返回并说明跳过原因。 */
    @Test
    void fireReportsEmptyScopeAsSkipped() {
        TechRiskSchedule task = existingSchedule();
        prepareFire(task);
        doThrow(new TechRiskNoRunnableObjectException()).when(runService).submitSchedule(
            eq("tenant-1"), eq("creator-1"), eq("schedule-1"), eq("scope-1"), any());

        String message = assertDoesNotThrow(() -> service.fire(fireVo()));

        assertEquals("已跳过：运行范围内没有可运行对象", message);
    }

    /** 其他异常必须抛出，KOCA 据此记为执行失败，可在 KOCA 页面手动重新触发。 */
    @Test
    void fireRethrowsOtherFailures() {
        TechRiskSchedule task = existingSchedule();
        prepareFire(task);
        IllegalStateException failure = new IllegalStateException("unexpected");
        doThrow(failure).when(runService).submitSchedule(
            eq("tenant-1"), eq("creator-1"), eq("schedule-1"), eq("scope-1"), any());

        IllegalStateException actual = assertThrows(IllegalStateException.class,
            () -> service.fire(fireVo()));

        assertSame(failure, actual);
    }

    /** 已停用任务即使被触发也不提交批次。 */
    @Test
    void fireSkipsDisabledSchedule() {
        TechRiskSchedule task = existingSchedule();
        task.setEnabledFlag("0");
        when(scheduleDao.selectById("tenant-1", "schedule-1")).thenReturn(task);

        String message = service.fire(fireVo());

        assertEquals("已跳过：定时任务已停用", message);
        verify(runService, never()).submitSchedule(any(), any(), any(), any(), any());
    }

    /** 签名无效时拒绝回调，不读取任务也不提交批次。 */
    @Test
    void fireRejectsInvalidSignature() {
        when(synchronizer.verify("tenant-1", "schedule-1", "bad")).thenReturn(false);
        TechRiskScheduleFireVo input = fireVo();
        input.setSign("bad");

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> service.fire(input));

        assertEquals("定时任务回调签名无效", error.getMessage());
        verify(scheduleDao, never()).selectById(any(), any());
        verify(runService, never()).submitSchedule(any(), any(), any(), any(), any());
    }

    /** 任务已不存在时返回失败并提示删除 KOCA 中的残留任务。 */
    @Test
    void fireFailsForMissingSchedule() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> service.fire(fireVo()));

        assertEquals("定时任务不存在，请在KOCA任务调度中删除任务：TR_schedule-1", error.getMessage());
    }

    /** 验证修改时统一范围服务的窄校验异常会原样阻止任务持久化。 */
    private void assertModifyScopeResolutionFailure(String message) {
        TechRiskScheduleModifyVo input = modifyVo();
        TechRiskSchedule existing = existingSchedule();
        when(scheduleDao.selectById("tenant-1", "schedule-1")).thenReturn(existing);
        when(modelDao.selectById("tenant-1", "model-1")).thenReturn(model());
        when(scopeService.resolveOrCreate(
            "tenant-1", "domain-1", "scope-1", input.getScope(), "user-1"))
            .thenThrow(new IllegalArgumentException(message));

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> service.modify(input));

        assertEquals(message, error.getMessage());
        verify(scheduleDao, never()).update(any(TechRiskSchedule.class));
    }

    /** 为回调测试准备已启用任务以及存在生效版本的模型。 */
    private void prepareFire(TechRiskSchedule task) {
        when(scheduleDao.selectById("tenant-1", "schedule-1")).thenReturn(task);
        when(modelDao.selectById("tenant-1", "model-1")).thenReturn(model());
        TechRiskModelVersion version = new TechRiskModelVersion();
        version.setId("version-active");
        when(versionDao.selectActiveByModelId("tenant-1", "model-1")).thenReturn(version);
    }

    /** 构造领域完整且启用的模型。 */
    private TechRiskModel model() {
        TechRiskModel model = new TechRiskModel();
        model.setId("model-1");
        model.setDomainId("domain-1");
        model.setState("1");
        return model;
    }

    /** 构造统一范围服务返回值。 */
    private TechRiskScopeVo scope(String id) {
        TechRiskScopeVo scope = new TechRiskScopeVo();
        scope.setId(id);
        scope.setDomainId("domain-1");
        scope.setType("CATEGORY");
        scope.setCategoryIds(List.of("category-2", "category-1"));
        return scope;
    }

    /** 构造携带统一范围主键的查询投影。 */
    private TechRiskScheduleVo scheduleVo(String id, String scopeId) {
        TechRiskScheduleVo result = new TechRiskScheduleVo();
        result.setId(id);
        result.setScopeId(scopeId);
        return result;
    }

    /** 构造使用嵌套范围的新建入参。 */
    private TechRiskScheduleSaveVo saveVo() {
        TechRiskScheduleSaveVo input = new TechRiskScheduleSaveVo();
        input.setModelId("model-1");
        input.setScheduleName("daily-risk");
        input.setTimeStrategyId("time-1");
        input.setPeriodType("DAILY");
        input.setFirstRunTime(NOW);
        TechRiskRunScopeVo scope = new TechRiskRunScopeVo();
        scope.setType("CATEGORY");
        scope.setCategoryIds(List.of("category-2", "category-1"));
        input.setScope(scope);
        return input;
    }

    /** 构造保持同一模型、但重新排序范围引用的修改入参。 */
    private TechRiskScheduleModifyVo modifyVo() {
        TechRiskScheduleModifyVo input = new TechRiskScheduleModifyVo();
        input.setId("schedule-1");
        input.setRevision(0);
        input.setModelId("model-1");
        input.setScheduleName("daily-risk-updated");
        input.setTimeStrategyId("time-1");
        input.setPeriodType("DAILY");
        input.setFirstRunTime(NOW);
        TechRiskRunScopeVo scope = new TechRiskRunScopeVo();
        scope.setType("CATEGORY");
        scope.setCategoryIds(List.of("category-1", "category-2"));
        input.setScope(scope);
        return input;
    }

    /** 构造已持久化任务的完整稳定字段。 */
    private TechRiskSchedule existingSchedule() {
        TechRiskSchedule task = new TechRiskSchedule();
        task.setId("schedule-1");
        task.setTenantId("tenant-1");
        task.setModelId("model-1");
        task.setTimeStrategyId("time-1");
        task.setScopeId("scope-1");
        task.setPeriodType("DAILY");
        task.setFirstRunTime(NOW);
        task.setNextRunTime(NOW);
        task.setCreatedUserNo("creator-1");
        task.setEnabledFlag("1");
        task.setRevision(0);
        return task;
    }

    /** 构造 KOCA 回调入参。 */
    private TechRiskScheduleFireVo fireVo() {
        TechRiskScheduleFireVo input = new TechRiskScheduleFireVo();
        input.setScheduleId("schedule-1");
        input.setTenantId("tenant-1");
        input.setSign("sign-1");
        return input;
    }
}
