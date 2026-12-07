package com.szkingdom.audit.module.techrisk.handler.metric.securityorg;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.metric.TechRiskMetricHandler;
import com.szkingdom.audit.module.techrisk.handler.metric.TechRiskMetricHandlerUtils;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObject;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricLoadContext;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricValueVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeRangeVo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 机构风险详情页第二期指标的公共取数骨架：按机构建实例树，再由子类逐个目标指标计算。
 *
 * <p>年报（定期）表单读年报，变更类表单读实时报送；指定年度时分别取年报年度或实时年度，
 * 和现有处理器（SecurityOrgReportedMetricHandler、SecurityOrgAiModelBySelfHandler）的口径一致。
 * 子类返回 null 原始值表示“空值”（不计入有效样本），不要用 0 或 false 代替。</p>
 */
public abstract class AbstractSecurityOrgTreeMetricHandler implements TechRiskMetricHandler {

    /** 多选字段的分隔符。 */
    private static final Pattern MULTI_VALUE_SEPARATOR = Pattern.compile("[,，、;；]");

    protected final TechRiskSecurityOrgDao securityOrgDao;
    private final boolean realtime;

    /**
     * 创建处理器。
     *
     * @param securityOrgDao 证券机构指标明细数据访问对象
     * @param realtime true 表示变更类表单（读实时报送），false 表示定期表单（读年报）
     */
    protected AbstractSecurityOrgTreeMetricHandler(TechRiskSecurityOrgDao securityOrgDao,
        boolean realtime) {
        this.securityOrgDao = securityOrgDao;
        this.realtime = realtime;
    }

    /** {@inheritDoc} */
    @Override
    public Set<String> getSupportedDomainCodes() {
        return Collections.singleton("SECURITY_ORG");
    }

    /** 本处理器负责的目标指标编码（不区分大小写）。 */
    protected abstract Set<String> targetCodes();

    /** 一次批量查询需要的底层字段编码（7 位字段编码或字段组前缀）。 */
    protected abstract List<String> sourceCodes();

    /**
     * 计算单个机构单个目标指标。
     *
     * @param targetCode 目标指标编码（已转大写）
     * @param tree 机构实例树；机构没有任何相关报送时为只有根实例的空树
     * @return 计算结果；原始值为 null 表示空值
     */
    protected abstract Outcome evaluate(String targetCode, SecurityOrgInstanceTree tree);

    /**
     * 带机构上下文的计算入口；需要报送年度或关基标识的子类覆盖它，默认转给两参数版本。
     *
     * @param targetCode 目标指标编码（已转大写）
     * @param tree 机构实例树
     * @param org 机构上下文（报送年度、关基标识）
     * @return 计算结果
     */
    protected Outcome evaluate(String targetCode, SecurityOrgInstanceTree tree, OrgContext org) {
        return evaluate(targetCode, tree);
    }

    /** 运行当月，实时表单“近 N 个月”类口径的终点；测试可覆盖。 */
    protected java.time.YearMonth currentMonth() {
        return java.time.YearMonth.now();
    }

    /**
     * 年报类“近 N 个月”口径的终点：报送年度的 12 月（决策 AE），例如 2026 年报固定按 2026-12，
     * 与哪个月跑批无关。报送年度缺失或不是年份时退回运行当月。
     *
     * @param org 机构上下文
     * @return 统计终点月份
     */
    protected java.time.YearMonth reportAnchorMonth(OrgContext org) {
        String reportYear = org == null ? null : TechRiskMetricHandlerUtils.trimToNull(org.getReportYear());
        if (reportYear != null && reportYear.length() >= 4) {
            try {
                return java.time.YearMonth.of(Integer.parseInt(reportYear.substring(0, 4)), 12);
            } catch (NumberFormatException exception) {
                // 非年份格式，按运行当月处理。
            }
        }
        return currentMonth();
    }

    /** 是否需要查询机构的关基标识（koca_org_info_base.IS_CI_UNIT）；默认不查。 */
    protected boolean needsCiUnitFlag() {
        return false;
    }

    /** {@inheritDoc} */
    @Override
    public List<TechRiskMetricValueVo> batchLoad(TechRiskMetricLoadContext context) {
        // 第一步：只处理本处理器负责的指标和具备机构编码的对象。
        TechRiskMetricHandlerUtils.validateContextWithTimeRange(context, "模型运行时间范围不能为空");
        Set<String> targets = targetCodes().stream().map(String::toUpperCase)
            .collect(Collectors.toSet());
        List<TechRiskMetric> metrics = TechRiskMetricHandlerUtils.validMetrics(context.getMetrics())
            .stream().filter(metric -> targets.contains(metric.getMetricCode().trim().toUpperCase()))
            .collect(Collectors.toList());
        List<TechRiskObject> objects = TechRiskMetricHandlerUtils.validObjects(context.getObjects());
        if (metrics.isEmpty() || objects.isEmpty()) {
            return Collections.emptyList();
        }
        // 第二步：一次查询全部机构的底层字段，按机构建实例树。
        List<String> orgCodes = objects.stream().map(TechRiskMetricHandlerUtils::resolveOrgCode)
            .distinct().collect(Collectors.toList());
        List<TechRiskSecurityOrgDao.IndicatorValueRow> rows = selectRows(orgCodes, context.getTimeRange());
        Map<String, SecurityOrgInstanceTree> trees = SecurityOrgInstanceTree.build(rows);
        Map<String, String> reportYears = new java.util.HashMap<>();
        for (TechRiskSecurityOrgDao.IndicatorValueRow row : rows == null
            ? Collections.<TechRiskSecurityOrgDao.IndicatorValueRow>emptyList() : rows) {
            if (row != null && TechRiskMetricHandlerUtils.hasText(row.getOrgCode())
                && TechRiskMetricHandlerUtils.hasText(row.getReportYear())) {
                reportYears.merge(row.getOrgCode().trim(), row.getReportYear().trim(),
                    (left, right) -> left.compareTo(right) >= 0 ? left : right);
            }
        }
        Map<String, Boolean> ciUnits = needsCiUnitFlag() ? selectCiUnits(orgCodes)
            : Collections.emptyMap();
        // 第三步：逐机构、逐指标计算；没有报送的机构交给子类按空树处理（通常返回空值）。
        List<TechRiskMetricValueVo> values = new ArrayList<>();
        for (TechRiskObject object : objects) {
            String orgCode = TechRiskMetricHandlerUtils.resolveOrgCode(object);
            SecurityOrgInstanceTree tree = trees.get(orgCode);
            if (tree == null) {
                tree = SecurityOrgInstanceTree.of(orgCode, Collections.emptyList());
            }
            for (TechRiskMetric metric : metrics) {
                OrgContext org = new OrgContext(orgCode, reportYears.get(orgCode), ciUnits.get(orgCode));
                Outcome outcome = evaluate(metric.getMetricCode().trim().toUpperCase(), tree, org);
                TechRiskMetricValueVo value = TechRiskMetricHandlerUtils.value(object.getId(), metric,
                    outcome.rawValue, outcome.description, outcome.details);
                value.setSingleValue(outcome.singleValue);
                values.add(value);
            }
        }
        return values;
    }

    /** 按表单类型和时间策略查询底层字段。 */
    private List<TechRiskSecurityOrgDao.IndicatorValueRow> selectRows(List<String> orgCodes,
        TechRiskTimeRangeVo timeRange) {
        if (timeRange.isLatestReport()) {
            return realtime ? securityOrgDao.selectLatestRealtimeValues(orgCodes, sourceCodes())
                : securityOrgDao.selectLatestAnnualValues(orgCodes, sourceCodes());
        }
        String reportYear = timeRange.getTimePoint() != null ? timeRange.getTimePoint()
            : realtime ? timeRange.getRealtimeReportYear() : timeRange.getAnnualReportYear();
        TechRiskMetricHandlerUtils.requireText(reportYear, getDisplayName() + "：报送年度不能为空");
        return securityOrgDao.selectValues(orgCodes, reportYear, sourceCodes());
    }

    /** 查询关基标识：Y 为 true，其他为 false；机构主档里没有的机构不放入结果（按未知处理）。 */
    private Map<String, Boolean> selectCiUnits(List<String> orgCodes) {
        Map<String, Boolean> flags = new java.util.HashMap<>();
        List<TechRiskSecurityOrgDao.CiUnitFlagRow> rows = securityOrgDao.selectCiUnitFlags(orgCodes);
        for (TechRiskSecurityOrgDao.CiUnitFlagRow row : rows == null
            ? Collections.<TechRiskSecurityOrgDao.CiUnitFlagRow>emptyList() : rows) {
            if (row != null && TechRiskMetricHandlerUtils.hasText(row.getOrgCode())) {
                flags.putIfAbsent(row.getOrgCode().trim(), "Y".equalsIgnoreCase(
                    TechRiskMetricHandlerUtils.trimToNull(row.getCiUnitFlag())));
            }
        }
        return flags;
    }

    /** 判断“是”。 */
    protected static boolean isYes(String value) {
        return "是".equals(TechRiskMetricHandlerUtils.trimToNull(value));
    }

    /** 判断“否”。 */
    protected static boolean isNo(String value) {
        return "否".equals(TechRiskMetricHandlerUtils.trimToNull(value));
    }

    /** 多选字段拆分后去空白，空字段返回空列表。 */
    protected static List<String> tokens(String value) {
        if (!TechRiskMetricHandlerUtils.hasText(value)) {
            return Collections.emptyList();
        }
        return Arrays.stream(MULTI_VALUE_SEPARATOR.split(value)).map(String::trim)
            .filter(token -> !token.isEmpty()).collect(Collectors.toList());
    }

    /**
     * 比例结果：分母为 0 时返回空值（决策 I），否则百分比保留两位小数。
     *
     * @param numerator 分子
     * @param denominator 分母
     * @param what 说明里的对象名称，例如“模型”
     * @return 计算结果
     */
    protected static Outcome ratio(long numerator, long denominator, String what) {
        if (denominator == 0) {
            return Outcome.empty("没有" + what + "，比例按空值处理");
        }
        BigDecimal percent = BigDecimal.valueOf(numerator * 100L)
            .divide(BigDecimal.valueOf(denominator), 2, RoundingMode.HALF_UP).stripTrailingZeros();
        return Outcome.of(percent.toPlainString(), "共" + denominator + "个" + what + "，其中符合条件"
            + numerator + "个");
    }

    /** 机构上下文：报送年度取该机构查询结果里最大的 REPORT_YEAR；关基标识只在 needsCiUnitFlag 时查询。 */
    public static final class OrgContext {
        private final String orgCode;
        private final String reportYear;
        private final Boolean ciUnit;

        public OrgContext(String orgCode, String reportYear, Boolean ciUnit) {
            this.orgCode = orgCode;
            this.reportYear = reportYear;
            this.ciUnit = ciUnit;
        }

        public String getOrgCode() {
            return orgCode;
        }

        /** 报送年度；机构没有任何相关报送时为 null。 */
        public String getReportYear() {
            return reportYear;
        }

        /** 是否关基机构；没查询或机构主档里没有时为 null。 */
        public Boolean getCiUnit() {
            return ciUnit;
        }
    }

    /**
     * 按字典计数（§5.3）：键先按字典顺序列全（计数可为 0），字典外的取值按出现顺序追加在后面；
     * 没有任何取值时返回空值。原始值是紧凑 JSON，如 {@code {"每日":2,"每周":1}}。
     *
     * @param items 参与计数的实例
     * @param code 取值字段
     * @param options 字典项，按展示顺序
     * @param what 说明里的计数对象，例如“系统”
     * @return 计算结果
     */
    protected static Outcome enumCounts(List<SecurityOrgInstanceTree.Instance> items, String code,
        List<String> options, String what) {
        Map<String, Integer> counts = new java.util.LinkedHashMap<>();
        options.forEach(option -> counts.put(option, 0));
        int answered = 0;
        for (SecurityOrgInstanceTree.Instance item : items) {
            String value = TechRiskMetricHandlerUtils.trimToNull(item.value(code));
            if (value == null) {
                continue;
            }
            counts.merge(value, 1, Integer::sum);
            answered++;
        }
        if (answered == 0) {
            return Outcome.empty(items.isEmpty() ? "没有符合条件的" + what : "没有填报");
        }
        List<String> parts = new ArrayList<>();
        counts.forEach((key, count) -> parts.add("\"" + key.replace("\\", "\\\\")
            .replace("\"", "\\\"") + "\":" + count));
        return Outcome.of("{" + String.join(",", parts) + "}", answered + "个" + what + "已填报");
    }

    /** 解析 YYYY-MM（兼容带日的写法和斜杠）；空值、“无”和非日期返回 null。 */
    protected static java.time.YearMonth yearMonth(String value) {
        String text = TechRiskMetricHandlerUtils.trimToNull(value);
        if (text == null || "无".equals(text) || text.length() < 7) {
            return null;
        }
        try {
            return java.time.YearMonth.parse(text.substring(0, 7).replace('/', '-'));
        } catch (java.time.format.DateTimeParseException exception) {
            return null;
        }
    }

    /** 年月是否落在以 now 为终点、含当月的近 months 个月内。 */
    protected static boolean withinMonths(java.time.YearMonth month, java.time.YearMonth now, int months) {
        return month != null && !month.isBefore(now.minusMonths(months - 1L)) && !month.isAfter(now);
    }

    /** 单个指标的计算结果。 */
    public static final class Outcome {
        private final String rawValue;
        private final String description;
        private final List<String> details;
        private String singleValue;

        Outcome singleValue(String value) {
            this.singleValue = value;
            return this;
        }

        private Outcome(String rawValue, String description, List<String> details) {
            this.rawValue = rawValue;
            this.description = description;
            this.details = details;
        }

        /** 有值的结果。 */
        public static Outcome of(String rawValue, String description) {
            return new Outcome(rawValue, description, null);
        }

        /** 有值并带明细的结果。 */
        public static Outcome of(String rawValue, String description, List<String> details) {
            return new Outcome(rawValue, description, details);
        }

        /** 空值结果，不计入有效样本。 */
        public static Outcome empty(String description) {
            return new Outcome(null, description, null);
        }

        /** 布尔结果，原始值为 true/false。 */
        public static Outcome bool(boolean value, String description) {
            return new Outcome(Boolean.toString(value), description, null);
        }

        public String getRawValue() {
            return rawValue;
        }

        public String getDescription() {
            return description;
        }

        public List<String> getDetails() {
            return details;
        }
    }
}
