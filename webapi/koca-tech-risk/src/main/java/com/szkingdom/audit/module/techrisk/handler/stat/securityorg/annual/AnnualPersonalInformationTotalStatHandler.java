package com.szkingdom.audit.module.techrisk.handler.stat.securityorg.annual;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import org.springframework.stereotype.Component;

/** 汇总证券机构个人信息数据总量。 */
@Component("annualPersonalInformationTotalStatHandler")
public class AnnualPersonalInformationTotalStatHandler
    extends AbstractSingleSourceAnnualStatMetricHandler {

    /** 数据不涉及个人信息时填报的占位值，求和时跳过，避免整机构因数值格式错误而失败。 */
    static final String NOT_INVOLVED = "无";

    /** 创建个人信息数据总量统计处理器。 */
    public AnnualPersonalInformationTotalStatHandler(TechRiskSecurityOrgDao securityOrgDao) {
        super(securityOrgDao, "个人信息数据总量", 90, "1100104",
            SecurityOrgAnnualStatOperation.SUM, NOT_INVOLVED);
    }
}
