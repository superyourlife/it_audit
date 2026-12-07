package com.szkingdom.audit.module.techrisk.handler.metric.securityorg.annual;
import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.metric.securityorg.AbstractSecurityOrgAggregatingMetricHandler;
import org.springframework.stereotype.Component;
@Component("securityOrgAnnualMetricDistinctCountHandler")
public class SecurityOrgAnnualMetricDistinctCountHandler extends AbstractSecurityOrgAggregatingMetricHandler {
    public SecurityOrgAnnualMetricDistinctCountHandler(TechRiskSecurityOrgDao dao) { super(dao, "年报指标去重count获取类", 70, false, Operation.DISTINCT_COUNT); }
}
