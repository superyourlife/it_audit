package com.szkingdom.audit.module.techrisk.handler.stat.securityorg.annual;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import org.springframework.stereotype.Component;

/** 汇总证券行业信息科技人员总数。 */
@Component("annualItStaffTotalStatHandler")
public class AnnualItStaffTotalStatHandler
    extends AbstractSingleSourceAnnualStatMetricHandler {

    /** 创建信息科技人员总数统计处理器。 */
    public AnnualItStaffTotalStatHandler(TechRiskSecurityOrgDao securityOrgDao) {
        super(securityOrgDao, "行业信息科技人员总数", 10, "1020102",
            SecurityOrgAnnualStatOperation.SUM);
    }
}
