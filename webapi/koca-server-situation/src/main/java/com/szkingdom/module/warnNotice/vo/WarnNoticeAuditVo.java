package com.szkingdom.module.warnNotice.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WarnNoticeAuditVo {

    private String auditId;
    private String noticeId;
    private String receiptId;
    private String auditType;
    private String auditResult;
    private String auditOpinion;
    private String auditorRole;
    private String auditorAgencyName;
    private LocalDateTime auditTime;
}
