package com.szkingdom.audit.module.techrisk.handler.metric.securityorg;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 机构风险详情 43、45 号指标：网络安全等级保护（2010100，变更类，读实时报送）。
 *
 * <ul>
 *   <li>{@code MLPS_COVER_ALL_SYSTEMS}（43）：2010101 是否覆盖公司所有信息系统，“是 / 否”转成 true / false
 *       （评分引擎和数据获取测试只认 true / false）；有多条记录时任一“否”即为 false；没有取值时返回空值。
 *       注意 2010101 的 PARENT_ID 是字段组编码 2010100（§5.5），实例树里是一个名为 2010100 的实例；</li>
 *   <li>{@code MLPS_L3_TESTED_THIS_YEAR}（45）：等保备案记录（实例 20101000N）中 2010104 定级 = 三级 的系统，
 *       任一条 2010106 测评报告日期为空、为“无”或不在本年度（运行当年）即为 false，否则为 true；
 *       没有三级系统时返回空值。</li>
 * </ul>
 */
@Component("securityOrgMlpsCoverageMetricHandler")
public class SecurityOrgMlpsCoverageMetricHandler extends AbstractSecurityOrgTreeMetricHandler {

    /** 43 号：等保是否覆盖公司所有信息系统。 */
    public static final String TARGET = "MLPS_COVER_ALL_SYSTEMS";
    /** 45 号：本年度三级系统是否开展等保测评。 */
    public static final String L3_TESTED_TARGET = "MLPS_L3_TESTED_THIS_YEAR";
    /** 2010101 是否覆盖公司所有信息系统。 */
    static final String SOURCE_CODE = "2010101";
    static final String RECORD_GROUP = "2010100";
    static final String SYSTEM_NAME_CODE = "2010102";
    static final String LEVEL_CODE = "2010104";
    static final String REPORT_DATE_CODE = "2010106";
    static final String LEVEL_THREE = "三级";

    /** 创建等保覆盖处理器。 */
    public SecurityOrgMlpsCoverageMetricHandler(TechRiskSecurityOrgDao securityOrgDao) {
        super(securityOrgDao, true);
    }

    /** {@inheritDoc} */
    @Override
    public String getDisplayName() {
        return "（运算）等保是否覆盖所有信息系统 / 本年度三级系统是否测评";
    }

    /** {@inheritDoc} */
    @Override
    public int getSortNo() {
        return 210;
    }

    /** {@inheritDoc} */
    @Override
    protected Set<String> targetCodes() {
        return Set.of(TARGET, L3_TESTED_TARGET);
    }

    /** {@inheritDoc} */
    @Override
    protected List<String> sourceCodes() {
        return List.of(SOURCE_CODE, SYSTEM_NAME_CODE, LEVEL_CODE, REPORT_DATE_CODE);
    }

    /** {@inheritDoc} */
    @Override
    protected Outcome evaluate(String targetCode, SecurityOrgInstanceTree tree) {
        if (L3_TESTED_TARGET.equals(targetCode)) {
            return levelThreeTested(tree);
        }
        List<String> values = tree.instances("").stream().map(item -> item.value(SOURCE_CODE))
            .collect(Collectors.toList());
        values.add(tree.root().value(SOURCE_CODE));
        if (values.stream().anyMatch(AbstractSecurityOrgTreeMetricHandler::isNo)) {
            return Outcome.bool(false, "填报为“否”");
        }
        if (values.stream().anyMatch(AbstractSecurityOrgTreeMetricHandler::isYes)) {
            return Outcome.bool(true, "填报为“是”");
        }
        return Outcome.empty("没有填报是否覆盖公司所有信息系统");
    }

    private Outcome levelThreeTested(SecurityOrgInstanceTree tree) {
        int year = currentMonth().getYear();
        List<SecurityOrgInstanceTree.Instance> levelThree = tree.instances(RECORD_GROUP).stream()
            .filter(item -> LEVEL_THREE.equals(item.value(LEVEL_CODE) == null ? null
                : item.value(LEVEL_CODE).trim()))
            .collect(Collectors.toList());
        if (levelThree.isEmpty()) {
            return Outcome.empty("没有等保三级系统");
        }
        List<String> untested = levelThree.stream().filter(item -> {
            java.time.YearMonth month = yearMonth(item.value(REPORT_DATE_CODE));
            return month == null || month.getYear() != year;
        }).map(item -> item.value(SYSTEM_NAME_CODE) == null ? item.getId() : item.value(SYSTEM_NAME_CODE))
            .collect(Collectors.toList());
        return untested.isEmpty()
            ? Outcome.bool(true, levelThree.size() + "个三级系统均在" + year + "年完成测评")
            : Outcome.of("false", year + "年未完成测评的三级系统：" + String.join("、", untested), untested);
    }
}
