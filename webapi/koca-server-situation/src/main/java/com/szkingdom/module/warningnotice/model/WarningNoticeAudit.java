package com.szkingdom.module.warningnotice.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WarningNoticeAudit {

    private String auditId;
    private String tenantId;
    private String feedbackId;
    private String receiptId;
    private String noticeId;
    private String auditResult;
    private String auditOpinion;
    private String processInstanceId;
    private String workflowNode;
    private String auditorNo;
    private String auditorName;
    private LocalDateTime auditTime;
}
