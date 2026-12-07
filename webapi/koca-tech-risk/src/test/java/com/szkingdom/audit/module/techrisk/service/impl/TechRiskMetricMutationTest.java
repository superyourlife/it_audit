/*
 * <p>文件名称: TechRiskMetricMutationTest.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.dao.TechRiskMetricDao;
import com.szkingdom.audit.module.techrisk.dao.TechRiskDomainDao;
import com.szkingdom.audit.module.techrisk.dao.TechRiskModelVersionDao;
import com.szkingdom.audit.module.techrisk.handler.metric.TechRiskMetricHandler;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskDomain;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskMetricDelVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskMetricModifyVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskDomainVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricImpactVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricMutationResultVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricTypeVo;
import com.szkingdom.audit.module.techrisk.service.TechRiskDomainService;
import com.szkingdom.audit.module.techrisk.service.TechRiskMetricDependencyService;
import com.szkingdom.audit.module.techrisk.service.TechRiskMetricTypeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** 指标失效对激活模型的两阶段确认协议测试。 */
class TechRiskMetricMutationTest {

    private TechRiskMetricDao metricDao;
    private TechRiskModelVersionDao versionDao;
    private TechRiskMetricDependencyService dependencyService;
    private TechRiskMetricServiceImpl service;
    private TechRiskMetric existing;
    private TechRiskMetric dependent;

    /** 创建真实指标服务并隔离数据库及处理器边界。 */
    @BeforeEach
    void setUp() {
        metricDao = mock(TechRiskMetricDao.class);
        versionDao = mock(TechRiskModelVersionDao.class);
        dependencyService = mock(TechRiskMetricDependencyService.class);
        TechRiskDomainDao domainDao = mock(TechRiskDomainDao.class);
        TechRiskDomainService domainService = mock(TechRiskDomainService.class);
        TechRiskMetricTypeService typeService = mock(TechRiskMetricTypeService.class);
        TechRiskMetricHandler handler = mock(TechRiskMetricHandler.class);
        service = new TechRiskMetricServiceImpl();
        ReflectionTestUtils.setField(service, "techRiskMetricDao", metricDao);
        ReflectionTestUtils.setField(service, "techRiskDomainDao", domainDao);
        ReflectionTestUtils.setField(service, "domainService", domainService);
        ReflectionTestUtils.setField(service, "metricTypeService", typeService);
        ReflectionTestUtils.setField(service, "metricDependencyService", dependencyService);
        ReflectionTestUtils.setField(service, "modelVersionDao", versionDao);
        ReflectionTestUtils.setField(service, "metricHandlers", Map.of(
            "newHandler", handler, "oldHandler", handler));

        TechRiskDomainVo domain = new TechRiskDomainVo();
        domain.setId("D1");
        domain.setDomainCode("DOMAIN_CODE");
        domain.setState("1");
        when(domainService.queryById("D1")).thenReturn(domain);
        when(domainDao.selectById("D1")).thenReturn(new TechRiskDomain());
        TechRiskMetricTypeVo type = new TechRiskMetricTypeVo();
        type.setId("T1");
        type.setDomainId("D1");
        type.setState("1");
        type.setTypeUsage(1);
        when(typeService.queryById("T1")).thenReturn(type);
        when(handler.getSupportedDomainCodes()).thenReturn(Set.of("DOMAIN_CODE"));

        existing = metric("M1", "BASE", "oldHandler");
        dependent = metric("M2", "CALC", null);
        dependent.setSourceType("FORMULA");
        dependent.setFormulaContent("BASE + 1");
        when(metricDao.selectById("M1")).thenReturn(existing);
        when(dependencyService.resolveInvalidatedMetrics("D1", existing))
            .thenReturn(List.of(dependent));
    }

    /** 未确认的高影响修改必须返回清单且不产生任何数据库写入。 */
    @Test
    void returnsImpactWithoutWritingWhenConfirmationIsRequired() {
        when(versionDao.selectActiveMetricImpacts(List.of("M1", "M2")))
            .thenReturn(List.of(impact()));

        TechRiskMetricMutationResultVo result = service.modify(changeHandler(false));

        assertTrue(result.isConfirmationRequired());
        assertFalse(result.isChanged());
        assertEquals("模型A", result.getImpacts().get(0).getModelName());
        verify(metricDao, never()).update(any());
        verify(metricDao, never()).updateVerifyStatuses(anyList());
    }

    /** 客户确认后必须重新查询影响并原子写入目标及级联待验证状态。 */
    @Test
    void forcedModifyRechecksImpactAndPersistsPendingStates() {
        when(versionDao.selectActiveMetricImpacts(List.of("M1", "M2")))
            .thenReturn(List.of(impact()));
        when(metricDao.update(existing)).thenReturn(1);
        when(metricDao.updateVerifyStatuses(List.of(dependent))).thenReturn(1);

        TechRiskMetricMutationResultVo result = service.modify(changeHandler(true));

        assertTrue(result.isChanged());
        assertFalse(result.isConfirmationRequired());
        assertEquals("PENDING", existing.getVerifyStatus());
        assertEquals("PENDING", dependent.getVerifyStatus());
        verify(versionDao).selectActiveMetricImpacts(List.of("M1", "M2"));
        verify(metricDao).update(existing);
        verify(metricDao).updateVerifyStatuses(List.of(dependent));
    }

    /** 修改接口直接请求作废也不能绕过激活模型影响确认。 */
    @Test
    void modifyToObsoleteRequiresTheSameImpactConfirmation() {
        when(versionDao.selectActiveMetricImpacts(List.of("M1", "M2")))
            .thenReturn(List.of(impact()));
        TechRiskMetricModifyVo input = changeHandler(false);
        input.setHandlerCode("oldHandler");
        input.setState("0");

        TechRiskMetricMutationResultVo result = service.modify(input);

        assertTrue(result.isConfirmationRequired());
        assertTrue(existing.isActive());
        verify(metricDao, never()).update(any());
        verify(metricDao, never()).updateVerifyStatuses(anyList());
    }

    /** 未确认作废影响激活模型时必须返回清单且保持指标启用。 */
    @Test
    void returnsImpactWithoutWritingWhenDeleteRequiresConfirmation() {
        when(versionDao.selectActiveMetricImpacts(List.of("M1", "M2")))
            .thenReturn(List.of(impact()));

        TechRiskMetricMutationResultVo result = service.remove(delete(false));

        assertTrue(result.isConfirmationRequired());
        assertTrue(existing.isActive());
        verify(metricDao, never()).deactivate(any());
        verify(metricDao, never()).updateVerifyStatuses(anyList());
    }

    /** 确认作废后必须重查影响并级联失效下游公式指标。 */
    @Test
    void forcedDeleteDeactivatesTargetAndPersistsDependentPendingStates() {
        when(versionDao.selectActiveMetricImpacts(List.of("M1", "M2")))
            .thenReturn(List.of(impact()));
        when(metricDao.deactivate(existing)).thenReturn(1);
        when(metricDao.updateVerifyStatuses(List.of(dependent))).thenReturn(1);

        TechRiskMetricMutationResultVo result = service.remove(delete(true));

        assertTrue(result.isChanged());
        assertFalse(existing.isActive());
        assertEquals("PENDING", existing.getVerifyStatus());
        assertEquals("PENDING", dependent.getVerifyStatus());
        verify(metricDao).deactivate(existing);
        verify(metricDao).updateVerifyStatuses(List.of(dependent));
    }

    /** 恢复作废指标时只恢复生命周期并强制回到待验证状态。 */
    @Test
    void restoresObsoleteMetricAsPendingVerification() {
        existing.setState("0");
        existing.setVerifyStatus("PENDING");
        when(metricDao.selectById("M1")).thenReturn(existing);
        when(metricDao.reactivate(existing)).thenReturn(1);

        TechRiskMetricMutationResultVo result = service.restore(delete(false));

        assertTrue(result.isChanged());
        assertTrue(existing.isActive());
        assertEquals("PENDING", existing.getVerifyStatus());
        verify(metricDao).reactivate(existing);
    }

    private TechRiskMetricModifyVo changeHandler(boolean force) {
        TechRiskMetricModifyVo input = new TechRiskMetricModifyVo();
        input.setId("M1");
        input.setRevision(2);
        input.setDomainId("D1");
        input.setTypeId("T1");
        input.setMetricName("基础指标");
        input.setMetricCode("BASE");
        input.setDataType("NUMBER");
        input.setSourceType("FIXED");
        input.setHandlerCode("newHandler");
        input.setMetricUsage(1);
        input.setState("1");
        input.setForce(force);
        return input;
    }

    private TechRiskMetricDelVo delete(boolean force) {
        TechRiskMetricDelVo input = new TechRiskMetricDelVo();
        input.setId("M1");
        input.setRevision(2);
        input.setForce(force);
        return input;
    }

    private TechRiskMetric metric(String id, String code, String handlerCode) {
        TechRiskMetric metric = new TechRiskMetric();
        metric.setId(id);
        metric.setDomainId("D1");
        metric.setTypeId("T1");
        metric.setMetricName("基础指标");
        metric.setMetricCode(code);
        metric.setDataType("NUMBER");
        metric.setSourceType("FIXED");
        metric.setHandlerCode(handlerCode);
        metric.setMetricUsage(1);
        metric.setState("1");
        metric.setVerifyStatus("NORMAL");
        metric.setRevision(2);
        return metric;
    }

    private TechRiskMetricImpactVo impact() {
        TechRiskMetricImpactVo impact = new TechRiskMetricImpactVo();
        impact.setModelId("MODEL1");
        impact.setModelName("模型A");
        impact.setModelCode("MODEL_A");
        impact.setVersionId("V1");
        impact.setVersionNo("1.0");
        impact.setVersionName("运行版");
        impact.setMetricId("M1");
        impact.setMetricCode("BASE");
        impact.setMetricName("基础指标");
        return impact;
    }
}
