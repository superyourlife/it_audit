package com.szkingdom.audit.module.techrisk.handler.metric.securityorg;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.TechRiskSecurityOrgStatHandlerUtils;
import org.springframework.stereotype.Component;

import java.time.YearMonth;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 机构风险详情 12、13、14 号指标：信息技术审计（2010500，定期表单，读年报）。
 *
 * <p>每条审计记录是一个实例 {@code 20105000N}：2010501 审计类型（内部审计 / 外部审计 / 未开展）、
 * 2010502 审计范围（多选，字典：全面审计、专项审计、信息技术治理、信息技术合规与风险管理、信息技术安全管理、
 * 应急管理、其他）、2010503 覆盖时间范围（如 {@code 2025-01—2025-12}）。时间一律按覆盖范围的<b>终止月</b>判断，
 * 以<b>报送年度的 12 月</b>为终点、含当月（决策 AE，例如 2026 年报固定按 2026-12）。</p>
 * <p>2010502 是“大类/子类”的多选，取值形如 {@code 专项审计/信息技术治理,专项审计/应急管理,全面审计}；
 * 也兼容只填子类（仿真数据）和 JSON 数组写法。每个选项按“/”拆成层级后一起参与判断。</p>
 * <ul>
 *   <li>专项审计记录：任一选项的层级里有“专项审计”，或有 4 个核心类别中的任意一个（只填子类时按类别推断）；
 *       全面审计记录：层级里有“全面审计”；</li>
 *   <li>{@code IT_AUDIT_SPECIAL_COUNT_1Y}（12）：近 12 个月内的专项审计记录数（次/年）；</li>
 *   <li>{@code IT_AUDIT_SPECIAL_COVERAGE_3Y}（13）：近 36 个月内全部专项审计记录覆盖的核心类别（合并去重）数 ÷ 4 × 100。
 *       例：A 全面审计；B 专项审计/信息技术治理、专项审计/应急管理、专项审计/其他；C 专项审计/信息技术安全管理
 *       → 覆盖 3 类 = 75%。“其他”和 4 类以外的取值不计入（决策 Y、AE）；</li>
 *   <li>{@code IT_AUDIT_EXTERNAL_FULL_3Y}（14）：近 36 个月内 2010501 = 外部审计 且为全面审计的记录数。</li>
 * </ul>
 * <p>没有任何审计填报的机构返回空值；只填了“未开展”的机构按 0 计算。</p>
 */
@Component("securityOrgItAuditMetricHandler")
public class SecurityOrgItAuditMetricHandler extends AbstractSecurityOrgTreeMetricHandler {

    /** 12 号：专项审计频率（次/年）。 */
    public static final String SPECIAL_COUNT_TARGET = "IT_AUDIT_SPECIAL_COUNT_1Y";
    /** 13 号：近三年专项审计覆盖率。 */
    public static final String SPECIAL_COVERAGE_TARGET = "IT_AUDIT_SPECIAL_COVERAGE_3Y";
    /** 14 号：近三年外部全面审计次数。 */
    public static final String EXTERNAL_FULL_TARGET = "IT_AUDIT_EXTERNAL_FULL_3Y";
    static final String RECORD_GROUP = "2010500";
    static final String TYPE_CODE = "2010501";
    static final String SCOPE_CODE = "2010502";
    static final String PERIOD_CODE = "2010503";
    static final String SPECIAL = "专项审计";
    static final String FULL = "全面审计";
    static final String EXTERNAL = "外部审计";
    /** 专项审计的 4 个核心类别，按字典顺序。 */
    public static final List<String> CORE_CATEGORIES =
        List.of("信息技术治理", "信息技术合规与风险管理", "信息技术安全管理", "应急管理");
    /** 选项内的层级分隔符，以及 JSON 数组写法残留的括号和引号。 */
    private static final Pattern SCOPE_LEVEL_SEPARATOR = Pattern.compile("[/／>＞\\[\\]\"]");

    /** 创建信息技术审计处理器。 */
    public SecurityOrgItAuditMetricHandler(TechRiskSecurityOrgDao securityOrgDao) {
        super(securityOrgDao, false);
    }

    /** {@inheritDoc} */
    @Override
    public String getDisplayName() {
        return "（运算）信息技术专项审计频率 / 覆盖率 / 外部全面审计次数";
    }

    /** {@inheritDoc} */
    @Override
    public int getSortNo() {
        return 280;
    }

    /** {@inheritDoc} */
    @Override
    protected Set<String> targetCodes() {
        return Set.of(SPECIAL_COUNT_TARGET, SPECIAL_COVERAGE_TARGET, EXTERNAL_FULL_TARGET);
    }

    /** {@inheritDoc} */
    @Override
    protected List<String> sourceCodes() {
        return List.of(TYPE_CODE, SCOPE_CODE, PERIOD_CODE);
    }

    /** {@inheritDoc} */
    @Override
    protected Outcome evaluate(String targetCode, SecurityOrgInstanceTree tree) {
        return evaluate(targetCode, tree, null);
    }

    /** {@inheritDoc} */
    @Override
    protected Outcome evaluate(String targetCode, SecurityOrgInstanceTree tree, OrgContext org) {
        List<SecurityOrgInstanceTree.Instance> records = tree.instances(RECORD_GROUP).stream()
            .filter(item -> item.hasValue(TYPE_CODE) || item.hasValue(SCOPE_CODE))
            .collect(Collectors.toList());
        if (records.isEmpty()) {
            return Outcome.empty("没有填报信息技术审计");
        }
        YearMonth now = reportAnchorMonth(org);
        if (SPECIAL_COUNT_TARGET.equals(targetCode)) {
            long count = records.stream().filter(SecurityOrgItAuditMetricHandler::isSpecial)
                .filter(item -> withinMonths(endMonth(item), now, 12)).count();
            return Outcome.of(Long.toString(count), "近12个月（终止月在" + now.minusMonths(11) + "～" + now
                + "）专项审计" + count + "次");
        }
        List<SecurityOrgInstanceTree.Instance> recent = records.stream()
            .filter(item -> withinMonths(endMonth(item), now, 36)).collect(Collectors.toList());
        if (SPECIAL_COVERAGE_TARGET.equals(targetCode)) {
            Set<String> covered = new LinkedHashSet<>();
            recent.stream().filter(SecurityOrgItAuditMetricHandler::isSpecial)
                .flatMap(item -> scopeLevels(item).stream())
                .filter(CORE_CATEGORIES::contains).forEach(covered::add);
            Outcome outcome = ratio(covered.size(), CORE_CATEGORIES.size(), "核心类别");
            List<String> ordered = CORE_CATEGORIES.stream().filter(covered::contains).collect(Collectors.toList());
            return Outcome.of(outcome.getRawValue(), "近36个月（终止月在" + now.minusMonths(35) + "～" + now
                + "）专项审计覆盖核心类别：" + (ordered.isEmpty()
                ? "无" : String.join("、", ordered)), ordered);
        }
        long count = recent.stream()
            .filter(item -> EXTERNAL.equals(item.value(TYPE_CODE) == null ? null : item.value(TYPE_CODE).trim()))
            .filter(item -> scopeLevels(item).contains(FULL)).count();
        return Outcome.of(Long.toString(count), "近36个月（终止月在" + now.minusMonths(35) + "～" + now
            + "）外部全面审计" + count + "次");
    }

    private static boolean isSpecial(SecurityOrgInstanceTree.Instance item) {
        Set<String> levels = scopeLevels(item);
        return levels.contains(SPECIAL) || levels.stream().anyMatch(CORE_CATEGORIES::contains);
    }

    /** 审计范围拆成选项、再把每个选项按层级拆开，合并成一个集合，例如“专项审计/应急管理”→ {专项审计, 应急管理}。 */
    static Set<String> scopeLevels(SecurityOrgInstanceTree.Instance item) {
        return tokens(item.value(SCOPE_CODE)).stream()
            .flatMap(option -> Arrays.stream(SCOPE_LEVEL_SEPARATOR.split(option)))
            .map(String::trim).filter(level -> !level.isEmpty())
            .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private static YearMonth endMonth(SecurityOrgInstanceTree.Instance item) {
        return yearMonth(TechRiskSecurityOrgStatHandlerUtils.periodEnd(item.value(PERIOD_CODE)));
    }
}
