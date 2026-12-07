package com.szkingdom.audit.module.techrisk.handler.metric.securityorg.annual;
import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.metric.securityorg.AbstractSecurityOrgAggregatingMetricHandler;
import org.springframework.stereotype.Component;
@Component("securityOrgAnnualMetricSumHandler")
public class SecurityOrgAnnualMetricSumHandler extends AbstractSecurityOrgAggregatingMetricHandler {
    public SecurityOrgAnnualMetricSumHandler(TechRiskSecurityOrgDao dao) { super(dao, "年报指标求和获取类", 50, false, Operation.SUM); }
}
