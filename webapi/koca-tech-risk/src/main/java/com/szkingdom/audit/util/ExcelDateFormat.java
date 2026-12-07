package com.szkingdom.audit.util;


import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.ANNOTATION_TYPE, ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ExcelDateFormat {
    String[] analysisFormat() default {};
    String[] defaultAnalysisFormat() default {"yyyy-MM-dd HH:mm:ss.S","yyyy-MM-dd HH:mm:ss"};
    String  exportFormat() default "";
}
