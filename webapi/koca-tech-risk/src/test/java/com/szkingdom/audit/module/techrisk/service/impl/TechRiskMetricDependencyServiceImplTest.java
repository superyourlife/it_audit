/*
 * <p>文件名称: TechRiskMetricDependencyServiceImplTest.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.dao.TechRiskMetricDao;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** 运算指标反向依赖失效测试。 */
class TechRiskMetricDependencyServiceImplTest {

    private TechRiskMetricDao metricDao;
    private TechRiskMetricDependencyServiceImpl service;

    /** 创建只隔离数据访问层的真实依赖分析服务。 */
    @BeforeEach
    void setUp() {
        metricDao = mock(TechRiskMetricDao.class);
        service = new TechRiskMetricDependencyServiceImpl();
        ReflectionTestUtils.setField(service, "metricDao", metricDao);
    }

    /** 固定指标失效时必须递归失效直接及间接运算指标。 */
    @Test
    void resolvesDirectAndTransitiveFormulaDependents() {
        TechRiskMetric source = fixed("A");
        when(metricDao.selectActiveByDomain("D1")).thenReturn(List.of(
            source, formula("B", "A + 1"), formula("C", "B * 2")));

        List<TechRiskMetric> result = service.resolveInvalidatedMetrics("D1", source);

        assertEquals(Set.of("B", "C"), result.stream()
            .map(TechRiskMetric::getMetricCode).collect(Collectors.toSet()));
    }

    /** 不引用变更指标的运算指标必须保持原验证状态。 */
    @Test
    void ignoresUnrelatedFormulaMetrics() {
        TechRiskMetric source = fixed("A");
        when(metricDao.selectActiveByDomain("D1")).thenReturn(List.of(
            source, fixed("X"), formula("Y", "X + 1")));

        assertTrue(service.resolveInvalidatedMetrics("D1", source).isEmpty());
    }

    /** 纯数字代码的固定指标失效时也必须识别公式依赖。 */
    @Test
    void resolvesNumericMetricCodeDependents() {
        TechRiskMetric source = fixed("1020202");
        when(metricDao.selectActiveByDomain("D1")).thenReturn(List.of(
            source, fixed("1020201"), formula("200", "1020202 / 1020201")));

        List<TechRiskMetric> result = service.resolveInvalidatedMetrics("D1", source);

        assertEquals(List.of("200"), result.stream()
            .map(TechRiskMetric::getMetricCode).collect(Collectors.toList()));
    }

    private TechRiskMetric fixed(String code) {
        TechRiskMetric metric = base(code);
        metric.setSourceType("FIXED");
        return metric;
    }

    private TechRiskMetric formula(String code, String formula) {
        TechRiskMetric metric = base(code);
        metric.setSourceType("FORMULA");
        metric.setFormulaContent(formula);
        return metric;
    }

    private TechRiskMetric base(String code) {
        TechRiskMetric metric = new TechRiskMetric();
        metric.setId("ID_" + code);
        metric.setDomainId("D1");
        metric.setMetricCode(code);
        metric.setMetricName(code);
        metric.setState("1");
        metric.setVerifyStatus("NORMAL");
        metric.setRevision(1);
        return metric;
    }
}
