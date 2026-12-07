package com.szkingdom.audit.module.techrisk.handler.metric.securityorg;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.metric.TechRiskMetricHandler;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObject;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricLoadContext;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricValueVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeRangeVo;
import com.szkingdom.audit.module.techrisk.handler.metric.securityorg.annual.SecurityOrgAnnualMetricCountHandler;
import com.szkingdom.audit.module.techrisk.handler.metric.securityorg.annual.SecurityOrgAnnualMetricDistinctCountHandler;
import com.szkingdom.audit.module.techrisk.handler.metric.securityorg.annual.SecurityOrgAnnualMetricSumHandler;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SecurityOrgAggregatingMetricHandlerTest {
    @Test
    void latestModelCountUsesKvEvenWithoutAnAnnualReport() {
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        when(dao.selectLatestAnnualValues(List.of("ORG1"), List.of("1060101", "1090101")))
            .thenReturn(List.of(row("ORG1", "1090101", "甲"), row("ORG1", "1090101", "乙")));
        TechRiskObject org = new TechRiskObject();
        org.setId("O1");
        org.setSourceId("ORG1");
        TechRiskMetric models = new TechRiskMetric();
        models.setMetricCode("1090101");
        TechRiskMetric annual = new TechRiskMetric();
        annual.setMetricCode("1060101");
        TechRiskMetricLoadContext context = new TechRiskMetricLoadContext("h", List.of(org),
            List.of(annual, models), TechRiskTimeRangeVo.latestReport());

        List<TechRiskMetricValueVo> values = new SecurityOrgAnnualMetricCountHandler(dao).batchLoad(context);
        assertEquals(2, values.size());
        assertEquals("0", values.get(0).getRawValue());
        assertEquals("1090101", values.get(1).getMetricCode());
        assertEquals("2", values.get(1).getRawValue());
    }

    @Test
    void aggregatesAnnualOneToManyValuesByMetricCode() {
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        when(dao.selectValues(anyList(), org.mockito.ArgumentMatchers.eq("2025"), anyList()))
            .thenReturn(List.of(row("ORG1", "MODEL", "模型A"), row("ORG1", "MODEL", "模型A"),
                row("ORG1", "MODEL", "模型B"), row("ORG1", "MODEL", " ")));
        TechRiskObject object = new TechRiskObject(); object.setId("O1"); object.setSourceId("ORG1");
        TechRiskMetric metric = new TechRiskMetric(); metric.setMetricCode("MODEL"); metric.setDataType("NUMBER");
        TechRiskMetricLoadContext context = new TechRiskMetricLoadContext("h", List.of(object),
            List.of(metric), TechRiskTimeRangeVo.reportYears("2025", "2025"));

        TechRiskMetricValueVo count = load(new SecurityOrgAnnualMetricCountHandler(dao), context);
        TechRiskMetricValueVo distinct = load(new SecurityOrgAnnualMetricDistinctCountHandler(dao), context);
        assertEquals("3", count.getRawValue());
        assertEquals(List.of("模型A", "模型A", "模型B"), count.getRawValues());
        assertEquals("2", distinct.getRawValue());
        assertEquals(List.of("模型A", "模型A", "模型B"), distinct.getRawValues());
    }

    @Test
    void sumsRealtimeNumericValues() {
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        when(dao.selectValues(anyList(), org.mockito.ArgumentMatchers.eq("2026"), anyList()))
            .thenReturn(List.of(row("ORG1", "AMOUNT", "1.5"), row("ORG1", "AMOUNT", "2")));
        TechRiskObject object = new TechRiskObject(); object.setId("O1"); object.setSourceId("ORG1");
        TechRiskMetric metric = new TechRiskMetric(); metric.setMetricCode("AMOUNT");
        TechRiskMetricLoadContext context = new TechRiskMetricLoadContext("h", List.of(object),
            List.of(metric), TechRiskTimeRangeVo.reportYears("2025", "2026"));
        TechRiskMetricValueVo value = load(new com.szkingdom.audit.module.techrisk.handler.metric.securityorg.realtime.SecurityOrgRealtimeMetricSumHandler(dao), context);
        assertEquals("3.5", value.getRawValue());
        assertEquals(List.of("1.5", "2"), value.getRawValues());
    }

    @Test
    void usesNumericPrefixWhenConfiguredMetricHasSuffix() {
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        when(dao.selectValues(anyList(), org.mockito.ArgumentMatchers.eq("2025"),
            org.mockito.ArgumentMatchers.eq(List.of("1060407"))))
            .thenReturn(List.of(row("ORG1", "106040701", "产品A")));
        TechRiskObject object = new TechRiskObject(); object.setId("O1"); object.setSourceId("ORG1");
        TechRiskMetric metric = new TechRiskMetric(); metric.setMetricCode("1060407_GC");
        TechRiskMetricLoadContext context = new TechRiskMetricLoadContext("h", List.of(object),
            List.of(metric), TechRiskTimeRangeVo.reportYears("2025", "2025"));

        TechRiskMetricValueVo value = load(new SecurityOrgAnnualMetricCountHandler(dao), context);

        assertEquals("1", value.getRawValue());
        assertEquals(List.of("产品A"), value.getRawValues());
        assertEquals("1060407_GC", value.getMetricCode());
    }

    @Test
    void usesNumericPrefixForDistinctCountAndSumButKeepsConfiguredMetricCode() {
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        when(dao.selectValues(anyList(), org.mockito.ArgumentMatchers.eq("2025"),
            org.mockito.ArgumentMatchers.eq(List.of("1060407"))))
            .thenReturn(List.of(row("ORG1", "106040701", "2"),
                row("ORG1", "106040702", "2")));
        TechRiskObject object = new TechRiskObject(); object.setId("O1"); object.setSourceId("ORG1");
        TechRiskMetric distinctMetric = new TechRiskMetric(); distinctMetric.setMetricCode("1060407_GC");
        TechRiskMetricLoadContext distinctContext = new TechRiskMetricLoadContext("h", List.of(object),
            List.of(distinctMetric), TechRiskTimeRangeVo.reportYears("2025", "2025"));
        TechRiskMetricValueVo distinct = load(new SecurityOrgAnnualMetricDistinctCountHandler(dao),
            distinctContext);

        TechRiskMetric sumMetric = new TechRiskMetric(); sumMetric.setMetricCode("1060407_GC");
        TechRiskMetricLoadContext sumContext = new TechRiskMetricLoadContext("h", List.of(object),
            List.of(sumMetric), TechRiskTimeRangeVo.reportYears("2025", "2025"));
        TechRiskMetricValueVo sum = load(new SecurityOrgAnnualMetricSumHandler(dao), sumContext);

        assertEquals("1", distinct.getRawValue());
        // 两条明细值均为 2：去重计数为 1，求和为 4。
        assertEquals("4", sum.getRawValue());
        assertEquals("1060407_GC", distinct.getMetricCode());
        assertEquals("1060407_GC", sum.getMetricCode());
    }

    private TechRiskMetricValueVo load(TechRiskMetricHandler handler, TechRiskMetricLoadContext context) {
        return handler.batchLoad(context).get(0);
    }

    private static TechRiskSecurityOrgDao.IndicatorValueRow row(String org, String code, String value) {
        TechRiskSecurityOrgDao.IndicatorValueRow row = new TechRiskSecurityOrgDao.IndicatorValueRow();
        row.setOrgCode(org); row.setMetricCode(code); row.setIndicatorValue(value); return row;
    }
}
