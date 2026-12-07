/*
 * <p>文件名称: OverallAnnualMatchStatHandler.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.handler.stat.securityorg.annual;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.metric.securityorg.SecurityOrgInstanceTree;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMeasure;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMeasureType;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.AbstractSecurityOrgTreeStatHandler;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 整体风险情况（行业关键指标）数据安全三项“机构数量”：机构返回是否满足（MATCH），汇总用 MATCH_COUNT 计机构数。
 *
 * <ul>
 *   <li>16 号 {@code OV_CORE_DATA_ORG_COUNT}：有任一条重要及核心数据（1100101 数据名称）。
 *       1100 表单本身就是重要及核心数据清单；报了年报但没有数据的机构为“否”。</li>
 *   <li>17 号 {@code OV_DATA_RISK_ASSESSED_ORG_COUNT}：任一条数据 1100401＝是。</li>
 *   <li>18 号 {@code OV_DATA_EXPORT_ASSESSED_ORG_COUNT}：同一条数据已申报且有评估时间。</li>
 * </ul>
 * <p>没有报送年报的机构为空值（未填报）；17、18 号对没有重要及核心数据的机构为空值（不涉及）。
 * 年报是否报送用 1020101 公司正式员工总人数判断（年报必填的机构级字段）。</p>
 */
@Component("overallAnnualMatchStatHandler")
public class OverallAnnualMatchStatHandler extends AbstractSecurityOrgTreeStatHandler {

    public static final String CORE_DATA_ORG = "OV_CORE_DATA_ORG_COUNT";
    public static final String DATA_RISK_ASSESSED_ORG = "OV_DATA_RISK_ASSESSED_ORG_COUNT";
    public static final String DATA_EXPORT_ASSESSED_ORG = "OV_DATA_EXPORT_ASSESSED_ORG_COUNT";

    static final String REPORT_MARKER = "1020101";
    static final String DATA_GROUP = "1100000";
    static final String DATA_NAME = "1100101";
    static final String EXPORT_DECLARED = "1100301";
    static final String RISK_ASSESSED = "1100401";
    static final String EXPORT_TIME = "1100302";

    /** 创建整体风险情况数据安全机构数处理器。 */
    public OverallAnnualMatchStatHandler(TechRiskSecurityOrgDao securityOrgDao) {
        super(securityOrgDao, false);
    }

    /** {@inheritDoc} */
    @Override
    public String getDisplayName() {
        return "整体风险情况：数据安全机构数（重要数据、风险评估、出境评估）";
    }

    /** {@inheritDoc} */
    @Override
    public int getSortNo() {
        return 310;
    }

    /** {@inheritDoc} */
    @Override
    public TechRiskStatMeasureType getMeasureType() {
        return TechRiskStatMeasureType.MATCH;
    }

    /** {@inheritDoc} */
    @Override
    protected Set<String> targetCodes() {
        return Set.of(CORE_DATA_ORG, DATA_RISK_ASSESSED_ORG, DATA_EXPORT_ASSESSED_ORG);
    }

    /** {@inheritDoc} */
    @Override
    protected List<String> sourceCodes() {
        return List.of(REPORT_MARKER, DATA_NAME, EXPORT_DECLARED, RISK_ASSESSED, EXPORT_TIME);
    }

    /** {@inheritDoc} */
    @Override
    protected TechRiskStatMeasure evaluate(Target target, SecurityOrgInstanceTree tree, OrgContext org) {
        List<SecurityOrgInstanceTree.Instance> data = tree.instances(DATA_GROUP);
        boolean reported = !data.isEmpty()
            || OverallAnnualRatioStatHandler.orgValue(tree, REPORT_MARKER) != null;
        if (!reported) {
            return empty(target, "没有最新有效年报，未填报");
        }
        switch (target.getCode()) {
            case CORE_DATA_ORG:
                return match(target, data.stream().anyMatch(item -> item.hasValue(DATA_NAME)));
            case DATA_RISK_ASSESSED_ORG:
                if (data.isEmpty()) {
                    return empty(target, "没有重要及核心数据，不涉及");
                }
                return match(target, data.stream().anyMatch(item -> isYes(item.value(RISK_ASSESSED))));
            case DATA_EXPORT_ASSESSED_ORG:
                List<SecurityOrgInstanceTree.Instance> declared = data.stream()
                    .filter(item -> isYes(item.value(EXPORT_DECLARED))).collect(Collectors.toList());
                if (declared.isEmpty()) {
                    boolean allNo = data.stream().allMatch(item -> "否".equals(item.value(EXPORT_DECLARED)));
                    return empty(target, allNo ? "不涉及" : "未填报");
                }
                return match(target, declared.stream().anyMatch(item -> isPresent(item.value(EXPORT_TIME))));
            default:
                throw new IllegalArgumentException("不支持的整体风险情况指标：" + target.getMetricCode());
        }
    }
}
