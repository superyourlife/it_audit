package com.szkingdom.module.warnNotice.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.Set;

/** 定时设置：在起止日期内，每隔 N 天/周/月/年的指定时刻下发一次。 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class WarnScheduleSetting {

    private static final Set<String> UNITS = Set.of("DAY", "WEEK", "MONTH", "YEAR");

    private String periodUnit;
    private Integer periodInterval;
    /** HH:mm */
    private String runTime;
    /** yyyy-MM-dd */
    private String startDate;
    private String endDate;

    public void validate() {
        if (periodUnit == null || !UNITS.contains(periodUnit) || periodInterval == null || periodInterval < 1 || periodInterval > 999
            || runTime == null || !runTime.matches("([01]\\d|2[0-3]):[0-5]\\d")) {
            throw NoticeForm.error("请选择定时周期、1 到 999 的整数间隔和下发时间");
        }
        try {
            if (LocalDate.parse(endDate).isBefore(LocalDate.parse(startDate))) throw NoticeForm.error("任务结束日期不能早于开始日期");
        } catch (java.time.DateTimeException | NullPointerException e) {
            throw NoticeForm.error("请选择有效的任务开始日期和结束日期");
        }
    }

    /**
     * 晚于 after 的第一个执行时间，超出结束日期返回 null。
     * 每次都从开始日期推算：每月 31 日的任务，2 月在 28 日执行后，3 月仍回到 31 日。
     */
    public LocalDateTime nextAfter(LocalDateTime after) {
        LocalDateTime first = LocalDate.parse(startDate).atTime(LocalTime.parse(runTime));
        LocalDateTime next = first;
        if (!first.isAfter(after)) {
            ChronoUnit unit = "WEEK".equals(periodUnit) ? ChronoUnit.WEEKS : "MONTH".equals(periodUnit) ? ChronoUnit.MONTHS
                : "YEAR".equals(periodUnit) ? ChronoUnit.YEARS : ChronoUnit.DAYS;
            long steps = unit.between(first, after) / periodInterval;
            do {
                next = first.plus(steps++ * periodInterval, unit);
            } while (!next.isAfter(after));
        }
        return next.toLocalDate().isAfter(LocalDate.parse(endDate)) ? null : next;
    }
}
