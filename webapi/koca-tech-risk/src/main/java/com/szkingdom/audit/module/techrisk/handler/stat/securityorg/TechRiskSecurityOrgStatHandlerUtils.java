package com.szkingdom.audit.module.techrisk.handler.stat.securityorg;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMeasure;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMetricLoadContext;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObject;
import org.springframework.util.Assert;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** 证券机构统计处理器共享的校验、筛选和度量构造方法。 */
public final class TechRiskSecurityOrgStatHandlerUtils {

    /** 完整日期。 */
    private static final Pattern DATE = Pattern.compile("\\d{4}-\\d{2}-\\d{2}");
    /** 年月。 */
    private static final Pattern YEAR_MONTH = Pattern.compile("\\d{4}-\\d{2}");
    /** 时间段分隔符：全角破折号、波浪线、“至”“到”及两个以上短横线。 */
    private static final Pattern PERIOD_SEPARATOR = Pattern.compile("\\s*(?:[—–~～至到]+|-{2,})\\s*");
    /**
     * 单个短横线连接的时间段，如2010402的“2026-03-14-2026-03-25”或“2025-01-2025-05”。
     * 短横线同时是日期内部分隔符，只能按“两端都是完整日期或年月”整体匹配后再拆分。
     */
    private static final Pattern HYPHEN_PERIOD = Pattern.compile(
        "(\\d{4}[-/.]\\d{1,2}(?:[-/.]\\d{1,2})?)\\s*-\\s*(\\d{4}[-/.]\\d{1,2}(?:[-/.]\\d{1,2})?)");

    /** 工具类不允许实例化。 */
    private TechRiskSecurityOrgStatHandlerUtils() {
    }

    /** 校验统计处理器批量取值的基础上下文。 */
    public static void validateContext(TechRiskStatMetricLoadContext context) {
        Assert.notNull(context, "统计指标采集上下文不能为空");
        Assert.notNull(context.getObjects(), "统计对象不能为空");
        Assert.notNull(context.getMetrics(), "统计指标不能为空");
    }

    /** 校验统计处理器上下文，并要求时间范围存在。 */
    public static void validateContextWithTimeRange(TechRiskStatMetricLoadContext context,
        String message) {
        validateContext(context);
        Assert.notNull(context.getTimeRange(), message);
    }

    /** 保留具有证券机构编码的有效对象。 */
    public static List<TechRiskObject> validObjects(List<TechRiskObject> objects) {
        if (objects == null) {
            return Collections.emptyList();
        }
        return objects.stream().filter(Objects::nonNull)
            .filter(object -> resolveOrgCode(object) != null).collect(Collectors.toList());
    }

    /** 保留具有有效编码的统计指标。 */
    public static List<TechRiskMetric> validMetrics(List<TechRiskMetric> metrics) {
        if (metrics == null) {
            return Collections.emptyList();
        }
        return metrics.stream().filter(Objects::nonNull)
            .filter(metric -> hasText(metric.getMetricCode())).collect(Collectors.toList());
    }

    /** 优先使用来源编号解析证券机构编码，缺失时回退对象编码。 */
    public static String resolveOrgCode(TechRiskObject object) {
        if (object == null) {
            return null;
        }
        return hasText(object.getSourceId()) ? object.getSourceId().trim()
            : trimToNull(object.getObjectCode());
    }

    /** 构造成功的数值度量。 */
    public static TechRiskStatMeasure number(String objectId, String metricCode, String rawValue,
        BigDecimal numericValue) {
        TechRiskStatMeasure measure = base(objectId, metricCode, rawValue);
        measure.setNumericValue(numericValue);
        measure.setResultStatus("SUCCESS");
        return measure;
    }

    /** 构造成功的匹配度量。 */
    public static TechRiskStatMeasure match(String objectId, String metricCode, boolean matched,
        String rawValue) {
        TechRiskStatMeasure measure = base(objectId, metricCode, rawValue);
        measure.setMatchedFlag(matched);
        measure.setResultStatus("SUCCESS");
        return measure;
    }

    /** 构造可同时支持数平均和大基数平均的机构度量。 */
    public static TechRiskStatMeasure average(String objectId, String metricCode, String rawValue,
        BigDecimal total, BigDecimal count) {
        TechRiskStatMeasure measure = base(objectId, metricCode, rawValue);
        measure.setNumeratorValue(total);
        measure.setDenominatorValue(count);
        if (count != null && count.compareTo(BigDecimal.ZERO) != 0) {
            measure.setNumericValue(total.divide(count, 8, RoundingMode.HALF_UP));
        }
        measure.setResultStatus("SUCCESS");
        return measure;
    }

    /** 构造失败度量。 */
    public static TechRiskStatMeasure failed(String objectId, String metricCode, String status,
        String message) {
        TechRiskStatMeasure measure = base(objectId, metricCode, null);
        measure.setResultStatus(status);
        measure.setErrorMessage(message);
        return measure;
    }

    /** 构造单机构、单指标的基础度量。 */
    public static TechRiskStatMeasure base(String objectId, String metricCode, String rawValue) {
        TechRiskStatMeasure measure = new TechRiskStatMeasure();
        measure.setObjectId(objectId);
        measure.setMetricCode(metricCode);
        measure.setRawValue(rawValue);
        return measure;
    }

    /** 保留指定底层指标编码的非空明细。 */
    public static List<TechRiskSecurityOrgDao.IndicatorValueRow> nonBlank(
        List<TechRiskSecurityOrgDao.IndicatorValueRow> rows, String sourceCode) {
        if (rows == null) {
            return Collections.emptyList();
        }
        return rows.stream().filter(Objects::nonNull)
            .filter(row -> matchesSourceCode(row.getMetricCode(), sourceCode))
            .filter(row -> hasText(row.getIndicatorValue())).collect(Collectors.toList());
    }

    /**
     * 判断明细编码是否属于源指标，支持通配后缀和两位数字明细后缀。
     *
     * @param actualCode 查询结果中的指标编码
     * @param sourceCode 处理器声明的源指标编码
     * @return true表示属于该源指标
     */
    public static boolean matchesSourceCode(String actualCode, String sourceCode) {
        if (!hasText(actualCode) || !hasText(sourceCode)) {
            return false;
        }
        String actual = actualCode.trim();
        String source = sourceCode.trim();
        if (source.endsWith("%")) {
            return actual.startsWith(source.substring(0, source.length() - 1));
        }
        source = baseIndicatorCode(source);
        return actual.equals(source) || (actual.startsWith(source)
            && actual.length() == source.length() + 2
            && actual.substring(source.length()).chars().allMatch(Character::isDigit));
    }

    /** 提取统计目标编码开头的数字部分作为底层指标编码。 */
    public static String baseIndicatorCode(String metricCode) {
        String value = trimToNull(metricCode);
        if (value == null) {
            return null;
        }
        int end = 0;
        while (end < value.length() && Character.isDigit(value.charAt(end))) {
            end++;
        }
        return end == 0 ? value : value.substring(0, end);
    }

    /**
     * 判断填报的日期是否位于阈值当天或之后。
     *
     * <p>新版指标中评估、测试等时间多为{@code YYYY-MM}，此时按月比较：阈值所在月份视为满足，
     * 避免“2025-11”与“2025-11-03”按字符串比较时被误判为早于阈值。“无”“未开展”等非日期文本、
     * 次数等数值一律视为不满足，不再按字符串大小比较。时间段（如{@code YYYY-MM-DD—YYYY-MM-DD}）
     * 沿用原口径按开始时间判断。</p>
     *
     * @param value 填报值
     * @param threshold 阈值日期，格式为{@code yyyy-MM-dd}
     * @return true表示填报时间不早于阈值
     */
    public static boolean onOrAfter(String value, String threshold) {
        LocalDate thresholdDate = parseDate(threshold);
        String text = periodStart(value);
        if (thresholdDate == null || text == null) {
            return false;
        }
        YearMonth month = parseYearMonth(text);
        if (month != null) {
            return !month.isBefore(YearMonth.from(thresholdDate));
        }
        LocalDate date = parseDate(text);
        return date != null && !date.isBefore(thresholdDate);
    }

    /**
     * 解析填报的日期，兼容{@code yyyy-MM-dd}、{@code yyyy/MM/dd}及带时间的写法。
     *
     * @param value 填报值
     * @return 合法日期；空值、“无”等非日期文本返回null
     */
    public static LocalDate parseDate(String value) {
        String text = normalizeDate(value);
        if (text == null || !DATE.matcher(text).matches()) {
            return null;
        }
        try {
            return LocalDate.parse(text);
        } catch (DateTimeParseException exception) {
            return null;
        }
    }

    /**
     * 解析年月，兼容{@code yyyy-MM}与{@code yyyy/MM}。
     *
     * @param value 填报值
     * @return 合法年月；完整日期或非日期文本返回null
     */
    public static YearMonth parseYearMonth(String value) {
        String text = normalizeDate(value);
        if (text == null || !YEAR_MONTH.matcher(text).matches()) {
            return null;
        }
        try {
            return YearMonth.parse(text);
        } catch (DateTimeParseException exception) {
            return null;
        }
    }

    /**
     * 取时间段的开始部分；非时间段原样返回。
     *
     * @param value 填报值，如“2025-06-01—2025-06-15”“2025-06-01至2025-06-15”“2026-03-14-2026-03-25”
     * @return 开始时间文本；空值返回null
     */
    public static String periodStart(String value) {
        String[] parts = splitPeriod(value);
        return parts == null ? null : parts[0];
    }

    /**
     * 取时间段的结束部分；非时间段返回原值（即开始和结束相同）。
     *
     * @param value 填报值，如2010503的“2025-01—2025-05”
     * @return 结束时间文本；空值返回null
     */
    public static String periodEnd(String value) {
        String[] parts = splitPeriod(value);
        return parts == null ? null : parts[1];
    }

    /**
     * 统一的时间段解析：依次识别破折号、波浪线、“至/到”、多个短横线，以及单个短横线连接的两个日期。
     *
     * @param value 填报值
     * @return 长度为2的[开始, 结束]；非时间段两项相同；空值返回null
     */
    static String[] splitPeriod(String value) {
        String text = trimToNull(value);
        if (text == null) {
            return null;
        }
        String[] parts = PERIOD_SEPARATOR.split(text, 2);
        if (parts.length == 2) {
            String start = trimToNull(parts[0]);
            String end = trimToNull(parts[1]);
            return new String[] {start, end == null ? start : end};
        }
        java.util.regex.Matcher matcher = HYPHEN_PERIOD.matcher(text);
        if (matcher.matches()) {
            return new String[] {matcher.group(1), matcher.group(2)};
        }
        return new String[] {text, text};
    }

    private static String normalizeDate(String value) {
        String text = trimToNull(value);
        if (text == null) {
            return null;
        }
        // 带时间的值只取日期部分，斜杠、点号统一为短横线。
        if (text.length() > 10 && (text.charAt(10) == ' ' || text.charAt(10) == 'T')) {
            text = text.substring(0, 10);
        }
        return text.replace('/', '-').replace('.', '-');
    }

    /** 解析一年期阈值；最新报送没有开始时间时按当前日期回溯一年。 */
    public static String oneYearAgoDate(TechRiskStatMetricLoadContext context) {
        String startTime = context.getTimeRange().getStartTime();
        return hasText(startTime) ? startTime.trim().substring(0, 10)
            : LocalDate.now().minusYears(1).toString();
    }

    /** 生成同一机构明细的稳定去重键。 */
    public static String rowIdentity(TechRiskSecurityOrgDao.IndicatorValueRow row) {
        return String.valueOf(row.getParentId()) + "\u0000" + row.getIndicatorValue().trim();
    }

    /** 判断文本是否包含非空白字符。 */
    public static boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    /** 去除文本首尾空白，并将空文本转换为null。 */
    public static String trimToNull(String value) {
        return hasText(value) ? value.trim() : null;
    }
}
