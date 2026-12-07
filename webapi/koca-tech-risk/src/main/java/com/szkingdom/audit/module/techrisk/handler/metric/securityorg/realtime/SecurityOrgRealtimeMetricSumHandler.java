package com.szkingdom.audit.module.techrisk.handler.metric.securityorg.realtime;
import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.metric.securityorg.AbstractSecurityOrgAggregatingMetricHandler;
import org.springframework.stereotype.Component;
@Component("securityOrgRealtimeMetricSumHandler")
public class SecurityOrgRealtimeMetricSumHandler extends AbstractSecurityOrgAggregatingMetricHandler {
    public SecurityOrgRealtimeMetricSumHandler(TechRiskSecurityOrgDao dao) { super(dao, "实时指标求和获取类", 80, true, Operation.SUM); }
}
