package com.szkingdom.audit.module.techrisk.handler.stat.securityorg.annual;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import org.springframework.stereotype.Component;

/** 统计证券机构同城灾备系统数量。 */
@Component("annualLocalDisasterRecoveryCountStatHandler")
public class AnnualLocalDisasterRecoveryCountStatHandler
    extends AbstractSingleSourceAnnualStatMetricHandler {

    /** 没有对应灾备机房时填报的占位值。 */
    static final String NO_DISASTER_RECOVERY = "无";

    /** 创建同城灾备系统数量统计处理器。 */
    public AnnualLocalDisasterRecoveryCountStatHandler(TechRiskSecurityOrgDao securityOrgDao) {
        super(securityOrgDao, "同城灾备系统数量", 40, "1060302",
            SecurityOrgAnnualStatOperation.COUNT_PARENTS, NO_DISASTER_RECOVERY);
    }
}
