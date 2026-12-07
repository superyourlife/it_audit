package com.szkingdom.audit.module.techrisk.handler.stat;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.annual.AnnualSystemDeveloperDistinctStatHandler;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObject;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeRangeVo;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** 重要信息系统开发商跨机构去重处理器（§8 X）的机构级度量测试。 */
class AnnualSystemDeveloperDistinctStatHandlerTest {

    /** 机构内拆分多值、规范写法、排除“无”后去重，集合交给引擎跨机构合并。 */
    @Test
    void collectsNormalizedDistinctDevelopersPerInstitution() {
        TechRiskStatMeasure measure = load(
            row("ORG1", "1060110", "106000001", "91330000143090069c"),
            row("ORG1", "1060110", "106000002", " 91330000143090069C ，91440300708461136T"),
            row("ORG1", "1060110", "106000003", "无"),
            row("ORG1", "1060109", "106000004", "仅填名称"));

        assertEquals("SUCCESS", measure.getResultStatus());
        assertEquals(new BigDecimal("2"), measure.getNumericValue());
        assertEquals("2", measure.getRawValue());
        assertEquals(List.of("91330000143090069C", "91440300708461136T"),
            measure.getDistinctValues());
    }

    /** 缺码的机构没有有效开发商样本。 */
    @Test
    void missingCodesDoNotContributeAValidSample() {
        TechRiskStatMeasure measure = load(
            row("ORG1", "1060109", "106000001", "无"),
            row("ORG1", "1060101", "106000001", "核心交易系统"));

        assertEquals("EMPTY", measure.getResultStatus());
        org.junit.jupiter.api.Assertions.assertNull(measure.getNumericValue());
    }

    /** 处理器声明集合度量，只能配跨机构去重聚合。 */
    @Test
    void declaresDistinctSetMeasure() {
        assertEquals(TechRiskStatMeasureType.DISTINCT_SET,
            new AnnualSystemDeveloperDistinctStatHandler(mock(TechRiskSecurityOrgDao.class))
                .getMeasureType());
    }

    private TechRiskStatMeasure load(TechRiskSecurityOrgDao.IndicatorValueRow... rows) {
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        when(dao.selectLatestAnnualValues(anyList(), anyList())).thenReturn(List.of(rows));
        TechRiskObject object = new TechRiskObject();
        object.setId("OBJ1");
        object.setObjectCode("DISPLAY-ORG1");
        object.setSourceId("ORG1");
        TechRiskMetric metric = new TechRiskMetric();
        metric.setMetricCode("1060109_DISCOUNT_P");
        List<TechRiskStatMeasure> measures = new AnnualSystemDeveloperDistinctStatHandler(dao)
            .batchLoad(new TechRiskStatMetricLoadContext("annualSystemDeveloperDistinctStatHandler",
                List.of(object), List.of(metric), TechRiskTimeRangeVo.latestReport()));
        assertEquals(1, measures.size());
        return measures.get(0);
    }

    private TechRiskSecurityOrgDao.IndicatorValueRow row(String orgCode, String metricCode,
        String parentId, String value) {
        TechRiskSecurityOrgDao.IndicatorValueRow row = new TechRiskSecurityOrgDao.IndicatorValueRow();
        row.setOrgCode(orgCode);
        row.setReportYear("2026");
        row.setMetricCode(metricCode);
        row.setParentId(parentId);
        row.setIndicatorValue(value);
        return row;
    }
}
