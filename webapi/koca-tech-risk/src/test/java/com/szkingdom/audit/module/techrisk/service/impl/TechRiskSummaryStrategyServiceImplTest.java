/*
 * <p>文件名称: TechRiskSummaryStrategyServiceImplTest.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.dao.TechRiskSummaryStrategyDao;
import com.szkingdom.audit.module.techrisk.handler.summary.TechRiskSummaryStrategyHandler;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskSummaryStrategy;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskSummaryStrategyAddVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskSummaryStrategyQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskSummaryStrategyVo;
import com.szkingdom.audit.module.techrisk.service.TechRiskDomainService;
import com.szkingdom.koca.admin.tenant.holder.TenantIdHolder;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.context.AuthContextHolderStrategy;
import com.szkingdom.koca.auth.util.ApplicationContextUtils;
import com.szkingdom.koca.idgenerator.IdGenerator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationContext;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** 汇总策略主档服务的服务端信任边界测试。 */
class TechRiskSummaryStrategyServiceImplTest {

    private TechRiskSummaryStrategyDao strategyDao;
    private IdGenerator idGenerator;
    private TechRiskSummaryStrategyServiceImpl service;

    /** 初始化可信上下文、DAO和处理器注册表。 */
    @BeforeEach
    void setUp() {
        strategyDao = mock(TechRiskSummaryStrategyDao.class);
        idGenerator = mock(IdGenerator.class);
        TechRiskDomainService domainService = mock(TechRiskDomainService.class);
        TechRiskSummaryStrategyHandler handler = mock(TechRiskSummaryStrategyHandler.class);
        service = new TechRiskSummaryStrategyServiceImpl();
        ReflectionTestUtils.setField(service, "strategyDao", strategyDao);
        ReflectionTestUtils.setField(service, "domainService", domainService);
        ReflectionTestUtils.setField(service, "idGenerator", idGenerator);
        ReflectionTestUtils.setField(service, "summaryStrategyHandlers", Map.of(
            "sceneHandler", handler,
            "allHandler", handler,
            "regionHandler", handler));

        TenantIdHolder.setTenantId("TENANT");
        TrustedPrincipal principal = new TrustedPrincipal();
        principal.setUserNo("USER");
        AuthContextHolderStrategy holderStrategy = () -> principal;
        ApplicationContext applicationContext = mock(ApplicationContext.class);
        when(applicationContext.getBean(AuthContextHolderStrategy.class)).thenReturn(holderStrategy);
        new ApplicationContextUtils().setApplicationContext(applicationContext);
    }

    /** 清理静态租户及认证上下文，避免测试互相污染。 */
    @AfterEach
    void tearDown() {
        TenantIdHolder.clear();
        new ApplicationContextUtils().setApplicationContext(null);
    }

    /** 新增策略必须使用可信租户、可信用户和服务端生成的主键。 */
    @Test
    void addBuildsTrustedPersistenceRecord() {
        TechRiskSummaryStrategyAddVo addVo = addVo(null, "场景汇总", "sceneHandler");
        when(idGenerator.getId("TECH_RISK_SUMMARY_STRATEGY")).thenReturn("S1");
        when(strategyDao.insert(any(TechRiskSummaryStrategyVo.class))).thenReturn(1);

        assertEquals("S1", service.add(addVo));

        ArgumentCaptor<TechRiskSummaryStrategyVo> captor =
            ArgumentCaptor.forClass(TechRiskSummaryStrategyVo.class);
        verify(strategyDao).insert(captor.capture());
        TechRiskSummaryStrategyVo saved = captor.getValue();
        assertEquals("TENANT", saved.getTenantId());
        assertEquals("USER", saved.getCreatedUserNo());
        assertEquals("sceneHandler", saved.getHandlerCode());
        assertNull(saved.getDomainId());
    }

    /** 非租户模式下允许使用空租户上下文查询策略。 */
    @Test
    void queryAllowsMissingTenantContextInNonTenantMode() {
        TenantIdHolder.clear();
        TechRiskSummaryStrategyQueryVo queryVo = new TechRiskSummaryStrategyQueryVo();
        when(strategyDao.selectByQuery(null, queryVo)).thenReturn(List.of());

        assertEquals(List.of(), service.query(queryVo));

        verify(strategyDao).selectByQuery(null, queryVo);
    }

    /** 未注册的Handler不能进入策略主档。 */
    @Test
    void addRejectsUnregisteredHandlerBeforePersistence() {
        TechRiskSummaryStrategyAddVo addVo = addVo(null, "未知汇总", "missingHandler");

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> service.add(addVo));

        assertEquals("未注册的汇总策略处理类：missingHandler", error.getMessage());
        verifyNoInteractions(strategyDao, idGenerator);
    }

    /** 同一租户和领域范围内的策略名称不能重复。 */
    @Test
    void addRejectsDuplicateNameInSameScope() {
        TechRiskSummaryStrategyAddVo addVo = addVo(null, "场景汇总", "sceneHandler");
        when(strategyDao.selectByScopeAndName("TENANT", null, "场景汇总"))
            .thenReturn(record("EXISTING", null, "场景汇总", "sceneHandler", "1"));

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> service.add(addVo));

        assertEquals("汇总策略名称已存在", error.getMessage());
        verify(strategyDao, never()).insert(any());
    }

    /** 模型保存解析策略时保留客户端ID顺序，同时快照排序号沿用服务端主档。 */
    @Test
    void resolveEnabledSnapshotsPreservesRequestedOrderAndServerFields() {
        TechRiskSummaryStrategyVo generic = record("ALL", null, "全部机构", "allHandler", "1");
        TechRiskSummaryStrategyVo domain = record("REGION", "D1", "证监局", "regionHandler", "1");
        when(strategyDao.selectByIds("TENANT", List.of("REGION", "ALL")))
            .thenReturn(List.of(generic, domain));
        generic.setSortNo(10);
        domain.setSortNo(40);

        List<TechRiskSummaryStrategy> snapshots = service.resolveEnabledSnapshots(
            List.of("REGION", "ALL"), "D1");

        assertEquals(List.of("REGION", "ALL"), snapshots.stream()
            .map(TechRiskSummaryStrategy::getId).toList());
        assertEquals(List.of("证监局", "全部机构"), snapshots.stream()
            .map(TechRiskSummaryStrategy::getStrategyName).toList());
        assertEquals(List.of("regionHandler", "allHandler"), snapshots.stream()
            .map(TechRiskSummaryStrategy::getHandlerCode).toList());
        assertEquals(List.of(40, 10), snapshots.stream()
            .map(TechRiskSummaryStrategy::getSortNo).toList());
    }

    /** 同一模型版本不得重复配置相同汇总策略。 */
    @Test
    void resolveEnabledSnapshotsRejectsDuplicateIdsBeforeQuery() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> service.resolveEnabledSnapshots(List.of("ALL", "ALL"), "D1"));

        assertEquals("模型汇总策略不能重复：ALL", error.getMessage());
        verifyNoInteractions(strategyDao);
    }

    /** 领域专属策略只能配置到所属领域，通用策略则允许所有领域。 */
    @Test
    void resolveEnabledSnapshotsRejectsStrategyFromAnotherDomain() {
        TechRiskSummaryStrategyVo otherDomain = record(
            "REGION", "D2", "证监局", "regionHandler", "1");
        when(strategyDao.selectByIds("TENANT", List.of("REGION")))
            .thenReturn(List.of(otherDomain));

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> service.resolveEnabledSnapshots(List.of("REGION"), "D1"));

        assertEquals("汇总策略不属于模型领域：证监局", error.getMessage());
    }

    /** 构建新增策略测试入参。 */
    private TechRiskSummaryStrategyAddVo addVo(String domainId, String name, String handlerCode) {
        TechRiskSummaryStrategyAddVo addVo = new TechRiskSummaryStrategyAddVo();
        addVo.setDomainId(domainId);
        addVo.setStrategyName(name);
        addVo.setHandlerCode(handlerCode);
        addVo.setSortNo(0);
        addVo.setState("1");
        return addVo;
    }

    /** 构建服务端策略主档测试记录。 */
    private TechRiskSummaryStrategyVo record(String id, String domainId, String name,
        String handlerCode, String state) {
        TechRiskSummaryStrategyVo record = new TechRiskSummaryStrategyVo();
        record.setId(id);
        record.setTenantId("TENANT");
        record.setDomainId(domainId);
        record.setStrategyName(name);
        record.setHandlerCode(handlerCode);
        record.setState(state);
        record.setSortNo(0);
        return record;
    }
}
