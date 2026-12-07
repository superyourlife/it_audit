/*
 * <p>文件名称: TechRiskSchedulePeriodTest.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.constant;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** 定时任务周期到 Quartz Cron 表达式的换算测试。 */
class TechRiskSchedulePeriodTest {

    /** 以 2026-11-01（周日）02:30:00 为锚点的各周期表达式。 */
    @Test
    void buildsCronFromAnchor() {
        LocalDateTime anchor = LocalDateTime.of(2026, 11, 1, 2, 30, 0);

        assertEquals("0 30 2 * * ?", TechRiskSchedulePeriod.DAILY.toCron(anchor));
        assertEquals("0 30 2 ? * SUN", TechRiskSchedulePeriod.WEEKLY.toCron(anchor));
        assertEquals("0 30 2 1 * ?", TechRiskSchedulePeriod.MONTHLY.toCron(anchor));
        assertEquals("0 30 2 1 2/3 ?", TechRiskSchedulePeriod.QUARTERLY.toCron(anchor));
        assertEquals("0 30 2 1 11 ?", TechRiskSchedulePeriod.YEARLY.toCron(anchor));
    }

    /** 锚点日期超过 28 日时，月度及以上周期改为每月最后一天，避免 Quartz 跳过小月。 */
    @Test
    void usesLastDayOfMonthAfterTheTwentyEighth() {
        LocalDateTime anchor = LocalDateTime.of(2026, 1, 31, 23, 5, 9);

        assertEquals("9 5 23 L * ?", TechRiskSchedulePeriod.MONTHLY.toCron(anchor));
        assertEquals("9 5 23 L 1/3 ?", TechRiskSchedulePeriod.QUARTERLY.toCron(anchor));
        assertEquals("9 5 23 L 1 ?", TechRiskSchedulePeriod.YEARLY.toCron(anchor));
        assertEquals("9 5 23 ? * SAT", TechRiskSchedulePeriod.WEEKLY.toCron(anchor));
    }
}
