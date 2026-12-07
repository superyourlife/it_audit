package com.szkingdom.audit.module.techrisk.handler.metric.securityorg;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.metric.TechRiskMetricHandlerUtils;
import org.springframework.stereotype.Component;

import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 机构风险详情 39 号指标：近一年关基单位是否开展关基保护评估（2010303 关基评估时间，变更类，读实时报送）。
 *
 * <p>只对关基机构计算（决策 9）：非关基机构返回空值；关基机构近 12 个月内（含当月，按年月比较）存在
 * 2010303 评估时间即为 true，否则为 false。近 12 个月以运行当月为终点。</p>
 */
@Component("securityOrgCiProtectionAssessmentMetricHandler")
public class SecurityOrgCiProtectionAssessmentMetricHandler extends AbstractSecurityOrgTreeMetricHandler {

    /** 39 号：近一年是否开展关基保护评估。 */
    public static final String TARGET = "CI_PROTECTION_ASSESSED_1Y";
    /** 2010303 关基评估时间（旧编码 2030103）。 */
    static final String ASSESSMENT_TIME = "2010303";

    /** 创建关基保护评估处理器。 */
    public SecurityOrgCiProtectionAssessmentMetricHandler(TechRiskSecurityOrgDao securityOrgDao) {
        super(securityOrgDao, true);
    }

    /** {@inheritDoc} */
    @Override
    public String getDisplayName() {
        return "（运算）近一年关基单位是否开展关基保护评估";
    }

    /** {@inheritDoc} */
    @Override
    public int getSortNo() {
        return 260;
    }

    /** {@inheritDoc} */
    @Override
    protected Set<String> targetCodes() {
        return Set.of(TARGET);
    }

    /** {@inheritDoc} */
    @Override
    protected List<String> sourceCodes() {
        return List.of(ASSESSMENT_TIME);
    }

    /** {@inheritDoc} */
    @Override
    protected boolean needsCiUnitFlag() {
        return true;
    }

    /** {@inheritDoc} */
    @Override
    protected Outcome evaluate(String targetCode, SecurityOrgInstanceTree tree) {
        throw new UnsupportedOperationException("需要机构上下文");
    }

    /** {@inheritDoc} */
    @Override
    protected Outcome evaluate(String targetCode, SecurityOrgInstanceTree tree, OrgContext org) {
        if (!Boolean.TRUE.equals(org.getCiUnit())) {
            return Outcome.empty("非关基机构，关基类指标不适用");
        }
        YearMonth now = currentMonth();
        YearMonth from = now.minusMonths(11);
        List<String> times = tree.instances("").stream().map(item -> item.value(ASSESSMENT_TIME))
            .collect(Collectors.toList());
        times.add(tree.root().value(ASSESSMENT_TIME));
        List<String> recent = times.stream().filter(time -> {
            YearMonth month = month(time);
            return month != null && !month.isBefore(from) && !month.isAfter(now);
        }).collect(Collectors.toList());
        return Outcome.bool(!recent.isEmpty(), from + " 至 " + now + " 关基保护评估" + recent.size() + "次");
    }

    private static YearMonth month(String value) {
        String text = TechRiskMetricHandlerUtils.trimToNull(value);
        if (text == null || text.length() < 7) {
            return null;
        }
        try {
            return YearMonth.parse(text.substring(0, 7).replace('/', '-'));
        } catch (DateTimeParseException exception) {
            return null;
        }
    }
}
