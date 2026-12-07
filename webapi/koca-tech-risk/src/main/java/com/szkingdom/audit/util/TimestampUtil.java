package com.szkingdom.audit.util;

import java.sql.Timestamp;
import java.time.LocalDateTime;

public class TimestampUtil {
    public static Timestamp subtractValidPeriod(Timestamp timestamp, Integer expTime, String unit) {
        if (expTime == null || unit == null || timestamp == null) {
            return timestamp; // 无效输入直接返回原时间
        }

        LocalDateTime ldt = timestamp.toLocalDateTime();

        switch (unit) {
            case "年":
                ldt = ldt.minusYears(expTime);
                break;
            case "月":
                ldt = ldt.minusMonths(expTime);
                break;
            case "日":
                ldt = ldt.minusDays(expTime);
                break;
            default:
                // 非法单位，默认返回原时间
                break;
        }

        return Timestamp.valueOf(ldt);
    }

}
