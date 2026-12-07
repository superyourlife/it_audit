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
import java.util.Objects;

/** 按机构一年内是否参加行业级攻防演练返回一或零。 */
@Component("realtimeIndustryDrillOrgStatHandler")
public class RealtimeIndustryDrillOrgStatHandler
    extends AbstractSecurityOrgRealtimeStatMetricHandler {

    /** 2010401 参加的攻防演习活动级别（新版由旧2040101迁移）。 */
    static final String LEVEL_CODE = "2010401";
    /** 2010402 攻防演习活动的起止时间，格式YYYY-MM-DD—YYYY-MM-DD（新版由旧2040102迁移）。 */
    static final String PERIOD_CODE = "2010402";
    /** 行业级活动取值。 */
    static final String INDUSTRY_LEVEL = "行业级";

    /** 创建行业攻防演练统计处理器。 */
    public RealtimeIndustryDrillOrgStatHandler(TechRiskSecurityOrgDao securityOrgDao) {
        super(securityOrgDao);
    }

    /** {@inheritDoc} */
    @Override
    public String getDisplayName() {
        return "一年内参加行业攻防演练的机构数";
    }

    /** {@inheritDoc} */
    @Override
    public int getSortNo() {
        return 150;
    }

    /** {@inheritDoc} */
    @Override
    public TechRiskStatMeasureType getMeasureType() {
        return TechRiskStatMeasureType.NUMBER;
    }

    /** {@inheritDoc} */
    @Override
    protected List<String> sourceCodes() {
        return List.of(LEVEL_CODE, PERIOD_CODE);
    }

    /** {@inheritDoc} */
    @Override
    protected TechRiskStatMeasure calculate(String objectId, TechRiskMetric metric,
        List<TechRiskSecurityOrgDao.IndicatorValueRow> rows,
        TechRiskStatMetricLoadContext context) {
        // 第一步：以一年期窗口判断是否存在行业级活动，并要求日期属于同一条记录。
        String threshold = TechRiskSecurityOrgStatHandlerUtils.oneYearAgoDate(context);
        boolean matched = rows.stream()
            .filter(row -> TechRiskSecurityOrgStatHandlerUtils.matchesSourceCode(
                row.getMetricCode(), LEVEL_CODE)
                && INDUSTRY_LEVEL.equals(TechRiskSecurityOrgStatHandlerUtils.trimToNull(
                row.getIndicatorValue())))
            .anyMatch(level -> hasRecentDrillPeriod(rows, level.getParentId(), threshold));
        // 第二步：机构命中返回1，未命中返回0，由汇总层使用SUM统计机构数。
        long count = matched ? 1L : 0L;
        return TechRiskSecurityOrgStatHandlerUtils.number(objectId, metric.getMetricCode(),
            Long.toString(count), BigDecimal.valueOf(count));
    }

    /** 判断同一演练记录是否存在统计窗口内的演练日期。 */
    private boolean hasRecentDrillPeriod(
        List<TechRiskSecurityOrgDao.IndicatorValueRow> rows, String parentId, String threshold) {
        return rows.stream().anyMatch(period -> TechRiskSecurityOrgStatHandlerUtils.matchesSourceCode(
                period.getMetricCode(), PERIOD_CODE)
            && Objects.equals(parentId, period.getParentId())
            && TechRiskSecurityOrgStatHandlerUtils.onOrAfter(
                period.getIndicatorValue(), threshold));
    }
}
