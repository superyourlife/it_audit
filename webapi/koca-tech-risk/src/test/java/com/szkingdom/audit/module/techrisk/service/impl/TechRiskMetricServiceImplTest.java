/*
 * <p>文件名称: TechRiskMetricServiceImplTest.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.dao.TechRiskMetricDao;
import com.szkingdom.audit.module.techrisk.dao.TechRiskDomainDao;
import com.szkingdom.audit.module.techrisk.dao.TechRiskModelVersionDao;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskDomain;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskMetricAddVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskMetricBatchDataTestVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskMetricDataTestVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskMetricModifyVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskMetricFormulaTestVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskMetricFormulaVariableVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskMetricFormulaValidateVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskDomainVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricTypeVo;
import com.szkingdom.audit.module.techrisk.service.TechRiskDomainService;
import com.szkingdom.audit.module.techrisk.service.TechRiskMetricDataTestService;
import com.szkingdom.audit.module.techrisk.service.TechRiskMetricDependencyService;
import com.szkingdom.audit.module.techrisk.service.TechRiskMetricTypeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class TechRiskMetricServiceImplTest {

    private TechRiskMetricDao metricDao;
    private TechRiskMetricDependencyService metricDependencyService;
    private TechRiskMetricServiceImpl service;
    private TechRiskMetricTypeVo metricType;

    @BeforeEach
    void setUp() {
        metricDao = mock(TechRiskMetricDao.class);
        TechRiskDomainService domainService = mock(TechRiskDomainService.class);
        TechRiskMetricTypeService metricTypeService = mock(TechRiskMetricTypeService.class);
        TechRiskDomainDao domainDao = mock(TechRiskDomainDao.class);
        service = new TechRiskMetricServiceImpl();
        ReflectionTestUtils.setField(service, "techRiskMetricDao", metricDao);
        ReflectionTestUtils.setField(service, "techRiskDomainDao", domainDao);
        ReflectionTestUtils.setField(service, "domainService", domainService);
        ReflectionTestUtils.setField(service, "metricTypeService", metricTypeService);
        metricDependencyService = mock(TechRiskMetricDependencyService.class);
        ReflectionTestUtils.setField(service, "metricDependencyService", metricDependencyService);
        ReflectionTestUtils.setField(service, "modelVersionDao",
            mock(TechRiskModelVersionDao.class));

        TechRiskDomainVo domain = new TechRiskDomainVo();
        domain.setId("DOMAIN001");
        domain.setState("1");
        when(domainService.queryById("DOMAIN001")).thenReturn(domain);
        when(domainDao.selectById("DOMAIN001")).thenReturn(new TechRiskDomain());

        metricType = new TechRiskMetricTypeVo();
        metricType.setId("TYPE001");
        metricType.setDomainId("DOMAIN001");
        metricType.setState("1");
        metricType.setTypeUsage(1);
        when(metricTypeService.queryById("TYPE001")).thenReturn(metricType);
    }

    /** 跑批开关关闭（互联网）时，指标取数测试直接拒绝，不读指标明细（互联网是密文）。 */
    @Test
    void dataTestIsRejectedWhenRunSwitchIsOff() {
        TechRiskMetricDataTestService dataTestService = mock(TechRiskMetricDataTestService.class);
        ReflectionTestUtils.setField(service, "metricDataTestService", dataTestService);
        ReflectionTestUtils.setField(service, "runEnabled", false);

        assertEquals(TechRiskRunSwitch.MESSAGE, assertThrows(IllegalArgumentException.class,
            () -> service.testData(new TechRiskMetricDataTestVo())).getMessage());
        assertThrows(IllegalArgumentException.class, () -> service.testDataBatch(new TechRiskMetricBatchDataTestVo()));
        verifyNoInteractions(dataTestService);
    }

    @Test
    void modifyAllowsChangingMetricCodeWhenTheNewCodeIsAvailable() {
        TechRiskMetric existing = existingMetric("OLD_CODE");
        when(metricDao.selectById("METRIC001")).thenReturn(existing);
        when(metricDao.selectByDomainAndCode("DOMAIN001", "NEW_CODE")).thenReturn(null);
        when(metricDao.selectActiveByDomain("DOMAIN001"))
            .thenReturn(Collections.singletonList(existing));
        when(metricDao.update(any(TechRiskMetric.class))).thenReturn(1);

        service.modify(modifyVo("NEW_CODE"));

        ArgumentCaptor<TechRiskMetric> entity = ArgumentCaptor.forClass(TechRiskMetric.class);
        verify(metricDao).update(entity.capture());
        assertEquals("NEW_CODE", entity.getValue().getMetricCode());
    }

    @Test
    void modifyRejectsChangingMetricCodeToAnotherMetricCodeInTheSameDomain() {
        TechRiskMetric existing = existingMetric("OLD_CODE");
        TechRiskMetric duplicate = existingMetric("NEW_CODE");
        duplicate.setId("METRIC002");
        when(metricDao.selectById("METRIC001")).thenReturn(existing);
        when(metricDao.selectByDomainAndCode("DOMAIN001", "NEW_CODE")).thenReturn(duplicate);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> service.modify(modifyVo("NEW_CODE")));

        assertEquals("指标编码已存在", error.getMessage());
    }

    @Test
    void modifyRejectsFormulaThatStillReferencesThePreviousMetricCodeAfterRename() {
        TechRiskMetric existing = existingMetric("OLD_CODE");
        when(metricDao.selectById("METRIC001")).thenReturn(existing);
        when(metricDao.selectByDomainAndCode("DOMAIN001", "NEW_CODE")).thenReturn(null);
        when(metricDao.selectActiveByDomain("DOMAIN001"))
            .thenReturn(Collections.singletonList(existing));
        TechRiskMetricModifyVo modifyVo = modifyVo("NEW_CODE");
        modifyVo.setFormulaContent("OLD_CODE + 1");

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> service.modify(modifyVo));

        assertEquals("运算公式引用了不可用指标：OLD_CODE", error.getMessage());
    }

    @Test
    void addRejectsCombinedMetricUsageBeforeWriting() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> service.add(addVo(3)));

        assertEquals("指标用途只能是评分或统计", error.getMessage());
    }

    @Test
    void modifyRejectsCombinedMetricUsageBeforeWriting() {
        TechRiskMetricModifyVo input = modifyVo("NEW_CODE");
        input.setMetricUsage(3);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> service.modify(input));

        assertEquals("指标用途只能是评分或统计", error.getMessage());
    }

    @Test
    void addRejectsScoreMetricInStatisticsType() {
        metricType.setTypeUsage(2);
        when(metricDao.selectByDomainAndCode("DOMAIN001", "TEST_CODE"))
            .thenReturn(new TechRiskMetric());

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> service.add(addVo(1)));

        assertEquals("指标用途必须与指标分类用途一致", error.getMessage());
    }

    @Test
    void modifyRejectsStatisticsMetricInScoreType() {
        TechRiskMetric existing = existingMetric("OLD_CODE");
        when(metricDao.selectById("METRIC001")).thenReturn(existing);
        TechRiskMetricModifyVo input = modifyVo("OLD_CODE");
        input.setMetricUsage(2);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> service.modify(input));

        assertEquals("指标用途必须与指标分类用途一致", error.getMessage());
    }

    @Test
    void modifyDefaultsNullMetricUsageToScoreAndPersistsIt() {
        TechRiskMetric existing = existingMetric("OLD_CODE");
        existing.setMetricUsage(null);
        when(metricDao.selectById("METRIC001")).thenReturn(existing);
        when(metricDao.selectActiveByDomain("DOMAIN001"))
            .thenReturn(Collections.singletonList(existing));
        when(metricDependencyService.resolveInvalidatedMetrics("DOMAIN001", existing))
            .thenReturn(Collections.emptyList());
        when(metricDao.update(any(TechRiskMetric.class))).thenReturn(1);
        TechRiskMetricModifyVo input = modifyVo("OLD_CODE");
        input.setMetricUsage(null);

        service.modify(input);

        ArgumentCaptor<TechRiskMetric> entity = ArgumentCaptor.forClass(TechRiskMetric.class);
        verify(metricDao).update(entity.capture());
        assertEquals(1, input.getMetricUsage());
        assertEquals(1, entity.getValue().getMetricUsage());
    }

    @Test
    void testFormulaUsesCandidatesFromRequestedMetricUsage() {
        TechRiskMetric statMetric = existingMetric("STAT_METRIC");
        statMetric.setMetricUsage(2);
        statMetric.setSourceType("FIXED");
        statMetric.setFormulaContent(null);
        when(metricDao.selectActiveByDomain("DOMAIN001"))
            .thenReturn(Collections.singletonList(statMetric));

        TechRiskMetricFormulaTestVo input = new TechRiskMetricFormulaTestVo();
        input.setDomainId("DOMAIN001");
        input.setMetricCode("STAT_FORMULA");
        input.setMetricUsage(2);
        input.setFormulaContent("STAT_METRIC + 1");
        TechRiskMetricFormulaVariableVo variable = new TechRiskMetricFormulaVariableVo();
        variable.setMetricCode("STAT_METRIC");
        variable.setDataType("NUMBER");
        variable.setNumberValue(java.math.BigDecimal.ONE);
        input.setVariables(Collections.singletonList(variable));

        assertEquals("2",
            service.testFormula(input).getNumberResult().toPlainString());
    }

    @Test
    void validateFormulaUsesCandidatesFromRequestedMetricUsage() {
        TechRiskMetric statMetric = existingMetric("STAT_METRIC");
        statMetric.setMetricUsage(2);
        statMetric.setSourceType("FIXED");
        statMetric.setFormulaContent(null);
        when(metricDao.selectActiveByDomain("DOMAIN001"))
            .thenReturn(Collections.singletonList(statMetric));

        TechRiskMetricFormulaValidateVo input = new TechRiskMetricFormulaValidateVo();
        input.setDomainId("DOMAIN001");
        input.setMetricCode("STAT_FORMULA");
        input.setMetricUsage(2);
        input.setFormulaContent("STAT_METRIC + 1");

        service.validateFormula(input);
    }

    private TechRiskMetric existingMetric(String metricCode) {
        TechRiskMetric metric = new TechRiskMetric();
        metric.setId("METRIC001");
        metric.setDomainId("DOMAIN001");
        metric.setTypeId("TYPE001");
        metric.setMetricName("测试指标");
        metric.setMetricCode(metricCode);
        metric.setDataType("NUMBER");
        metric.setSourceType("FORMULA");
        metric.setFormulaContent("1 + 1");
        metric.setMetricUsage(1);
        metric.setState("1");
        metric.setRevision(1);
        return metric;
    }

    private TechRiskMetricModifyVo modifyVo(String metricCode) {
        TechRiskMetricModifyVo modifyVo = new TechRiskMetricModifyVo();
        modifyVo.setId("METRIC001");
        modifyVo.setRevision(1);
        modifyVo.setDomainId("DOMAIN001");
        modifyVo.setTypeId("TYPE001");
        modifyVo.setMetricName("测试指标");
        modifyVo.setMetricCode(metricCode);
        modifyVo.setDataType("NUMBER");
        modifyVo.setSourceType("FORMULA");
        modifyVo.setFormulaContent("1 + 1");
        modifyVo.setState("1");
        modifyVo.setMetricUsage(1);
        return modifyVo;
    }

    private TechRiskMetricAddVo addVo(int metricUsage) {
        TechRiskMetricAddVo addVo = new TechRiskMetricAddVo();
        addVo.setDomainId("DOMAIN001");
        addVo.setTypeId("TYPE001");
        addVo.setMetricName("测试指标");
        addVo.setMetricCode("TEST_CODE");
        addVo.setDataType("NUMBER");
        addVo.setSourceType("FIXED");
        addVo.setMetricUsage(metricUsage);
        return addVo;
    }
}
