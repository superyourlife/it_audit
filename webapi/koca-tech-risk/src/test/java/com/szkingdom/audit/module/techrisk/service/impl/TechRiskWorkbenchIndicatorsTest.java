package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.dao.TechRiskWorkbenchIndicatorsDao;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskWorkbenchIndicatorsVo;
import com.szkingdom.koca.admin.tenant.holder.TenantIdHolder;
import com.szkingdom.koca.auth.bean.AuthRole;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.context.AuthContextHolderStrategy;
import com.szkingdom.koca.auth.util.ApplicationContextUtils;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.datasource.unpooled.UnpooledDataSource;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.*;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.junit.jupiter.api.*;
import org.springframework.context.ApplicationContext;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** 真实MyBatis查询覆盖批次隔离、ALL分组、租户、缺项和旧编码替换。 */
class TechRiskWorkbenchIndicatorsTest {
    private SqlSession session;
    private TechRiskWorkbenchIndicatorsService service;
    private TrustedPrincipal principal;
    @BeforeEach void setup() throws Exception {
        var ds = new UnpooledDataSource("org.h2.Driver", "jdbc:h2:mem:indicators_" + UUID.randomUUID()
            + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE", "sa", "");
        var config = new Configuration(new Environment("test", new JdbcTransactionFactory(), ds));
        String resource = "mybatis/techrisk/TechRiskWorkbenchIndicatorsDao.xml";
        try (var input = Resources.getResourceAsStream(resource)) {
            new XMLMapperBuilder(input, config, resource, config.getSqlFragments()).parse();
        }
        session = new SqlSessionFactoryBuilder().build(config).openSession(true);
        service = new TechRiskWorkbenchIndicatorsService(session.getMapper(TechRiskWorkbenchIndicatorsDao.class));
        sql("create table TB_M_TR_RUN_BATCH (ID varchar(32),TENANT_ID varchar(32),VERSION_ID varchar(32),GMT_CREATED timestamp)");
        sql("create table TB_M_TR_MODEL_METRIC (ID varchar(32),TENANT_ID varchar(32),VERSION_ID varchar(32),METRIC_USAGE int,"
            + "METRIC_CODE varchar(100),METRIC_NAME varchar(200),PARENT_CATEGORY_NAME varchar(100),CATEGORY_NAME varchar(100),"
            + "PARENT_CATEGORY_SORT_NO int,CATEGORY_SORT_NO int,DISPLAY_UNIT varchar(32),DECIMAL_SCALE int,STAT_SORT_NO int,SORT_NO int)");
        sql("create table TB_M_TR_RUN_STAT_RESULT (ID varchar(32),TENANT_ID varchar(32),BATCH_ID varchar(32),MODEL_METRIC_ID varchar(32),"
            + "SUMMARY_STRATEGY_ID varchar(32),SUMMARY_GROUP_ID varchar(32),SCOPE_TYPE varchar(20),METRIC_CODE varchar(100),METRIC_NAME varchar(200),"
            + "RESULT_VALUE decimal(30,8),RESULT_STATUS varchar(20),ERROR_MESSAGE varchar(200),DISPLAY_UNIT varchar(32),DECIMAL_SCALE int,SORT_NO int,GMT_CREATED timestamp)");
        principal = new TrustedPrincipal(); principal.setUserNo("viewer"); role("中证技术");
        ApplicationContext context = mock(ApplicationContext.class);
        when(context.getBean(AuthContextHolderStrategy.class)).thenReturn((AuthContextHolderStrategy) () -> principal);
        new ApplicationContextUtils().setApplicationContext(context);
        TenantIdHolder.clear();
        sql("insert into TB_M_TR_RUN_BATCH values ('old',null,'v1','2026-11-01'),('new',null,'v2','2026-11-23'),('foreign','T','v3','2026-12-01')");
    }
    @AfterEach void cleanup() {
        if (session != null) session.close();
        TenantIdHolder.clear(); new ApplicationContextUtils().setApplicationContext(null);
    }
    @Test void keepsLatestBatchAndExactAllGroupEvenWhenNewResultFails() throws Exception {
        result("1","old","oldmetric","OLD","99","SUCCESS","ALL","a");
        result("2","new","newmetric","CURRENT",null,"FAILED","ALL","b");
        result("3","new","regionmetric","REGION","100","SUCCESS","REGION","c");
        var value = service.query();
        assertEquals("new",value.getBatchId()); assertEquals(1,value.getMetrics().size());
        assertEquals("CURRENT",value.getMetrics().get(0).getMetricCode());
        assertEquals("--",value.getMetrics().get(0).getDisplayValue());
    }
    @Test void noAllResultsInLatestBatchDoesNotUseOldBatchOrRegion() throws Exception {
        result("1","old","m","OLD","99","SUCCESS","ALL","a");
        result("2","new","m","REGION","66","SUCCESS","REGION","b");
        var value = service.query(); assertEquals("new",value.getBatchId()); assertTrue(value.getMetrics().isEmpty());
    }
    @Test void snapshotDefinesMissingItemsAndNewCodeSuppressesOldEvenWithoutValue() throws Exception {
        sql("insert into TB_M_TR_MODEL_METRIC values ('new-metric',null,'v2',2,'OV_AI_FILED_RATIO','真实备案覆盖率','人工智能安全','二级分类',4,1,'%',1,2,2)");
        result("1","new","old-metric","RGZN_BA_R_T","99","SUCCESS","ALL","a");
        var rows = service.query().getMetrics(); assertEquals(1,rows.size());
        assertEquals("OV_AI_FILED_RATIO",rows.get(0).getMetricCode());
        assertEquals("真实备案覆盖率",rows.get(0).getMetricName());
        assertEquals("人工智能安全",rows.get(0).getCategoryName());
        assertEquals("%",rows.get(0).getDisplayUnit()); assertEquals("--",rows.get(0).getDisplayValue());
    }
    @Test void preservesLargeDecimalsUnitsAndOnlyDisplaysSuccess() throws Exception {
        result("1","new","m1","LARGE","123456789012345678901.125","SUCCESS","ALL","a");
        result("2","new","m2","PARTIAL","20","PARTIAL_SUCCESS","ALL","a");
        result("3","new","m3","EMPTY",null,"EMPTY","ALL","a");
        result("4","new","m4","ZERO","0","SUCCESS","ALL","a");
        var rows = service.query().getMetrics();
        assertEquals("123456789012345678901.13",metric(rows,"LARGE").getDisplayValue());
        assertNull(metric(rows,"LARGE").getDisplayUnit());
        assertEquals("--",metric(rows,"PARTIAL").getDisplayValue());
        assertEquals("--",metric(rows,"EMPTY").getDisplayValue());
        assertEquals("0.00",metric(rows,"ZERO").getDisplayValue());
    }
    @Test void choosesOneAllGroupInsteadOfCombiningStrategies() throws Exception {
        result("1","new","m1","ONE","1","SUCCESS","ALL","a");
        result("2","new","m2","TWO","2","SUCCESS","ALL","b");
        var value = service.query(); assertEquals("b",value.getGroupId()); assertEquals(1,value.getMetrics().size());
        assertEquals("TWO",value.getMetrics().get(0).getMetricCode());
    }
    @Test void enforcesTenantIsolationIncludingNullTenant() throws Exception {
        TenantIdHolder.setTenantId("T");
        assertEquals("foreign",service.query().getBatchId());
        TenantIdHolder.setTenantId("absent"); assertNull(service.query().getBatchId());
    }
    @Test void restrictsWholeIndustryDataToAuthorizedViewers() {
        role("机构人员"); assertThrows(IllegalArgumentException.class,service::query);
        role("证监局"); assertThrows(IllegalArgumentException.class,service::query);
        role("科技司"); assertDoesNotThrow(service::query);
        principal = null; assertThrows(IllegalArgumentException.class,service::query);
    }
    private TechRiskWorkbenchIndicatorsVo.Metric metric(List<TechRiskWorkbenchIndicatorsVo.Metric> rows,String code) {
        return rows.stream().filter(row -> code.equals(row.getMetricCode())).findFirst().orElseThrow();
    }
    private void role(String name) { var role=mock(AuthRole.class); when(role.getRoleName()).thenReturn(name); principal.setAuthRoles(Set.of(role)); }
    private void sql(String text) throws Exception { try (var statement=session.getConnection().createStatement()) { statement.execute(text); } }
    private void result(String id,String batch,String metricId,String code,String value,String status,String scope,String group) throws Exception {
        sql("insert into TB_M_TR_RUN_STAT_RESULT values ('"+id+"',null,'"+batch+"','"+metricId+"','s','"+group+"','"+scope+"','"+code+"','真实指标',"
            +(value==null?"null":value)+",'"+status+"',null,null,2,1,'2026-11-23 10:43:21')");
    }
}
