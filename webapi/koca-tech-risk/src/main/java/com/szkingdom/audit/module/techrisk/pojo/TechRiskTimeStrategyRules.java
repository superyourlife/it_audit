/*
 * <p>文件名称: TechRiskTimeStrategyRules.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import org.springframework.util.Assert;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

public final class TechRiskTimeStrategyRules {

    private TechRiskTimeStrategyRules() {
    }

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern(
        "uuuu-MM-dd HH:mm:ss").withResolverStyle(ResolverStyle.STRICT);

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern(
        "uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    public static void validate(String strategyType, String fixedMode, String startTime,
        String endTime, String timePoint, String handlerCode) {
        Assert.isTrue("FIXED".equals(strategyType) || "DYNAMIC".equals(strategyType),
            "时间策略类型只能是FIXED或DYNAMIC");
        if ("DYNAMIC".equals(strategyType)) {
            Assert.hasText(handlerCode, "Handler Bean Code不能为空");
            return;
        }
        Assert.isTrue("RANGE".equals(fixedMode) || "POINT".equals(fixedMode),
            "固定日期模式只能是RANGE或POINT");
        if ("RANGE".equals(fixedMode)) {
            validateRange(startTime, endTime);
            return;
        }
        validateTimePoint(timePoint);
    }

    private static void validateRange(String startTime, String endTime) {
        Assert.hasText(startTime, "开始时间不能为空");
        Assert.hasText(endTime, "结束时间不能为空");
        try {
            LocalDateTime start = LocalDateTime.parse(startTime, DATE_TIME_FORMATTER);
            LocalDateTime end = LocalDateTime.parse(endTime, DATE_TIME_FORMATTER);
            Assert.isTrue(end.isAfter(start), "结束时间必须晚于开始时间");
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException("时间范围格式必须为yyyy-MM-dd HH:mm:ss");
        }
    }

    private static void validateTimePoint(String timePoint) {
        Assert.hasText(timePoint, "固定时间点不能为空");
        try {
            if (timePoint.matches("\\d{4}")) {
                Year.parse(timePoint);
            } else if (timePoint.matches("\\d{4}-\\d{2}")) {
                YearMonth.parse(timePoint);
            } else if (timePoint.matches("\\d{4}-\\d{2}-\\d{2}")) {
                LocalDate.parse(timePoint, DATE_FORMATTER);
            } else {
                throw new DateTimeParseException("unsupported", timePoint, 0);
            }
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException("固定时间点格式必须为yyyy、yyyy-MM或yyyy-MM-dd");
        }
    }

}
