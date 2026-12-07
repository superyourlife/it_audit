package com.szkingdom.audit.module.techrisk.handler.stat;

import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.session.Configuration;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TechRiskStatMetricSqlTest {

    @Test
    void annualAndRealtimeSelectTheSameLatestKvYearPerOrganization() throws Exception {
        String resource = "mybatis/techrisk/TechRiskSecurityOrgDao.xml";
        Configuration configuration = new Configuration();
        try (InputStream stream = getClass().getResourceAsStream("/" + resource)) {
            new XMLMapperBuilder(stream, configuration, resource, configuration.getSqlFragments()).parse();
        }
        String namespace = "com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao.";
        Map<String, List<String>> params = Map.of("orgCodes", List.of("ORG1", "ORG2"),
            "indicatorCodes", List.of("1060407"));
        String annual = configuration.getMappedStatement(namespace + "selectLatestAnnualValues")
            .getBoundSql(params).getSql();
        String realtime = configuration.getMappedStatement(namespace + "selectLatestRealtimeValues")
            .getBoundSql(params).getSql();
        assertEquals(annual, realtime);
        assertTrue(annual.contains("MAX(S.REPORT_YEAR)"));
        assertTrue(annual.contains("FROM TSGZ_INDICATOR_DATA S"));
        assertTrue(annual.contains("GROUP BY S.ORG_CODE"));
        assertTrue(annual.contains("S.REPORT_PERIOD = '年报'"));
        assertTrue(annual.contains("D.REPORT_PERIOD = '年报'"));
        assertTrue(annual.contains("D.INDICATOR_CODE = ?"));
        assertTrue(annual.contains("D.INDICATOR_CODE LIKE CONCAT(?, '__')"));
        assertFalse(annual.contains("REPORT_RECORD"));
    }

    @Test
    void selectValuesReturnsReportYearForSpecifiedYearRuns() throws Exception {
        // 指定年度跑批时，处理器按行上的报送年度确定“本年度”和年报类时间窗口终点（决策 AE）。
        String resource = "mybatis/techrisk/TechRiskSecurityOrgDao.xml";
        Configuration configuration = new Configuration();
        try (InputStream stream = getClass().getResourceAsStream("/" + resource)) {
            new XMLMapperBuilder(stream, configuration, resource, configuration.getSqlFragments()).parse();
        }
        String namespace = "com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao.";
        Map<String, Object> params = Map.of("orgCodes", List.of("ORG1"), "reportYear", "2026",
            "indicatorCodes", List.of("1060801"));
        String sql = configuration.getMappedStatement(namespace + "selectValues").getBoundSql(params).getSql();
        assertTrue(sql.contains("REPORT_YEAR AS reportYear"));
        assertTrue(sql.contains("REPORT_YEAR = ?"));
    }
}
