/*
 * <p>文件名称: TechRiskScheduleTransactionIntegrationTest.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.dao.TechRiskModelDao;
import com.szkingdom.audit.module.techrisk.dao.TechRiskModelVersionDao;
import com.szkingdom.audit.module.techrisk.dao.TechRiskRunDao;
import com.szkingdom.audit.module.techrisk.dao.TechRiskScheduleDao;
import com.szkingdom.audit.module.techrisk.exception.TechRiskNoRunnableObjectException;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskModel;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskModelVersion;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskSchedule;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRunScopeVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRunSubmitVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskScheduleFireVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskRunOptionVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskScopeVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeStrategyVo;
import com.szkingdom.audit.module.techrisk.service.TechRiskModelService;
import com.szkingdom.audit.module.techrisk.service.TechRiskRunBatchExecutor;
import com.szkingdom.audit.module.techrisk.service.TechRiskRunService;
import com.szkingdom.audit.module.techrisk.service.TechRiskScopeService;
import com.szkingdom.audit.module.techrisk.service.TechRiskTimeStrategyService;
import com.szkingdom.koca.admin.tenant.holder.TenantIdHolder;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.context.AuthContextHolderStrategy;
import com.szkingdom.koca.auth.util.ApplicationContextUtils;
import com.szkingdom.koca.idgenerator.IdGenerator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.annotation.AnnotationTransactionAttributeSource;
import org.springframework.transaction.interceptor.TransactionInterceptor;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Timestamp;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** KOCA 回调触发跑分时运行服务事务语义的真实 Spring 代理集成测试。 */
class TechRiskScheduleTransactionIntegrationTest {

    private static final Timestamp NOW = Timestamp.valueOf("2026-08-24 10:00:00");

    private Connection connection;
    private DataSourceTransactionManager transactionManager;
    private TechRiskScheduleDao scheduleDao;
    private TechRiskScopeService scopeService;
    private TechRiskRunService runService;
    private TechRiskScheduleServiceImpl scheduleService;
    private TechRiskRunSubmitVo input;

    /** 建立真实事务拦截器与运行服务代理，回调入口经由该代理提交批次。 */
    @BeforeEach
    void setUp() throws Exception {
        // 第一步：DataSourceTransactionManager 使用真实事务状态机，连接仅隔离物理数据库。
        DataSource dataSource = mock(DataSource.class);
        connection = mock(Connection.class);
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.getAutoCommit()).thenReturn(true);
        transactionManager = new DataSourceTransactionManager(dataSource);

        // 第二步：构造真实运行服务，使调度入口只读取已有范围并在动态对象为空时抛窄异常。
        TechRiskRunDao runDao = mock(TechRiskRunDao.class);
        TechRiskModelService modelService = mock(TechRiskModelService.class);
        TechRiskTimeStrategyService timeStrategyService = mock(TechRiskTimeStrategyService.class);
        scopeService = mock(TechRiskScopeService.class);
        TechRiskRunServiceImpl runTarget = new TechRiskRunServiceImpl();
        ReflectionTestUtils.setField(runTarget, "runDao", runDao);
        ReflectionTestUtils.setField(runTarget, "modelService", modelService);
        ReflectionTestUtils.setField(runTarget, "timeStrategyService", timeStrategyService);
        ReflectionTestUtils.setField(runTarget, "scopeService", scopeService);
        ReflectionTestUtils.setField(runTarget, "executor", mock(TechRiskRunBatchExecutor.class));
        ReflectionTestUtils.setField(runTarget, "idGenerator", mock(IdGenerator.class));
        runService = transactionalProxy(runTarget, TechRiskRunService.class);

        TechRiskModel model = activeModel();
        when(modelService.queryActiveById("tenant-1", "model-1")).thenReturn(model);
        TechRiskRunOptionVo option = new TechRiskRunOptionVo();
        option.setVersionId("version-1");
        when(runDao.selectRunOptions("tenant-1", "model-1")).thenReturn(List.of(option));
        TechRiskTimeStrategyVo strategy = new TechRiskTimeStrategyVo();
        strategy.setDomainId("domain-1");
        strategy.setState("1");
        when(timeStrategyService.queryById("time-1")).thenReturn(strategy);
        when(scopeService.queryById("tenant-1", "scope-1")).thenReturn(existingScope());
        when(scopeService.resolveObjects("tenant-1", "domain-1", "scope-1"))
            .thenReturn(Collections.emptyList());

        // 第三步：构造真实回调入口；回调本身不开启事务，只经由运行服务事务代理提交批次。
        scheduleDao = mock(TechRiskScheduleDao.class);
        TechRiskModelDao modelDao = mock(TechRiskModelDao.class);
        TechRiskModelVersionDao versionDao = mock(TechRiskModelVersionDao.class);
        TechRiskKocaJobSynchronizer synchronizer = mock(TechRiskKocaJobSynchronizer.class);
        when(synchronizer.verify(any(), any(), any())).thenReturn(true);
        scheduleService = new TechRiskScheduleServiceImpl();
        ReflectionTestUtils.setField(scheduleService, "scheduleDao", scheduleDao);
        ReflectionTestUtils.setField(scheduleService, "modelDao", modelDao);
        ReflectionTestUtils.setField(scheduleService, "versionDao", versionDao);
        ReflectionTestUtils.setField(scheduleService, "runService", runService);
        ReflectionTestUtils.setField(scheduleService, "kocaJobSynchronizer", synchronizer);
        when(scheduleDao.selectById("tenant-1", "schedule-1")).thenReturn(schedule());
        when(modelDao.selectById("tenant-1", "model-1")).thenReturn(model);
        TechRiskModelVersion version = new TechRiskModelVersion();
        version.setId("version-1");
        when(versionDao.selectActiveByModelId("tenant-1", "model-1")).thenReturn(version);

        // 第四步：手动入口继续从可信线程上下文取租户和用户，用于验证其原有回滚语义。
        TenantIdHolder.setTenantId("tenant-1");
        TrustedPrincipal principal = new TrustedPrincipal();
        principal.setUserNo("user-1");
        AuthContextHolderStrategy holderStrategy = () -> principal;
        ApplicationContext applicationContext = mock(ApplicationContext.class);
        when(applicationContext.getBean(AuthContextHolderStrategy.class)).thenReturn(holderStrategy);
        new ApplicationContextUtils().setApplicationContext(applicationContext);
        input = submitInput();
    }

    /** 清理框架静态可信上下文。 */
    @AfterEach
    void tearDown() {
        TenantIdHolder.clear();
        new ApplicationContextUtils().setApplicationContext(null);
    }

    /** 定时回调遇到空范围时运行服务按 noRollbackFor 提交事务，回调返回跳过说明。 */
    @Test
    void emptyScheduledScopeCommitsAndIsReportedAsSkipped() throws Exception {
        String message = assertDoesNotThrow(() -> scheduleService.fire(fireVo()));

        assertEquals("已跳过：运行范围内没有可运行对象", message);
        verify(connection).commit();
        verify(connection, never()).rollback();
        verify(scopeService).queryById("tenant-1", "scope-1");
        verify(scopeService, never()).resolveOrCreate(any(), any(), any(), any(), any());
        verify(scheduleDao, never()).update(any(TechRiskSchedule.class));
    }

    /** 普通运行异常必须回滚运行服务事务并抛给 KOCA 记为失败。 */
    @Test
    void otherScheduledFailureRollsBack() throws Exception {
        when(scopeService.resolveObjects("tenant-1", "domain-1", "scope-1"))
            .thenThrow(new IllegalStateException("unexpected"));

        assertThrows(IllegalStateException.class, () -> scheduleService.fire(fireVo()));

        verify(connection).rollback();
        verify(connection, never()).commit();
    }

    /** 手动提交的空范围仍必须按原事务规则回滚。 */
    @Test
    void emptyManualScopeStillRollsBack() throws Exception {
        when(scopeService.resolveOrCreate(
            "tenant-1", "domain-1", null, input.getScope(), "user-1"))
            .thenReturn(existingScope());

        assertThrows(TechRiskNoRunnableObjectException.class, () -> runService.submit(input));

        verify(connection).rollback();
        verify(connection, never()).commit();
    }

    /** 使用 Spring TransactionInterceptor 为目标类建立基于其真实注解的事务代理。 */
    @SuppressWarnings("unchecked")
    private <T> T transactionalProxy(Object target, Class<T> requiredType) {
        // 注解属性源读取生产方法的 rollbackFor/noRollbackFor，代理参与同一线程事务。
        TransactionInterceptor interceptor = new TransactionInterceptor();
        interceptor.setTransactionManager(transactionManager);
        interceptor.setTransactionAttributeSource(new AnnotationTransactionAttributeSource());
        ProxyFactory factory = new ProxyFactory(target);
        factory.setProxyTargetClass(true);
        factory.addAdvice(interceptor);
        return (T) requiredType.cast(factory.getProxy());
    }

    /** 构造启用且具有稳定领域的模型。 */
    private TechRiskModel activeModel() {
        TechRiskModel model = new TechRiskModel();
        model.setId("model-1");
        model.setDomainId("domain-1");
        model.setState("1");
        return model;
    }

    /** 构造调度读取的已有不可变范围。 */
    private TechRiskScopeVo existingScope() {
        TechRiskScopeVo scope = new TechRiskScopeVo();
        scope.setId("scope-1");
        scope.setDomainId("domain-1");
        scope.setType("ALL");
        scope.setCategoryIds(Collections.emptyList());
        scope.setSceneIds(Collections.emptyList());
        return scope;
    }

    /** 构造手动提交使用的嵌套范围协议。 */
    private TechRiskRunSubmitVo submitInput() {
        TechRiskRunScopeVo scope = new TechRiskRunScopeVo();
        scope.setType("ALL");
        TechRiskRunSubmitVo result = new TechRiskRunSubmitVo();
        result.setModelId("model-1");
        result.setVersionId("version-1");
        result.setTimeStrategyId("time-1");
        result.setScope(scope);
        return result;
    }

    /** 构造已启用且引用已有统一范围的任务。 */
    private TechRiskSchedule schedule() {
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
        return input;
    }
}
