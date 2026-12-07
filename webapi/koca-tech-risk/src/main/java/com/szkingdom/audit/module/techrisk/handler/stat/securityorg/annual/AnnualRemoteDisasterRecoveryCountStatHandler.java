package com.szkingdom.audit.module.techrisk.handler.stat.securityorg.annual;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import org.springframework.stereotype.Component;

/** 统计证券机构异地灾备系统数量。 */
@Component("annualRemoteDisasterRecoveryCountStatHandler")
public class AnnualRemoteDisasterRecoveryCountStatHandler
    extends AbstractSingleSourceAnnualStatMetricHandler {

    /** 没有对应灾备机房时填报的占位值。 */
    static final String NO_DISASTER_RECOVERY = "无";

    /** 创建异地灾备系统数量统计处理器。 */
    public AnnualRemoteDisasterRecoveryCountStatHandler(TechRiskSecurityOrgDao securityOrgDao) {
        super(securityOrgDao, "异地灾备系统数量", 50, "1060304",
            SecurityOrgAnnualStatOperation.COUNT_PARENTS, NO_DISASTER_RECOVERY);
    }
}
