/*
 * <p>文件名称: TechRiskStatMetricHandlerContractTest.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.handler.stat;

import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskStatHandlerQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskDomainVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricHandlerVo;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.AbstractSecurityOrgStatMetricHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.realtime.RealtimeCiUnitCountStatHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.realtime.RealtimeSecurityEventCountStatHandler;
import com.szkingdom.audit.module.techrisk.service.TechRiskDomainService;
import com.szkingdom.audit.module.techrisk.service.impl.TechRiskMetricServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** 统计指标处理器契约及目录查询测试。 */
class TechRiskStatMetricHandlerContractTest {

    private TechRiskMetricServiceImpl service;

    /** 初始化领域和统计处理器目录。 */
    @BeforeEach
    void setUp() {
        TechRiskDomainService domainService = mock(TechRiskDomainService.class);
        TechRiskDomainVo domain = new TechRiskDomainVo();
        domain.setDomainCode("SECURITY_ORG");
        domain.setState("1");
        when(domainService.queryById("D1")).thenReturn(domain);

        Map<String, TechRiskStatMetricHandler> handlers = new LinkedHashMap<>();
        handlers.put("annualNumberHandler", handler("年度人员总数", 20,
            Set.of("SECURITY_ORG"), TechRiskStatMeasureType.NUMBER));
        handlers.put("realtimeMatchHandler", handler("实时机构数量", 10,
            Set.of("security_org"), TechRiskStatMeasureType.MATCH));
        handlers.put("otherDomainHandler", handler("其他领域机构数量", 1,
            Set.of("OTHER"), TechRiskStatMeasureType.MATCH));

        service = new TechRiskMetricServiceImpl();
        ReflectionTestUtils.setField(service, "domainService", domainService);
        ReflectionTestUtils.setField(service, "statMetricHandlers", handlers);
    }

    /** 强类型度量必须同时承载数值、匹配标志、比例和失败信息。 */
    @Test
    void carriesTypedInstitutionMeasure() {
        TechRiskStatMeasure measure = new TechRiskStatMeasure();
        measure.setObjectId("ORG1");
        measure.setMetricCode("M1");
        measure.setRawValue("2/4");
        measure.setNumericValue(new BigDecimal("2"));
        measure.setMatchedFlag(Boolean.TRUE);
        measure.setNumeratorValue(new BigDecimal("2"));
        measure.setDenominatorValue(new BigDecimal("4"));
        measure.setResultStatus("SUCCESS");

        assertEquals("ORG1", measure.getObjectId());
        assertEquals("M1", measure.getMetricCode());
        assertEquals(new BigDecimal("2"), measure.getNumericValue());
        assertEquals(Boolean.TRUE, measure.getMatchedFlag());
        assertEquals(new BigDecimal("4"), measure.getDenominatorValue());
        assertNull(measure.getErrorMessage());
    }

    /** 目录必须按领域过滤、关键词匹配、排序号排序并返回度量类型。 */
    @Test
    void queriesStatHandlersByDomainKeywordAndSortOrder() {
        TechRiskStatHandlerQueryVo query = new TechRiskStatHandlerQueryVo();
        query.setDomainId("D1");
        query.setKeyword("机构");
        query.setLimit(10);

        List<TechRiskMetricHandlerVo> result = service.queryStatHandlers(query);

        assertEquals(1, result.size());
        assertEquals("realtimeMatchHandler", result.get(0).getBeanName());
        assertEquals("实时机构数量", result.get(0).getDisplayName());
        assertEquals(10, result.get(0).getSortNo());
        assertEquals(TechRiskStatMeasureType.MATCH, result.get(0).getMeasureType());
    }

    /** 无关键词时统计处理器必须按排序号和 Bean Code 稳定排序。 */
    @Test
    void sortsStatHandlersStably() {
        TechRiskStatHandlerQueryVo query = new TechRiskStatHandlerQueryVo();
        query.setDomainId("D1");

        List<TechRiskMetricHandlerVo> result = service.queryStatHandlers(query);

        assertEquals(List.of("realtimeMatchHandler", "annualNumberHandler"), result.stream()
            .map(TechRiskMetricHandlerVo::getBeanName).toList());
        assertEquals(List.of(TechRiskStatMeasureType.MATCH, TechRiskStatMeasureType.NUMBER),
            result.stream().map(TechRiskMetricHandlerVo::getMeasureType).toList());
    }

    /** 直接数据源统计处理器不应被报送统计基类强制要求 sourceCodes 和 calculate。 */
    @Test
    void directSourceHandlersDoNotUseReportHandlerContract() {
        assertEquals(AbstractSecurityOrgStatMetricHandler.class,
            RealtimeCiUnitCountStatHandler.class.getSuperclass());
        assertEquals(AbstractSecurityOrgStatMetricHandler.class,
            RealtimeSecurityEventCountStatHandler.class.getSuperclass());
    }

    /** 创建仅用于验证目录契约的统计处理器。 */
    private TechRiskStatMetricHandler handler(String displayName, int sortNo,
        Set<String> domainCodes, TechRiskStatMeasureType measureType) {
        return new TechRiskStatMetricHandler() {
            /** {@inheritDoc} */
            @Override
            public String getDisplayName() {
                return displayName;
            }

            /** {@inheritDoc} */
            @Override
            public int getSortNo() {
                return sortNo;
            }

            /** {@inheritDoc} */
            @Override
            public Set<String> getSupportedDomainCodes() {
                return domainCodes;
            }

            /** {@inheritDoc} */
            @Override
            public TechRiskStatMeasureType getMeasureType() {
                return measureType;
            }

            /** {@inheritDoc} */
            @Override
            public List<TechRiskStatMeasure> batchLoad(TechRiskStatMetricLoadContext context) {
                return Collections.emptyList();
            }
        };
    }
}
