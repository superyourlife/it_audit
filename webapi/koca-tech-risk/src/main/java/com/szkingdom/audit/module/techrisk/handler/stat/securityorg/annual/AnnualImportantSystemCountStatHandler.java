package com.szkingdom.audit.module.techrisk.handler.stat.securityorg.annual;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import org.springframework.stereotype.Component;

/** 统计证券机构重要信息系统数量。 */
@Component("annualImportantSystemCountStatHandler")
public class AnnualImportantSystemCountStatHandler
    extends AbstractSingleSourceAnnualStatMetricHandler {

    /** 创建重要信息系统数量统计处理器。 */
    public AnnualImportantSystemCountStatHandler(TechRiskSecurityOrgDao securityOrgDao) {
        super(securityOrgDao, "重要系统数量", 30, "1060101",
            SecurityOrgAnnualStatOperation.COUNT);
    }
}
