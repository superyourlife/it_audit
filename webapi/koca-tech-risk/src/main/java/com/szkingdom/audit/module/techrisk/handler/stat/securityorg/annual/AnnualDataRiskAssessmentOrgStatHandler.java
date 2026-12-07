package com.szkingdom.audit.module.techrisk.handler.stat.securityorg.annual;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMeasure;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMeasureType;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMetricLoadContext;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.AbstractSecurityOrgAnnualStatMetricHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.TechRiskSecurityOrgStatHandlerUtils;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/** 按机构是否填写数据安全风险评估日期返回一或零。 */
@Component("annualDataRiskAssessmentOrgStatHandler")
public class AnnualDataRiskAssessmentOrgStatHandler
    extends AbstractSecurityOrgAnnualStatMetricHandler {

    /** 创建数据安全风险评估机构统计处理器。 */
    public AnnualDataRiskAssessmentOrgStatHandler(TechRiskSecurityOrgDao securityOrgDao) {
        super(securityOrgDao);
    }

    /** {@inheritDoc} */
    @Override
    public String getDisplayName() {
        return "开展数据安全风险评估的机构数（按日期统计，不校验评估结论文本）";
    }

    /** {@inheritDoc} */
    @Override
    public int getSortNo() {
        return 100;
    }

    /** {@inheritDoc} */
    @Override
    public TechRiskStatMeasureType getMeasureType() {
        return TechRiskStatMeasureType.NUMBER;
    }

    /** {@inheritDoc} */
    @Override
    protected List<String> sourceCodes() {
        return List.of("1100402");
    }

    /** {@inheritDoc} */
    @Override
    protected TechRiskStatMeasure calculate(String objectId, TechRiskMetric metric,
        List<TechRiskSecurityOrgDao.IndicatorValueRow> rows,
        TechRiskStatMetricLoadContext context) {
        // 只按风险评估日期判断是否开展评估，不推断未纳入统计的数据字段。
        List<TechRiskSecurityOrgDao.IndicatorValueRow> dates =
            TechRiskSecurityOrgStatHandlerUtils.nonBlank(rows, "1100402");
        if (dates.isEmpty()) {
            return TechRiskSecurityOrgStatHandlerUtils.number(objectId, metric.getMetricCode(),
                "0", BigDecimal.ZERO);
        }
        String date = dates.get(0).getIndicatorValue().trim();
        return TechRiskSecurityOrgStatHandlerUtils.number(objectId, metric.getMetricCode(),
            "1", BigDecimal.ONE);
    }
}
