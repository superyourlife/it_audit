/*
 * <p>文件名称: AbstractSecurityOrgTreeStatHandler.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.handler.stat.securityorg;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.metric.securityorg.SecurityOrgInstanceTree;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMeasure;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMetricLoadContext;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObject;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunStat;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeRangeVo;
import org.springframework.util.Assert;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 整体风险情况（行业关键指标）统计处理器的公共骨架：按机构建填报实例树，再由子类逐个目标指标计算机构级度量。
 *
 * <p>和评分侧 {@code AbstractSecurityOrgTreeMetricHandler} 口径一致：定期表单读年报、变更类表单读实时报送，
 * 指定年度时分别取年报年度或实时年度；实例归属一律走 {@link SecurityOrgInstanceTree}，不按编号推算。</p>
 *
 * <p>空值约定（整体风险情况改造决策 B5）：分母为 0、不适用（例如非关基机构）、没有填报时返回
 * {@link TechRiskRunStat#STATUS_EMPTY}，原因写在 errorMessage，统计引擎不计入样本、也不算失败。
 * 没有任何相关报送的机构同样交给子类按空树处理，由子类决定是空值还是 0（例如攻防演练没有记录就是“未参加”）。</p>
 */
public abstract class AbstractSecurityOrgTreeStatHandler extends AbstractSecurityOrgStatMetricHandler {

    /** 多选字段的分隔符。 */
    private static final Pattern MULTI_VALUE_SEPARATOR = Pattern.compile("[,，、;；]");

    private final boolean realtime;

    /**
     * 创建处理器。
     *
     * @param securityOrgDao 证券机构指标明细数据访问对象
     * @param realtime true 表示变更类表单（读实时报送），false 表示定期表单（读年报）
     */
    protected AbstractSecurityOrgTreeStatHandler(TechRiskSecurityOrgDao securityOrgDao, boolean realtime) {
        super(securityOrgDao);
        this.realtime = realtime;
    }

    /** 本处理器负责的目标指标编码（不区分大小写）。 */
    protected abstract Set<String> targetCodes();

    /** 一次批量查询需要的底层字段编码（7 位字段编码或字段组前缀）。 */
    protected abstract List<String> sourceCodes();

    /**
     * 计算单个机构单个目标指标。
     *
     * @param target 统一后的目标指标上下文（对象主键、模型指标编码、目标编码）
     * @param tree 机构实例树；机构没有任何相关报送时为只有根实例的空树
     * @param org 机构上下文（报送年度、关基标识）
     * @return 机构级度量；不能返回 null
     */
    protected abstract TechRiskStatMeasure evaluate(Target target, SecurityOrgInstanceTree tree, OrgContext org);

    /** 是否需要查询机构的关基标识（koca_org_info_base.IS_CI_UNIT）；默认不查。 */
    protected boolean needsCiUnitFlag() {
        return false;
    }

    /** 运行当月，实时表单“近 N 个月 / 本年度”口径的终点；测试可覆盖。 */
    protected YearMonth currentMonth() {
        return YearMonth.now();
    }

    /**
     * 年报类“近 N 个月”口径的终点：报送年度的 12 月（决策 AE、B6）；报送年度缺失时退回运行当月。
     *
     * @param org 机构上下文
     * @return 统计终点月份
     */
    protected YearMonth reportAnchorMonth(OrgContext org) {
        String reportYear = org == null ? null : TechRiskSecurityOrgStatHandlerUtils.trimToNull(org.getReportYear());
        if (reportYear != null && reportYear.length() >= 4) {
            try {
                return YearMonth.of(Integer.parseInt(reportYear.substring(0, 4)), 12);
            } catch (NumberFormatException exception) {
                // 非年份格式，按运行当月处理。
            }
        }
        return currentMonth();
    }

    /** {@inheritDoc} */
    @Override
    public List<TechRiskStatMeasure> batchLoad(TechRiskStatMetricLoadContext context) {
        // 第一步：校验上下文，只处理具备机构编码的对象。
        TechRiskSecurityOrgStatHandlerUtils.validateContextWithTimeRange(context, "统计时间范围不能为空");
        List<TechRiskObject> objects = TechRiskSecurityOrgStatHandlerUtils.validObjects(context.getObjects());
        List<TechRiskMetric> metrics = TechRiskSecurityOrgStatHandlerUtils.validMetrics(context.getMetrics());
        if (objects.isEmpty() || metrics.isEmpty()) {
            return Collections.emptyList();
        }
        Set<String> targets = targetCodes().stream().map(AbstractSecurityOrgTreeStatHandler::normalize)
            .collect(Collectors.toSet());
        // 第二步：一次查询全部机构的底层字段，按机构建实例树，并记下各机构的报送年度。
        List<String> orgCodes = objects.stream().map(TechRiskSecurityOrgStatHandlerUtils::resolveOrgCode)
            .distinct().collect(Collectors.toList());
        List<TechRiskSecurityOrgDao.IndicatorValueRow> rows = selectRows(orgCodes, context.getTimeRange());
        Map<String, SecurityOrgInstanceTree> trees = SecurityOrgInstanceTree.build(rows);
        Map<String, String> reportYears = new HashMap<>();
        for (TechRiskSecurityOrgDao.IndicatorValueRow row : rows == null
            ? Collections.<TechRiskSecurityOrgDao.IndicatorValueRow>emptyList() : rows) {
            if (row != null && TechRiskSecurityOrgStatHandlerUtils.hasText(row.getOrgCode())
                && TechRiskSecurityOrgStatHandlerUtils.hasText(row.getReportYear())) {
                reportYears.merge(row.getOrgCode().trim(), row.getReportYear().trim(),
                    (left, right) -> left.compareTo(right) >= 0 ? left : right);
            }
        }
        Map<String, Boolean> ciUnits = needsCiUnitFlag() ? selectCiUnits(orgCodes) : Collections.emptyMap();
        // 第三步：逐机构、逐指标计算；单个指标异常只让该机构该指标失败。
        List<TechRiskStatMeasure> result = new ArrayList<>();
        for (TechRiskObject object : objects) {
            String orgCode = TechRiskSecurityOrgStatHandlerUtils.resolveOrgCode(object);
            SecurityOrgInstanceTree tree = trees.get(orgCode);
            if (tree == null) {
                tree = SecurityOrgInstanceTree.of(orgCode, Collections.emptyList());
            }
            OrgContext org = new OrgContext(orgCode, reportYears.get(orgCode), ciUnits.get(orgCode));
            for (TechRiskMetric metric : metrics) {
                String code = metric.getMetricCode().trim();
                if (!targets.contains(normalize(code))) {
                    result.add(TechRiskSecurityOrgStatHandlerUtils.failed(object.getId(), code, "FAILED",
                        getDisplayName() + "不支持指标：" + code));
                    continue;
                }
                try {
                    result.add(evaluate(new Target(object.getId(), code, normalize(code)), tree, org));
                } catch (RuntimeException exception) {
                    result.add(TechRiskSecurityOrgStatHandlerUtils.failed(object.getId(), code, "FAILED",
                        exception.getMessage() == null ? exception.getClass().getSimpleName()
                            : exception.getMessage()));
                }
            }
        }
        return result;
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
        Assert.hasText(reportYear, getDisplayName() + "：报送年度不能为空");
        return securityOrgDao.selectValues(orgCodes, reportYear.trim(), sourceCodes());
    }

    /** 查询关基标识：Y 为 true，其他为 false；机构主档里没有的机构不放入结果。 */
    private Map<String, Boolean> selectCiUnits(List<String> orgCodes) {
        Map<String, Boolean> flags = new HashMap<>();
        List<TechRiskSecurityOrgDao.CiUnitFlagRow> rows = securityOrgDao.selectCiUnitFlags(orgCodes);
        for (TechRiskSecurityOrgDao.CiUnitFlagRow row : rows == null
            ? Collections.<TechRiskSecurityOrgDao.CiUnitFlagRow>emptyList() : rows) {
            if (row != null && TechRiskSecurityOrgStatHandlerUtils.hasText(row.getOrgCode())) {
                flags.putIfAbsent(row.getOrgCode().trim(), "Y".equalsIgnoreCase(
                    TechRiskSecurityOrgStatHandlerUtils.trimToNull(row.getCiUnitFlag())));
            }
        }
        return flags;
    }

    /**
     * 比例度量：分别给出分子、分母，由统计引擎按范围先求和再相除（∑分子 ÷ ∑分母）。
     * 分母为 0 时返回空值（决策 I、B5）。原始值是本机构的百分数，保留两位小数，便于对象明细展示。
     *
     * @param target 目标指标
     * @param numerator 分子
     * @param denominator 分母
     * @param what 说明里的对象名称，例如“系统”
     * @return 机构级度量
     */
    protected static TechRiskStatMeasure ratio(Target target, BigDecimal numerator, BigDecimal denominator,
        String what) {
        if (denominator == null || denominator.compareTo(BigDecimal.ZERO) == 0) {
            return empty(target, "没有" + what + "，比例按空值处理");
        }
        BigDecimal safeNumerator = numerator == null ? BigDecimal.ZERO : numerator;
        BigDecimal percent = safeNumerator.multiply(BigDecimal.valueOf(100))
            .divide(denominator, 2, RoundingMode.HALF_UP).stripTrailingZeros();
        TechRiskStatMeasure measure = TechRiskSecurityOrgStatHandlerUtils.base(target.getObjectId(),
            target.getMetricCode(), percent.toPlainString());
        measure.setNumericValue(percent);
        measure.setNumeratorValue(safeNumerator);
        measure.setDenominatorValue(denominator);
        measure.setResultStatus("SUCCESS");
        return measure;
    }

    /** 整数分子分母的比例度量。 */
    protected static TechRiskStatMeasure ratio(Target target, long numerator, long denominator, String what) {
        return ratio(target, BigDecimal.valueOf(numerator), BigDecimal.valueOf(denominator), what);
    }

    /** 机构是否满足条件（MATCH 度量，汇总时 MATCH_COUNT 计机构数）；原始值为“是 / 否”。 */
    protected static TechRiskStatMeasure match(Target target, boolean matched) {
        return TechRiskSecurityOrgStatHandlerUtils.match(target.getObjectId(), target.getMetricCode(), matched,
            matched ? "是" : "否");
    }

    /** 空值 / 不适用度量：不计入样本、不算失败，原因写在 errorMessage。 */
    protected static TechRiskStatMeasure empty(Target target, String reason) {
        return TechRiskSecurityOrgStatHandlerUtils.failed(target.getObjectId(), target.getMetricCode(),
            TechRiskRunStat.STATUS_EMPTY, reason);
    }

    /** 判断“是”。 */
    protected static boolean isYes(String value) {
        return "是".equals(TechRiskSecurityOrgStatHandlerUtils.trimToNull(value));
    }

    /** 不为空且不为“无”的有效取值。 */
    protected static boolean isPresent(String value) {
        String text = TechRiskSecurityOrgStatHandlerUtils.trimToNull(value);
        return text != null && !"无".equals(text);
    }

    /** 多选字段拆分后去空白，空字段返回空列表。 */
    protected static List<String> tokens(String value) {
        if (!TechRiskSecurityOrgStatHandlerUtils.hasText(value)) {
            return Collections.emptyList();
        }
        return Arrays.stream(MULTI_VALUE_SEPARATOR.split(value)).map(String::trim)
            .filter(token -> !token.isEmpty()).collect(Collectors.toList());
    }

    /** 解析数值；空值、“无”和非法数值返回 null。 */
    protected static BigDecimal decimal(String value) {
        String text = TechRiskSecurityOrgStatHandlerUtils.trimToNull(value);
        if (text == null || "无".equals(text)) {
            return null;
        }
        try {
            return new BigDecimal(text.replace(",", ""));
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    /** 解析 YYYY-MM（兼容带日的写法和斜杠）；空值、“无”和非日期返回 null。 */
    protected static YearMonth yearMonth(String value) {
        String text = TechRiskSecurityOrgStatHandlerUtils.trimToNull(value);
        if (text == null || "无".equals(text) || text.length() < 7) {
            return null;
        }
        try {
            return YearMonth.parse(text.substring(0, 7).replace('/', '-'));
        } catch (DateTimeParseException exception) {
            return null;
        }
    }

    /** 年月是否落在以 now 为终点、含当月的近 months 个月内。 */
    protected static boolean withinMonths(YearMonth month, YearMonth now, int months) {
        return month != null && !month.isBefore(now.minusMonths(months - 1L)) && !month.isAfter(now);
    }

    private static String normalize(String code) {
        return code == null ? "" : code.trim().toUpperCase(Locale.ROOT);
    }

    /** 一个机构的一个目标指标。 */
    public static final class Target {
        private final String objectId;
        private final String metricCode;
        private final String code;

        /**
         * @param objectId 对象主键
         * @param metricCode 模型里的指标编码（原样，写回度量）
         * @param code 统一为大写的目标编码（子类按它分派）
         */
        public Target(String objectId, String metricCode, String code) {
            this.objectId = objectId;
            this.metricCode = metricCode;
            this.code = code;
        }

        public String getObjectId() {
            return objectId;
        }

        public String getMetricCode() {
            return metricCode;
        }

        public String getCode() {
            return code;
        }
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

        /** 是否关基机构；没查询或机构主档里没有时为 null（按非关基处理）。 */
        public Boolean getCiUnit() {
            return ciUnit;
        }
    }
}
