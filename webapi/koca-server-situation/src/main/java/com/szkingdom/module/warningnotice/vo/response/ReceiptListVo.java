package com.szkingdom.module.warningnotice.vo.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ReceiptListVo {

    private String receiptId;
    private String noticeId;
    private String noticeNo;
    private String title;
    private String noticeType;
    private String urgencyLevel;
    private String publishOrg;
    private String orgCode;
    private String orgName;
    private String orgType;
    private String readStatus;
    private String feedbackStatus;
    private String auditStatus;
    private String processInstanceId;
    private String workflowStatus;
    private String workflowNode;
    private String overdueFlag;
    private LocalDateTime publishTime;
    private LocalDateTime deadlineTime;
    private LocalDateTime submitTime;
}
