package com.szkingdom.module.warningnotice.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WarningNotice {

    private String noticeId;
    private String tenantId;
    private String noticeNo;
    private String title;
    private String noticeType;
    private String urgencyLevel;
    private String feedbackRequired;
    private String longTermFlag;
    private LocalDateTime startTime;
    private LocalDateTime deadlineTime;
    private String selectedForm;
    private String ccTargets;
    private String importantFlag;
    private String remindNodes;
    private String customRemindType;
    private Integer customRemindValue;
    private String customRemindUnit;
    private String customRemindContent;
    private String content;
    private String status;
    private String publishOrg;
    private String creatorNo;
    private String creatorName;
    private LocalDateTime publishTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
