/*
 * <p>文件名称: TechRiskScopeServiceImplTest.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.dao.TechRiskScopeDao;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObject;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskScope;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskScopeItem;
import com.szkingdom.audit.module.techrisk.pojo.constant.TechRiskRunScopeType;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRunScopeVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskScopeVo;
import com.szkingdom.koca.idgenerator.IdGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** 科技风险统一运行范围持久化、校验与动态解析测试。 */
class TechRiskScopeServiceImplTest {

    private static final Timestamp CREATED_TIME = Timestamp.valueOf("2026-08-21 10:00:00");

    private TechRiskScopeDao scopeDao;
    private IdGenerator idGenerator;
    private TechRiskScopeServiceImpl service;

    /** 创建仅隔离数据库和主键生成器的真实范围服务。 */
    @BeforeEach
    void setUp() {
        // 第一步：隔离外部数据访问与全局主键生成器。
        scopeDao = mock(TechRiskScopeDao.class);
        idGenerator = mock(IdGenerator.class);
        when(scopeDao.insert(any())).thenReturn(1);
        when(scopeDao.insertItems(any())).thenAnswer(invocation ->
            ((List<?>) invocation.getArgument(0)).size());
        // 第二步：注入真实服务，确保断言覆盖范围业务分支。
        service = new TechRiskScopeServiceImpl();
        ReflectionTestUtils.setField(service, "scopeDao", scopeDao);
        ReflectionTestUtils.setField(service, "idGenerator", idGenerator);
    }

    /** 验证创建分类范围时一次性拒绝无效或跨领域引用。 */
    @Test
    void createRejectsCrossDomainCategoryReferences() {
        when(scopeDao.selectActiveCategoryIds("domain-1", List.of("c-1", "c-2")))
            .thenReturn(List.of("c-1"));

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> service.resolveOrCreate("tenant-1", "domain-1", null,
                scope("CATEGORY", List.of("c-1", "c-2"), List.of()), "user-1"));

        assertEquals("分类范围包含无效或不属于当前领域的项", error.getMessage());
        verify(scopeDao, never()).insert(any());
        verify(scopeDao, times(1)).selectActiveCategoryIds("domain-1", List.of("c-1", "c-2"));
    }

    /** 验证创建场景范围时一次性拒绝无效或跨领域引用。 */
    @Test
    void createRejectsCrossDomainSceneReferences() {
        when(scopeDao.selectActiveSceneIds("domain-1", List.of("s-1", "s-2")))
            .thenReturn(List.of("s-1"));

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> service.resolveOrCreate("tenant-1", "domain-1", null,
                scope("SCENE", List.of(), List.of("s-1", "s-2")), "user-1"));

        assertEquals("场景范围包含无效或不属于当前领域的项", error.getMessage());
        verify(scopeDao, never()).insert(any());
        verify(scopeDao, times(1)).selectActiveSceneIds("domain-1", List.of("s-1", "s-2"));
    }

    /** 验证全量规则仅创建范围主表且不申请或写入范围项。 */
    @Test
    void allScopeCreatesNoItems() {
        when(idGenerator.getId("TECH_RISK_SCOPE")).thenReturn("scope-new");

        TechRiskScopeVo result = service.resolveOrCreate("tenant-1", "domain-1", null,
            scope("ALL", List.of(), List.of()), "user-1");

        assertEquals("scope-new", result.getId());
        assertEquals("ALL", result.getType());
        assertTrue(result.getCategoryIds().isEmpty());
        assertTrue(result.getSceneIds().isEmpty());
        verify(idGenerator, never()).getIdList(any(), any(Integer.class));
        verify(scopeDao, never()).insertItems(any());
    }

    /** 验证跑分链路允许创建并读取空租户范围。 */
    @Test
    void nullTenantScopeCanBeCreatedAndLoaded() {
        when(idGenerator.getId("TECH_RISK_SCOPE")).thenReturn("scope-null-tenant");
        when(scopeDao.selectById(null, "scope-null-tenant"))
            .thenReturn(root("scope-null-tenant", null, "domain-1", "ALL"));
        when(scopeDao.selectItems(List.of("scope-null-tenant"))).thenReturn(List.of());

        TechRiskScopeVo created = service.resolveOrCreate(null, "domain-1", null,
            scope("ALL", List.of(), List.of()), "user-1");
        TechRiskScopeVo loaded = service.queryById(null, created.getId());

        assertEquals("scope-null-tenant", loaded.getId());
        assertEquals("ALL", loaded.getType());
    }

    /** 验证已有范围与归一化后的输入相同就直接复用主键。 */
    @Test
    void unchangedExistingRuleIsReused() {
        when(scopeDao.selectById("tenant-1", "scope-1"))
            .thenReturn(root("scope-1", "tenant-1", "domain-1", "CATEGORY"));
        when(scopeDao.selectItems(List.of("scope-1")))
            .thenReturn(List.of(item("scope-1", "c-1"), item("scope-1", "c-2")));

        TechRiskScopeVo result = service.resolveOrCreate("tenant-1", "domain-1", "scope-1",
            scope("CATEGORY", List.of(" c-2 ", "c-1", "c-2"), List.of()), "user-1");

        assertEquals("scope-1", result.getId());
        verify(scopeDao, never()).insert(any());
    }

    /** 验证已有范围规则变化时创建新范围且不改写旧规则。 */
    @Test
    void changedExistingRuleCreatesNewScope() {
        when(scopeDao.selectById("tenant-1", "scope-1"))
            .thenReturn(root("scope-1", "tenant-1", "domain-1", "CATEGORY"));
        when(scopeDao.selectItems(List.of("scope-1")))
            .thenReturn(List.of(item("scope-1", "c-1")));
        when(scopeDao.selectActiveCategoryIds("domain-1", List.of("c-2")))
            .thenReturn(List.of("c-2"));
        when(idGenerator.getId("TECH_RISK_SCOPE")).thenReturn("scope-new");
        when(idGenerator.getIdList("TECH_RISK_SCOPE_ITEM", 1)).thenReturn(List.of("item-new"));

        TechRiskScopeVo result = service.resolveOrCreate("tenant-1", "domain-1", "scope-1",
            scope("CATEGORY", List.of("c-2"), List.of()), "user-1");

        assertEquals("scope-new", result.getId());
        assertEquals(List.of("c-2"), result.getCategoryIds());
        verify(scopeDao, times(1)).insert(any(TechRiskScope.class));
        verify(scopeDao, times(1)).insertItems(any());
    }

    /** 验证 JDBC 批量成功但不报告行数时仍完成不可变范围创建。 */
    @Test
    void batchSuccessNoInfoStillCreatesScope() {
        when(scopeDao.selectActiveCategoryIds("domain-1", List.of("c-1")))
            .thenReturn(List.of("c-1"));
        when(idGenerator.getId("TECH_RISK_SCOPE")).thenReturn("scope-new");
        when(idGenerator.getIdList("TECH_RISK_SCOPE_ITEM", 1)).thenReturn(List.of("item-new"));
        doReturn(Statement.SUCCESS_NO_INFO).when(scopeDao).insertItems(any());

        TechRiskScopeVo result = service.resolveOrCreate("tenant-1", "domain-1", null,
            scope("CATEGORY", List.of("c-1"), List.of()), "user-1");

        assertEquals("scope-new", result.getId());
        assertEquals(List.of("c-1"), result.getCategoryIds());
    }

    /** 验证范围明细批量写入异常原样传播给事务边界。 */
    @Test
    void batchInsertExceptionPropagates() {
        when(scopeDao.selectActiveCategoryIds("domain-1", List.of("c-1")))
            .thenReturn(List.of("c-1"));
        when(idGenerator.getId("TECH_RISK_SCOPE")).thenReturn("scope-new");
        when(idGenerator.getIdList("TECH_RISK_SCOPE_ITEM", 1)).thenReturn(List.of("item-new"));
        IllegalStateException failure = new IllegalStateException("batch insert failed");
        doThrow(failure).when(scopeDao).insertItems(any());

        IllegalStateException error = assertThrows(IllegalStateException.class,
            () -> service.resolveOrCreate("tenant-1", "domain-1", null,
                scope("CATEGORY", List.of("c-1"), List.of()), "user-1"));

        assertSame(failure, error);
    }

    /** 验证指定的已有范围不存在或属于其他租户时拒绝继续创建。 */
    @Test
    void missingOrCrossTenantExistingScopeFails() {
        when(scopeDao.selectById("tenant-1", "scope-other-tenant")).thenReturn(null);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> service.resolveOrCreate("tenant-1", "domain-1", "scope-other-tenant",
                scope("ALL", List.of(), List.of()), "user-1"));

        assertEquals("运行范围不存在或不属于当前租户", error.getMessage());
        verify(scopeDao, never()).insert(any());
    }

    /** 验证已有范围不能跨领域复用或作为新建依据。 */
    @Test
    void crossDomainExistingScopeFails() {
        when(scopeDao.selectById("tenant-1", "scope-1"))
            .thenReturn(root("scope-1", "tenant-1", "domain-2", "ALL"));

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> service.resolveOrCreate("tenant-1", "domain-1", "scope-1",
                scope("ALL", List.of(), List.of()), "user-1"));

        assertEquals("运行范围不属于当前领域", error.getMessage());
        verify(scopeDao, never()).insert(any());
    }

    /** 验证按类型批量查询只加载一次全部范围项并按各自主键装配。 */
    @Test
    void queryByTypeAssemblesItemsWithOneSelectItemsCall() {
        when(scopeDao.selectByType("tenant-1", "domain-1", TechRiskRunScopeType.CATEGORY))
            .thenReturn(List.of(
                root("scope-1", "tenant-1", "domain-1", "CATEGORY"),
                root("scope-2", "tenant-1", "domain-1", "CATEGORY")));
        when(scopeDao.selectItems(List.of("scope-1", "scope-2"))).thenReturn(List.of(
            item("scope-1", "c-1"),
            item("scope-2", "c-2"),
            item("scope-2", "c-3")));

        List<TechRiskScopeVo> result = service.queryByType(
            "tenant-1", "domain-1", TechRiskRunScopeType.CATEGORY);

        assertEquals(List.of("c-1"), result.get(0).getCategoryIds());
        assertEquals(List.of("c-2", "c-3"), result.get(1).getCategoryIds());
        verify(scopeDao, times(1)).selectItems(List.of("scope-1", "scope-2"));
    }

    /** 验证全量范围每次执行都重新查询当前有效对象而不缓存旧结果。 */
    @Test
    void allResolutionRequeriesCurrentObjectsEachCall() {
        when(scopeDao.selectById("tenant-1", "scope-1"))
            .thenReturn(root("scope-1", "tenant-1", "domain-1", "ALL"));
        when(scopeDao.selectItems(List.of("scope-1"))).thenReturn(List.of());
        when(scopeDao.selectAllObjects("domain-1"))
            .thenReturn(List.of(object("o-1")))
            .thenReturn(List.of(object("o-1"), object("o-2")));

        List<TechRiskObject> first = service.resolveObjects("tenant-1", "domain-1", "scope-1");
        List<TechRiskObject> second = service.resolveObjects("tenant-1", "domain-1", "scope-1");

        assertEquals(List.of("o-1"), first.stream().map(TechRiskObject::getId).toList());
        assertEquals(List.of("o-1", "o-2"), second.stream().map(TechRiskObject::getId).toList());
        verify(scopeDao, times(2)).selectAllObjects("domain-1");
    }

    /** 验证分类执行解析直接忽略已失效引用并保留当前有效对象。 */
    @Test
    void categoryResolutionIgnoresInactiveReferences() {
        when(scopeDao.selectById("tenant-1", "scope-1"))
            .thenReturn(root("scope-1", "tenant-1", "domain-1", "CATEGORY"));
        when(scopeDao.selectItems(List.of("scope-1"))).thenReturn(List.of(
            item("scope-1", "c-active"),
            item("scope-1", "c-inactive")));
        when(scopeDao.selectObjectsByCategories("domain-1", List.of("c-active", "c-inactive")))
            .thenReturn(List.of(object("o-1")));

        List<TechRiskObject> result = service.resolveObjects(
            "tenant-1", "domain-1", "scope-1");

        assertEquals(List.of("o-1"), result.stream().map(TechRiskObject::getId).toList());
    }

    /** 验证场景执行忽略失效引用并按首次出现顺序去重对象。 */
    @Test
    void sceneResolutionIgnoresInactiveReferencesAndDeduplicatesObjects() {
        when(scopeDao.selectById("tenant-1", "scope-1"))
            .thenReturn(root("scope-1", "tenant-1", "domain-1", "SCENE"));
        when(scopeDao.selectItems(List.of("scope-1"))).thenReturn(List.of(
            item("scope-1", "s-active"),
            item("scope-1", "s-inactive")));
        when(scopeDao.selectObjectsByScenes("domain-1", List.of("s-active", "s-inactive")))
            .thenReturn(List.of(object("o-1"), object("o-1"), object("o-2")));

        List<TechRiskObject> result = service.resolveObjects(
            "tenant-1", "domain-1", "scope-1");

        assertEquals(List.of("o-1", "o-2"),
            result.stream().map(TechRiskObject::getId).toList());
    }

    /** 构造服务入口使用的嵌套范围协议。 */
    private TechRiskRunScopeVo scope(String type, List<String> categoryIds, List<String> sceneIds) {
        // 第一步：集中提供范围类型及两类互斥引用。
        TechRiskRunScopeVo input = new TechRiskRunScopeVo();
        input.setType(type);
        input.setCategoryIds(categoryIds);
        input.setSceneIds(sceneIds);
        return input;
    }

    /** 构造数据库范围主表投影。 */
    private TechRiskScopeDao.ScopeRecord root(String id, String tenantId, String domainId,
        String scopeType) {
        // 第一步：提供完整可信归属和审计字段，模拟真实持久化行。
        TechRiskScopeDao.ScopeRecord record = new TechRiskScopeDao.ScopeRecord();
        record.setId(id);
        record.setTenantId(tenantId);
        record.setDomainId(domainId);
        record.setScopeType(scopeType);
        record.setCreatedUserNo("user-created");
        record.setGmtCreated(CREATED_TIME);
        return record;
    }

    /** 构造数据库范围项投影。 */
    private TechRiskScopeDao.ScopeItemRecord item(String scopeId, String referenceId) {
        // 第一步：提供四列表结构中范围装配所需的主键、范围、引用和创建时间。
        TechRiskScopeDao.ScopeItemRecord record = new TechRiskScopeDao.ScopeItemRecord();
        record.setId(scopeId + "-" + referenceId);
        record.setScopeId(scopeId);
        record.setReferenceId(referenceId);
        record.setGmtCreated(CREATED_TIME);
        return record;
    }

    /** 构造解析结果中的当前有效对象。 */
    private TechRiskObject object(String id) {
        // 第一步：对象标识是动态解析与稳定去重的业务依据。
        TechRiskObject object = new TechRiskObject();
        object.setId(id);
        object.setDomainId("domain-1");
        object.setState("1");
        return object;
    }
}
