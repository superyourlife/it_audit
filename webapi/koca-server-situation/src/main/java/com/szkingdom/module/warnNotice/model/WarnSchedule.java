package com.szkingdom.module.warnNotice.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** 定时任务。contentJson 是通报内容（{@link WarnNotice}），每次执行据此新建一条通报。 */
@Data
public class WarnSchedule {

    private String scheduleId;
    private String taskNo;
    private String title;
    private String noticeType;
    private String publisherUnit;
    private String contentJson;
    private String periodUnit;
    private Integer periodInterval;
    private String runTime;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;
    private LocalDateTime nextRunAt;
    private LocalDateTime lastRunAt;
    private Integer runCount;
    private String status;
    private String lastError;
    private String terminatedBy;
    private LocalDateTime terminatedAt;
    private String createdUserId;
    private String createdUserName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public WarnScheduleSetting setting() {
        WarnScheduleSetting s = new WarnScheduleSetting();
        s.setPeriodUnit(periodUnit);
        s.setPeriodInterval(periodInterval);
        s.setRunTime(runTime);
        s.setStartDate(startDate.toString());
        s.setEndDate(endDate.toString());
        return s;
    }

    public void apply(WarnScheduleSetting s) {
        periodUnit = s.getPeriodUnit();
        periodInterval = s.getPeriodInterval();
        runTime = s.getRunTime();
        startDate = LocalDate.parse(s.getStartDate());
        endDate = LocalDate.parse(s.getEndDate());
    }
}
