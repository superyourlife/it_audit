/*
 * <p>文件名称: OverallRealtimeRatioStatHandler.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.handler.stat.securityorg.realtime;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.metric.securityorg.SecurityOrgInstanceTree;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMeasure;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMeasureType;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.AbstractSecurityOrgTreeStatHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.TechRiskSecurityOrgStatHandlerUtils;
import org.springframework.stereotype.Component;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 整体风险情况（行业关键指标）变更类表单比例：机构返回分子、分母，统计引擎按范围 ∑分子 ÷ ∑分母。
 *
 * <ul>
 *   <li>6 号 {@code OV_CI_ASSESSED_ORG_RATIO}：关基机构近 12 个月（运行当月为终点）有 2010303 关基保护评估时间记 1/1，
 *       无有效日期、日期超窗或非关基机构均不计入分母。</li>
 *   <li>11 号 {@code OV_AI_FILED_RATIO}：1090301 = 是（已备案）的模型 ÷ 模型数。</li>
 *   <li>12 号 {@code OV_AI_DOMESTIC_RATIO}：国产模型 ÷ 模型数；1090113 有值以填报为准，为空且 1090102 = 自研 也算国产（决策 B11、Q24）。</li>
 *   <li>15 号 {@code OV_DRILL_ORG_RATIO}：运行当年参加过攻防演习（2010402 起始日在当年，不限级别，决策 B13）记 1/1，
 *       没有记 0/1。没有任何演习记录的机构就是“未参加”，不算空值。机构层显示“是 / 否”。</li>
 * </ul>
 * <p>模型按实例 {@code 10900000N} 且填了 1090101 模型名称计；没有模型的机构为空值。</p>
 */
@Component("overallRealtimeRatioStatHandler")
public class OverallRealtimeRatioStatHandler extends AbstractSecurityOrgTreeStatHandler {

    public static final String CI_ASSESSED_ORG = "OV_CI_ASSESSED_ORG_RATIO";
    public static final String AI_FILED = "OV_AI_FILED_RATIO";
    public static final String AI_DOMESTIC = "OV_AI_DOMESTIC_RATIO";
    public static final String DRILL_ORG = "OV_DRILL_ORG_RATIO";

    static final String CI_ASSESSMENT_TIME = "2010303";
    static final String DRILL_PERIOD = "2010402";
    static final String MODEL_GROUP = "1090000";
    static final String MODEL_NAME = "1090101";
    static final String BUILD_MODE = "1090102";
    static final String DOMESTIC_FLAG = "1090113";
    static final String FILED = "1090301";
    static final String FILING_GROUP = "1090300";
    static final String SELF_DEVELOPED = "自研";

    /** 创建整体风险情况变更类比例处理器。 */
    public OverallRealtimeRatioStatHandler(TechRiskSecurityOrgDao securityOrgDao) {
        super(securityOrgDao, true);
    }

    /** {@inheritDoc} */
    @Override
    public String getDisplayName() {
        return "整体风险情况：变更类比例（关基评估、攻防演练、人工智能）";
    }

    /** {@inheritDoc} */
    @Override
    public int getSortNo() {
        return 320;
    }

    /** {@inheritDoc} */
    @Override
    public TechRiskStatMeasureType getMeasureType() {
        return TechRiskStatMeasureType.RATIO;
    }

    /** {@inheritDoc} */
    @Override
    protected Set<String> targetCodes() {
        return Set.of(CI_ASSESSED_ORG, AI_FILED, AI_DOMESTIC, DRILL_ORG);
    }

    /** {@inheritDoc} */
    @Override
    protected List<String> sourceCodes() {
        // 1090300 用来取回“模型 → 备案子实例”的关联行（如果填报端是这么存的）。
        return List.of(CI_ASSESSMENT_TIME, DRILL_PERIOD, MODEL_NAME, BUILD_MODE, DOMESTIC_FLAG, FILED,
            FILING_GROUP);
    }

    /** 6 号只对关基机构计算。 */
    @Override
    protected boolean needsCiUnitFlag() {
        return true;
    }

    /** {@inheritDoc} */
    @Override
    protected TechRiskStatMeasure evaluate(Target target, SecurityOrgInstanceTree tree, OrgContext org) {
        switch (target.getCode()) {
            case CI_ASSESSED_ORG:
                if (!Boolean.TRUE.equals(org.getCiUnit())) {
                    return empty(target, "非关基机构，不适用");
                }
                YearMonth now = currentMonth();
                boolean assessed = values(tree, CI_ASSESSMENT_TIME).stream()
                    .anyMatch(value -> withinMonths(yearMonth(value), now, 12));
                return assessed ? ratio(target, 1, 1, "关基机构") : empty(target, "近12个月无有效关基保护评估日期");
            case DRILL_ORG:
                int year = currentMonth().getYear();
                boolean drilled = values(tree, DRILL_PERIOD).stream()
                    .map(value -> yearMonth(TechRiskSecurityOrgStatHandlerUtils.periodStart(value)))
                    .anyMatch(start -> start != null && start.getYear() == year);
                return ratio(target, drilled ? 1 : 0, 1, "机构");
            case AI_FILED:
                return modelRatio(target, tree, this::isFiled);
            case AI_DOMESTIC:
                return modelRatio(target, tree, this::isDomestic);
            default:
                throw new IllegalArgumentException("不支持的整体风险情况指标：" + target.getMetricCode());
        }
    }

    private TechRiskStatMeasure modelRatio(Target target, SecurityOrgInstanceTree tree,
        java.util.function.Predicate<SecurityOrgInstanceTree.Instance> condition) {
        List<SecurityOrgInstanceTree.Instance> models = tree.instances(MODEL_GROUP).stream()
            .filter(model -> model.hasValue(MODEL_NAME)).collect(Collectors.toList());
        return ratio(target, models.stream().filter(condition).count(), models.size(), "人工智能模型");
    }

    /** 已备案：1090301 填在模型实例上，或挂在模型下的备案子实例上，两种都认。 */
    private boolean isFiled(SecurityOrgInstanceTree.Instance model) {
        return isYes(model.value(FILED)) || model.children(FILING_GROUP).stream()
            .anyMatch(child -> isYes(child.value(FILED)));
    }

    /** 1090113 有值以填报为准；为空时 1090102 = 自研 算国产。 */
    private boolean isDomestic(SecurityOrgInstanceTree.Instance model) {
        String flag = TechRiskSecurityOrgStatHandlerUtils.trimToNull(model.value(DOMESTIC_FLAG));
        if (flag != null) {
            return isYes(flag);
        }
        return SELF_DEVELOPED.equals(TechRiskSecurityOrgStatHandlerUtils.trimToNull(model.value(BUILD_MODE)));
    }

    /** 机构里某字段的全部取值（根实例和所有实例）。 */
    private static List<String> values(SecurityOrgInstanceTree tree, String code) {
        List<String> result = new ArrayList<>();
        String rootValue = tree.root().value(code);
        if (rootValue != null && !rootValue.isEmpty()) {
            result.add(rootValue);
        }
        for (SecurityOrgInstanceTree.Instance instance : tree.instances("")) {
            String value = instance.value(code);
            if (value != null && !value.isEmpty()) {
                result.add(value);
            }
        }
        return result;
    }
}
