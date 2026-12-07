package com.szkingdom.audit.module.techrisk.handler.metric.securityorg;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.metric.TechRiskMetricHandlerUtils;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 机构风险详情 49、50、51 号指标：重要及核心数据的存储系统等保定级、出境安全评估、数据安全风险评估
 * （1100000，定期表单，读年报）。
 *
 * <p>每条重要数据是一个实例 11000000N，1100301 / 1100302 / 1100401 都填在数据实例上。</p>
 * <ul>
 *   <li>{@code DATA_STORAGE_MLPS_LEVEL}（49）：存储记录子实例 {@code 11002000N}（经关联行挂在数据下）的 1100202 等保定级，
 *       按字典 {一级、二级、三级、四级、五级、未定级} 按机构内无定级冲突的不同系统计数（枚举，§5.3）；</li>
 *   <li>{@code DATA_EXPORT_ASSESSED}（50）：1100301 的实际含义是“是否申报数据出境安全评估”。
 *       仅统计 1100301＝是的记录。机构没有已申报记录时取空值；已申报记录的 1100302 均有评估时间时为“是”，任一为空或为“无”时为“否”。</li>
 *   <li>{@code DATA_RISK_ASSESSED}（51）：任一条 1100401 = 否 即 false；有“是”且没有“否”为 true；
 *       没有 1100401 取值时返回空值。</li>
 * </ul>
 */
@Component("securityOrgImportantDataAssessmentMetricHandler")
public class SecurityOrgImportantDataAssessmentMetricHandler extends AbstractSecurityOrgTreeMetricHandler {

    /** 49 号：重要及核心数据主要存储系统的等保定级。 */
    public static final String STORAGE_LEVEL_TARGET = "DATA_STORAGE_MLPS_LEVEL";
    /** 49 号字典。 */
    public static final List<String> STORAGE_LEVEL_OPTIONS = List.of("一级", "二级", "三级", "四级", "五级", "未定级");
    static final String STORAGE_GROUP = "1100200";
    static final String STORAGE_NAME_CODE = "1100201";
    static final String STORAGE_LEVEL_CODE = "1100202";
    /** 50 号：出境数据是否开展出境安全评估。 */
    public static final String EXPORT_TARGET = "DATA_EXPORT_ASSESSED";
    /** 51 号：是否开展数据安全风险评估。 */
    public static final String RISK_TARGET = "DATA_RISK_ASSESSED";
    static final String DATA_GROUP = "1100000";
    static final String DATA_NAME_CODE = "1100101";
    static final String EXPORT_DECLARED_CODE = "1100301";
    static final String EXPORT_TIME_CODE = "1100302";
    static final String RISK_ASSESSED_CODE = "1100401";

    /** 创建重要数据评估处理器。 */
    public SecurityOrgImportantDataAssessmentMetricHandler(TechRiskSecurityOrgDao securityOrgDao) {
        super(securityOrgDao, false);
    }

    /** {@inheritDoc} */
    @Override
    public String getDisplayName() {
        return "（运算）重要数据存储系统等保定级 / 出境评估 / 数据安全风险评估";
    }

    /** {@inheritDoc} */
    @Override
    public int getSortNo() {
        return 240;
    }

    /** {@inheritDoc} */
    @Override
    protected Set<String> targetCodes() {
        return Set.of(STORAGE_LEVEL_TARGET, EXPORT_TARGET, RISK_TARGET);
    }

    /** {@inheritDoc} */
    @Override
    protected List<String> sourceCodes() {
        return List.of(DATA_NAME_CODE, EXPORT_DECLARED_CODE, EXPORT_TIME_CODE, RISK_ASSESSED_CODE,
            STORAGE_NAME_CODE, STORAGE_LEVEL_CODE);
    }

    /** {@inheritDoc} */
    @Override
    protected Outcome evaluate(String targetCode, SecurityOrgInstanceTree tree) {
        if (STORAGE_LEVEL_TARGET.equals(targetCode)) {
            return storageLevels(tree);
        }
        List<SecurityOrgInstanceTree.Instance> data = tree.instances(DATA_GROUP);
        if (EXPORT_TARGET.equals(targetCode)) {
            List<SecurityOrgInstanceTree.Instance> declared = data.stream()
                .filter(item -> isYes(item.value(EXPORT_DECLARED_CODE))).collect(Collectors.toList());
            if (declared.isEmpty()) {
                return Outcome.empty("没有已申报的数据出境安全评估记录");
            }
            List<String> notAssessed = declared.stream().filter(item -> {
                String time = TechRiskMetricHandlerUtils.trimToNull(item.value(EXPORT_TIME_CODE));
                return time == null || "无".equals(time);
            }).map(SecurityOrgImportantDataAssessmentMetricHandler::name).collect(Collectors.toList());
            return notAssessed.isEmpty()
                ? Outcome.bool(true, declared.size() + "条重要数据均已申报并完成数据出境安全评估")
                : Outcome.of("false", "已申报但未填评估时间：" + String.join("、", notAssessed),
                    notAssessed);
        }
        List<String> answers = data.stream().map(item -> item.value(RISK_ASSESSED_CODE))
            .filter(TechRiskMetricHandlerUtils::hasText).collect(Collectors.toList());
        if (answers.isEmpty()) {
            return Outcome.empty("没有填报是否开展数据安全风险评估");
        }
        List<String> notAssessed = data.stream().filter(item -> isNo(item.value(RISK_ASSESSED_CODE)))
            .map(SecurityOrgImportantDataAssessmentMetricHandler::name).collect(Collectors.toList());
        if (!notAssessed.isEmpty()) {
            return Outcome.of("false", "未开展数据安全风险评估：" + String.join("、", notAssessed),
                notAssessed);
        }
        if (answers.stream().noneMatch(AbstractSecurityOrgTreeMetricHandler::isYes)) {
            return Outcome.empty("是否开展数据安全风险评估的取值不是“是/否”");
        }
        return Outcome.bool(true, answers.size() + "条重要数据均已开展数据安全风险评估");
    }

    /** 同机构同名系统计一次，存在不同定级的系统整体排除。 */
    private static Outcome storageLevels(SecurityOrgInstanceTree tree) {
        Map<String, SecurityOrgInstanceTree.Instance> systems = new LinkedHashMap<>();
        Set<String> conflicts = new HashSet<>();
        for (SecurityOrgInstanceTree.Instance record : tree.instances(STORAGE_GROUP)) {
            String system = TechRiskMetricHandlerUtils.trimToNull(record.value(STORAGE_NAME_CODE));
            String level = TechRiskMetricHandlerUtils.trimToNull(record.value(STORAGE_LEVEL_CODE));
            if (system == null || "无".equals(system) || level == null) {
                continue;
            }
            SecurityOrgInstanceTree.Instance first = systems.putIfAbsent(system, record);
            if (first != null && !level.equals(first.value(STORAGE_LEVEL_CODE).trim())) {
                conflicts.add(system);
            }
        }
        systems.keySet().removeAll(conflicts);
        return enumCounts(new ArrayList<>(systems.values()), STORAGE_LEVEL_CODE, STORAGE_LEVEL_OPTIONS, "系统");
    }

    private static String name(SecurityOrgInstanceTree.Instance item) {
        String name = item.value(DATA_NAME_CODE);
        return name == null ? item.getId() : name;
    }
}
