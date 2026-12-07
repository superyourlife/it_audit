package com.szkingdom.audit.module.techrisk.handler.metric.securityorg;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.TechRiskSecurityOrgStatHandlerUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 机构风险详情 48 号指标：本年度参加攻防演习活动的次数（2010400，变更类，读实时报送）。
 *
 * <p>每条攻防演习记录是一个实例 {@code 20104000N}。按 2010402 起止时间的<b>起始</b>年月判断是否在本年度
 * （运行当年）；起止时间的格式不统一（{@code 2026-04-13-2026-04-17}、破折号、“至”等），统一用
 * {@link TechRiskSecurityOrgStatHandlerUtils#periodStart} 解析。没有任何攻防演习记录的机构返回空值（未录入不计入样本）。</p>
 */
@Component("securityOrgAttackDefenseDrillMetricHandler")
public class SecurityOrgAttackDefenseDrillMetricHandler extends AbstractSecurityOrgTreeMetricHandler {

    /** 48 号：本年度参加攻防演习活动的次数。 */
    public static final String TARGET = "ATTACK_DEFENSE_DRILL_COUNT";
    static final String RECORD_GROUP = "2010400";
    static final String LEVEL_CODE = "2010401";
    static final String PERIOD_CODE = "2010402";

    /** 创建攻防演习处理器。 */
    public SecurityOrgAttackDefenseDrillMetricHandler(TechRiskSecurityOrgDao securityOrgDao) {
        super(securityOrgDao, true);
    }

    /** {@inheritDoc} */
    @Override
    public String getDisplayName() {
        return "（运算）本年度参加攻防演习活动的次数";
    }

    /** {@inheritDoc} */
    @Override
    public int getSortNo() {
        return 270;
    }

    /** {@inheritDoc} */
    @Override
    protected Set<String> targetCodes() {
        return Set.of(TARGET);
    }

    /** {@inheritDoc} */
    @Override
    protected List<String> sourceCodes() {
        return List.of(LEVEL_CODE, PERIOD_CODE);
    }

    /** {@inheritDoc} */
    @Override
    protected Outcome evaluate(String targetCode, SecurityOrgInstanceTree tree) {
        List<SecurityOrgInstanceTree.Instance> records = tree.instances(RECORD_GROUP).stream()
            .filter(item -> item.hasValue(PERIOD_CODE) || item.hasValue(LEVEL_CODE))
            .collect(Collectors.toList());
        if (records.isEmpty()) {
            return Outcome.empty("没有攻防演习记录");
        }
        int year = currentMonth().getYear();
        List<String> thisYear = records.stream().map(item -> item.value(PERIOD_CODE))
            .filter(period -> {
                java.time.YearMonth start = yearMonth(TechRiskSecurityOrgStatHandlerUtils.periodStart(period));
                return start != null && start.getYear() == year;
            }).collect(Collectors.toList());
        return Outcome.of(Integer.toString(thisYear.size()), year + "年开始的攻防演习" + thisYear.size()
            + "次（共" + records.size() + "条记录）", thisYear);
    }
}
