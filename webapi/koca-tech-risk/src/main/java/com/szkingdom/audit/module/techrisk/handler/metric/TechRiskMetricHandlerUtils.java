package com.szkingdom.audit.module.techrisk.handler.metric;

import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObject;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricLoadContext;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricValueVo;
import org.springframework.util.Assert;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/** 指标处理器共享的上下文校验、对象规范化和结果构造方法。 */
public final class TechRiskMetricHandlerUtils {

    private TechRiskMetricHandlerUtils() {
    }

    /**
     * 校验指标处理器批量取数所需的上下文。
     *
     * @param context 批量取数上下文
     */
    public static void validateContext(TechRiskMetricLoadContext context) {
        Assert.notNull(context, "指标采集上下文不能为空");
        Assert.notNull(context.getObjects(), "待采集对象不能为空");
        Assert.notNull(context.getMetrics(), "待采集指标不能为空");
    }

    /**
     * 校验指标处理器批量取数所需的上下文，并要求时间范围存在。
     *
     * @param context 批量取数上下文
     * @param timeRangeMessage 时间范围为空时的提示
     */
    public static void validateContextWithTimeRange(TechRiskMetricLoadContext context,
        String timeRangeMessage) {
        validateContext(context);
        Assert.notNull(context.getTimeRange(), timeRangeMessage);
    }

    /**
     * 校验文本参数，并统一使用指标处理器的参数异常类型。
     *
     * @param value 待校验文本
     * @param message 校验失败提示
     */
    public static void requireText(String value, String message) {
        Assert.hasText(value, message);
    }

    /**
     * 保留可以通过机构编码关联指标数据的对象。
     *
     * @param objects 待处理对象
     * @return 非空且具有机构编码的对象列表
     */
    public static List<TechRiskObject> validObjects(List<TechRiskObject> objects) {
        if (objects == null) {
            return Collections.emptyList();
        }
        return objects.stream().filter(Objects::nonNull)
            .filter(object -> resolveOrgCode(object) != null).collect(Collectors.toList());
    }

    /**
     * 保留具有有效指标编码的指标。
     *
     * @param metrics 待处理指标
     * @return 非空且编码有效的指标列表
     */
    public static List<TechRiskMetric> validMetrics(List<TechRiskMetric> metrics) {
        if (metrics == null) {
            return Collections.emptyList();
        }
        return metrics.stream().filter(Objects::nonNull)
            .filter(metric -> hasText(metric.getMetricCode())).collect(Collectors.toList());
    }

    /**
     * 解析对象对应的证券机构编码，优先使用同步来源编号。
     *
     * @param object 科技风险对象
     * @return 规范化后的机构编码，无法解析时返回null
     */
    public static String resolveOrgCode(TechRiskObject object) {
        if (object == null) {
            return null;
        }
        return hasText(object.getSourceId()) ? object.getSourceId().trim()
            : trimToNull(object.getObjectCode());
    }

    /**
     * 构造指标原始值对象，并统一填充对象、指标和数据类型。
     *
     * @param objectId 对象主键
     * @param metric 指标定义
     * @param rawValue 原始值
     * @return 指标原始值对象
     */
    public static TechRiskMetricValueVo value(String objectId, TechRiskMetric metric,
        String rawValue) {
        return value(objectId, metric, rawValue, null);
    }

    /**
     * 构造带取值说明的指标原始值对象。
     *
     * @param objectId 对象主键
     * @param metric 指标定义
     * @param rawValue 原始值
     * @param description 取值说明
     * @return 指标原始值对象
     */
    public static TechRiskMetricValueVo value(String objectId, TechRiskMetric metric,
        String rawValue, String description) {
        return value(objectId, metric, rawValue, description, null);
    }

    /** 构造带取值说明和原始明细的指标值对象。 */
    public static TechRiskMetricValueVo value(String objectId, TechRiskMetric metric,
        String rawValue, String description, List<String> rawValues) {
        TechRiskMetricValueVo value = new TechRiskMetricValueVo();
        value.setObjectId(objectId);
        value.setMetricCode(metric.getMetricCode());
        value.setDataType(metric.getDataType());
        value.setRawValue(rawValue);
        value.setValueDescription(description);
        value.setRawValues(rawValues);
        return value;
    }

    /** 判断文本是否包含非空白字符。 */
    public static boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    /** 去除首尾空白，并将空文本转换为null。 */
    public static String trimToNull(String value) {
        return hasText(value) ? value.trim() : null;
    }

    /** 去除首尾空白，空文本转换为空字符串。 */
    public static String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    /** 提取指标编码开头的连续数字，兼容业务后缀如1060407_GC。 */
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
}
