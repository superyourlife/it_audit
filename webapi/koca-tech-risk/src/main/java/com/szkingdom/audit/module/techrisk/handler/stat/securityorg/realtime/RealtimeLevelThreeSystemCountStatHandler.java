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
import java.util.Set;
import java.util.stream.Collectors;

/** 统计证券机构三级及以上等级保护系统数量。 */
@Component("realtimeLevelThreeSystemCountStatHandler")
public class RealtimeLevelThreeSystemCountStatHandler
    extends AbstractSecurityOrgRealtimeStatMetricHandler {

    /** 创建三级以上等保系统统计处理器。 */
    public RealtimeLevelThreeSystemCountStatHandler(TechRiskSecurityOrgDao securityOrgDao) {
        super(securityOrgDao);
    }

    /** {@inheritDoc} */
    @Override
    public String getDisplayName() {
        return "三级以上等保系统数量";
    }

    /** {@inheritDoc} */
    @Override
    public int getSortNo() {
        return 120;
    }

    /** {@inheritDoc} */
    @Override
    public TechRiskStatMeasureType getMeasureType() {
        return TechRiskStatMeasureType.NUMBER;
    }

    /** {@inheritDoc} */
    @Override
    protected List<String> sourceCodes() {
        return List.of("2010102", "2010104");
    }

    /** {@inheritDoc} */
    @Override
    protected TechRiskStatMeasure calculate(String objectId, TechRiskMetric metric,
        List<TechRiskSecurityOrgDao.IndicatorValueRow> rows,
        TechRiskStatMetricLoadContext context) {
        // 先定位三级及以上等保记录，再统计这些父记录下不重复的系统名称。
        Set<String> qualifiedParents = TechRiskSecurityOrgStatHandlerUtils.nonBlank(rows, "2010104")
            .stream()
            .filter(row -> List.of("三级", "四级", "五级")
                .contains(row.getIndicatorValue().trim()))
            .map(TechRiskSecurityOrgDao.IndicatorValueRow::getParentId)
            .collect(Collectors.toSet());
        long count = rows.stream()
            .filter(row -> row.getMetricCode() != null
                && row.getMetricCode().startsWith("2010102")
                && TechRiskSecurityOrgStatHandlerUtils.hasText(row.getIndicatorValue())
                && qualifiedParents.contains(row.getParentId()))
            .map(TechRiskSecurityOrgStatHandlerUtils::rowIdentity)
            .distinct()
            .count();
        return TechRiskSecurityOrgStatHandlerUtils.number(objectId, metric.getMetricCode(),
            Long.toString(count), BigDecimal.valueOf(count));
    }
}
