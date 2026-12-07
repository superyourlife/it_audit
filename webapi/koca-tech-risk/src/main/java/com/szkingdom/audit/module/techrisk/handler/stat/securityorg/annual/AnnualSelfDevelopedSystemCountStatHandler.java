package com.szkingdom.audit.module.techrisk.handler.stat.securityorg.annual;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMeasure;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMetricLoadContext;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.AbstractSecurityOrgAnnualStatMetricHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.TechRiskSecurityOrgStatHandlerUtils;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/**
 * 统计证券机构自建的重要信息系统数量。
 *
 * <p>决策O：开发模式1060108严格按新字典判定“自建”＝完全自主开发、核心自主开发、引进后自主开发；
 * 旧字典值“自主研发”已过时，不再识别。联合开发、外包开发、外购不计入。</p>
 */
@Component("annualSelfDevelopedSystemCountStatHandler")
public class AnnualSelfDevelopedSystemCountStatHandler
    extends AbstractSecurityOrgAnnualStatMetricHandler {

    /** 新字典中视为“自建”的开发模式。 */
    static final Set<String> SELF_BUILT_MODES = Set.of("完全自主开发", "核心自主开发", "引进后自主开发");

    /** 创建自建系统数量统计处理器。 */
    public AnnualSelfDevelopedSystemCountStatHandler(TechRiskSecurityOrgDao securityOrgDao) {
        super(securityOrgDao);
    }

    /** {@inheritDoc} */
    @Override
    public String getDisplayName() {
        return "自建系统数量";
    }

    /** {@inheritDoc} */
    @Override
    public int getSortNo() {
        return 60;
    }

    /** {@inheritDoc} */
    @Override
    protected List<String> sourceCodes() {
        return List.of("1060108");
    }

    /** {@inheritDoc} */
    @Override
    protected TechRiskStatMeasure calculate(String objectId, TechRiskMetric metric,
        List<TechRiskSecurityOrgDao.IndicatorValueRow> rows,
        TechRiskStatMetricLoadContext context) {
        long count = TechRiskSecurityOrgStatHandlerUtils.nonBlank(rows, "1060108").stream()
            .filter(row -> SELF_BUILT_MODES.contains(row.getIndicatorValue().trim()))
            .map(TechRiskSecurityOrgStatHandlerUtils::rowIdentity).distinct().count();
        return TechRiskSecurityOrgStatHandlerUtils.number(objectId, metric.getMetricCode(),
            Long.toString(count), BigDecimal.valueOf(count));
    }
}
