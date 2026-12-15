package com.szkingdom.module.sync.support;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 时间值的统一文本格式：{@code yyyy-MM-dd HH:mm:ss}，有毫秒/微秒时后面加小数部分（去掉末尾的 0）。
 * 同一格式的文本可以直接按字符串比较先后。
 */
public final class SyncTimes {

    private static final DateTimeFormatter SECONDS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private SyncTimes() {
    }

    public static String format(LocalDateTime time) {
        if (time == null) {
            return null;
        }
        String base = SECONDS.format(time);
        int nano = time.getNano();
        if (nano == 0) {
            return base;
        }
        String fraction = String.format("%09d", nano);
        int end = fraction.length();
        while (end > 0 && fraction.charAt(end - 1) == '0') {
            end--;
        }
        return base + "." + fraction.substring(0, end);
    }

    public static LocalDateTime parse(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        String s = text.trim();
        if (s.length() == 10) {
            return LocalDate.parse(s).atStartOfDay();
        }
        return LocalDateTime.parse(s.replace(' ', 'T'));
    }

    /** 比较两个时间文本，null 最小。 */
    public static int compare(String a, String b) {
        if (a == null || b == null) {
            return a == null ? (b == null ? 0 : -1) : 1;
        }
        return parse(a).compareTo(parse(b));
    }

    public static String max(String a, String b) {
        return compare(a, b) >= 0 ? a : b;
    }

    public static String minusSeconds(String time, long seconds) {
        if (time == null) {
            return null;
        }
        return format(parse(time).minusSeconds(seconds));
    }
}
