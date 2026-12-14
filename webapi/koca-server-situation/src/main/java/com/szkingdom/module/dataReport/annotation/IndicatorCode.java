package com.szkingdom.module.dataReport.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface IndicatorCode {

    /**
     * TSGZ_INDICATOR.INDICATOR_CODE
     */
    String value();

    /** 选择“其他”时，使用同名 Value 字段作为自定义值。 */
    boolean customValueWhenOther() default false;

    /** 自定义值字段名，默认使用指标字段名加 Value。 */
    String customValueField() default "";

    /** 人数或金额为零时，使用指标字段名加 Remark 的字段作为备注。 */
    boolean remarkWhenZero() default false;
}
