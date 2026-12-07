package com.szkingdom.audit.module.techrisk.handler.stat.securityorg.annual;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import org.springframework.stereotype.Component;

/** 汇总证券机构重要及核心数据总量。 */
@Component("annualImportantCoreDataTotalStatHandler")
public class AnnualImportantCoreDataTotalStatHandler
    extends AbstractSingleSourceAnnualStatMetricHandler {

    /** 创建重要及核心数据总量统计处理器。 */
    public AnnualImportantCoreDataTotalStatHandler(TechRiskSecurityOrgDao securityOrgDao) {
        super(securityOrgDao, "重要及核心数据总量", 80, "1100103",
            SecurityOrgAnnualStatOperation.SUM);
    }
}
