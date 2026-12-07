package com.szkingdom.audit.module.techrisk.handler.stat.securityorg;

import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMeasure;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObject;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/** 证券机构统计处理器公共方法测试。 */
class TechRiskSecurityOrgStatHandlerUtilsTest {

    /** 机构编码必须优先使用同步来源编号，并统一去除首尾空白。 */
    @Test
    void resolvesNormalizedSecurityOrgCode() {
        TechRiskObject object = new TechRiskObject();
        object.setSourceId(" ORG-SOURCE ");
        object.setObjectCode("ORG-CODE");

        assertEquals("ORG-SOURCE", TechRiskSecurityOrgStatHandlerUtils.resolveOrgCode(object));

        object.setSourceId(" ");
        assertEquals("ORG-CODE", TechRiskSecurityOrgStatHandlerUtils.resolveOrgCode(object));
        object.setObjectCode(" ");
        assertNull(TechRiskSecurityOrgStatHandlerUtils.resolveOrgCode(object));
    }

    /** 对象和指标筛选必须剔除空项及无法参与统计的记录。 */
    @Test
    void filtersInvalidObjectsAndMetrics() {
        TechRiskObject validObject = new TechRiskObject();
        validObject.setObjectCode("ORG1");
        TechRiskObject invalidObject = new TechRiskObject();
        invalidObject.setObjectCode(" ");
        TechRiskMetric validMetric = new TechRiskMetric();
        validMetric.setMetricCode("M1");
        TechRiskMetric invalidMetric = new TechRiskMetric();
        invalidMetric.setMetricCode(" ");

        assertEquals(List.of(validObject), TechRiskSecurityOrgStatHandlerUtils.validObjects(
            List.of(validObject, invalidObject)));
        assertEquals(List.of(validMetric), TechRiskSecurityOrgStatHandlerUtils.validMetrics(
            List.of(validMetric, invalidMetric)));
    }

    /** 数值度量构造必须统一成功状态和强类型值。 */
    @Test
    void createsSuccessfulNumericMeasure() {
        TechRiskStatMeasure measure = TechRiskSecurityOrgStatHandlerUtils.number(
            "OBJ1", "M1", "12.5", new BigDecimal("12.5"));

        assertEquals("OBJ1", measure.getObjectId());
        assertEquals("M1", measure.getMetricCode());
        assertEquals("12.5", measure.getRawValue());
        assertEquals(new BigDecimal("12.5"), measure.getNumericValue());
        assertEquals("SUCCESS", measure.getResultStatus());
    }

    /** 统一时间段解析：破折号、“至”、单个短横线连接的日期或年月都能拆出开始和结束。 */
    @Test
    void splitsPeriodsInEveryReportedFormat() {
        assertEquals("2026-03-14", TechRiskSecurityOrgStatHandlerUtils.periodStart(
            "2026-03-14-2026-03-25"));
        assertEquals("2026-03-25", TechRiskSecurityOrgStatHandlerUtils.periodEnd(
            "2026-03-14-2026-03-25"));
        assertEquals("2025-01", TechRiskSecurityOrgStatHandlerUtils.periodStart("2025-01—2025-05"));
        assertEquals("2025-05", TechRiskSecurityOrgStatHandlerUtils.periodEnd("2025-01—2025-05"));
        assertEquals("2025-01", TechRiskSecurityOrgStatHandlerUtils.periodStart("2025-01-2025-05"));
        assertEquals("2025-05", TechRiskSecurityOrgStatHandlerUtils.periodEnd("2025-01-2025-05"));
        assertEquals("2025-06-15", TechRiskSecurityOrgStatHandlerUtils.periodEnd(
            "2025-06-01 至 2025-06-15"));
        // 单个日期或年月不是时间段，开始和结束相同。
        assertEquals("2025-06-01", TechRiskSecurityOrgStatHandlerUtils.periodStart("2025-06-01"));
        assertEquals("2025-06", TechRiskSecurityOrgStatHandlerUtils.periodEnd("2025-06"));
        assertNull(TechRiskSecurityOrgStatHandlerUtils.periodEnd(" "));
    }
}
