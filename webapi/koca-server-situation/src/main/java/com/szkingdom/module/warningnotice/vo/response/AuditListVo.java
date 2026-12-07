package com.szkingdom.module.warningnotice.vo.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AuditListVo {

    private String feedbackId;
    private String receiptId;
    private String noticeId;
    private String noticeNo;
    private String title;
    private String noticeType;
    private String orgCode;
    private String orgName;
    private String disposeConclusion;
    private LocalDateTime finishTime;
    private String contactName;
    private String contactPhone;
    private String feedbackContent;
    private String auditStatus;
    private String processInstanceId;
    private String workflowStatus;
    private String workflowNode;
    private String auditOpinion;
    private String auditorName;
    private LocalDateTime publishTime;
    private LocalDateTime deadlineTime;
    private LocalDateTime submitTime;
    private LocalDateTime auditTime;
}
