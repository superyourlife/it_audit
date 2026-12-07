package com.szkingdom.audit.util.rectificationParse;

import com.alibaba.cloud.commons.lang.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.apache.poi.ss.usermodel.DateUtil;

import java.sql.Timestamp;
import java.util.Date;

/**
 * @author cuan
 * @create 2026/3/12 10:41
 * @Description TODO
 */
public class ExcelValueConvertor {
    private static final String[] dateFormats = {"yyyy-MM-dd HH:mm:ss.S", "yyyy-MM-dd HH:mm:ss"};
    public static <T> T convert(Object excelValue, Class<T> targetType) {
        // 处理空值
        if (excelValue == null || StringUtils.isBlank(excelValue.toString().trim())) {
            return null;
        }

        // 按目标类型分支转换
        if (targetType == String.class) {
            return targetType.cast(excelValue);
        } else if (targetType == Integer.class || targetType == int.class) {
            return targetType.cast(convertToInt(excelValue));
        } else if (targetType == Long.class || targetType == long.class) {
            return targetType.cast(convertToLong(excelValue));
        } else if (targetType == Double.class || targetType == double.class) {
            return targetType.cast(convertToDouble(excelValue));
        } else if (targetType == Boolean.class || targetType == boolean.class) {
            return targetType.cast(convertToBoolean(excelValue));
        } else if (targetType == Timestamp.class) {
            return targetType.cast(convertToTimestamp(excelValue));
        } else if (targetType == Date.class) {
            return targetType.cast(convertToTimestamp(excelValue));
        } else {
            throw new IllegalArgumentException("不支持的目标类型：" + targetType.getName());
        }
    }

    private static Timestamp convertToTimestamp(Object value) {
        try {
            // if value的类型是Data 就转成成Timestamp if value的类型是String 也转换成Timestamp
            if (value instanceof Number) {
                double excelDateNumber = ((Number) value).doubleValue();
                Date date = DateUtil.getJavaDate(excelDateNumber);
                return new Timestamp(date.getTime());
            }
            if (value instanceof Date) {
                return new Timestamp(((Date) value).getTime());
            } else if (value instanceof String) {
                Date date = DateUtils.parseDate((String) value, dateFormats);
                if (date == null) {
                    return null;
                }
                return new Timestamp(date.getTime());
            }
            throw new IllegalArgumentException("无法转换为日期：" + value);
        }
        catch (Exception e) {
            throw new IllegalArgumentException("日期转化失败：" + value, e);
        }
    }

    private static Integer convertToInt(Object value) {
        try {
            if (value instanceof Number) {
                return ((Number) value).intValue();
            }
            String str = value.toString().trim();
            if (NumberUtils.isCreatable(str)) {
                return Double.valueOf(str).intValue();
            }
            throw new IllegalArgumentException("无法转换为整数：" + value);
        } catch (Exception e) {
            throw new IllegalArgumentException("转换整数失败：" + value, e);
        }
    }

    // 转长整数
    private static Long convertToLong(Object value) {
        try {
            if (value instanceof Number) {
                return ((Number) value).longValue();
            }
            String str = value.toString().trim();
            if (NumberUtils.isCreatable(str)) {
                return Double.valueOf(str).longValue();
            }
            throw new IllegalArgumentException("无法转换为长整数：" + value);
        } catch (Exception e) {
            throw new IllegalArgumentException("转换长整数失败：" + value, e);
        }
    }

    // 转小数
    private static Double convertToDouble(Object value) {
        try {
            if (value instanceof Number) {
                return ((Number) value).doubleValue();
            }
            String str = value.toString().trim();
            if (NumberUtils.isCreatable(str)) {
                return Double.valueOf(str);
            }
            throw new IllegalArgumentException("无法转换为小数：" + value);
        } catch (Exception e) {
            throw new IllegalArgumentException("转换小数失败：" + value, e);
        }
    }

    private static Boolean convertToBoolean(Object value) {
        if (value instanceof Boolean) {
            return ((Boolean) value).booleanValue();
        }
        throw new IllegalArgumentException("无法转换为布尔：" + value);
    }


}
