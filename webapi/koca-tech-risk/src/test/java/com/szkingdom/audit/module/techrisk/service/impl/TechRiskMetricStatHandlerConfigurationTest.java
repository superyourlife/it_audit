/*
 * <p>文件名称: TechRiskMetricStatHandlerConfigurationTest.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.dao.TechRiskMetricDao;
import com.szkingdom.audit.module.techrisk.handler.metric.TechRiskMetricHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMetricHandler;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskMetricAddVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskDomainVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricTypeVo;
import com.szkingdom.audit.module.techrisk.service.TechRiskDomainService;
import com.szkingdom.audit.module.techrisk.service.TechRiskMetricTypeService;
import com.szkingdom.koca.idgenerator.IdGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TechRiskMetricStatHandlerConfigurationTest {

    private TechRiskMetricDao metricDao;
    private TechRiskMetricServiceImpl service;
    private TechRiskMetricTypeVo metricType;

    @BeforeEach
    void setUp() {
        metricDao = mock(TechRiskMetricDao.class);
        TechRiskDomainService domainService = mock(TechRiskDomainService.class);
        TechRiskMetricTypeService metricTypeService = mock(TechRiskMetricTypeService.class);
        service = new TechRiskMetricServiceImpl();
        ReflectionTestUtils.setField(service, "techRiskMetricDao", metricDao);
        ReflectionTestUtils.setField(service, "domainService", domainService);
        ReflectionTestUtils.setField(service, "metricTypeService", metricTypeService);
        ReflectionTestUtils.setField(service, "idGenerator", mock(IdGenerator.class));

        TechRiskDomainVo domain = new TechRiskDomainVo();
        domain.setId("DOMAIN001");
        domain.setDomainCode("TECH_RISK");
        domain.setState("1");
        when(domainService.queryById("DOMAIN001")).thenReturn(domain);
        metricType = new TechRiskMetricTypeVo();
        metricType.setId("TYPE001");
        metricType.setDomainId("DOMAIN001");
        metricType.setState("1");
        metricType.setTypeUsage(1);
        when(metricTypeService.queryById("TYPE001")).thenReturn(metricType);
        when(metricDao.insert(any(TechRiskMetric.class))).thenReturn(1);
    }

    @Test
    void rejectsStatPurposeWithoutRegisteredStatHandler() {
        ReflectionTestUtils.setField(service, "metricHandlers", Collections.emptyMap());
        ReflectionTestUtils.setField(service, "statMetricHandlers", Collections.emptyMap());

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> service.add(metric(2, null, null)));

        assertEquals("参与统计时必须选择统计处理类", error.getMessage());
    }

    @Test
    void persistsStatHandlerForStatMetric() {
        TechRiskStatMetricHandler statHandler = mock(TechRiskStatMetricHandler.class);
        when(statHandler.getSupportedDomainCodes()).thenReturn(Collections.singleton("TECH_RISK"));
        ReflectionTestUtils.setField(service, "metricHandlers", Collections.emptyMap());
        ReflectionTestUtils.setField(service, "statMetricHandlers", Map.of("statHandler", statHandler));

        service.add(metric(2, null, "statHandler"));

        ArgumentCaptor<TechRiskMetric> captor = ArgumentCaptor.forClass(TechRiskMetric.class);
        verify(metricDao).insert(captor.capture());
        assertNull(captor.getValue().getHandlerCode());
        assertEquals("statHandler", captor.getValue().getStatHandlerCode());
    }

    @Test
    void allowsFormulaStatMetricWithoutStatHandler() {
        TechRiskMetricAddVo input = metric(2, null, null);
        input.setSourceType("FORMULA");
        input.setFormulaContent("1 + 1");
        ReflectionTestUtils.setField(service, "metricHandlers", Collections.emptyMap());
        ReflectionTestUtils.setField(service, "statMetricHandlers", Collections.emptyMap());

        service.add(input);

        ArgumentCaptor<TechRiskMetric> captor = ArgumentCaptor.forClass(TechRiskMetric.class);
        verify(metricDao).insert(captor.capture());
        assertNull(captor.getValue().getStatHandlerCode());
        assertEquals("1 + 1", captor.getValue().getFormulaContent());
    }

    @Test
    void rejectsCombinedMetricUsage() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> service.add(metric(3, null, null)));

        assertEquals("指标用途只能是评分或统计", error.getMessage());
    }

    @Test
    void clearsStatHandlerWhenStatPurposeIsRemoved() {
        TechRiskMetricHandler scoreHandler = mock(TechRiskMetricHandler.class);
        when(scoreHandler.getSupportedDomainCodes()).thenReturn(Collections.singleton("TECH_RISK"));
        ReflectionTestUtils.setField(service, "metricHandlers", Map.of("scoreHandler", scoreHandler));
        ReflectionTestUtils.setField(service, "statMetricHandlers", Collections.emptyMap());

        service.add(metric(1, "scoreHandler", "obsoleteStatHandler"));

        ArgumentCaptor<TechRiskMetric> captor = ArgumentCaptor.forClass(TechRiskMetric.class);
        verify(metricDao).insert(captor.capture());
        assertNull(captor.getValue().getStatHandlerCode());
    }

    private TechRiskMetricAddVo metric(Integer usage, String handlerCode, String statHandlerCode) {
        metricType.setTypeUsage(usage == 2 ? 2 : 1);
        TechRiskMetricAddVo vo = new TechRiskMetricAddVo();
        vo.setDomainId("DOMAIN001");
        vo.setTypeId("TYPE001");
        vo.setMetricName("测试指标");
        vo.setMetricCode("TEST_METRIC");
        vo.setDataType("NUMBER");
        vo.setSourceType("FIXED");
        vo.setMetricUsage(usage);
        vo.setHandlerCode(handlerCode);
        vo.setStatHandlerCode(statHandlerCode);
        vo.setState("1");
        return vo;
    }
}
