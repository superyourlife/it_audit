package com.szkingdom.audit.module.techrisk.handler.metric;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.metric.securityorg.SecurityOrgAttackDefenseDrillMetricHandler;
import com.szkingdom.audit.module.techrisk.handler.metric.securityorg.SecurityOrgImportantDataAssessmentMetricHandler;
import com.szkingdom.audit.module.techrisk.handler.metric.securityorg.SecurityOrgItAuditMetricHandler;
import com.szkingdom.audit.module.techrisk.handler.metric.securityorg.SecurityOrgMlpsCoverageMetricHandler;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObject;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricLoadContext;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricValueVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeRangeVo;
import org.junit.jupiter.api.Test;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 机构风险详情第二期第三批（12、13、14、45、48、49 号）处理器的口径测试；运行当月固定为 2026-11。
 * 放在 handler.metric 包下的原因同 SecurityOrgDetailPhase2MetricHandlerTest。
 */
class SecurityOrgDetailPhase2Batch3MetricHandlerTest {

    private static final YearMonth NOW = YearMonth.of(2026, 11);

    /**
     * 12、13、14：终点固定为报送年度 12 月（2026 年报 → 2026-12），与运行月份无关（这里故意把运行月设成 2027-03）；
     * 审计范围是“大类/子类”写法，也兼容只填子类和 JSON 数组；只填“未开展”按 0；没填为空值。
     */
    @Test
    void itAudit() {
        SecurityOrgItAuditMetricHandler handler = new SecurityOrgItAuditMetricHandler(annual(
            // A：全面审计，不算专项。
            row("ORG1", "2010501", "201050001", "内部审计"), row("ORG1", "2010502", "201050001", "全面审计"),
            row("ORG1", "2010503", "201050001", "2026-01—2026-06"),
            // B：专项审计/信息技术治理、应急管理、其他（“其他”不计覆盖）。
            row("ORG1", "2010501", "201050002", "内部审计"),
            row("ORG1", "2010502", "201050002", "专项审计/信息技术治理,专项审计/应急管理,专项审计/其他"),
            row("ORG1", "2010503", "201050002", "2025-07—2026-06"),
            // C：专项审计/信息技术安全管理，终止月 2024-12，在近 36 个月内、不在近 12 个月内。
            row("ORG1", "2010501", "201050003", "外部审计"), row("ORG1", "2010502", "201050003", "专项审计/信息技术安全管理"),
            row("ORG1", "2010503", "201050003", "2024-01—2024-12"),
            // 外部全面审计：2024-06 算，2023-12 超出 2024-01～2026-12。
            row("ORG1", "2010501", "201050004", "外部审计"), row("ORG1", "2010502", "201050004", "全面审计"),
            row("ORG1", "2010503", "201050004", "2024-03-2024-06"),
            row("ORG1", "2010501", "201050005", "外部审计"), row("ORG1", "2010502", "201050005", "全面审计"),
            row("ORG1", "2010503", "201050005", "2023-01—2023-12"),
            // 终止月 2027-03 在报送年度之后，不计入（按运行月算会被计入）。
            row("ORG1", "2010501", "201050006", "内部审计"),
            row("ORG1", "2010502", "201050006", "专项审计/信息技术合规与风险管理"),
            row("ORG1", "2010503", "201050006", "2027-01—2027-03"),
            row("ORG2", "2010501", "201050001", "未开展"),
            row("ORG4", "2010501", "201050001", "外部审计"),
            row("ORG4", "2010502", "201050001", "[[\"专项审计\",\"应急管理\"],[\"全面审计\"]]"),
            row("ORG4", "2010503", "201050001", "2026-01—2026-03"),
            row("ORG5", "2010501", "201050001", "内部审计"), row("ORG5", "2010502", "201050001", "信息技术治理"),
            row("ORG5", "2010503", "201050001", "2025-12"))) {
            @Override
            protected YearMonth currentMonth() {
                return YearMonth.of(2027, 3);
            }
        };
        // 近 12 个月 = 2026-01～2026-12：只有 B。
        assertEquals("1", value(handler, "ORG1", SecurityOrgItAuditMetricHandler.SPECIAL_COUNT_TARGET));
        // 近 36 个月 = 2024-01～2026-12：B、C 覆盖 信息技术治理、应急管理、信息技术安全管理 = 3 / 4（需求示例）。
        assertEquals("75", value(handler, "ORG1", SecurityOrgItAuditMetricHandler.SPECIAL_COVERAGE_TARGET));
        assertEquals("1", value(handler, "ORG1", SecurityOrgItAuditMetricHandler.EXTERNAL_FULL_TARGET));
        assertEquals("0", value(handler, "ORG2", SecurityOrgItAuditMetricHandler.SPECIAL_COUNT_TARGET));
        assertEquals("0", value(handler, "ORG2", SecurityOrgItAuditMetricHandler.SPECIAL_COVERAGE_TARGET));
        assertNull(value(handler, "ORG3", SecurityOrgItAuditMetricHandler.EXTERNAL_FULL_TARGET));
        // JSON 数组写法：同一条记录既是专项也是全面。
        assertEquals("1", value(handler, "ORG4", SecurityOrgItAuditMetricHandler.SPECIAL_COUNT_TARGET));
        assertEquals("25", value(handler, "ORG4", SecurityOrgItAuditMetricHandler.SPECIAL_COVERAGE_TARGET));
        assertEquals("1", value(handler, "ORG4", SecurityOrgItAuditMetricHandler.EXTERNAL_FULL_TARGET));
        // 只填子类（仿真数据写法）按类别推断为专项；2025-12 不在 2026 年报的近 12 个月内。
        assertEquals("0", value(handler, "ORG5", SecurityOrgItAuditMetricHandler.SPECIAL_COUNT_TARGET));
        assertEquals("25", value(handler, "ORG5", SecurityOrgItAuditMetricHandler.SPECIAL_COVERAGE_TARGET));
    }

    /** 45：三级系统全部在本年度测评为 true；有一条为“无”或往年即 false；没有三级系统为空值。 */
    @Test
    void levelThreeTested() {
        SecurityOrgMlpsCoverageMetricHandler handler = new SecurityOrgMlpsCoverageMetricHandler(realtime(
            row("ORG1", "2010101", "2010100", "是"),
            row("ORG1", "2010104", "201010001", "三级"), row("ORG1", "2010106", "201010001", "2026-02"),
            row("ORG1", "2010104", "201010002", "二级"), row("ORG1", "2010106", "201010002", "无"),
            row("ORG2", "2010102", "201010001", "交易系统"), row("ORG2", "2010104", "201010001", "三级"),
            row("ORG2", "2010106", "201010001", "2025-12"),
            row("ORG4", "2010104", "201010001", "三级"), row("ORG4", "2010106", "201010001", "无"),
            row("ORG3", "2010104", "201010001", "二级"))) {
            @Override
            protected YearMonth currentMonth() {
                return NOW;
            }
        };
        assertEquals("true", value(handler, "ORG1", SecurityOrgMlpsCoverageMetricHandler.L3_TESTED_TARGET));
        assertEquals("false", value(handler, "ORG2", SecurityOrgMlpsCoverageMetricHandler.L3_TESTED_TARGET));
        assertEquals("false", value(handler, "ORG4", SecurityOrgMlpsCoverageMetricHandler.L3_TESTED_TARGET));
        assertNull(value(handler, "ORG3", SecurityOrgMlpsCoverageMetricHandler.L3_TESTED_TARGET));
        // 43 号不受新目标影响。
        assertEquals("true", value(handler, "ORG1", SecurityOrgMlpsCoverageMetricHandler.TARGET));
    }

    /** 48：按起始年月计本年度次数；单短横线连接的日期段也能解析；没有记录为空值。 */
    @Test
    void attackDefenseDrillCount() {
        SecurityOrgAttackDefenseDrillMetricHandler handler = new SecurityOrgAttackDefenseDrillMetricHandler(realtime(
            row("ORG1", "2010401", "201040001", "行业级"), row("ORG1", "2010402", "201040001", "2026-04-13-2026-04-17"),
            row("ORG1", "2010401", "201040002", "省级"), row("ORG1", "2010402", "201040002", "2025-12-28—2026-01-05"),
            row("ORG1", "2010401", "201040003", "市级"), row("ORG1", "2010402", "201040003", "2026-09-14至2026-09-16"))) {
            @Override
            protected YearMonth currentMonth() {
                return NOW;
            }
        };
        assertEquals("2", value(handler, "ORG1", SecurityOrgAttackDefenseDrillMetricHandler.TARGET));
        assertNull(value(handler, "ORG2", SecurityOrgAttackDefenseDrillMetricHandler.TARGET));
    }

    /** 49：存储记录按等保定级字典计数，字典外取值排在后面。 */
    @Test
    void storageLevelCounts() {
        SecurityOrgImportantDataAssessmentMetricHandler handler = new SecurityOrgImportantDataAssessmentMetricHandler(annual(
            row("ORG1", "1100101", "110000001", "客户信息"),
            row("ORG1", "1100201", "110020001", "交易"), row("ORG1", "1100201", "110020002", "结算"),
            row("ORG1", "1100201", "110020003", "交易"), row("ORG1", "1100201", "110020004", "结算"),
            row("ORG1", "110020001", "110000001", null), row("ORG1", "1100202", "110020001", "三级"),
            row("ORG1", "110020002", "110000001", null), row("ORG1", "1100202", "110020002", "二级"),
            row("ORG1", "110020003", "110000001", null), row("ORG1", "1100202", "110020003", "三级"),
            row("ORG1", "110020004", "110000001", null), row("ORG1", "1100202", "110020004", "待定")));
        assertEquals("{\"一级\":0,\"二级\":0,\"三级\":1,\"四级\":0,\"五级\":0,\"未定级\":0}",
            value(handler, "ORG1", SecurityOrgImportantDataAssessmentMetricHandler.STORAGE_LEVEL_TARGET));
        assertNull(value(handler, "ORG2", SecurityOrgImportantDataAssessmentMetricHandler.STORAGE_LEVEL_TARGET));
    }

    private String value(TechRiskMetricHandler handler, String orgCode, String metricCode) {
        TechRiskObject object = new TechRiskObject();
        object.setId("OBJ-" + orgCode);
        object.setSourceId(orgCode);
        TechRiskMetric metric = new TechRiskMetric();
        metric.setMetricCode(metricCode);
        metric.setDataType("NUMBER");
        List<TechRiskMetricValueVo> values = handler.batchLoad(new TechRiskMetricLoadContext("handler",
            List.of(object), List.of(metric), TechRiskTimeRangeVo.latestReport()));
        assertEquals(1, values.size());
        return values.get(0).getRawValue();
    }

    private TechRiskSecurityOrgDao realtime(TechRiskSecurityOrgDao.IndicatorValueRow... rows) {
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        when(dao.selectLatestRealtimeValues(anyList(), anyList())).thenReturn(new ArrayList<>(Arrays.asList(rows)));
        return dao;
    }

    private TechRiskSecurityOrgDao annual(TechRiskSecurityOrgDao.IndicatorValueRow... rows) {
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        when(dao.selectLatestAnnualValues(anyList(), anyList())).thenReturn(new ArrayList<>(Arrays.asList(rows)));
        return dao;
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
