package com.szkingdom.audit.module.techrisk.handler.stat.securityorg.realtime;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMeasure;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMeasureType;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMetricLoadContext;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.AbstractSecurityOrgRealtimeStatMetricHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.TechRiskSecurityOrgStatHandlerUtils;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/** 按机构一年内是否通过关基保护评估返回一或零。 */
@Component("realtimeCriticalAssessmentOrgStatHandler")
public class RealtimeCriticalAssessmentOrgStatHandler
    extends AbstractSecurityOrgRealtimeStatMetricHandler {

    /** 2010303 关基保护评估时间（新版由旧2030103迁移）。 */
    static final String ASSESSMENT_TIME_CODE = "2010303";

    /** 创建关基保护评估统计处理器。 */
    public RealtimeCriticalAssessmentOrgStatHandler(TechRiskSecurityOrgDao securityOrgDao) {
        super(securityOrgDao);
    }
    /** {@inheritDoc} */
    @Override
    public String getDisplayName() {
        return "一年内通过关基保护评估的机构数";
    }

    /** {@inheritDoc} */
    @Override
    public int getSortNo() {
        return 140;
    }

    /** {@inheritDoc} */
    @Override
    public TechRiskStatMeasureType getMeasureType() {
        return TechRiskStatMeasureType.NUMBER;
    }

    /** {@inheritDoc} */
    @Override
    protected List<String> sourceCodes() {
        return List.of(ASSESSMENT_TIME_CODE);
    }

    /** {@inheritDoc} */
    @Override
    protected TechRiskStatMeasure calculate(String objectId, TechRiskMetric metric,
        List<TechRiskSecurityOrgDao.IndicatorValueRow> rows,
        TechRiskStatMetricLoadContext context) {
        // 关基保护评估日期落在统计窗口内，即视为该机构满足条件。
        String threshold = TechRiskSecurityOrgStatHandlerUtils.oneYearAgoDate(context);
        boolean matched = TechRiskSecurityOrgStatHandlerUtils.nonBlank(rows, ASSESSMENT_TIME_CODE).stream()
            .anyMatch(row -> TechRiskSecurityOrgStatHandlerUtils.onOrAfter(
                row.getIndicatorValue(), threshold));
        long value = matched ? 1L : 0L;
        return TechRiskSecurityOrgStatHandlerUtils.number(objectId, metric.getMetricCode(),
            Long.toString(value), BigDecimal.valueOf(value));
    }
}
