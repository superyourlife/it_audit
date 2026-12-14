package com.szkingdom.module.dataReport.util;

import com.szkingdom.koca.core.exception.BizException;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Map;
import java.util.regex.Pattern;
/**
 * 按填报字段的校验类型匹配格式，并对部分日期和时间格式检查日历有效性及区间顺序。
 */
public final class RegexValidateUtils {

    public static final DateTimeFormatter DATE_TIME =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * 监管端报送结果导出时间校验类型，格式 yyyy-MM-dd HH:mm:ss。
     */
    public static final String TYPE_DATE_TIME =
            "DATE_TIME";

    /**
     * yyyy-MM-dd 格式日期校验类型。
     */
    public static final String TYPE_DATE_YYYY_MM_DD = "DATE_YYYY_MM_DD";

    /**
     * yyyy-MM-dd-yyyy-MM-dd 格式日期范围校验类型。
     */
    public static final String TYPE_DATE_RANGE_YYYY_MM_DD = "DATE_RANGE_YYYY_MM_DD";

    /**
     * yyyy-MM—yyyy-MM 格式年月范围校验类型。
     */
    public static final String TYPE_DATE_RANGE_YYYY_MM = "DATE_RANGE_YYYY_MM";

    /**
     * yyyy-MM-dd-yyyy-MM-dd 格式日期范围或“未计划”校验类型。
     */
    public static final String TYPE_DATE_RANGE_OR_UNPLANNED = "DATE_RANGE_OR_UNPLANNED";

    /**
     * yyyy-MM 格式日期校验类型。
     */
    public static final String TYPE_DATE_YYYY_MM = "DATE_YYYY_MM";

    /**
     * 大于 0 的数字校验类型，支持整数和小数，例如：1、0.1、12.34。
     */
    public static final String TYPE_NUMBER_GT_ZERO = "NUMBER_GT_ZERO";

    /**
     * 正整数校验类型，不包含 0，例如：1、2、100。
     */
    public static final String TYPE_POSITIVE_INTEGER = "POSITIVE_INTEGER";

    /**
     * 非负整数校验类型，包含 0，例如：0、1、100。
     */
    public static final String TYPE_NON_NEGATIVE_INTEGER = "NON_NEGATIVE_INTEGER";

    /**
     * 整数校验类型，支持正整数、负整数和 0，例如：-1、0、100。
     */
    public static final String TYPE_INTEGER = "INTEGER";

    /**
     * 小数校验类型，支持正小数和负小数，例如：1.23、-0.5。
     */
    public static final String TYPE_DECIMAL = "DECIMAL";

    /**
     * 百分比数校验类型，范围为 0% 到 100%，最多保留两位小数，例如：0%、12.34%、100.00%。
     */
    public static final String TYPE_PERCENTAGE_TWO_DECIMAL_PLACES = "PERCENTAGE_TWO_DECIMAL_PLACES";

    /**
     * 两位小数的数字校验类型，支持正数、负数和零，最多保留两位小数，例如：1、-0.5、0.00。
     */
    public static final String TYPE_NUMBER_TWO_DECIMAL_PLACES = "NUMBER_TWO_DECIMAL_PLACES";

    /**
     * 非负数字校验类型，最多保留两位小数，例如：0、1.2、12.34。
     */
    public static final String TYPE_NON_NEGATIVE_NUMBER_TWO_DECIMAL_PLACES =
            "NON_NEGATIVE_NUMBER_TWO_DECIMAL_PLACES";

    /**
     * 非负两位小数校验类型，必须恰好保留两位小数，例如：0.00、1.20、12.34。
     */
    public static final String TYPE_NON_NEGATIVE_NUMBER_EXACT_TWO_DECIMAL_PLACES =
            "NON_NEGATIVE_NUMBER_EXACT_TWO_DECIMAL_PLACES";

    /**
     * 两位小数校验类型，支持正数、负数和零，必须恰好保留两位小数，例如：1.20、-0.50、0.00。
     */
    public static final String TYPE_NUMBER_EXACT_TWO_DECIMAL_PLACES = "NUMBER_EXACT_TWO_DECIMAL_PLACES";

    /**
     * 中国大陆手机号校验类型。
     */
    public static final String TYPE_MOBILE_CN = "MOBILE_CN";

    /**
     * 电话号码校验类型，支持中国大陆手机号和常见座机号码。
     */
    public static final String TYPE_PHONE = "PHONE";

    /**
     * 邮箱地址校验类型。
     */
    public static final String TYPE_EMAIL = "EMAIL";

    /**
     * 中国大陆 18 位身份证号校验类型，仅校验基本格式。
     */
    public static final String TYPE_ID_CARD_CN = "ID_CARD_CN";

    /**
     * 统一社会信用代码校验类型。
     */
    public static final String TYPE_USCC = "USCC";

    /**
     * yyyy-MM-dd 格式日期正则。
     * 年份为 4 位数字，月份范围 01-12，日期范围 01-31。
     * 注意：该正则只校验格式和基础范围，不校验真实日期，例如 2026-02-31 可能通过。
     */
    public static final String REGEX_DATE_YYYY_MM_DD =
            "^\\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[12]\\d|3[01])$";

    /**
     * yyyy-MM-dd-yyyy-MM-dd 格式日期范围正则。
     * 两个日期之间使用连字符连接。
     */
    public static final String REGEX_DATE_RANGE_YYYY_MM_DD =
            "^\\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[12]\\d|3[01])-"
                    + "\\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[12]\\d|3[01])$";

    /**
     * yyyy-MM—yyyy-MM 格式年月范围正则，年月之间使用中文破折号连接。
     */
    public static final String REGEX_DATE_RANGE_YYYY_MM =
            "^\\d{4}-(0[1-9]|1[0-2])\u2014\\d{4}-(0[1-9]|1[0-2])$";

    /**
     * yyyy-MM-dd-yyyy-MM-dd 格式日期范围或“未计划”正则。
     */
    public static final String REGEX_DATE_RANGE_OR_UNPLANNED =
            "^(未计划|\\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[12]\\d|3[01])-"
                    + "\\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[12]\\d|3[01]))$";
    /**
     * yyyy-MM 格式日期
     */
    private static final String REGEX_DATE_YYYY_MM = "^\\d{4}-(0[1-9]|1[0-2])$";

    /**
     * 大于 0 的数字正则。
     * 支持正整数和正小数，例如：1、10、0.1、12.34。
     * 不允许 0、0.0、负数、空字符串。
     */
    public static final String REGEX_NUMBER_GT_ZERO =
            "^(?!0+(\\.0+)?$)(0|[1-9]\\d*)(\\.\\d+)?$";

    /**
     * 正整数正则。
     * 必须大于 0，不允许小数、负数和 0。
     */
    public static final String REGEX_POSITIVE_INTEGER =
            "^[1-9]\\d*$";

    /**
     * 非负整数正则。
     * 支持 0 和正整数，不允许负数和小数。
     */
    public static final String REGEX_NON_NEGATIVE_INTEGER =
            "^(0|[1-9]\\d*)$";

    /**
     * 整数正则。
     * 支持正整数、负整数和 0，不允许小数。
     */
    public static final String REGEX_INTEGER =
            "^-?(0|[1-9]\\d*)$";

    /**
     * 小数正则。
     * 支持正小数和负小数，必须包含小数点。
     */
    public static final String REGEX_DECIMAL =
            "^-?(0|[1-9]\\d*)\\.\\d+$";

    /**
     * 百分比数正则。
     * 范围为 0% 到 100%，最多保留两位小数，必须以 % 结尾。
     */
    public static final String REGEX_PERCENTAGE_TWO_DECIMAL_PLACES =
            "^(100(\\.0{1,2})?|(0|[1-9]\\d?)(\\.\\d{1,2})?)%$";

    /**
     * 两位小数的数字正则。
     * 支持正数、负数和零，最多保留两位小数。
     */
    public static final String REGEX_NUMBER_TWO_DECIMAL_PLACES =
            "^-?(0|[1-9]\\d*)(\\.\\d{1,2})?$";

    /**
     * 非负数字正则。
     * 支持零和正数，最多保留两位小数，不允许负号和整数部分前导零。
     */
    public static final String REGEX_NON_NEGATIVE_NUMBER_TWO_DECIMAL_PLACES =
            "^(0|[1-9]\\d*)(\\.\\d{1,2})?$";

    /**
     * 非负两位小数正则。
     * 必须包含小数点且恰好保留两位小数，不允许负号和整数部分前导零。
     */
    public static final String REGEX_NON_NEGATIVE_NUMBER_EXACT_TWO_DECIMAL_PLACES =
            "^(0|[1-9]\\d*)\\.\\d{2}$";

    /**
     * 两位小数正则。
     * 支持正数、负数和零，必须包含小数点且恰好保留两位小数，不允许整数部分前导零。
     */
    public static final String REGEX_NUMBER_EXACT_TWO_DECIMAL_PLACES =
            "^-?(0|[1-9]\\d*)\\.\\d{2}$";

    /**
     * 中国大陆手机号正则。
     * 以 1 开头，第二位为 3-9，总长度 11 位。
     */
    public static final String REGEX_MOBILE_CN =
            "^1[3-9]\\d{9}$";

    /**
     * 电话号码正则。
     * 支持 11 位手机号、区号-号码、区号号码，可带分机号。
     */
    public static final String REGEX_PHONE =
            "^(1[3-9]\\d{9}|0\\d{2,3}-?\\d{7,8}(-\\d{1,6})?)$";

    /**
     * 邮箱地址正则。
     * 用于常见邮箱格式校验，不覆盖所有 RFC 邮箱规则。
     */
    public static final String REGEX_EMAIL =
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";

    /**
     * 中国大陆 18 位身份证号正则。
     * 校验地址码、出生年月日基础格式、顺序码和末位校验字符格式。
     * 注意：不校验行政区划真实性、真实日期和校验位算法。
     */
    public static final String REGEX_ID_CARD_CN =
            "^[1-9]\\d{5}(18|19|20)\\d{2}"
                    + "(0[1-9]|1[0-2])"
                    + "(0[1-9]|[12]\\d|3[01])"
                    + "\\d{3}[0-9Xx]$";

    /**
     * 18 位统一社会信用代码正则。
     * 使用统一社会信用代码规定的数字和大写英文字母字符集。
     */
    public static final String REGEX_USCC =
            "^[0-9A-HJ-NPQRTUWXY]{18}$";

    /**
     * 监管端报送结果导出时间正则，格式 yyyy-MM-dd HH:mm:ss。
     */
    public static final String REGEX_REGULATOR_REPORT_LIST_EXPORT_TIME_FORMAT =
            "^\\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[12]\\d|3[01]) "
                    + "([01]\\d|2[0-3]):[0-5]\\d:[0-5]\\d$";

    private static final Map<String, Pattern> PATTERN_MAP = Map.ofEntries(
            Map.entry(TYPE_DATE_TIME,
                    Pattern.compile(REGEX_REGULATOR_REPORT_LIST_EXPORT_TIME_FORMAT)),
            Map.entry(TYPE_DATE_YYYY_MM_DD, Pattern.compile(REGEX_DATE_YYYY_MM_DD)),
            Map.entry(TYPE_DATE_RANGE_YYYY_MM_DD, Pattern.compile(REGEX_DATE_RANGE_YYYY_MM_DD)),
            Map.entry(TYPE_DATE_RANGE_YYYY_MM, Pattern.compile(REGEX_DATE_RANGE_YYYY_MM)),
            Map.entry(TYPE_DATE_RANGE_OR_UNPLANNED, Pattern.compile(REGEX_DATE_RANGE_OR_UNPLANNED)),
            Map.entry(TYPE_NUMBER_GT_ZERO, Pattern.compile(REGEX_NUMBER_GT_ZERO)),
            Map.entry(TYPE_POSITIVE_INTEGER, Pattern.compile(REGEX_POSITIVE_INTEGER)),
            Map.entry(TYPE_NON_NEGATIVE_INTEGER, Pattern.compile(REGEX_NON_NEGATIVE_INTEGER)),
            Map.entry(TYPE_INTEGER, Pattern.compile(REGEX_INTEGER)),
            Map.entry(TYPE_DECIMAL, Pattern.compile(REGEX_DECIMAL)),
            Map.entry(TYPE_PERCENTAGE_TWO_DECIMAL_PLACES,
                    Pattern.compile(REGEX_PERCENTAGE_TWO_DECIMAL_PLACES)),
            Map.entry(TYPE_NUMBER_TWO_DECIMAL_PLACES,
                    Pattern.compile(REGEX_NUMBER_TWO_DECIMAL_PLACES)),
            Map.entry(TYPE_NON_NEGATIVE_NUMBER_TWO_DECIMAL_PLACES,
                    Pattern.compile(REGEX_NON_NEGATIVE_NUMBER_TWO_DECIMAL_PLACES)),
            Map.entry(TYPE_NON_NEGATIVE_NUMBER_EXACT_TWO_DECIMAL_PLACES,
                    Pattern.compile(REGEX_NON_NEGATIVE_NUMBER_EXACT_TWO_DECIMAL_PLACES)),
            Map.entry(TYPE_NUMBER_EXACT_TWO_DECIMAL_PLACES,
                    Pattern.compile(REGEX_NUMBER_EXACT_TWO_DECIMAL_PLACES)),
            Map.entry(TYPE_MOBILE_CN, Pattern.compile(REGEX_MOBILE_CN)),
            Map.entry(TYPE_PHONE, Pattern.compile(REGEX_PHONE)),
            Map.entry(TYPE_EMAIL, Pattern.compile(REGEX_EMAIL)),
            Map.entry(TYPE_ID_CARD_CN, Pattern.compile(REGEX_ID_CARD_CN)),
            Map.entry(TYPE_USCC, Pattern.compile(REGEX_USCC)),
            Map.entry(TYPE_DATE_YYYY_MM, Pattern.compile(REGEX_DATE_YYYY_MM))
    );

    /**
     * 按指定类型校验字符串格式，并对时间戳、日期区间和年月区间执行额外校验。
     *
     * @param value 待校验字符串
     * @param type 校验类型，可使用本类中以 {@code TYPE_} 开头的常量
     * @return 校验通过时返回 {@code true}，任一参数为空白或校验失败时返回 {@code false}
     * @throws BizException 两个参数均非空白且校验类型不受支持时抛出
     */
    public static boolean validate(String value, String type) {
        if (StringUtils.isBlank(value) || StringUtils.isBlank(type)) {
            return false;
        }

        Pattern pattern = PATTERN_MAP.get(type);
        if (pattern == null) {
            throw new BizException("200001", "Unsupported regex validate type: " + type);
        }

        if (!pattern.matcher(value).matches()) {
            return false;
        }

        if (TYPE_DATE_TIME.equals(type)) {
            return validateRegulatorReportListExportTime(value);
        }

        if (TYPE_DATE_RANGE_YYYY_MM_DD.equals(type)) {
            return validateDateRange(value);
        }

        if (TYPE_DATE_RANGE_YYYY_MM.equals(type)) {
            return validateYearMonthRange(value);
        }

        if (TYPE_DATE_RANGE_OR_UNPLANNED.equals(type)) {
            return "未计划".equals(value) || validateDateRange(value);
        }

        return true;
    }

    /**
     * 检查已匹配格式的监管端导出时间能否解析为有效的日期时间。
     *
     * @param value 格式为 {@code yyyy-MM-dd HH:mm:ss} 的时间字符串
     * @return 日期和时间可解析时返回 {@code true}
     */
    private static boolean validateRegulatorReportListExportTime(String value) {
        try {
            LocalDateTime.parse(value.replace(' ', 'T'));
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    /**
     * 检查日期区间的起止日期均有效，且起始日期不晚于结束日期。
     *
     * @param value 格式为 {@code yyyy-MM-dd-yyyy-MM-dd} 的日期区间
     * @return 两个日期均可解析且顺序正确时返回 {@code true}
     */
    private static boolean validateDateRange(String value) {
        try {
            LocalDate startDate = LocalDate.parse(value.substring(0, 10));
            LocalDate endDate = LocalDate.parse(value.substring(11));
            return !startDate.isAfter(endDate);
        } catch (DateTimeParseException | IndexOutOfBoundsException e) {
            return false;
        }
    }

    /**
     * 检查年月区间的起止月份均有效，且起始月份不晚于结束月份。
     *
     * @param value 格式为 {@code yyyy-MM—yyyy-MM} 的年月区间
     * @return 两个月份均可解析且顺序正确时返回 {@code true}
     */
    private static boolean validateYearMonthRange(String value) {
        try {
            YearMonth startMonth = YearMonth.parse(value.substring(0, 7));
            YearMonth endMonth = YearMonth.parse(value.substring(8));
            return !startMonth.isAfter(endMonth);
        } catch (DateTimeParseException | IndexOutOfBoundsException e) {
            return false;
        }
    }

    /**
     * 判断是否支持该校验类型。
     *
     * @param type 校验类型
     * @return true 表示支持，false 表示不支持
     */
    public static boolean supports(String type) {
        return type != null && PATTERN_MAP.containsKey(type);
    }
}
