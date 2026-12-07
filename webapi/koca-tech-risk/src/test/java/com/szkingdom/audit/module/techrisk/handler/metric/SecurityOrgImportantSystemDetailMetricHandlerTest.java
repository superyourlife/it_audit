package com.szkingdom.audit.module.techrisk.handler.metric;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.metric.securityorg.SecurityOrgCiProtectionAssessmentMetricHandler;
import com.szkingdom.audit.module.techrisk.handler.metric.securityorg.SecurityOrgImportantSystemDetailMetricHandler;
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
 * 机构风险详情第二期第二批（15–39 号，系统级和关基）处理器的口径测试。
 * 放在 handler.metric 包下的原因同 SecurityOrgDetailPhase2MetricHandlerTest。
 */
class SecurityOrgImportantSystemDetailMetricHandlerTest {

    private static final String S1 = "106000001";
    private static final String S2 = "106000002";
    private static final String S3 = "106000003";

    /** ORG1 关基机构 3 个系统；ORG2 非关基机构同样数据；ORG3 没有任何报送。 */
    private TechRiskSecurityOrgDao dao() {
        List<TechRiskSecurityOrgDao.IndicatorValueRow> rows = new ArrayList<>();
        for (String org : List.of("ORG1", "ORG2")) {
            rows.addAll(List.of(
                row(org, "1060103", S1, "ORG2".equals(org) ? "是" : "否"),
                row(org, "1060101", S1, "交易系统"), row(org, "1060105", S1, "三级"),
                row(org, "1060108", S1, "外购"), row(org, "1060202", S1, "80"), row(org, "1060203", S1, "2"),
                row(org, "1060204", S1, "78"), row(org, "1060302", S1, "同城机房"), row(org, "1060304", S1, "无"),
                row(org, "1060307", S1, "每日"), row(org, "1060308", S1, "每月"), row(org, "1060501", S1, "36.75"),
                row(org, "1060502", S1, "12.5"), row(org, "1060603", S1, "2"), row(org, "1060701", S1, "每周"),
                row(org, "1060101", S2, "登记系统"), row(org, "1060105", S2, "四级"),
                row(org, "1060108", S2, "完全自主开发"), row(org, "1060202", S2, "20"), row(org, "1060203", S2, "3"),
                row(org, "1060204", S2, "20"), row(org, "1060302", S2, "无"), row(org, "1060304", S2, "无"),
                row(org, "1060307", S2, "每日"), row(org, "1060308", S2, "按需"), row(org, "1060501", S2, "48.25"),
                row(org, "1060603", S2, "0"), row(org, "1060701", S2, "每月"),
                row(org, "1060101", S3, "估值系统"), row(org, "1060105", S3, "二级"),
                row(org, "1060307", S3, "每周"), row(org, "1060701", S3, "每季"), row(org, "1060603", S3, "1"),
                // 演练子实例编号全机构连续：S1 两条（2024-11 超出近 24 个月），S3 一条 2025 年。
                row(org, "106080001", S1, null), row(org, "1060801", "106080001", "2024-11"),
                row(org, "106080002", S1, null), row(org, "1060801", "106080002", "2026-03"),
                row(org, "106080003", S3, null), row(org, "1060801", "106080003", "2025-06")));
        }
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        when(dao.selectLatestAnnualValues(anyList(), anyList())).thenReturn(rows);
        TechRiskSecurityOrgDao.CiUnitFlagRow ci = new TechRiskSecurityOrgDao.CiUnitFlagRow();
        ci.setOrgCode("ORG1");
        ci.setCiUnitFlag("Y");
        TechRiskSecurityOrgDao.CiUnitFlagRow notCi = new TechRiskSecurityOrgDao.CiUnitFlagRow();
        notCi.setOrgCode("ORG2");
        notCi.setCiUnitFlag("N");
        when(dao.selectCiUnitFlags(anyList())).thenReturn(new ArrayList<>(Arrays.asList(ci, notCi)));
        return dao;
    }

    /** 比例类：外购、变更（先求和再除）、灾备、压力测试、演练覆盖率。 */
    @Test
    void ratios() {
        SecurityOrgImportantSystemDetailMetricHandler handler = handler();
        assertEquals("33.33", value(handler, "ORG2", SecurityOrgImportantSystemDetailMetricHandler.OUTSOURCED_RATIO));
        // (2 + 3) ÷ (80 + 20)；S3 没填变更总数不计入。
        assertEquals("5", value(handler, "ORG2", SecurityOrgImportantSystemDetailMetricHandler.EMERGENCY_CHANGE_RATIO));
        assertEquals("98", value(handler, "ORG2", SecurityOrgImportantSystemDetailMetricHandler.CHANGE_SUCCESS_RATIO));
        // 同城或异地任一不为空且不为“无”：只有 S1。
        assertEquals("33.33", value(handler, "ORG2", SecurityOrgImportantSystemDetailMetricHandler.DR_RATIO));
        assertEquals("66.67", value(handler, "ORG2", SecurityOrgImportantSystemDetailMetricHandler.STRESS_TEST_RATIO));
        // 2026 年报：近 24 个月 = 2025-01 ～ 2026-12；S1（2026-03）、S3（2025-06）覆盖，2024-11 不算。
        assertEquals("66.67", value(handler, "ORG2", SecurityOrgImportantSystemDetailMetricHandler.DRILL_COVERAGE_2Y));
        assertEquals("33.33", value(handler, "ORG2", SecurityOrgImportantSystemDetailMetricHandler.DRILL_THIS_YEAR));
        assertNull(value(handler, "ORG3", SecurityOrgImportantSystemDetailMetricHandler.OUTSOURCED_RATIO));
    }

    /** 枚举：按字典顺序计数，字典外取值排在后面；漏洞扫描只看三级及以上。 */
    @Test
    void enumCounts() {
        SecurityOrgImportantSystemDetailMetricHandler handler = handler();
        assertEquals("{\"每日\":2,\"每周\":1,\"每月\":0,\"每季\":0,\"每半年\":0,\"每年\":0}",
            value(handler, "ORG2", SecurityOrgImportantSystemDetailMetricHandler.BACKUP_FREQ));
        assertEquals("{\"每日\":0,\"每周\":0,\"每月\":1,\"每季\":0,\"每半年\":0,\"每年\":0,\"按需\":1}",
            value(handler, "ORG2", SecurityOrgImportantSystemDetailMetricHandler.BACKUP_VERIFY_FREQ));
        assertEquals("{\"每周\":1,\"每月\":1,\"每季\":0,\"每半年\":0,\"每年\":0,\"未开展\":0,\"其他\":0}",
            value(handler, "ORG2", SecurityOrgImportantSystemDetailMetricHandler.VULN_SCAN_FREQ));
    }

    /** 日志留存：机构值为全部系统之和，没填的系统不计入。 */
    @Test
    void retentionSums() {
        SecurityOrgImportantSystemDetailMetricHandler handler = handler();
        assertEquals("每周", measure(handler, "ORG2", SecurityOrgImportantSystemDetailMetricHandler.BACKUP_FREQ).getSingleValue());
        assertEquals("85", value(handler, "ORG2", SecurityOrgImportantSystemDetailMetricHandler.BIZ_LOG_RETENTION));
        assertEquals("12.5", value(handler, "ORG2", SecurityOrgImportantSystemDetailMetricHandler.SYSTEM_LOG_RETENTION));
    }

    /** 日志留存填 -1 为永久留存：该系统不计入求和；全部系统都是 -1 时为空值，不计入样本。 */
    @Test
    void permanentRetentionExcluded() {
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        when(dao.selectLatestAnnualValues(anyList(), anyList())).thenReturn(new ArrayList<>(Arrays.asList(
            row("ORG1", "1060101", S1, "交易系统"), row("ORG1", "1060501", S1, "-1"),
            row("ORG1", "1060101", S2, "登记系统"), row("ORG1", "1060501", S2, "60"),
            row("ORG1", "1060101", S3, "估值系统"), row("ORG1", "1060501", S3, "24"),
            row("ORG2", "1060101", S1, "交易系统"), row("ORG2", "1060501", S1, "-1"),
            row("ORG2", "1060101", S2, "登记系统"), row("ORG2", "1060501", S2, "-1.00"))));
        SecurityOrgImportantSystemDetailMetricHandler handler = new SecurityOrgImportantSystemDetailMetricHandler(dao);
        assertEquals("24", measure(handler, "ORG1", SecurityOrgImportantSystemDetailMetricHandler.BIZ_LOG_RETENTION).getSingleValue());
        assertEquals("永久留存", measure(handler, "ORG2", SecurityOrgImportantSystemDetailMetricHandler.BIZ_LOG_RETENTION).getSingleValue());
        assertEquals("84", value(handler, "ORG1", SecurityOrgImportantSystemDetailMetricHandler.BIZ_LOG_RETENTION));
        assertNull(value(handler, "ORG2", SecurityOrgImportantSystemDetailMetricHandler.BIZ_LOG_RETENTION));
    }

    /** 26：终点固定为报送年度 12 月。2025 年报 → 2024-01～2025-12，运行月 2026-11 不影响结果。 */
    @Test
    void drillCoverageAnchoredToReportYear() {
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        List<TechRiskSecurityOrgDao.IndicatorValueRow> rows = new ArrayList<>(List.of(
            row("ORG1", "1060101", S1, "交易系统"), row("ORG1", "1060101", S2, "登记系统"),
            row("ORG1", "1060101", S3, "估值系统"),
            row("ORG1", "106080001", S1, null), row("ORG1", "1060801", "106080001", "2026-03"),
            row("ORG1", "106080002", S2, null), row("ORG1", "1060801", "106080002", "2023-12"),
            row("ORG1", "106080003", S3, null), row("ORG1", "1060801", "106080003", "2025-06")));
        rows.forEach(item -> item.setReportYear("2025"));
        when(dao.selectLatestAnnualValues(anyList(), anyList())).thenReturn(rows);
        SecurityOrgImportantSystemDetailMetricHandler handler = new SecurityOrgImportantSystemDetailMetricHandler(dao) {
            @Override
            protected YearMonth currentMonth() {
                return YearMonth.of(2026, 11);
            }
        };
        // 只有 S3（2025-06）在窗口内；按运行月算会是 2/3。
        assertEquals("33.33", value(handler, "ORG1", SecurityOrgImportantSystemDetailMetricHandler.DRILL_COVERAGE_2Y));
    }

    /** 关基版本：所有机构均按系统标志取样。 */
    @Test
    void ciVariants() {
        SecurityOrgImportantSystemDetailMetricHandler handler = handler();
        String ci = SecurityOrgImportantSystemDetailMetricHandler.CI_PREFIX;
        assertNull(value(handler, "ORG1", ci + SecurityOrgImportantSystemDetailMetricHandler.OUTSOURCED_RATIO));
        assertEquals("100", value(handler, "ORG2", ci + SecurityOrgImportantSystemDetailMetricHandler.OUTSOURCED_RATIO));
        assertEquals("100", value(handler, "ORG2", ci + SecurityOrgImportantSystemDetailMetricHandler.DRILL_THIS_YEAR));
        assertEquals("false", value(handler, "ORG2", ci + SecurityOrgImportantSystemDetailMetricHandler.DR_RATIO));
        assertNull(value(handler, "ORG3", ci + SecurityOrgImportantSystemDetailMetricHandler.BACKUP_FREQ));
    }

    /** 39：关基机构近 12 个月有评估为 true，过早为 false；非关基为空值。 */
    @Test
    void ciProtectionAssessment() {
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        when(dao.selectLatestRealtimeValues(anyList(), anyList())).thenReturn(new ArrayList<>(Arrays.asList(
            row("ORG1", "2010303", "201030001", "2025-12"), row("ORG4", "2010303", "201030001", "2025-11"))));
        TechRiskSecurityOrgDao.CiUnitFlagRow ci1 = new TechRiskSecurityOrgDao.CiUnitFlagRow();
        ci1.setOrgCode("ORG1");
        ci1.setCiUnitFlag("Y");
        TechRiskSecurityOrgDao.CiUnitFlagRow ci4 = new TechRiskSecurityOrgDao.CiUnitFlagRow();
        ci4.setOrgCode("ORG4");
        ci4.setCiUnitFlag("Y");
        when(dao.selectCiUnitFlags(anyList())).thenReturn(new ArrayList<>(Arrays.asList(ci1, ci4)));
        SecurityOrgCiProtectionAssessmentMetricHandler handler = new SecurityOrgCiProtectionAssessmentMetricHandler(dao) {
            @Override
            protected YearMonth currentMonth() {
                return YearMonth.of(2026, 11);
            }
        };
        assertEquals("true", value(handler, "ORG1", SecurityOrgCiProtectionAssessmentMetricHandler.TARGET));
        assertEquals("false", value(handler, "ORG4", SecurityOrgCiProtectionAssessmentMetricHandler.TARGET));
        assertNull(value(handler, "ORG2", SecurityOrgCiProtectionAssessmentMetricHandler.TARGET));
    }

    /** 固定运行当月为 2026-11。 */
    private SecurityOrgImportantSystemDetailMetricHandler handler() {
        return new SecurityOrgImportantSystemDetailMetricHandler(dao()) {
            @Override
            protected YearMonth currentMonth() {
                return YearMonth.of(2026, 11);
            }
        };
    }

    private String value(TechRiskMetricHandler handler, String orgCode, String metricCode) {
        return measure(handler, orgCode, metricCode).getRawValue();
    }

    private TechRiskMetricValueVo measure(TechRiskMetricHandler handler, String orgCode, String metricCode) {
        TechRiskObject object = new TechRiskObject();
        object.setId("OBJ-" + orgCode);
        object.setSourceId(orgCode);
        TechRiskMetric metric = new TechRiskMetric();
        metric.setMetricCode(metricCode);
        metric.setDataType("NUMBER");
        List<TechRiskMetricValueVo> values = handler.batchLoad(new TechRiskMetricLoadContext("handler",
            List.of(object), List.of(metric), TechRiskTimeRangeVo.latestReport()));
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
