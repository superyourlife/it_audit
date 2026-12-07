package com.szkingdom.audit.module.techrisk.handler.stat.securityorg.annual;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import org.springframework.stereotype.Component;

/** 统计证券机构重要及核心数据条目数量。 */
@Component("annualImportantDataCountStatHandler")
public class AnnualImportantDataCountStatHandler
    extends AbstractSingleSourceAnnualStatMetricHandler {

    /** 创建重要及核心数据条目统计处理器。 */
    public AnnualImportantDataCountStatHandler(TechRiskSecurityOrgDao securityOrgDao) {
        super(securityOrgDao, "重要及核心数据条目数量", 70, "1100101",
            SecurityOrgAnnualStatOperation.COUNT);
    }
}
