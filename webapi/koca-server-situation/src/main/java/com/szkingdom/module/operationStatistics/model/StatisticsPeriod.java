package com.szkingdom.module.operationStatistics.model;

import com.szkingdom.koca.core.exception.BizException;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/** 统一使用左闭右开的整月区间，避免月末精度遗漏。 */
public record StatisticsPeriod(LocalDateTime start, LocalDateTime endExclusive,
                               String startDate, String endDateExclusive) {
    public static StatisticsPeriod of(String startTime, String endTime) {
        try {
            if (startTime == null || endTime == null
                || !startTime.matches("[0-9]{4}-(0[1-9]|1[0-2])")
                || !endTime.matches("[0-9]{4}-(0[1-9]|1[0-2])")) {
                throw new IllegalArgumentException();
            }
            YearMonth first = YearMonth.parse(startTime);
            YearMonth last = YearMonth.parse(endTime);
            if (first.getYear() < 1 || first.isAfter(last) || last.getYear() >= 9999) {
                throw new IllegalArgumentException();
            }
            var start = first.atDay(1);
            var end = last.plusMonths(1).atDay(1);
            return new StatisticsPeriod(start.atStartOfDay(), end.atStartOfDay(),
                start.format(DateTimeFormatter.BASIC_ISO_DATE), end.format(DateTimeFormatter.BASIC_ISO_DATE));
        } catch (DateTimeParseException | IllegalArgumentException ex) {
            throw new BizException("200001", "startTime和endTime须为yyyy-MM，且开始月份不能晚于结束月份");
        }
    }
}
