/*
 * <p>文件名称: SecurityOrgAiModelBySelfHandlerTest.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.handler.metric.securityorg;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObject;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricLoadContext;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricValueVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeRangeVo;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** 人工智能模型自研/国产数量处理器测试（决策24），数据形态取自11-10第二版KV仿真数据。 */
class SecurityOrgAiModelBySelfHandlerTest {

    /** 1090113=是计国产；自研模型没有1090113时按自研计国产；1090103服务商名称不参与判断。 */
    @Test
    void countsDomesticModelsByFlagOrSelfBuilt() {
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        when(dao.selectValues(List.of("JJJY0004"), "2026", List.of("1090102", "1090113")))
            .thenReturn(List.of(
                row("109000001", "1090102", "自研"),
                row("109000002", "1090102", "合作开发"),
                row("109000002", "1090113", "是"),
                row("109000003", "1090102", "外购"),
                row("109000003", "1090113", "否"),
                row("109000004", "1090102", "外购")));

        Map<String, TechRiskMetricValueVo> values = load(dao);

        // 国产：109000001（自研、未填1090113）+ 109000002（1090113=是）；外购且=否、外购且未填都不算。
        assertEquals("2", values.get("1090103_IS_GC_COUNT").getRawValue());
        assertEquals("1", values.get("1090102_IS_ZY_COUNT").getRawValue());
    }

    /** 1090113 填了“否”时以填报为准，即使建设模式为自研也不计国产。 */
    @Test
    void explicitFlagOverridesSelfBuiltFallback() {
        assertFalse(SecurityOrgAiModelBySelfHandler.isDomestic("自研", "否"));
        assertTrue(SecurityOrgAiModelBySelfHandler.isDomestic("自研", null));
        assertTrue(SecurityOrgAiModelBySelfHandler.isDomestic("外购", "是"));
        assertFalse(SecurityOrgAiModelBySelfHandler.isDomestic("合作开发", " "));
    }

    /** 没有任何人工智能模型数据的机构不返回值，由比例公式按空值处理。 */
    @Test
    void returnsNothingWithoutModels() {
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        when(dao.selectValues(List.of("JJJY0004"), "2026", List.of("1090102", "1090113")))
            .thenReturn(List.of());

        assertTrue(load(dao).isEmpty());
    }

    private Map<String, TechRiskMetricValueVo> load(TechRiskSecurityOrgDao dao) {
        TechRiskObject object = new TechRiskObject();
        object.setId("OBJECT-1");
        object.setSourceId("JJJY0004");
        return new SecurityOrgAiModelBySelfHandler(dao).batchLoad(new TechRiskMetricLoadContext("handler",
                List.of(object), List.of(metric("1090103_IS_GC_COUNT"), metric("1090102_IS_ZY_COUNT")),
                TechRiskTimeRangeVo.reportYears("2025", "2026")))
            .stream().collect(Collectors.toMap(TechRiskMetricValueVo::getMetricCode, Function.identity()));
    }

    private TechRiskMetric metric(String code) {
        TechRiskMetric metric = new TechRiskMetric();
        metric.setMetricCode(code);
        metric.setDataType("NUMBER");
        return metric;
    }

    private TechRiskSecurityOrgDao.IndicatorValueRow row(String parentId, String code, String value) {
        TechRiskSecurityOrgDao.IndicatorValueRow row = new TechRiskSecurityOrgDao.IndicatorValueRow();
        row.setOrgCode("JJJY0004");
        row.setParentId(parentId);
        row.setMetricCode(code);
        row.setIndicatorValue(value);
        return row;
    }
}
