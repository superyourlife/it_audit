package com.szkingdom.module.warnNotice.vo;

import lombok.Data;

import java.time.LocalDateTime;

/** 发送给本单位的审核意见 */
@Data
public class WarnNoticeOpinionVo {

    private String opinionId;
    private String noticeId;
    private String receiptId;
    private String noticeNo;
    private String title;
    private String noticeType;
    private String publisherUnit;
    private String orgName;
    private String auditOpinion;
    private String senderName;
    private LocalDateTime readTime;
    private LocalDateTime createdAt;
}
