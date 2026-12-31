package com.szkingdom.module.warnNotice.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WarnNoticeReceipt {

    private String receiptId;
    private String noticeId;
    private String orgCode;
    private String orgName;
    private String orgType;
    private String csrcRegionName;
    private LocalDateTime readTime;
    private String feedbackStatus;
    private LocalDateTime lastUrgeTime;
    private String disposeConclusion;
    private LocalDateTime finishTime;
    private String contactName;
    private String contactPhone;
    private String feedbackContent;
    private String submitUserId;
    private String submitUserName;
    private LocalDateTime submitTime;
    private String isForWard;//是否为转发机构
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    /** 限定可见角色，为空不限。 */
    private String audience;
}
