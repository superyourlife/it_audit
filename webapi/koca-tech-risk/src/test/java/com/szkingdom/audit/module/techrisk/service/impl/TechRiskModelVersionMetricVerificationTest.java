/*
 * <p>文件名称: TechRiskModelVersionMetricVerificationTest.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskModelDraftSaveVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskModelMetricSaveVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeStrategyVo;
import com.szkingdom.audit.module.techrisk.service.TechRiskMetricService;
import com.szkingdom.audit.module.techrisk.service.TechRiskTimeStrategyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** 模型版本只允许使用启用且已通过真实数据验证的指标。 */
class TechRiskModelVersionMetricVerificationTest {

    private TechRiskMetricService metricService;
    private TechRiskModelVersionServiceImpl service;

    /** 构造模型资源校验边界。 */
    @BeforeEach
    void setUp() {
        metricService = mock(TechRiskMetricService.class);
        TechRiskTimeStrategyService timeStrategyService = mock(TechRiskTimeStrategyService.class);
        service = new TechRiskModelVersionServiceImpl();
        ReflectionTestUtils.setField(service, "techRiskMetricService", metricService);
        ReflectionTestUtils.setField(service, "techRiskTimeStrategyService", timeStrategyService);
        TechRiskTimeStrategyVo strategy = new TechRiskTimeStrategyVo();
        strategy.setId("T1");
        strategy.setDomainId("D1");
        strategy.setState("1");
        when(timeStrategyService.queryById("T1")).thenReturn(strategy);
    }

    /** 待验证指标不能保存到模型草稿。 */
    @Test
    void saveDraftResourceCheckRejectsPendingMetric() {
        when(metricService.query(any())).thenReturn(List.of(metric("1", "PENDING")));

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> ReflectionTestUtils.invokeMethod(service, "validateReferencedResources",
                draftUsing("M1")));

        assertEquals("指标未通过数据获取测试：指标A", error.getMessage());
    }

    /** 已作废指标即便曾经验证正常也不能再进入模型。 */
    @Test
    void saveDraftResourceCheckRejectsObsoleteMetric() {
        when(metricService.query(any())).thenReturn(List.of(metric("0", "NORMAL")));

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> ReflectionTestUtils.invokeMethod(service, "validateReferencedResources",
                draftUsing("M1")));

        assertEquals("指标已作废：指标A", error.getMessage());
    }

    /** 组合用途主档不能进入模型用途配置。 */
    @Test
    void saveDraftResourceCheckRejectsCombinedMetric() {
        TechRiskMetricVo resource = metric("1", "NORMAL");
        resource.setMetricUsage(3);
        when(metricService.query(any())).thenReturn(List.of(resource));
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> ReflectionTestUtils.invokeMethod(service, "validateReferencedResources",
                draftUsing("M1")));
        assertEquals("指标不支持参与评分：指标A", error.getMessage());
    }

    private TechRiskModelDraftSaveVo draftUsing(String metricId) {
        TechRiskModelMetricSaveVo metric = new TechRiskModelMetricSaveVo();
        metric.setMetricId(metricId);
        metric.setMetricName("指标A");
        metric.setMetricUsage(1);
        TechRiskModelDraftSaveVo draft = new TechRiskModelDraftSaveVo();
        draft.setDomainId("D1");
        draft.setTimeStrategyId("T1");
        draft.setMetrics(List.of(metric));
        return draft;
    }

    private TechRiskMetricVo metric(String state, String verifyStatus) {
        TechRiskMetricVo metric = new TechRiskMetricVo();
        metric.setId("M1");
        metric.setDomainId("D1");
        metric.setMetricName("指标A");
        metric.setMetricCode("A");
        metric.setState(state);
        metric.setVerifyStatus(verifyStatus);
        return metric;
    }
}
