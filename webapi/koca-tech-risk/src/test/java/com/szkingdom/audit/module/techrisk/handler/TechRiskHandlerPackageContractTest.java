/*
 * <p>文件名称: TechRiskHandlerPackageContractTest.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.handler;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.metric.TechRiskMetricHandler;
import com.szkingdom.audit.module.techrisk.handler.metric.securityorg.SecurityOrgCiUnitMetricHandler;
import com.szkingdom.audit.module.techrisk.handler.metric.securityorg.SecurityOrgReportedMetricHandler;
import com.szkingdom.audit.module.techrisk.handler.metric.securityorg.SecurityOrgRealtimeMetricHandler;
import com.szkingdom.audit.module.techrisk.handler.metric.securityorg.SecurityOrgSecurityEventCountMetricHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.annual.AnnualImportantSystemCountStatHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.realtime.RealtimeCiUnitCountStatHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.realtime.RealtimeSecurityEventCountStatHandler;
import com.szkingdom.audit.module.techrisk.handler.objectsync.TechRiskObjectSyncContext;
import com.szkingdom.audit.module.techrisk.handler.objectsync.TechRiskObjectSyncHandler;
import com.szkingdom.audit.module.techrisk.handler.objectsync.common.TechRiskObjectDemoSyncHandler;
import com.szkingdom.audit.module.techrisk.handler.time.TechRiskTimeStrategyHandler;
import com.szkingdom.audit.module.techrisk.handler.time.common.TechRiskLatestHalfYearTimeStrategyHandler;
import com.szkingdom.audit.module.techrisk.handler.time.common.TechRiskLatestYearTimeStrategyHandler;
import com.szkingdom.audit.module.techrisk.handler.time.report.TechRiskAnnualRealtimeTimeStrategyHandler;
import org.junit.jupiter.api.Test;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/** 科技风险 Handler 扩展层包结构和稳定标识契约。 */
class TechRiskHandlerPackageContractTest {

    /** Handler 契约和实现必须位于按扩展类型、领域归属划分的独立包。 */
    @Test
    void handlerContractsAndImplementationsUseDedicatedPackages() {
        assertEquals("com.szkingdom.audit.module.techrisk.handler.metric",
            TechRiskMetricHandler.class.getPackage().getName());
        assertEquals("com.szkingdom.audit.module.techrisk.handler.objectsync",
            TechRiskObjectSyncHandler.class.getPackage().getName());
        assertEquals("com.szkingdom.audit.module.techrisk.handler.objectsync",
            TechRiskObjectSyncContext.class.getPackage().getName());
        assertEquals("com.szkingdom.audit.module.techrisk.handler.time",
            TechRiskTimeStrategyHandler.class.getPackage().getName());
        assertEquals("com.szkingdom.audit.module.techrisk.handler.metric.securityorg",
            SecurityOrgReportedMetricHandler.class.getPackage().getName());
        assertEquals("com.szkingdom.audit.module.techrisk.handler.metric.securityorg",
            SecurityOrgRealtimeMetricHandler.class.getPackage().getName());
        assertEquals("com.szkingdom.audit.module.techrisk.handler.metric.securityorg",
            SecurityOrgCiUnitMetricHandler.class.getPackage().getName());
        assertEquals("com.szkingdom.audit.module.techrisk.handler.metric.securityorg",
            SecurityOrgSecurityEventCountMetricHandler.class.getPackage().getName());
        assertEquals("com.szkingdom.audit.module.techrisk.handler.stat.securityorg.annual",
            AnnualImportantSystemCountStatHandler.class.getPackage().getName());
        assertEquals("com.szkingdom.audit.module.techrisk.handler.stat.securityorg.realtime",
            RealtimeCiUnitCountStatHandler.class.getPackage().getName());
        assertEquals("com.szkingdom.audit.module.techrisk.handler.stat.securityorg.realtime",
            RealtimeSecurityEventCountStatHandler.class.getPackage().getName());
        assertEquals("com.szkingdom.audit.module.techrisk.handler.objectsync.common",
            TechRiskObjectDemoSyncHandler.class.getPackage().getName());
        assertEquals("com.szkingdom.audit.module.techrisk.handler.time.common",
            TechRiskLatestHalfYearTimeStrategyHandler.class.getPackage().getName());
        assertEquals("com.szkingdom.audit.module.techrisk.handler.time.common",
            TechRiskLatestYearTimeStrategyHandler.class.getPackage().getName());
        assertEquals("com.szkingdom.audit.module.techrisk.handler.time.report",
            TechRiskAnnualRealtimeTimeStrategyHandler.class.getPackage().getName());
        assertEquals("com.szkingdom.audit.module.techrisk.dao.securityorg",
            TechRiskSecurityOrgDao.class.getPackage().getName());
    }

    /** 移动实现后必须保持数据库和前端配置引用的 Spring Bean Code。 */
    @Test
    void movedHandlersKeepStableBeanCodes() {
        assertBeanCode(SecurityOrgReportedMetricHandler.class,
            "securityOrgReportedMetricHandler");
        assertBeanCode(SecurityOrgRealtimeMetricHandler.class,
            "securityOrgRealtimeMetricHandler");
        assertBeanCode(SecurityOrgCiUnitMetricHandler.class,
            "securityOrgCiUnitMetricHandler");
        assertBeanCode(SecurityOrgSecurityEventCountMetricHandler.class,
            "securityOrgSecurityEventCountMetricHandler");
        assertBeanCode(AnnualImportantSystemCountStatHandler.class,
            "annualImportantSystemCountStatHandler");
        assertBeanCode(RealtimeCiUnitCountStatHandler.class,
            "realtimeCiUnitCountStatHandler");
        assertBeanCode(RealtimeSecurityEventCountStatHandler.class,
            "realtimeSecurityEventCountStatHandler");
        assertBeanCode(TechRiskObjectDemoSyncHandler.class,
            "techRiskObjectDemoSyncHandler");
        assertBeanCode(TechRiskLatestHalfYearTimeStrategyHandler.class,
            "techRiskLatestHalfYearTimeStrategyHandler");
        assertBeanCode(TechRiskLatestYearTimeStrategyHandler.class,
            "techRiskLatestYearTimeStrategyHandler");
        assertBeanCode(TechRiskAnnualRealtimeTimeStrategyHandler.class,
            "techRiskAnnualRealtimeTimeStrategyHandler");
    }

    /** 常规 Service 实现目录不得再次混入可插拔 Handler 实现。 */
    @Test
    void serviceImplContainsNoHandlerProductionClasses() throws IOException {
        Path serviceImpl = Paths.get("src/main/java/com/szkingdom/audit/module/techrisk/service/impl");
        try (Stream<Path> files = Files.list(serviceImpl)) {
            assertFalse(files.anyMatch(path -> path.getFileName().toString().endsWith("Handler.java")));
        }
    }

    /** 读取实现类上的显式组件名称，确保迁包不会破坏持久化 handlerCode。 */
    private void assertBeanCode(Class<?> type, String expected) {
        Component component = type.getAnnotation(Component.class);
        assertNotNull(component);
        assertEquals(expected, component.value());
    }
}
