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
}
