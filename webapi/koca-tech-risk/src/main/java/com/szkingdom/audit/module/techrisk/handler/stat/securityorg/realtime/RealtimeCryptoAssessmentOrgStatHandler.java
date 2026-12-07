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

@Component("realtimeCryptoAssessmentOrgStatHandler")
/** 按机构一年内是否通过密码应用安全性评估返回一或零。 */
public class RealtimeCryptoAssessmentOrgStatHandler
    extends AbstractSecurityOrgRealtimeStatMetricHandler {

    /**
     * 2010205 商用密码应用安全评估时间，格式YYYY-MM。
     *
     * <p>旧版使用2020103，新版该编码已改为“年度重大变更计划-变更类型”，不能再读取。</p>
     */
    static final String ASSESSMENT_TIME_CODE = "2010205";

    /** 创建密码应用安全性评估统计处理器。 */
    public RealtimeCryptoAssessmentOrgStatHandler(TechRiskSecurityOrgDao securityOrgDao) {
        super(securityOrgDao);
    }

    /** {@inheritDoc} */
    @Override
    public String getDisplayName() {
        return "一年内通过密评的机构数";
    }

    /** {@inheritDoc} */
    @Override
    public int getSortNo() {
        return 130;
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
        // 第一步：判断统计窗口内是否存在密评记录。
        String threshold = TechRiskSecurityOrgStatHandlerUtils.oneYearAgoDate(context);
        boolean matched = TechRiskSecurityOrgStatHandlerUtils.nonBlank(rows, ASSESSMENT_TIME_CODE).stream()
            .filter(row -> TechRiskSecurityOrgStatHandlerUtils.onOrAfter(
                row.getIndicatorValue(), threshold))
            .findAny().isPresent();
        // 第二步：机构命中返回1，未命中返回0，由汇总层使用SUM统计机构数。
        long count = matched ? 1L : 0L;
        return TechRiskSecurityOrgStatHandlerUtils.number(objectId, metric.getMetricCode(),
            Long.toString(count), BigDecimal.valueOf(count));
    }
}
