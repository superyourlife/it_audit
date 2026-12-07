/*
 * <p>文件名称: TechRiskSchedulePeriod.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.constant;

import org.springframework.util.Assert;

import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.util.Locale;

/**
 * 科技风险定时任务周期。
 *
 * <p>触发时间由 KOCA 任务调度（Quartz）决定，这里只负责把“周期 + 首次执行时间”换算为 Quartz Cron 表达式。
 * 首次执行时间作为锚点：时分秒取锚点的时分秒，周取锚点的星期，月/季/年取锚点的日期。</p>
 *
 * <p>锚点日期为 29、30、31 日时，月度及以上周期统一按“每月最后一天”（Cron 中的 {@code L}）执行，
 * 避免 Quartz 在没有该日期的月份直接跳过。</p>
 */
public enum TechRiskSchedulePeriod {
    DAILY,
    WEEKLY,
    MONTHLY,
    QUARTERLY,
    YEARLY;

    /** 所有月份都存在的最大日期，超过该日期改用月末。 */
    private static final int SAFE_DAY_OF_MONTH = 28;

    /**
     * 按首次执行时间生成 Quartz Cron 表达式（秒 分 时 日 月 周）。
     *
     * @param anchor 首次执行时间，需已换算到调度时区
     * @return Quartz Cron 表达式
     */
    public String toCron(LocalDateTime anchor) {
        // 第一步：确保周期换算具有确定的时间锚点。
        Assert.notNull(anchor, "首次执行时间不能为空");
        String time = anchor.getSecond() + " " + anchor.getMinute() + " " + anchor.getHour();
        int day = anchor.getDayOfMonth();
        String dayOfMonth = day > SAFE_DAY_OF_MONTH ? "L" : String.valueOf(day);
        int month = anchor.getMonthValue();
        // 第二步：按周期拼装日、月、周字段；日与周互斥，未使用的一侧填 ?。
        switch (this) {
            case DAILY:
                return time + " * * ?";
            case WEEKLY:
                String week = anchor.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
                    .toUpperCase(Locale.ROOT);
                return time + " ? * " + week;
            case MONTHLY:
                return time + " " + dayOfMonth + " * ?";
            case QUARTERLY:
                // 以锚点月份在季度内的位置为起点，每 3 个月一次，例如 11 月 → 2/3（2、5、8、11 月）。
                int quarterStartMonth = (month - 1) % 3 + 1;
                return time + " " + dayOfMonth + " " + quarterStartMonth + "/3 ?";
            case YEARLY:
                return time + " " + dayOfMonth + " " + month + " ?";
            default:
                throw new IllegalStateException("不支持的任务周期: " + this);
        }
    }
}
