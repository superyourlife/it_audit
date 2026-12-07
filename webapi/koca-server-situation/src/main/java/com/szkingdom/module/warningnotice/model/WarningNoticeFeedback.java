package com.szkingdom.module.warningnotice.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WarningNoticeFeedback {

    private String feedbackId;
    private String tenantId;
    private String receiptId;
    private String noticeId;
    private String orgCode;
    private String orgName;
    private String disposeConclusion;
    private LocalDateTime finishTime;
    private String contactName;
    private String contactPhone;
    private String feedbackContent;
    private String submitStatus;
    private String auditStatus;
    private String processInstanceId;
    private String workflowNode;
    private String submitterNo;
    private String submitterName;
    private LocalDateTime submitTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
