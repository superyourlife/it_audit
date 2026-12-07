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
}
