package com.szkingdom.audit.module.techrisk.handler.metric;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.metric.securityorg.SecurityOrgStressCapacityMetricHandler;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObject;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricLoadContext;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricValueVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeRangeVo;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 1126 新增 22 项压力测试容量指标的口径测试：普通 2 倍、关基 3 倍，按系统计“是/否”数。
 */
class SecurityOrgStressCapacityMetricHandlerTest {

    private static final String S1 = "106000001";
    private static final String S2 = "106000002";
    private static final String S3 = "106000003";
    private static final String CI = "CI_";

    /**
     * EXCH：证券交易所 3 个系统。S1 关基，峰值订单速率 100 → 350（2 倍、3 倍都够）；
     * S2 非关基，100 → 250（2 倍够、3 倍不够）；S3 只填了历史最大值，不是有效样本。
     * S1 的总订单笔数恰好等于 2 倍（判否）；S2 总订单笔数带单位，无法解析。
     * FUT：期货交易所 1 个关基结算系统，字段挂在经关联行归属的压力测试子实例上。
     * OTHER：普通机构，没有填任何容量字段。
     */
    private TechRiskSecurityOrgDao dao() {
        List<TechRiskSecurityOrgDao.IndicatorValueRow> rows = new ArrayList<>(List.of(
            row("EXCH", "1060101", S1, "交易系统A"), row("EXCH", "1060103", S1, "是"),
            row("EXCH", "1060607", S1, "100"), row("EXCH", "1060608", S1, "350"),
            row("EXCH", "1060609", S1, "1,000"), row("EXCH", "1060610", S1, "2000"),
            row("EXCH", "1060101", S2, "交易系统B"), row("EXCH", "1060103", S2, "否"),
            row("EXCH", "1060607", S2, "100"), row("EXCH", "1060608", S2, "250"),
            row("EXCH", "1060609", S2, "500"), row("EXCH", "1060610", S2, "2000万笔"),
            row("EXCH", "1060101", S3, "交易系统C"), row("EXCH", "1060607", S3, "80"),
            row("FUT", "1060101", S1, "结算系统"), row("FUT", "1060103", S1, "是"),
            row("FUT", "106060201", S1, null),
            row("FUT", "1060623", "106060201", "300"), row("FUT", "1060624", "106060201", "1000"),
            row("FUT", "1060625", "106060201", "100"), row("FUT", "1060626", "106060201", "1100"),
            row("OTHER", "1060101", S1, "集中交易系统"), row("OTHER", "1060603", S1, "2")));
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        when(dao.selectLatestAnnualValues(anyList(), anyList())).thenReturn(rows);
        return dao;
    }

    /** 普通版 2 倍：S1、S2 都够，S3 不完整不计入。 */
    @Test
    void normalUsesDoubleAndCountsSystems() {
        assertEquals("{\"是\":2,\"否\":0}", value("EXCH", SecurityOrgStressCapacityMetricHandler.SE_PEAK_ORDER_RATE));
    }

    /** 关基版 3 倍，只看 1060103＝是 的系统：S1 够。 */
    @Test
    void ciUsesTripleOnCiSystemsOnly() {
        assertEquals("{\"是\":1,\"否\":0}", value("EXCH", CI + SecurityOrgStressCapacityMetricHandler.SE_PEAK_ORDER_RATE));
    }

    /** 恰好等于 2 倍判否；带单位的值无法解析，不计入；千分位逗号可解析。 */
    @Test
    void equalIsNotEnoughAndUnparsableSkipped() {
        TechRiskMetricValueVo value = measure("EXCH", SecurityOrgStressCapacityMetricHandler.SE_TOTAL_ORDERS);
        assertEquals("{\"是\":0,\"否\":1}", value.getRawValue());
    }

    /** 子实例上的字段经关联行归属到系统；日结算处理容量 = (300 + 100) × 3 = 1200，结果 1100 不够。 */
    @Test
    void readsStressChildAndSumsBaseline() {
        assertEquals("{\"是\":1,\"否\":0}", value("FUT", SecurityOrgStressCapacityMetricHandler.FE_SETTLE_TOTAL_TRADES));
        assertEquals("{\"是\":1,\"否\":0}", value("FUT", SecurityOrgStressCapacityMetricHandler.FE_DAILY_SETTLE_CAPACITY));
        assertEquals("{\"是\":0,\"否\":1}", value("FUT", CI + SecurityOrgStressCapacityMetricHandler.FE_DAILY_SETTLE_CAPACITY));
    }

    /** 没有填报的机构、没有该组字段的机构、没有报送的机构都是空值。 */
    @Test
    void emptyWhenNotApplicable() {
        assertNull(value("OTHER", SecurityOrgStressCapacityMetricHandler.SE_PEAK_ORDER_RATE));
        assertNull(value("EXCH", SecurityOrgStressCapacityMetricHandler.CFMMC_DAILY_ACCOUNT_OPEN));
        assertNull(value("NONE", CI + SecurityOrgStressCapacityMetricHandler.SE_PEAK_ORDER_RATE));
    }

    private String value(String orgCode, String metricCode) {
        return measure(orgCode, metricCode).getRawValue();
    }

    private TechRiskMetricValueVo measure(String orgCode, String metricCode) {
        TechRiskObject object = new TechRiskObject();
        object.setId("OBJ-" + orgCode);
        object.setSourceId(orgCode);
        TechRiskMetric metric = new TechRiskMetric();
        metric.setMetricCode(metricCode);
        metric.setDataType("STRING");
        List<TechRiskMetricValueVo> values = new SecurityOrgStressCapacityMetricHandler(dao()).batchLoad(
            new TechRiskMetricLoadContext("handler", List.of(object), List.of(metric),
                TechRiskTimeRangeVo.latestReport()));
        assertEquals(1, values.size());
        return values.get(0);
    }

    private TechRiskSecurityOrgDao.IndicatorValueRow row(String orgCode, String code, String parentId,
        String value) {
        TechRiskSecurityOrgDao.IndicatorValueRow row = new TechRiskSecurityOrgDao.IndicatorValueRow();
        row.setOrgCode(orgCode);
        row.setReportYear("2026");
        row.setMetricCode(code);
        row.setParentId(parentId);
        row.setIndicatorValue(value);
        return row;
    }
}
