package com.szkingdom.module.warnNotice.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WarnNoticeListVo {

    private String noticeId;
    private String noticeNo;
    private String title;
    private String noticeType;
    private String urgencyLevel;
    private String feedbackRequired;
    private String techAuditRequired;
    private String noticeStatus;
    private String importantFlag;
    private LocalDateTime publishTime;
    private LocalDateTime deadlineTime;
    private String createdUserName;
    private Integer targetOrgCount;
    private Integer readCount;
    private Integer feedbackCount;
    private Integer overdueCount;
    private String cc;
    private String readStatus;
}
