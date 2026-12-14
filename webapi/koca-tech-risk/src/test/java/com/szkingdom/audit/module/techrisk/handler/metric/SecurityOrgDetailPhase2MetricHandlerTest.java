package com.szkingdom.audit.module.techrisk.handler.metric;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.metric.securityorg.SecurityOrgAiModelRatioMetricHandler;
import com.szkingdom.audit.module.techrisk.handler.metric.securityorg.SecurityOrgDepartmentDutyMetricHandler;
import com.szkingdom.audit.module.techrisk.handler.metric.securityorg.SecurityOrgImportantDataAssessmentMetricHandler;
import com.szkingdom.audit.module.techrisk.handler.metric.securityorg.SecurityOrgInstanceRatioMetricHandler;
import com.szkingdom.audit.module.techrisk.handler.metric.securityorg.SecurityOrgMlpsCoverageMetricHandler;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObject;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricLoadContext;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricValueVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeRangeVo;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 机构风险详情第二期第一批处理器（3、4、40、41、43、46、50、51、57）的口径测试。
 * 放在 handler.metric 包下是因为 securityorg 子目录超出了 Claude 读写工具的目录深度限制。
 */
class SecurityOrgDetailPhase2MetricHandlerTest {

    /** 3、4：职责类型严格按字典值匹配，多选拆分；没有职责类型填报时为空值。 */
    @Test
    void departmentDutyMatchesExactDictionaryValue() {
        TechRiskSecurityOrgDao dao = realtime(
            link("ORG1", "102040001", "102040201"), row("ORG1", "1020402", "102040201", "安全，运维"),
            link("ORG1", "102040002", "102040202"), row("ORG1", "1020402", "102040202", "数据管理"),
            row("ORG2", "1020402", "102040201", "数据治理"));
        SecurityOrgDepartmentDutyMetricHandler handler = new SecurityOrgDepartmentDutyMetricHandler(dao);

        assertEquals("true", value(handler, "ORG1", SecurityOrgDepartmentDutyMetricHandler.SECURITY_TARGET));
        // 12-14 用户确认：按填报字典的“数据管理”匹配（推翻决策 P），“数据治理”不再算。
        assertEquals("true", value(handler, "ORG1", SecurityOrgDepartmentDutyMetricHandler.DATA_TARGET));
        assertEquals("false", value(handler, "ORG2", SecurityOrgDepartmentDutyMetricHandler.DATA_TARGET));
        assertEquals("false", value(handler, "ORG2", SecurityOrgDepartmentDutyMetricHandler.SECURITY_TARGET));
        assertNull(value(handler, "ORG3", SecurityOrgDepartmentDutyMetricHandler.SECURITY_TARGET));
    }

    /** 43：是 / 否 转 true / false，未填为空值。 */
    @Test
    void mlpsCoverageConvertsYesNo() {
        SecurityOrgMlpsCoverageMetricHandler handler = new SecurityOrgMlpsCoverageMetricHandler(realtime(
            row("ORG1", "2010101", "201010001", "是"), row("ORG2", "2010101", null, "否")));

        assertEquals("true", value(handler, "ORG1", SecurityOrgMlpsCoverageMetricHandler.TARGET));
        assertEquals("false", value(handler, "ORG2", SecurityOrgMlpsCoverageMetricHandler.TARGET));
        assertNull(value(handler, "ORG3", SecurityOrgMlpsCoverageMetricHandler.TARGET));
    }

    /** 40、41：按模型计数；40 号按 1090108 是否用于交易执行（决策 B10）；安全评估在模型上或子实例上都认；没有模型为空值。 */
    @Test
    void aiRatiosCountModels() {
        SecurityOrgAiModelRatioMetricHandler handler = new SecurityOrgAiModelRatioMetricHandler(realtime(
            row("ORG1", "1090101", "109000001", "模型A"), row("ORG1", "1090108", "109000001", "是"),
            row("ORG1", "1090201", "109000001", "是"),
            row("ORG1", "1090101", "109000002", "模型B"), row("ORG1", "1090108", "109000002", "否"),
            link("ORG1", "109000002", "109020001"), row("ORG1", "1090201", "109020001", "是"),
            row("ORG1", "1090101", "109000003", "模型C"), row("ORG1", "1090105", "109000003", "交易执行"),
            row("ORG1", "1090201", "109000003", "否")));

        assertEquals("66.67", value(handler, "ORG1", SecurityOrgAiModelRatioMetricHandler.HIGH_RISK_TARGET));
        assertEquals("66.67", value(handler, "ORG1", SecurityOrgAiModelRatioMetricHandler.ASSESSED_TARGET));
        assertNull(value(handler, "ORG2", SecurityOrgAiModelRatioMetricHandler.HIGH_RISK_TARGET));
    }

    /** 第 5 版 1090105 多选按选项拆成子实例（109010501 挂在模型下），子实例上的“交易执行”也算高风险。 */
    @Test
    void aiHighRiskReadsSceneSubInstances() {
        SecurityOrgAiModelRatioMetricHandler handler = new SecurityOrgAiModelRatioMetricHandler(realtime(
            row("ORG1", "1090101", "109000001", "模型A"), row("ORG1", "1090108", "109000001", "否"),
            link("ORG1", "109000001", "109010501"), row("ORG1", "1090105", "109010501", "合规管理"),
            link("ORG1", "109000001", "109010502"), row("ORG1", "1090105", "109010502", "交易执行"),
            row("ORG1", "1090101", "109000002", "模型B"), row("ORG1", "1090108", "109000002", "否"),
            link("ORG1", "109000002", "109010503"), row("ORG1", "1090105", "109010503", "客户营销")));

        assertEquals("50", value(handler, "ORG1", SecurityOrgAiModelRatioMetricHandler.HIGH_RISK_TARGET));
    }

    /** 第 5 版 2010202 为进度字典：两个完成进度算已评估，其余进度不算；旧“是”仍算。 */
    @Test
    void cryptoRatioAcceptsDoneProgress() {
        SecurityOrgInstanceRatioMetricHandler handler = new SecurityOrgInstanceRatioMetricHandler(realtime(
            row("ORG1", "2010201", "201020001", "系统A"),
            row("ORG1", "2010202", "201020001", "完成系统商用密码评估，测评机构出具针对系统的商用密码应用安全性评估报告"),
            row("ORG1", "2010201", "201020002", "系统B"), row("ORG1", "2010202", "201020002", "将评估报告报密码局备案"),
            row("ORG1", "2010201", "201020003", "系统C"), row("ORG1", "2010202", "201020003", "开展商密改造"),
            row("ORG1", "2010201", "201020004", "系统D"), row("ORG1", "2010202", "201020004", "是")));

        assertEquals("75", value(handler, "ORG1", SecurityOrgInstanceRatioMetricHandler.CRYPTO_TARGET));
    }

    /** 57（第 5 版）：供应商命中国产名单即国产；选“其他”读是否国产；名单外供应商不算。 */
    @Test
    void securityProductRatioUsesVendorListThenFlag() {
        SecurityOrgInstanceRatioMetricHandler handler = new SecurityOrgInstanceRatioMetricHandler(realtime(
            row("ORG1", "1120501", "112050101", "防火墙"), row("ORG1", "1120502", "112050101", "奇安信"),
            row("ORG1", "1120501", "112050102", "WAF"), row("ORG1", "1120502", "112050102", "其他"),
            row("ORG1", "1120525", "112050102", "是"),
            row("ORG1", "1120501", "112050103", "IDS"), row("ORG1", "1120502", "112050103", "其他"),
            row("ORG1", "1120525", "112050103", "否"),
            row("ORG1", "1120504", "112050401", "终端防病毒"), row("ORG1", "1120505", "112050401", "Trend Micro")));

        assertEquals("50", value(handler, "ORG1", SecurityOrgInstanceRatioMetricHandler.SEC_PRODUCT_TARGET));
    }

    /** 46、57：按实例计数“是”的占比；分母为 0 为空值。 */
    @Test
    void instanceRatiosCountYes() {
        SecurityOrgInstanceRatioMetricHandler handler = new SecurityOrgInstanceRatioMetricHandler(realtime(
            row("ORG1", "2010201", "201020001", "核心交易系统"), row("ORG1", "2010202", "201020001", "是"),
            row("ORG1", "2010201", "201020002", "集中交易系统"), row("ORG1", "2010202", "201020002", "否"),
            row("ORG1", "1120501", "112050101", "防火墙"), row("ORG1", "1120525", "112050101", "是"),
            row("ORG1", "1120501", "112050102", "WAF"),
            row("ORG1", "1120501", "112050103", "IDS"), row("ORG1", "1120525", "112050103", "否"),
            row("ORG1", "1120501", "112050104", "堡垒机"), row("ORG1", "1120525", "112050104", "是"),
            // 其他类别各有自己的“是否国产”字段：1120504 → 1120526，1120522 → 1120532。
            row("ORG1", "1120504", "112050401", "终端防病毒"), row("ORG1", "1120526", "112050401", "否"),
            row("ORG1", "1120522", "112052201", "应急响应服务"), row("ORG1", "1120532", "112052201", "是"),
            row("ORG1", "1120525", "112050401", "是")));

        assertEquals("50", value(handler, "ORG1", SecurityOrgInstanceRatioMetricHandler.CRYPTO_TARGET));
        // 8 类合计：6 条产品，国产 3 条（112050401 上误挂的 1120525 不算，那一类看 1120526）。
        assertEquals("50", value(handler, "ORG1", SecurityOrgInstanceRatioMetricHandler.SEC_PRODUCT_TARGET));
        assertNull(value(handler, "ORG2", SecurityOrgInstanceRatioMetricHandler.CRYPTO_TARGET));
    }

    /** 50：仅已申报记录参与，缺评估时间即否；51：任一“否”即否；没有填报为空值。 */
    @Test
    void importantDataAssessments() {
        SecurityOrgImportantDataAssessmentMetricHandler handler =
            new SecurityOrgImportantDataAssessmentMetricHandler(annual(
                row("ORG1", "1100101", "110000001", "客户信息"), row("ORG1", "1100301", "110000001", "是"),
                row("ORG1", "1100302", "110000001", "2026-03"), row("ORG1", "1100401", "110000001", "是"),
                row("ORG1", "1100101", "110000002", "交易数据"), row("ORG1", "1100301", "110000002", "是"),
                row("ORG1", "1100302", "110000002", "无"), row("ORG1", "1100401", "110000002", "否"),
                row("ORG2", "1100101", "110000001", "客户信息"), row("ORG2", "1100301", "110000001", "否"),
                row("ORG2", "1100401", "110000001", "是"),
                row("ORG3", "1100101", "110000001", "客户信息"), row("ORG3", "1100301", "110000001", "是"),
                row("ORG3", "1100302", "110000001", "2025-12"),
                row("ORG3", "1100301", "110000002", "否"),
                row("ORG5", "1100301", "110000001", "是"),
                row("ORG4", "1100101", "110000001", "客户信息")));

        assertEquals("false", value(handler, "ORG1", SecurityOrgImportantDataAssessmentMetricHandler.EXPORT_TARGET));
        assertEquals("false", value(handler, "ORG1", SecurityOrgImportantDataAssessmentMetricHandler.RISK_TARGET));
        // 机构全部未申报时为空值。
        assertNull(value(handler, "ORG2", SecurityOrgImportantDataAssessmentMetricHandler.EXPORT_TARGET));
        assertEquals("false", value(handler, "ORG5", SecurityOrgImportantDataAssessmentMetricHandler.EXPORT_TARGET));
        assertNull(value(handler, "ORG4", SecurityOrgImportantDataAssessmentMetricHandler.EXPORT_TARGET));
        assertEquals("true", value(handler, "ORG2", SecurityOrgImportantDataAssessmentMetricHandler.RISK_TARGET));
        assertEquals("true", value(handler, "ORG3", SecurityOrgImportantDataAssessmentMetricHandler.EXPORT_TARGET));
        assertNull(value(handler, "ORG3", SecurityOrgImportantDataAssessmentMetricHandler.RISK_TARGET));
    }

    /** 不在本处理器负责范围内的指标不返回值。 */
    @Test
    void ignoresOtherMetrics() {
        SecurityOrgMlpsCoverageMetricHandler handler = new SecurityOrgMlpsCoverageMetricHandler(realtime(
            row("ORG1", "2010101", null, "是")));
        assertEquals(0, handler.batchLoad(context("ORG1", "OTHER_METRIC")).size());
    }

    private String value(TechRiskMetricHandler handler, String orgCode, String metricCode) {
        List<TechRiskMetricValueVo> values = handler.batchLoad(context(orgCode, metricCode));
        assertEquals(1, values.size());
        assertEquals("OBJ-" + orgCode, values.get(0).getObjectId());
        return values.get(0).getRawValue();
    }

    private TechRiskMetricLoadContext context(String orgCode, String metricCode) {
        TechRiskObject object = new TechRiskObject();
        object.setId("OBJ-" + orgCode);
        object.setSourceId(orgCode);
        TechRiskMetric metric = new TechRiskMetric();
        metric.setMetricCode(metricCode);
        metric.setDataType("NUMBER");
        return new TechRiskMetricLoadContext("handler", List.of(object), List.of(metric),
            TechRiskTimeRangeVo.latestReport());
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

    private TechRiskSecurityOrgDao.IndicatorValueRow link(String orgCode, String parentId, String childId) {
        return row(orgCode, childId, parentId, null);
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
