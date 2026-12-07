package com.szkingdom.audit.module.techrisk.handler.stat.securityorg.annual;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import org.springframework.stereotype.Component;

/** 汇总证券行业年度信息技术投入总额。 */
@Component("annualItInvestmentTotalStatHandler")
public class AnnualItInvestmentTotalStatHandler
    extends AbstractSingleSourceAnnualStatMetricHandler {

    /** 创建信息技术投入总额统计处理器。 */
    public AnnualItInvestmentTotalStatHandler(TechRiskSecurityOrgDao securityOrgDao) {
        super(securityOrgDao, "年度信息技术投入总额", 20, "1030101",
            SecurityOrgAnnualStatOperation.SUM);
    }
}
