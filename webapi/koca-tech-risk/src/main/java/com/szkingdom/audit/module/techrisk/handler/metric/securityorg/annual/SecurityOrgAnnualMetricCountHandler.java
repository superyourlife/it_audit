package com.szkingdom.audit.module.techrisk.handler.metric.securityorg.annual;
import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.metric.securityorg.AbstractSecurityOrgAggregatingMetricHandler;
import org.springframework.stereotype.Component;
@Component("securityOrgAnnualMetricCountHandler")
public class SecurityOrgAnnualMetricCountHandler extends AbstractSecurityOrgAggregatingMetricHandler {
    public SecurityOrgAnnualMetricCountHandler(TechRiskSecurityOrgDao dao) { super(dao, "年报指标count获取类", 60, false, Operation.COUNT); }
}
