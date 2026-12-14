package com.szkingdom.module.dataReport.util;

import com.szkingdom.module.dataReport.annotation.IndicatorCode;
import org.apache.commons.lang3.StringUtils;

/**
 * 根据指标注解确定备注字段，以及在选中“其他”或填报零值时应读取的备注内容。
 */
public final class IndicatorRemark {

    /** 此工具类仅提供静态方法。 */
    private IndicatorRemark() {
    }

    /**
     * 解析备注字段名，优先采用“其他”选项对应的自定义字段配置。
     *
     * @param indicatorFieldName 指标字段名
     * @param indicator 指标字段上的注解
     * @return “其他”自定义字段名（默认后缀为 {@code Value}）、零值备注字段名（后缀为 {@code Remark}），
     *         或在两项规则均未启用时返回 {@code null}
     */
    public static String fieldName(String indicatorFieldName, IndicatorCode indicator) {
        if (indicator.customValueWhenOther()) {
            return StringUtils.defaultIfBlank(indicator.customValueField(), indicatorFieldName + "Value");
        }
        return indicator.remarkWhenZero() ? indicatorFieldName + "Remark" : null;
    }

    /**
     * 按指标注解判断是否保留备注。“其他”规则优先，零值规则匹配字符串 {@code "0"} 或 {@code "0.00"}。
     *
     * @param indicator 指标字段上的注解
     * @param selection 指标填报值
     * @param remark 待保留的备注或自定义值
     * @return 规则适用且备注非空白时返回原备注，否则返回 {@code null}
     */
    public static String resolve(IndicatorCode indicator, Object selection, String remark) {
        if (indicator.customValueWhenOther()) {
            return whenOther(selection, remark);
        }
        if (indicator.remarkWhenZero() && ("0".equals(selection) || "0.00".equals(selection))) {
            return StringUtils.defaultIfBlank(remark, null);
        }
        return null;
    }

    /**
     * 在字典选项包含“其他”或“其它”时保留自定义值。
     *
     * @param selection 字典单选或多选值
     * @param value “其他”对应的自定义值
     * @return 选中“其他”或“其它”且自定义值非空白时返回原值，否则返回 {@code null}
     */
    public static String whenOther(Object selection, String value) {
        return DictionarySelection.hasOther(selection) ? StringUtils.defaultIfBlank(value, null) : null;
    }
}
