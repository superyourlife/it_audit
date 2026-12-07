package com.szkingdom.audit.module.techrisk.handler.stat.securityorg.annual;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMeasure;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMeasureType;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMetricLoadContext;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.TechRiskSecurityOrgStatHandlerUtils;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/** 按机构是否涉及重要及核心数据返回一或零。 */
@Component("annualImportantCoreDataOrgStatHandler")
public class AnnualImportantCoreDataOrgStatHandler extends AnnualImportantDataCountStatHandler {

    /** 创建涉及重要及核心数据机构统计处理器。 */
    public AnnualImportantCoreDataOrgStatHandler(TechRiskSecurityOrgDao securityOrgDao) {
        super(securityOrgDao);
    }

    /** {@inheritDoc} */
    @Override
    public String getDisplayName() {
        return "涉及重要及核心数据机构数";
    }

    /** {@inheritDoc} */
    @Override
    public int getSortNo() {
        return 75;
    }

    /** {@inheritDoc} */
    @Override
    public TechRiskStatMeasureType getMeasureType() {
        return TechRiskStatMeasureType.NUMBER;
    }

    /** {@inheritDoc} */
    @Override
    protected TechRiskStatMeasure calculate(String objectId, TechRiskMetric metric,
        List<TechRiskSecurityOrgDao.IndicatorValueRow> rows,
        TechRiskStatMetricLoadContext context) {
        boolean matched = !TechRiskSecurityOrgStatHandlerUtils.nonBlank(rows, "1100101")
            .isEmpty();
        long value = matched ? 1L : 0L;
        return TechRiskSecurityOrgStatHandlerUtils.number(objectId, metric.getMetricCode(),
            Long.toString(value), BigDecimal.valueOf(value));
    }
}
