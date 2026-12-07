package com.szkingdom.module.warningnotice.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WarningNoticeReceipt {

    private String receiptId;
    private String tenantId;
    private String noticeId;
    private String orgCode;
    private String orgName;
    private String orgType;
    private String readStatus;
    private LocalDateTime readTime;
    private String feedbackStatus;
    private String auditStatus;
    private String processInstanceId;
    private String workflowStatus;
    private String workflowNode;
    private String overdueFlag;
    private Integer urgeCount;
    private LocalDateTime lastUrgeTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
