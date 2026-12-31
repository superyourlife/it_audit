package com.szkingdom.module.warnNotice.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WarnNoticeAudit {

    private String auditId;
    private String noticeId;
    private String auditResult;
    private String auditOpinion;
    private String auditorUserId;
    private String auditorRole;
    private String auditorAgencyCode;
    private String auditorAgencyName;
    private LocalDateTime auditTime;
    private String auditType;
    private String receiptId;
}
