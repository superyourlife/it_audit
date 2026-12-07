package com.szkingdom.module.warnNotice.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WarnNoticeFeedback {

    private String feedbackId;
    private String receiptId;
    private String noticeId;
    private String orgCode;
    private String orgName;
    private String disposeConclusion;
    private LocalDateTime finishTime;
    private String contactName;
    private String contactPhone;
    private String feedbackContent;
    private String submitUserId;
    private String submitUserName;
    private String feedBackStatus;
    private LocalDateTime submitTime;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
