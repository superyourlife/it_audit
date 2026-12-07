package com.szkingdom.audit.module.techrisk.handler.metric.securityorg.realtime;
import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.metric.securityorg.AbstractSecurityOrgAggregatingMetricHandler;
import org.springframework.stereotype.Component;
@Component("securityOrgRealtimeMetricCountHandler")
public class SecurityOrgRealtimeMetricCountHandler extends AbstractSecurityOrgAggregatingMetricHandler {
    public SecurityOrgRealtimeMetricCountHandler(TechRiskSecurityOrgDao dao) { super(dao, "实时指标count获取类", 90, true, Operation.COUNT); }
}
