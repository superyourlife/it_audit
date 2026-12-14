package com.szkingdom.audit.module.techrisk.handler.metric.securityorg;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 机构风险详情 3、4 号指标：是否指定安全 / 数据管理责任部门（决策 H、P）。
 *
 * <p>部门（1020400，变更类）下的职责类型 1020402 位于部门的子实例里，机构级判断只需扫描全部 1020402 值：
 * 按逗号、顿号、分号拆分后，任一项严格等于目标字典值即为 true。没有任何 1020402 填报时返回空值。</p>
 * <ul>
 *   <li>{@code SEC_DUTY_DEPT_DESIGNATED}：职责类型 = 安全；</li>
 *   <li>{@code DATA_DUTY_DEPT_DESIGNATED}：职责类型 = 数据管理（与填报字典一致；12-14 用户确认，推翻决策 P 的“数据治理”）。</li>
 * </ul>
 */
@Component("securityOrgDepartmentDutyMetricHandler")
public class SecurityOrgDepartmentDutyMetricHandler extends AbstractSecurityOrgTreeMetricHandler {

    /** 3 号：是否指定安全责任部门。 */
    public static final String SECURITY_TARGET = "SEC_DUTY_DEPT_DESIGNATED";
    /** 4 号：是否指定数据管理责任部门。 */
    public static final String DATA_TARGET = "DATA_DUTY_DEPT_DESIGNATED";
    /** 1020402 部门职责类型。 */
    static final String DUTY_CODE = "1020402";

    /** 创建部门职责处理器。 */
    public SecurityOrgDepartmentDutyMetricHandler(TechRiskSecurityOrgDao securityOrgDao) {
        super(securityOrgDao, true);
    }

    /** {@inheritDoc} */
    @Override
    public String getDisplayName() {
        return "（运算）是否指定安全 / 数据管理责任部门";
    }

    /** {@inheritDoc} */
    @Override
    public int getSortNo() {
        return 200;
    }

    /** {@inheritDoc} */
    @Override
    protected Set<String> targetCodes() {
        return Set.of(SECURITY_TARGET, DATA_TARGET);
    }

    /** {@inheritDoc} */
    @Override
    protected List<String> sourceCodes() {
        return List.of(DUTY_CODE);
    }

    /** {@inheritDoc} */
    @Override
    protected Outcome evaluate(String targetCode, SecurityOrgInstanceTree tree) {
        String expected = SECURITY_TARGET.equals(targetCode) ? "安全" : "数据管理";
        List<String> duties = tree.instances("").stream()
            .map(instance -> instance.value(DUTY_CODE))
            .flatMap(value -> tokens(value).stream())
            .collect(Collectors.toList());
        duties.addAll(tokens(tree.root().value(DUTY_CODE)));
        if (duties.isEmpty()) {
            return Outcome.empty("没有填报部门职责类型");
        }
        boolean matched = duties.contains(expected);
        return Outcome.bool(matched, (matched ? "存在" : "不存在") + "职责类型为“" + expected
            + "”的部门；已填报职责类型：" + String.join("、", duties.stream().distinct()
            .collect(Collectors.toList())));
    }
}
