package com.szkingdom.module.warnNotice.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WarnNoticeSubmitResultVo {

    private String noticeId;
    private String noticeNo;
    private String noticeStatus;
    private Integer targetOrgCount;
    /** 设置了定时的，返回定时任务。 */
    private String scheduleId;
    private LocalDateTime nextRunAt;
}
