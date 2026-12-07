package com.szkingdom.audit.module.techrisk.handler.stat.securityorg.annual;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.metric.securityorg.SecurityOrgAiModelRatioMetricHandler;
import com.szkingdom.audit.module.techrisk.handler.metric.securityorg.SecurityOrgInstanceTree;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMeasure;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMetricLoadContext;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMeasureType;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.AbstractSecurityOrgRealtimeStatMetricHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.TechRiskSecurityOrgStatHandlerUtils;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * 统计机构涉及交易执行的人工智能模型数量。
 *
 * <p>新版人工智能（1090000）为“变更”类表单，数据随实时报送提交，因此改为读取最新实时报送；
 * 类名和Bean名称保留“annual”前缀，避免已配置指标的STAT_HANDLER_CODE失效。</p>
 */
@Component("annualTradingExecutionModelCountStatHandler")
public class AnnualTradingExecutionModelCountStatHandler
    extends AbstractSecurityOrgRealtimeStatMetricHandler {

    /** 创建涉及交易执行模型数量处理器。 */
    public AnnualTradingExecutionModelCountStatHandler(TechRiskSecurityOrgDao securityOrgDao) {
        super(securityOrgDao);
    }

    /** {@inheritDoc} */
    @Override
    public String getDisplayName() {
        return "涉及交易执行的模型数量";
    }

    /** {@inheritDoc} */
    @Override
    public int getSortNo() {
        return 115;
    }

    /** {@inheritDoc} */
    @Override
    public TechRiskStatMeasureType getMeasureType() {
        return TechRiskStatMeasureType.NUMBER;
    }

    /** {@inheritDoc} */
    @Override
    protected List<String> sourceCodes() {
        return List.of("1090101", "1090105", "1090108");
    }

    /** {@inheritDoc} */
    @Override
    protected TechRiskStatMeasure calculate(String objectId, TechRiskMetric metric,
        List<TechRiskSecurityOrgDao.IndicatorValueRow> rows,
        TechRiskStatMetricLoadContext context) {
        long count = SecurityOrgInstanceTree.build(rows).values().stream()
            .flatMap(tree -> tree.instances("1090000").stream())
            .filter(model -> model.hasValue("1090101"))
            .filter(SecurityOrgAiModelRatioMetricHandler::isHighRisk)
            .count();
        return TechRiskSecurityOrgStatHandlerUtils.number(objectId, metric.getMetricCode(),
            Long.toString(count), BigDecimal.valueOf(count));
    }
}
