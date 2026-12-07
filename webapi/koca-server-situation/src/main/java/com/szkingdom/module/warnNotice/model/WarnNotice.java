package com.szkingdom.module.warnNotice.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WarnNotice {

    private String customFormJson;
    private String noticeId;
    private String noticeNo;
    private String title;
    private String noticeType;
    private String urgencyLevel;
    private String feedbackRequired;
    private String longTermFlag;
    private LocalDateTime deadlineTime;
    private String techAuditRequired;
    private String noticeStatus;
    private String importantFlag;
    private String remindNodes;
    private String customRemindType;
    private Integer customRemindValue;
    private String customRemindUnit;
    private String customRemindContent;
    private String content;
    private String targetScopeDesc;
    private Integer targetOrgCount;
    private String publisherRoleType;
    private String publisherAgencyCode;
    private String publisherAgencyName;
    private LocalDateTime publishTime;
    private String createdUserId;
    private String createdUserName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
