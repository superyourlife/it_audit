package com.szkingdom.audit.module.techrisk.handler.metric.securityorg;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 机构风险详情 40、41 号指标：生成式人工智能高风险场景比例、开展安全评估比例。
 *
 * <p>人工智能（1090000）是变更类表单，读实时报送。分母都是模型实例数（实例 10900000N 且填了 1090101 模型名称）。</p>
 * <ul>
 *   <li>{@code AI_HIGH_RISK_SCENE_RATIO}（40）：交易执行标志为是，或应用场景包含交易执行的模型数。</li>
 *   <li>{@code AI_SECURITY_ASSESSED_RATIO}（41）：1090201 是否开展安全评估 = 是 的模型数。安全评估（1090200）
 *       可能直接填在模型实例上，也可能是通过关联行挂在模型下的子实例，两种都认。</li>
 * </ul>
 * <p>没有模型的机构返回空值（决策 I）。</p>
 */
@Component("securityOrgAiModelRatioMetricHandler")
public class SecurityOrgAiModelRatioMetricHandler extends AbstractSecurityOrgTreeMetricHandler {

    /** 40 号：高风险应用场景比例。 */
    public static final String HIGH_RISK_TARGET = "AI_HIGH_RISK_SCENE_RATIO";
    /** 41 号：开展安全评估比例。 */
    public static final String ASSESSED_TARGET = "AI_SECURITY_ASSESSED_RATIO";
    static final String MODEL_GROUP = "1090000";
    static final String MODEL_NAME_CODE = "1090101";
    /** 1090108 是否涉及交易执行（是 / 否）。 */
    static final String TRADING_EXECUTION_CODE = "1090108";
    static final String ASSESSMENT_GROUP = "1090200";
    static final String ASSESSED_CODE = "1090201";

    /** 创建人工智能比例处理器。 */
    public SecurityOrgAiModelRatioMetricHandler(TechRiskSecurityOrgDao securityOrgDao) {
        super(securityOrgDao, true);
    }

    /** {@inheritDoc} */
    @Override
    public String getDisplayName() {
        return "（运算）生成式人工智能高风险场景比例 / 安全评估比例";
    }

    /** {@inheritDoc} */
    @Override
    public int getSortNo() {
        return 220;
    }

    /** {@inheritDoc} */
    @Override
    protected Set<String> targetCodes() {
        return Set.of(HIGH_RISK_TARGET, ASSESSED_TARGET);
    }

    /** {@inheritDoc} */
    @Override
    protected List<String> sourceCodes() {
        // 1090200 用来取回“模型 → 安全评估子实例”的关联行（如果填报端是这么存的）。
        return List.of(MODEL_NAME_CODE, TRADING_EXECUTION_CODE, "1090105", ASSESSED_CODE, ASSESSMENT_GROUP);
    }

    /** {@inheritDoc} */
    @Override
    protected Outcome evaluate(String targetCode, SecurityOrgInstanceTree tree) {
        List<SecurityOrgInstanceTree.Instance> models = tree.instances(MODEL_GROUP).stream()
            .filter(model -> model.hasValue(MODEL_NAME_CODE)).collect(Collectors.toList());
        List<String> matched = models.stream()
            .filter(model -> HIGH_RISK_TARGET.equals(targetCode) ? isHighRisk(model) : isAssessed(model))
            .map(model -> model.value(MODEL_NAME_CODE)).collect(Collectors.toList());
        Outcome outcome = ratio(matched.size(), models.size(), "模型");
        return outcome.getRawValue() == null ? outcome
            : Outcome.of(outcome.getRawValue(), outcome.getDescription(), matched);
    }

    public static boolean isHighRisk(SecurityOrgInstanceTree.Instance model) {
        return isYes(model.value(TRADING_EXECUTION_CODE)) || tokens(model.value("1090105")).contains("交易执行");
    }

    private static boolean isAssessed(SecurityOrgInstanceTree.Instance model) {
        return isYes(model.value(ASSESSED_CODE)) || model.children(ASSESSMENT_GROUP).stream()
            .anyMatch(child -> isYes(child.value(ASSESSED_CODE)));
    }
}
