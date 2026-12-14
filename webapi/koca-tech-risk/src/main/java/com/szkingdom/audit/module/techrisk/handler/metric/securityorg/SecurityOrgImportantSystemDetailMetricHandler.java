package com.szkingdom.audit.module.techrisk.handler.metric.securityorg;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.metric.TechRiskMetricHandlerUtils;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * 机构风险详情 15–38 号指标：重要信息系统（1060000，定期表单，读年报）的系统级统计。
 *
 * <p>系统 = 实例 {@code 10600000N} 且填了 1060101 系统名称。15–26 号是全部机构；27–38 号是同样口径的关基版本，
 * 编码加前缀 {@code CI_}，只统计 1060103＝是 的系统。</p>
 *
 * <ul>
 *   <li>比例类：分母为 0 时返回空值（决策 I），百分比两位小数；</li>
 *   <li>枚举类（19/20/24 及关基版）：原始值是按字典顺序的计数 JSON（§5.3），字典外的取值排在后面；
 *       没有任何取值时返回空值；</li>
 *   <li>日志留存（21/22 及关基版）：机构值 = 全部系统留存月数之和（决策 C），结果类型 NUMBER_BINNED；
 *       填 {@code -1} 表示永久留存，该系统不计入求和；全部系统都是永久留存（或都没填）时机构值为空值，
 *       不计入样本（决策 AF）；</li>
 *   <li>应急演练（25/26 及关基版）：演练子实例 {@code 10608000N} 通过关联行挂在系统下（§6.3）。
 *       “本年度”= 报送年度（25）；“近两年”= 以报送年度 12 月为终点的近 24 个月（含当月，决策 AE，26）。</li>
 * </ul>
 */
@Component("securityOrgImportantSystemDetailMetricHandler")
public class SecurityOrgImportantSystemDetailMetricHandler extends AbstractSecurityOrgTreeMetricHandler {

    /** 关基版本的编码前缀。 */
    public static final String CI_PREFIX = "CI_";
    /** 15 / 27 外购系统比例。 */
    public static final String OUTSOURCED_RATIO = "SYS_OUTSOURCED_RATIO";
    /** 16 / 28 紧急变更占比。 */
    public static final String EMERGENCY_CHANGE_RATIO = "SYS_EMERGENCY_CHANGE_RATIO";
    /** 17 / 29 变更成功率。 */
    public static final String CHANGE_SUCCESS_RATIO = "SYS_CHANGE_SUCCESS_RATIO";
    /** 18 / 30 具备同城或异地灾备的系统比例。 */
    public static final String DR_RATIO = "SYS_DR_RATIO";
    /** 19 / 31 数据备份频率。 */
    public static final String BACKUP_FREQ = "SYS_BACKUP_FREQ";
    /** 20 / 32 备份有效性验证频率。 */
    public static final String BACKUP_VERIFY_FREQ = "SYS_BACKUP_VERIFY_FREQ";
    /** 21 / 33 业务日志留存时间。 */
    public static final String BIZ_LOG_RETENTION = "SYS_BIZ_LOG_RETENTION";
    /** 22 / 34 系统日志留存时间。 */
    public static final String SYSTEM_LOG_RETENTION = "SYS_SYSTEM_LOG_RETENTION";
    /** 23 / 35 本年度压力测试比例。 */
    public static final String STRESS_TEST_RATIO = "SYS_STRESS_TEST_RATIO";
    /** 24 / 36 等保三级及以上系统漏洞扫描频率。 */
    public static final String VULN_SCAN_FREQ = "SYS_VULN_SCAN_FREQ";
    /** 25 / 37 本年度应急演练系统覆盖率。 */
    public static final String DRILL_THIS_YEAR = "SYS_DRILL_THIS_YEAR";
    /** 26 / 38 近两年应急演练覆盖率。 */
    public static final String DRILL_COVERAGE_2Y = "SYS_DRILL_COVERAGE_2Y";

    static final String SYSTEM_GROUP = "1060000";
    static final String SYSTEM_NAME = "1060101";
    static final String MLPS_LEVEL = "1060105";
    static final String DEVELOP_MODE = "1060108";
    static final String CHANGE_TOTAL = "1060202";
    static final String CHANGE_EMERGENCY = "1060203";
    static final String CHANGE_SUCCESS = "1060204";
    static final String DR_LOCAL = "1060302";
    static final String DR_REMOTE = "1060304";
    static final String BACKUP = "1060307";
    static final String BACKUP_VERIFY = "1060308";
    static final String BIZ_LOG = "1060501";
    static final String SYSTEM_LOG = "1060502";
    static final String STRESS_TEST_TIMES = "1060603";
    static final String VULN_SCAN = "1060701";
    static final String DRILL_GROUP = "1060800";
    static final String DRILL_TIME = "1060801";

    /** 备份、备份验证频率字典（19、20）。 */
    public static final List<String> BACKUP_OPTIONS = List.of("每日", "每周", "每月", "每季", "每半年", "每年");
    /** 漏洞扫描频率字典（24）。 */
    public static final List<String> VULN_SCAN_OPTIONS =
        List.of("每周", "每月", "每季", "每半年", "每年", "未开展", "其他");
    /** 日志留存时间填 -1 表示永久留存。 */
    static final BigDecimal PERMANENT_RETENTION = BigDecimal.valueOf(-1);
    /** 等保三级及以上。 */
    static final Set<String> HIGH_LEVELS = Set.of("三级", "四级", "五级");

    private static final List<String> BASE_TARGETS = List.of(OUTSOURCED_RATIO, EMERGENCY_CHANGE_RATIO,
        CHANGE_SUCCESS_RATIO, DR_RATIO, BACKUP_FREQ, BACKUP_VERIFY_FREQ, BIZ_LOG_RETENTION,
        SYSTEM_LOG_RETENTION, STRESS_TEST_RATIO, VULN_SCAN_FREQ, DRILL_THIS_YEAR, DRILL_COVERAGE_2Y);

    /** 创建重要信息系统详情处理器。 */
    public SecurityOrgImportantSystemDetailMetricHandler(TechRiskSecurityOrgDao securityOrgDao) {
        super(securityOrgDao, false);
    }

    /** {@inheritDoc} */
    @Override
    public String getDisplayName() {
        return "（运算）重要信息系统详情统计（运行安全 / 关基安全）";
    }

    /** {@inheritDoc} */
    @Override
    public int getSortNo() {
        return 250;
    }

    /** {@inheritDoc} */
    @Override
    protected Set<String> targetCodes() {
        Set<String> codes = new java.util.LinkedHashSet<>(BASE_TARGETS);
        BASE_TARGETS.forEach(code -> codes.add(CI_PREFIX + code));
        return codes;
    }

    /** {@inheritDoc} */
    @Override
    protected List<String> sourceCodes() {
        // 1060800 用来取回“系统 → 演练子实例”的关联行（1060800NN）。
        return List.of(SYSTEM_NAME, "1060103", MLPS_LEVEL, DEVELOP_MODE, CHANGE_TOTAL, CHANGE_EMERGENCY,
            CHANGE_SUCCESS, DR_LOCAL, DR_REMOTE, BACKUP, BACKUP_VERIFY, BIZ_LOG, SYSTEM_LOG,
            STRESS_TEST_TIMES, VULN_SCAN, DRILL_GROUP, DRILL_TIME);
    }

    /** {@inheritDoc} */
    @Override
    protected Outcome evaluate(String targetCode, SecurityOrgInstanceTree tree) {
        throw new UnsupportedOperationException("需要机构上下文");
    }

    /** {@inheritDoc} */
    @Override
    protected Outcome evaluate(String targetCode, SecurityOrgInstanceTree tree, OrgContext org) {
        boolean ci = targetCode.startsWith(CI_PREFIX);
        String base = ci ? targetCode.substring(CI_PREFIX.length()) : targetCode;
        List<SecurityOrgInstanceTree.Instance> systems = sampleSystems(tree, ci);
        if (ci && systems.isEmpty()) {
            return Outcome.empty("没有关基重要信息系统");
        }
        switch (base) {
            case OUTSOURCED_RATIO:
                return countRatio(systems, item -> "外购".equals(trim(item.value(DEVELOP_MODE))));
            case EMERGENCY_CHANGE_RATIO:
                return sumRatio(systems, CHANGE_EMERGENCY, CHANGE_TOTAL, "变更");
            case CHANGE_SUCCESS_RATIO:
                return sumRatio(systems, CHANGE_SUCCESS, CHANGE_TOTAL, "变更");
            case DR_RATIO:
                if (ci) {
                    boolean allProtected = systems.stream().allMatch(item ->
                        hasDr(item.value(DR_LOCAL)) && hasDr(item.value(DR_REMOTE)));
                    return Outcome.bool(allProtected, allProtected ? "关基系统均具备同城和异地灾备" : "存在未同时具备两地灾备的关基系统");
                }
                return countRatio(systems, item -> hasDr(item.value(DR_LOCAL)) || hasDr(item.value(DR_REMOTE)));
            case BACKUP_FREQ:
                return backupFrequency(systems, BACKUP);
            case BACKUP_VERIFY_FREQ:
                return backupFrequency(systems, BACKUP_VERIFY);
            case BIZ_LOG_RETENTION:
                return retentionSum(systems, BIZ_LOG);
            case SYSTEM_LOG_RETENTION:
                return retentionSum(systems, SYSTEM_LOG);
            case STRESS_TEST_RATIO:
                return countRatio(systems, item -> positive(item.value(STRESS_TEST_TIMES)));
            case VULN_SCAN_FREQ:
                return enumCounts(systems.stream()
                    .filter(item -> HIGH_LEVELS.contains(trim(item.value(MLPS_LEVEL))))
                    .collect(Collectors.toList()), VULN_SCAN, VULN_SCAN_OPTIONS, "系统");
            case DRILL_THIS_YEAR:
                return drillThisYear(systems, org.getReportYear());
            case DRILL_COVERAGE_2Y:
                return drillCoverage(systems, reportAnchorMonth(org));
            default:
                throw new IllegalArgumentException("不支持的重要信息系统详情指标：" + targetCode);
        }
    }

    /**
     * 样本系统：普通版取填了 1060101 系统名称的系统实例；关基版取 1060103＝是 的系统实例。
     *
     * @param tree 机构实例树
     * @param ci 是否关基版
     * @return 样本系统，按实例 ID 排序
     */
    static List<SecurityOrgInstanceTree.Instance> sampleSystems(SecurityOrgInstanceTree tree, boolean ci) {
        return tree.instances(SYSTEM_GROUP).stream()
            .filter(item -> ci ? isYes(item.value("1060103")) : item.hasValue(SYSTEM_NAME))
            .collect(Collectors.toList());
    }

    private static Outcome backupFrequency(List<SecurityOrgInstanceTree.Instance> systems, String code) {
        Outcome counts = enumCounts(systems, code, BACKUP_OPTIONS, "系统");
        int lowest = systems.stream().map(item -> trim(item.value(code)))
            .filter(java.util.Objects::nonNull).mapToInt(BACKUP_OPTIONS::indexOf).max().orElse(-1);
        if (counts.getRawValue() == null) {
            return counts;
        }
        return counts.singleValue(lowest < 0 ? "无可比较频次" : BACKUP_OPTIONS.get(lowest));
    }

    /** 满足条件的系统数 ÷ 系统数。 */
    private static Outcome countRatio(List<SecurityOrgInstanceTree.Instance> systems,
        Predicate<SecurityOrgInstanceTree.Instance> condition) {
        List<String> matched = systems.stream().filter(condition)
            .map(item -> item.hasValue(SYSTEM_NAME) ? item.value(SYSTEM_NAME) : item.getId())
            .collect(Collectors.toList());
        Outcome outcome = ratio(matched.size(), systems.size(), "重要信息系统");
        return outcome.getRawValue() == null ? outcome
            : Outcome.of(outcome.getRawValue(), outcome.getDescription(), matched);
    }

    /** 各系统先求和再相除（16、17）；分母合计为 0 或没有分母取值时返回空值。 */
    private static Outcome sumRatio(List<SecurityOrgInstanceTree.Instance> systems, String numeratorCode,
        String denominatorCode, String what) {
        BigDecimal numerator = BigDecimal.ZERO;
        BigDecimal denominator = BigDecimal.ZERO;
        for (SecurityOrgInstanceTree.Instance system : systems) {
            BigDecimal total = number(system.value(denominatorCode));
            if (total == null) {
                continue;
            }
            denominator = denominator.add(total);
            BigDecimal part = number(system.value(numeratorCode));
            numerator = numerator.add(part == null ? BigDecimal.ZERO : part);
        }
        if (denominator.signum() == 0) {
            return Outcome.empty("没有" + what + "，比例按空值处理");
        }
        BigDecimal percent = numerator.multiply(BigDecimal.valueOf(100))
            .divide(denominator, 2, RoundingMode.HALF_UP).stripTrailingZeros();
        return Outcome.of(percent.toPlainString(), what + "总数" + denominator.stripTrailingZeros()
            .toPlainString() + "，符合条件" + numerator.stripTrailingZeros().toPlainString());
    }

    /**
     * 全部系统留存月数之和（决策 C），两位小数。-1 表示永久留存，该系统不计入（决策 AF）；
     * 其他负数和非数字的取值同样忽略。没有可计入的系统时返回空值，不计入样本。
     */
    private static Outcome retentionSum(List<SecurityOrgInstanceTree.Instance> systems, String code) {
        BigDecimal sum = BigDecimal.ZERO;
        BigDecimal minimum = null;
        int counted = 0;
        int permanent = 0;
        for (SecurityOrgInstanceTree.Instance system : systems) {
            BigDecimal months = number(system.value(code));
            if (months != null && months.compareTo(PERMANENT_RETENTION) == 0) {
                permanent++;
                continue;
            }
            if (months == null || months.signum() < 0) {
                continue;
            }
            sum = sum.add(months);
            minimum = minimum == null ? months : minimum.min(months);
            counted++;
        }
        String permanentNote = permanent == 0 ? "" : "；" + permanent + "个系统永久留存（-1），不计入";
        if (counted == 0) {
            return permanent == 0 ? Outcome.empty("没有填报日志留存时间")
                : Outcome.empty("全部系统均为永久留存（-1），不计入样本").singleValue("永久留存");
        }
        return Outcome.of(sum.setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString(),
            counted + "个系统合计（月）" + permanentNote)
            .singleValue(minimum.stripTrailingZeros().toPlainString());
    }

    /** 按关联行归属系统，计算报送年度内开展过演练的系统比例。 */
    private static Outcome drillThisYear(List<SecurityOrgInstanceTree.Instance> systems,
        String reportYear) {
        Integer year = year(reportYear);
        if (systems.isEmpty() || year == null) {
            return Outcome.empty("没有重要信息系统");
        }
        return countRatio(systems, system -> system.children(DRILL_GROUP).stream()
            .anyMatch(drill -> inYears(drill.value(DRILL_TIME), year, year)));
    }

    /** 近 24 个月（含当月）至少有一次演练的系统数 ÷ 系统数；演练经关联行归属到系统。 */
    private static Outcome drillCoverage(List<SecurityOrgInstanceTree.Instance> systems, YearMonth now) {
        YearMonth from = now.minusMonths(23);
        return countRatio(systems, system -> system.children(DRILL_GROUP).stream()
            .map(drill -> month(drill.value(DRILL_TIME)))
            .anyMatch(month -> month != null && !month.isBefore(from) && !month.isAfter(now)));
    }

    private static boolean inYears(String value, int fromYear, int toYear) {
        YearMonth month = month(value);
        return month != null && month.getYear() >= fromYear && month.getYear() <= toYear;
    }

    /** 解析 YYYY-MM（兼容带日的写法和斜杠）；“无”和非日期返回 null。 */
    private static YearMonth month(String value) {
        String text = trim(value);
        if (text == null || "无".equals(text) || text.length() < 7) {
            return null;
        }
        try {
            return YearMonth.parse(text.substring(0, 7).replace('/', '-'));
        } catch (DateTimeParseException exception) {
            return null;
        }
    }

    private static boolean hasDr(String value) {
        String text = trim(value);
        return text != null && !"无".equals(text);
    }

    private static boolean positive(String value) {
        BigDecimal number = number(value);
        return number != null && number.signum() > 0;
    }

    private static Integer year(String reportYear) {
        String text = trim(reportYear);
        if (text == null || text.length() < 4) {
            return null;
        }
        try {
            return Integer.valueOf(text.substring(0, 4));
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private static BigDecimal number(String value) {
        String text = trim(value);
        if (text == null) {
            return null;
        }
        try {
            return new BigDecimal(text);
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private static String trim(String value) {
        return TechRiskMetricHandlerUtils.trimToNull(value);
    }

    /** 供测试和元数据脚本使用：全部目标编码。 */
    static List<String> allTargets() {
        List<String> codes = new ArrayList<>(BASE_TARGETS);
        BASE_TARGETS.forEach(code -> codes.add(CI_PREFIX + code));
        return Collections.unmodifiableList(codes);
    }
}
