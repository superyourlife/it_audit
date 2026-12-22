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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** 证券机构软件供应链国产化派生指标处理器测试。 */
class SecurityOrgDomesticSupplyChainMetricHandlerTest {

    @Test
    void countsDomesticNamesForEachOrganizationAndTargetMetric() {
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        when(dao.selectValues(List.of("ORG-1", "ORG-2"), "2025",
            List.of("1060403", "1060405", "1060407", "1060410",
                "1060412", "1060413", "1060414", "1060416", "1120201", "1120203", "1120205")))
            .thenReturn(List.of(
                row("ORG-1", "P1", "1060403", "达梦数据库"),
                row("ORG-1", "P1", "1060403", "KingbaseES"),
                row("ORG-1", "P2", "1060403", "达梦数据库"),
                row("ORG-1", "P1", "1060405", "Apache Tomcat"),
                row("ORG-1", "P1", "1060407", "龙芯中科"),
                row("ORG-1", "112020001", "1120201", "海外公有云"),
                row("ORG-1", "112020001", "1120203", "亚马逊云科技"),
                row("ORG-1", "P1", "1060410", "中科曙光"),
                row("ORG-1", "P2", "1060403", "Oracle Database"),
                row("ORG-2", "P3", "1060403", "人大金仓"),
                row("ORG-2", "P3", "1060405", "东方通中间件(TongWeb/TongHTTP)"),
                row("ORG-2", "P3", "1060407", "Intel"),
                row("ORG-2", "112020001", "1120201", "私有云"),
                row("ORG-2", "112020001", "1120203", "华为云"),
                row("ORG-2", "P3", "1060410", "新华三 H3C")));

        SecurityOrgDomesticSupplyChainMetricHandler handler =
            new SecurityOrgDomesticSupplyChainMetricHandler(dao);

        List<TechRiskMetric> metrics = List.of(
            metric("DB_DOMESTIC", "数据库产品名称_国产"),
            metric("MIDDLEWARE_DOMESTIC", "中间件产品名称_国产"),
            metric("CPU_DOMESTIC", "中央处理器名称_国产"),
            metric("CLOUD_DOMESTIC", "云平台厂商_国产"),
            metric("SERVER_DOMESTIC", "服务器厂商_国产"));

        Map<String, TechRiskMetricValueVo> values = handler.batchLoad(new TechRiskMetricLoadContext(
                "securityOrgDomesticSupplyChainMetricHandler",
                List.of(object("ORG-1"), object("ORG-2")), metrics,
                TechRiskTimeRangeVo.reportYears("2025", "2025")))
            .stream()
            .collect(Collectors.toMap(value -> value.getObjectId() + ":" + value.getMetricCode(),
                Function.identity()));

        assertEquals("3", values.get("OBJECT-ORG-1:DB_DOMESTIC").getRawValue());
        assertEquals("0", values.get("OBJECT-ORG-1:MIDDLEWARE_DOMESTIC").getRawValue());
        assertEquals("1", values.get("OBJECT-ORG-1:CPU_DOMESTIC").getRawValue());
        assertEquals("0", values.get("OBJECT-ORG-1:CLOUD_DOMESTIC").getRawValue());
        assertEquals("1", values.get("OBJECT-ORG-1:SERVER_DOMESTIC").getRawValue());
        assertEquals("1", values.get("OBJECT-ORG-2:DB_DOMESTIC").getRawValue());
        assertEquals("1", values.get("OBJECT-ORG-2:MIDDLEWARE_DOMESTIC").getRawValue());
        assertEquals("0", values.get("OBJECT-ORG-2:CPU_DOMESTIC").getRawValue());
        // 云平台按云平台表 1120200 的服务商判断（第 5 版，12-14）：华为云在国产云服务商名单里。
        assertEquals("1", values.get("OBJECT-ORG-2:CLOUD_DOMESTIC").getRawValue());
        assertEquals("1", values.get("OBJECT-ORG-2:SERVER_DOMESTIC").getRawValue());
        verify(dao).selectValues(List.of("ORG-1", "ORG-2"), "2025",
            List.of("1060403", "1060405", "1060407", "1060410",
                "1060412", "1060413", "1060414", "1060416", "1120201", "1120203", "1120205"));
    }

    /** 新版填报字典中的国产选项标签必须识别为国产，境外选项和“其他”不计入。 */
    @Test
    void recognizesDomesticLabelsFromNewReportDictionary() {
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        when(dao.selectValues(List.of("ORG-1"), "2025",
            List.of("1060401", "1060403", "1060407", "1060410",
                "1060411", "1060412", "1060414", "1060416")))
            .thenReturn(List.of(
                row("ORG-1", "P1", "1060401", "银河麒麟高级服务器操作系统"),
                row("ORG-1", "P1", "1060401", "Red Hat Enterprise Linux"),
                row("ORG-1", "P2", "1060401", "统信服务器操作系统"),
                row("ORG-1", "P1", "1060403", "达梦数据库管理系统"),
                row("ORG-1", "P1", "1060403", "OceanBase数据库软件"),
                row("ORG-1", "P2", "1060403", "其他"),
                row("ORG-1", "P1", "1060407", "海光信息技术股份有限公司"),
                row("ORG-1", "P2", "1060407", "Intel"),
                row("ORG-1", "P1", "1060410", "浪潮"),
                row("ORG-1", "P2", "1060410", "华为")));
        SecurityOrgDomesticSupplyChainMetricHandler handler =
            new SecurityOrgDomesticSupplyChainMetricHandler(dao);

        Map<String, TechRiskMetricValueVo> values = handler.batchLoad(new TechRiskMetricLoadContext(
                "securityOrgDomesticSupplyChainMetricHandler", List.of(object("ORG-1")),
                List.of(metric("OS_DOMESTIC", "操作系统产品名称_国产"),
                    metric("DB_DOMESTIC", "数据库产品名称_国产"),
                    metric("CPU_DOMESTIC", "中央处理器名称_国产"),
                    metric("SERVER_DOMESTIC", "服务器厂商_国产")),
                TechRiskTimeRangeVo.reportYears("2025", "2025")))
            .stream().collect(Collectors.toMap(TechRiskMetricValueVo::getMetricCode,
                Function.identity()));

        assertEquals("2", values.get("OS_DOMESTIC").getRawValue());
        assertEquals("2", values.get("DB_DOMESTIC").getRawValue());
        assertEquals("1", values.get("CPU_DOMESTIC").getRawValue());
        assertEquals("2", values.get("SERVER_DOMESTIC").getRawValue());
    }

    @Test
    void readsLatestAnnualValuesAndDoesNotQueryUnrequestedSourceFields() {
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        when(dao.selectLatestAnnualValues(List.of("ORG-1"), List.of("1120201", "1120203", "1120205")))
            .thenReturn(List.of(row("ORG-1", "112020001", "1120201", "行业云"),
                row("ORG-1", "112020001", "1120203", "其他"),
                row("ORG-1", "112020001", "1120205", "是")));

        SecurityOrgDomesticSupplyChainMetricHandler handler =
            new SecurityOrgDomesticSupplyChainMetricHandler(dao);
        TechRiskMetricValueVo value = handler.batchLoad(new TechRiskMetricLoadContext(
                "securityOrgDomesticSupplyChainMetricHandler",
                List.of(object("ORG-1")),
                List.of(metric("CLOUD_DOMESTIC", "云平台厂商_国产")),
                TechRiskTimeRangeVo.latestReport())).get(0);

        assertEquals("1", value.getRawValue());
        verify(dao).selectLatestAnnualValues(List.of("ORG-1"), List.of("1120201", "1120203", "1120205"));
    }

    @Test
    void treatsBlankAndUnknownNamesAsNonDomestic() {
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        when(dao.selectValues(List.of("ORG-1"), "2025", List.of("1060403", "1060412")))
            .thenReturn(List.of(
                row("ORG-1", "P1", "1060403", "  "),
                row("ORG-1", "P1", "106040301", "Unknown database")));

        SecurityOrgDomesticSupplyChainMetricHandler handler =
            new SecurityOrgDomesticSupplyChainMetricHandler(dao);
        TechRiskMetricValueVo value = handler.batchLoad(new TechRiskMetricLoadContext(
                "securityOrgDomesticSupplyChainMetricHandler", List.of(object("ORG-1")),
                List.of(metric("1060403_国产", "数据库产品名称_国产")),
                TechRiskTimeRangeVo.reportYears("2025", "2025"))).get(0);

        assertEquals("0", value.getRawValue());
    }

    @Test
    void recognizesDomesticOperatingSystemNamesFromConfiguredDictionary() {
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        when(dao.selectValues(List.of("ORG-1"), "2025", List.of("1060401", "1060411")))
            .thenReturn(List.of(row("ORG-1", "P1", "1060401", "openEuler"),
                row("ORG-1", "P2", "1060401", "Windows")));

        SecurityOrgDomesticSupplyChainMetricHandler handler =
            new SecurityOrgDomesticSupplyChainMetricHandler(dao);
        TechRiskMetricValueVo value = handler.batchLoad(new TechRiskMetricLoadContext(
            "securityOrgDomesticSupplyChainMetricHandler", List.of(object("ORG-1")),
            List.of(metric("OS_DOMESTIC", "操作系统产品名称_国产")),
            TechRiskTimeRangeVo.reportYears("2025", "2025"))).get(0);

        assertEquals("1", value.getRawValue());
        assertEquals(List.of("openEuler"), value.getRawValues());
    }

    /** 名称为“其他”时读同一产品子实例的“是否国产”，按子实例配对而不是按顺序配对（决策23、F）。 */
    @Test
    void otherNameUsesDomesticFlagOfSameSubInstance() {
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        when(dao.selectValues(List.of("ORG-1"), "2026", List.of("1060403", "1060412")))
            .thenReturn(List.of(
                row("ORG-1", "106000001", "106040301", null),
                row("ORG-1", "106000001", "106040302", null),
                row("ORG-1", "106040301", "1060403", "其他"),
                row("ORG-1", "106040302", "1060403", "其他"),
                // 标记行顺序与名称行相反，验证按子实例而非按出现顺序配对。
                row("ORG-1", "106040302", "1060412", "否"),
                row("ORG-1", "106040301", "1060412", "是")));

        TechRiskMetricValueVo value = load(dao, "2026", metric("1060403_GC_COUNT", "国产数据库产品数量"));

        assertEquals("1", value.getRawValue());
    }

    /** 名单优先：名称命中国产名单时，即使“是否国产”填了否也按国产计。 */
    @Test
    void domesticNameListTakesPrecedenceOverFlag() {
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        when(dao.selectValues(List.of("ORG-1"), "2026", List.of("1060410", "1060416")))
            .thenReturn(List.of(
                row("ORG-1", "106041001", "1060410", "浪潮"),
                row("ORG-1", "106041001", "1060416", "否"),
                row("ORG-1", "106041002", "1060410", "Dell Technologies"),
                row("ORG-1", "106041002", "1060416", "是")));

        TechRiskMetricValueVo value = load(dao, "2026", metric("1060410_GC_COUNT", "国产服务器厂商数量"));

        assertEquals("1", value.getRawValue());
        assertEquals(List.of("浪潮"), value.getRawValues());
    }

    /**
     * 云平台（第 5 版）：按云平台表 1120200 统计，名称为“无”不计入；服务商命中国产名单为国产，选“其他”读 1120205；
     * 同名云平台只算一次，任一实例为国产即算国产。
     */
    @Test
    void cloudPlatformReadsPlatformTableVendorThenFlag() {
        TechRiskSecurityOrgDao dao = mock(TechRiskSecurityOrgDao.class);
        when(dao.selectValues(List.of("ORG-1"), "2026", List.of("1120201", "1120203", "1120205")))
            .thenReturn(List.of(
                row("ORG-1", "112020001", "1120201", "交易私有云"),
                row("ORG-1", "112020001", "1120203", "华为云"),
                row("ORG-1", "112020002", "1120201", "数据混合云"),
                row("ORG-1", "112020002", "1120203", "其他"),
                row("ORG-1", "112020002", "1120205", "否"),
                row("ORG-1", "112020003", "1120201", "无"),
                row("ORG-1", "112020004", "1120201", "交易私有云"),
                row("ORG-1", "112020004", "1120203", "Amazon Web Services")));
        SecurityOrgDomesticSupplyChainMetricHandler handler =
            new SecurityOrgDomesticSupplyChainMetricHandler(dao);

        Map<String, TechRiskMetricValueVo> values = handler.batchLoad(new TechRiskMetricLoadContext(
                "securityOrgDomesticSupplyChainMetricHandler", List.of(object("ORG-1")),
                List.of(metric("1060409_GC_COUNT", "国产云平台厂商数量"),
                    metric("1060409_YX_COUNT", "有效云平台数量")),
                TechRiskTimeRangeVo.reportYears("2026", "2026")))
            .stream().collect(Collectors.toMap(TechRiskMetricValueVo::getMetricCode,
                Function.identity()));

        assertEquals("1", values.get("1060409_GC_COUNT").getRawValue());
        assertEquals("2", values.get("1060409_YX_COUNT").getRawValue());
    }

    /** 服务器厂商：Lenovo 在字典里排在境外区，但 12-22 用户确认算国产；Dell 仍算境外。 */
    @Test
    void lenovoServerCountsAsDomestic() {
        assertEquals(true, SecurityOrgDomesticSupplyChainMetricHandler.isDomesticProduct("1060410", "Lenovo", null));
        assertEquals(false, SecurityOrgDomesticSupplyChainMetricHandler.isDomesticProduct("1060410", "Dell Technologies", null));
    }

    /** 网络安全产品供应商：名单优先，“其他”读是否国产。 */
    @Test
    void securityVendorUsesListThenFlag() {
        assertEquals(true, SecurityOrgDomesticSupplyChainMetricHandler.isDomesticSecurityVendor("奇安信", null));
        assertEquals(false, SecurityOrgDomesticSupplyChainMetricHandler.isDomesticSecurityVendor("Palo Alto Networks", "是"));
        assertEquals(true, SecurityOrgDomesticSupplyChainMetricHandler.isDomesticSecurityVendor("其他", "是"));
        assertEquals(false, SecurityOrgDomesticSupplyChainMetricHandler.isDomesticSecurityVendor("其他", null));
    }

    private TechRiskMetricValueVo load(TechRiskSecurityOrgDao dao, String year, TechRiskMetric metric) {
        return new SecurityOrgDomesticSupplyChainMetricHandler(dao).batchLoad(new TechRiskMetricLoadContext(
            "securityOrgDomesticSupplyChainMetricHandler", List.of(object("ORG-1")), List.of(metric),
            TechRiskTimeRangeVo.reportYears(year, year))).get(0);
    }

    private TechRiskMetric metric(String code, String name) {
        TechRiskMetric metric = new TechRiskMetric();
        metric.setMetricCode(code);
        metric.setMetricName(name);
        metric.setDataType("NUMBER");
        return metric;
    }

    private TechRiskObject object(String sourceId) {
        TechRiskObject object = new TechRiskObject();
        object.setId("OBJECT-" + sourceId);
        object.setSourceId(sourceId);
        return object;
    }

    private TechRiskSecurityOrgDao.IndicatorValueRow row(String orgCode, String parentId,
        String metricCode, String value) {
        TechRiskSecurityOrgDao.IndicatorValueRow row =
            new TechRiskSecurityOrgDao.IndicatorValueRow();
        row.setOrgCode(orgCode);
        row.setParentId(parentId);
        row.setMetricCode(metricCode);
        row.setIndicatorValue(value);
        return row;
    }
}
