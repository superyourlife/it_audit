package com.szkingdom.audit.util;


import org.apache.hc.core5.util.Args;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;

public class NewDateUtils {

    public static String formatDate(Date date, String pattern) {
        Args.notNull(date, "Date");
        Args.notNull(pattern, "Pattern");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);

        //设置时区
        Instant instant = date.toInstant();
        ZonedDateTime zonedDateTime = instant.atZone(ZoneId.systemDefault()); // 使用系统默认时区
        return formatter.format(zonedDateTime);
    }
}
