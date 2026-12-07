package com.szkingdom.audit.module.techrisk.handler.metric.securityorg.realtime;
import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.metric.securityorg.AbstractSecurityOrgAggregatingMetricHandler;
import org.springframework.stereotype.Component;
@Component("securityOrgRealtimeMetricDistinctCountHandler")
public class SecurityOrgRealtimeMetricDistinctCountHandler extends AbstractSecurityOrgAggregatingMetricHandler {
    public SecurityOrgRealtimeMetricDistinctCountHandler(TechRiskSecurityOrgDao dao) { super(dao, "实时指标去重count获取类", 100, true, Operation.DISTINCT_COUNT); }
}
