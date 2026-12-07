package com.szkingdom.module.warnNotice.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WarnNoticeCcListVo {

    private String ccId;
    private String noticeId;
    private String noticeNo;
    private String title;
    private String noticeType;
    private String urgencyLevel;
    private String feedbackRequired;
    private String noticeStatus;
    private String feedbackStatus;
    private String ccTargetType;
    private String ccTargetCode;
    private String ccTargetName;
    private String readStatus;
    private LocalDateTime readTime;
    private LocalDateTime publishTime;
    private LocalDateTime deadlineTime;
    private LocalDateTime createdAt;
}
